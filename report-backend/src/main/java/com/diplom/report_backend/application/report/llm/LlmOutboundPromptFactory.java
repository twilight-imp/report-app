package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.application.catalog.AnalyticsColumnResolver;
import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.ChartTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;


public final class LlmOutboundPromptFactory {

    private static final String SYSTEM_PROMPT = """
            Ты аналитик, готовишь пояснительный текст к рисунку в служебном отчёте на русском языке.
            Стиль — деловой, но живой: как пояснение коллеге-аналитику, без канцелярита и без английских терминов.
            Объём: 3–5 предложений. В начале допустимо: «Согласно данным, представленным на рисунке N, …» (если указан номер рисунка).
            Далее: что показано, как ведёт себя показатель (тренд, пики, доли), 1–2 осторожных вывода — только на основе переданной сводки.
            Если передан блок сравнения с прошлым месяцем/кварталом/годом — добавь одно короткое предложение о сопоставлении, только по цифрам из блока; не выдумывай причины.
            Запрещено в ответе:
            — английские типы графиков (BAR, LINE, DONUT, PIE) и слова «визуализация» в канцелярском смысле;
            — формулировки «ось X», «ось Y», «агрегированная метрика», имена полей БД;
            — даты в формате 2025-01-24 (используй формулировку периода из запроса или вид 24.01.2025).
            Числа и проценты — только из сводки; не выдумывай. Не используй имена людей, ИНН, адреса, URL, email и телефоны.
            """.strip();

    private LlmOutboundPromptFactory() {
    }

    public static String systemMessage() {
        return SYSTEM_PROMPT;
    }

    public static String categoricalTokenSystemAddendum() {
        return """
                Если в данных есть маркеры категорий C1, C2, C3, … — в ответе используй ТОЛЬКО эти маркеры для обозначения долей (ровно как в запросе), не подставляй свои названия категорий.
                Не меняй числа и проценты. Не добавляй новых маркеров. Формулировки строй так, чтобы они были корректны при номинативном перечислении (как в списке).
                """.strip();
    }

    public static String userMessage(ChartTemplate template, Dataset dataset, LocalDate periodFrom, LocalDate periodTo) {
        return userMessage(template, dataset, periodFrom, periodTo, 0, false);
    }

    public static String userMessage(
            ChartTemplate template,
            Dataset dataset,
            LocalDate periodFrom,
            LocalDate periodTo,
            int figureNumber
    ) {
        return userMessage(template, dataset, periodFrom, periodTo, figureNumber, false);
    }

    public static String userMessage(
            ChartTemplate template,
            Dataset dataset,
            LocalDate periodFrom,
            LocalDate periodTo,
            boolean includePublicTemplateLabel
    ) {
        return userMessage(template, dataset, periodFrom, periodTo, 0, includePublicTemplateLabel);
    }

    public static String userMessage(
            ChartTemplate template,
            Dataset dataset,
            LocalDate periodFrom,
            LocalDate periodTo,
            int figureNumber,
            boolean includePublicTemplateLabel
    ) {
        int seriesCount = countSeries(template.yField());
        String chartTypeRu = LlmChartTypeLabels.toRussian(template.chartType());
        String periodPhrase = LlmPeriodPhraseFormatter.format(periodFrom, periodTo);
        String dataLayout = describeDataLayout(dataset, template);
        String valueMode = describeValueMode(safeToken(template.aggregation()));

        String base = """
                Контекст диаграммы (обезличенный):
                — Вид: %s
                — %s
                — %s
                — Число показателей на графике: %d
                — Период для текста (используй эту формулировку): %s
                """.formatted(chartTypeRu, dataLayout, valueMode, seriesCount, periodPhrase)
                .strip();

        if (figureNumber > 0) {
            base += "\n— Номер рисунка в отчёте: " + figureNumber;
        }
        if (!includePublicTemplateLabel) {
            return base;
        }
        String label = sanitizePublicTemplateLabel(template.name());
        if (label.isBlank()) {
            return base;
        }
        return base + "\n— Тема диаграммы (можно упомянуть по смыслу, без новых фактов): " + label;
    }


    public static String sanitizePublicTemplateLabel(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return "";
        }
        String stripped = stripForbiddenPatterns(rawName.trim());
        String redacted = LlmResponseRedactor.redact(stripped);
        if (redacted.length() > 200) {
            return redacted.substring(0, 200).trim();
        }
        return redacted.trim();
    }

    private static int countSeries(String yFieldRaw) {
        if (yFieldRaw == null || yFieldRaw.isBlank()) {
            return 1;
        }
        return AnalyticsColumnResolver.parseYFields(yFieldRaw).size();
    }

    private static String describeDataLayout(Dataset dataset, ChartTemplate template) {
        String dateField = dataset.dateField();
        String xField = template.xField();
        if (dateField != null && !dateField.isBlank() && xField != null && dateField.equalsIgnoreCase(xField)) {
            return "Данные по времени: показатель меняется по датам (без технических имён полей).";
        }
        return "Данные по категориям: показатель сопоставлен с отдельными группами (без перечисления технических имён).";
    }

    private static String describeValueMode(String aggregationUpper) {
        if (aggregationUpper.contains("COUNT") && !aggregationUpper.contains("RAW")) {
            return "Значения: количество событий (подсчёт).";
        }
        if (aggregationUpper.contains("RAW")) {
            return "Значения: фактические измерения без предварительного сведения.";
        }
        return "Значения: сведённый показатель (%s).".formatted(aggregationLabelRu(aggregationUpper));
    }

    private static String aggregationLabelRu(String aggregationUpper) {
        if (aggregationUpper.contains("AVG") || aggregationUpper.contains("AVERAGE")) {
            return "среднее";
        }
        if (aggregationUpper.contains("MIN")) {
            return "минимум";
        }
        if (aggregationUpper.contains("MAX")) {
            return "максимум";
        }
        return "сумма";
    }

    private static String safeToken(String raw) {
        if (raw == null || raw.isBlank()) {
            return "UNKNOWN";
        }
        String t = raw.trim().toUpperCase(Locale.ROOT);
        if (!t.matches("[A-Z0-9_\\-,]+")) {
            return "CUSTOM";
        }
        return t.length() > 48 ? t.substring(0, 48) : t;
    }


    public static String stripForbiddenPatterns(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String withoutUuid = text.replaceAll(
                "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}",
                "[id]"
        );
        return withoutUuid.replaceAll("(?i)(inline://|jdbc:|postgres://|mysql://)", "[redacted]");
    }
}
