package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LlmOutboundPromptFactoryTest {

    @Test
    void userMessageDoesNotContainDatasetOrTemplateNames() {
        UUID tid = UUID.randomUUID();
        UUID did = UUID.randomUUID();
        ChartTemplate template = new ChartTemplate(
                tid,
                "Секретный KPI ООО Рога",
                "LINE",
                "event_day",
                "revenue",
                "SUM",
                did
        );
        Dataset dataset = new Dataset(
                did,
                "Закрытая таблица продаж ACME",
                "SQL",
                "sales.fact_orders",
                "event_day"
        );
        String msg = LlmOutboundPromptFactory.userMessage(
                template,
                dataset,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31)
        );
        assertFalse(msg.contains("Секретный"));
        assertFalse(msg.contains("ACME"));
        assertFalse(msg.contains("sales."));
        assertFalse(msg.contains("revenue"));
        assertFalse(msg.contains("event_day"));
        assertTrue(msg.contains("линейная"));
        assertFalse(msg.toUpperCase().contains("LINE"));
        assertFalse(msg.contains("ось X"));
        assertTrue(msg.contains("за "));
    }

    @Test
    void whenIncludeTemplateLabel_addsSanitizedLine() {
        UUID tid = UUID.randomUUID();
        UUID did = UUID.randomUUID();
        ChartTemplate template = new ChartTemplate(
                tid,
                "Динамика заказов по каналам",
                "BAR",
                "day",
                "cnt",
                "SUM",
                did
        );
        Dataset dataset = new Dataset(did, "Internal DS", "SQL", "x.y", "day");
        String msg = LlmOutboundPromptFactory.userMessage(
                template,
                dataset,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31),
                2,
                true
        );
        assertTrue(msg.contains("рисунке: 2") || msg.contains("рисунка в отчёте: 2"));
        assertTrue(msg.contains("Тема диаграммы"));
        assertTrue(msg.contains("столбчатая"));
        assertTrue(msg.contains("Динамика заказов"));
        assertFalse(msg.contains("Internal DS"));
    }
}
