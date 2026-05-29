package com.diplom.report_backend.adapters.outbound.reportfile;

import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.ReportAggregate;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import com.diplom.report_backend.domain.report.model.TextDescription;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public record ReportSection(Chart chart, ChartTemplate template, TextDescription description) {

    public static List<ReportSection> fromAggregate(ReportAggregate aggregate) {
        Map<UUID, TextDescription> descriptionsByTemplate = aggregate.descriptions().stream()
                .collect(Collectors.toMap(TextDescription::chartTemplateId, item -> item, (left, right) -> left));
        Map<UUID, ChartTemplate> templatesById = aggregate.templates().stream()
                .collect(Collectors.toMap(ChartTemplate::id, item -> item, (left, right) -> left));

        List<ReportSection> sections = new ArrayList<>();
        for (Chart chart : aggregate.charts()) {
            TextDescription description = descriptionsByTemplate.getOrDefault(
                    chart.templateId(),
                    new TextDescription(chart.templateId(), "stub-llm", "Auto generated placeholder text.")
            );
            sections.add(new ReportSection(chart, templatesById.get(chart.templateId()), description));
        }
        return sections;
    }
}
