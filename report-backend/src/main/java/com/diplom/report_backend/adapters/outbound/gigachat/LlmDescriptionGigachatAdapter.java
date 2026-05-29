package com.diplom.report_backend.adapters.outbound.gigachat;

import com.diplom.report_backend.application.report.llm.CategoricalAxisDetector;
import com.diplom.report_backend.application.report.llm.LlmCategorySlice;
import com.diplom.report_backend.application.report.llm.LlmCategorySlicesResolver;
import com.diplom.report_backend.application.report.llm.LlmCategoryTokenExpander;
import com.diplom.report_backend.application.report.llm.LlmDescriptionStylePolisher;
import com.diplom.report_backend.application.report.llm.LlmNumericSeriesSummary;
import com.diplom.report_backend.application.report.llm.LlmOutboundPromptFactory;
import com.diplom.report_backend.application.report.llm.LlmResponseRedactor;
import com.diplom.report_backend.application.report.port.LlmDescriptionPort;
import com.diplom.report_backend.config.ReportLlmPromptProperties;
import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import com.diplom.report_backend.domain.report.model.TextDescription;
import org.springframework.ai.chat.client.ChatClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class LlmDescriptionGigachatAdapter implements LlmDescriptionPort {

    private final ChatClient chatClient;
    private final ReportLlmPromptProperties promptProperties;
    private final String modelLabel;

    public LlmDescriptionGigachatAdapter(
            ChatClient chatClient,
            ReportLlmPromptProperties promptProperties,
            String modelLabel
    ) {
        this.chatClient = chatClient;
        this.promptProperties = promptProperties;
        this.modelLabel = modelLabel;
    }

    @Override
    public TextDescription describe(
            ChartTemplate template,
            Chart chart,
            Dataset dataset,
            LocalDate periodFrom,
            LocalDate periodTo,
            int figureNumber
    ) {
        return describe(template, chart, dataset, periodFrom, periodTo, figureNumber, null);
    }

    @Override
    public TextDescription describe(
            ChartTemplate template,
            Chart chart,
            Dataset dataset,
            LocalDate periodFrom,
            LocalDate periodTo,
            int figureNumber,
            String periodComparisonHint
    ) {
        Objects.requireNonNull(chart, "chart");
        String system = LlmOutboundPromptFactory.systemMessage();
        List<LlmCategorySlice> categorySlices = LlmCategorySlicesResolver.resolve(chart);
        boolean categorical = promptProperties.isCategoricalLlmTokenization() && !categorySlices.isEmpty();
        if (categorical) {
            system = system + "\n\n" + LlmOutboundPromptFactory.categoricalTokenSystemAddendum();
        }
        String userRaw = LlmOutboundPromptFactory.userMessage(
                template,
                dataset,
                periodFrom,
                periodTo,
                figureNumber,
                promptProperties.isIncludeTemplateNameInPrompt()
        );
        if (categorical) {
            double total = categorySlices.stream().mapToDouble(LlmCategorySlice::value).sum();
            userRaw += "\n— "
                    + LlmOutboundPromptFactory.stripForbiddenPatterns(
                    CategoricalAxisDetector.formatSlicesForPrompt(categorySlices, total)
            );
        } else if (promptProperties.isIncludeDataNumericSummaryInPrompt()) {
            String numericSummary = LlmNumericSeriesSummary.forLlmPrompt(chart);
            if (!numericSummary.isBlank()) {
                userRaw += "\n— Сводка по числам (можно использовать в выводах): "
                        + LlmOutboundPromptFactory.stripForbiddenPatterns(numericSummary);
            }
        }
        if (periodComparisonHint != null && !periodComparisonHint.isBlank()) {
            userRaw += "\n— "
                    + LlmOutboundPromptFactory.stripForbiddenPatterns(periodComparisonHint.trim());
        }
        String user = LlmOutboundPromptFactory.stripForbiddenPatterns(userRaw);
        String content = chatClient.prompt()
                .system(system)
                .user(user)
                .call()
                .content();
        if (content == null || content.isBlank()) {
            throw new IllegalStateException("GigaChat returned empty content");
        }
        String safe = LlmResponseRedactor.redact(content);
        String expanded = categorical ? LlmCategoryTokenExpander.expand(safe, categorySlices) : safe;
        String finalText = LlmDescriptionStylePolisher.polish(expanded, periodFrom, periodTo);
        return new TextDescription(template.id(), modelLabel, finalText);
    }
}
