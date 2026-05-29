package com.diplom.report_backend.application.report;

import com.diplom.report_backend.application.exception.ValidationException;
import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ReportChartDataValidator {

    public void ensurePeriodHasChartData(List<Chart> charts, List<ChartTemplate> templates) {
        List<String> emptyTemplateNames = new ArrayList<>();
        for (int index = 0; index < charts.size(); index++) {
            if (ReportChartDataInspector.hasRenderableData(charts.get(index))) {
                continue;
            }
            String templateName = index < templates.size() ? templates.get(index).name() : charts.get(index).title();
            emptyTemplateNames.add(templateName);
        }
        if (emptyTemplateNames.isEmpty()) {
            return;
        }
        String suffix = "Измените период отчета или состав диаграмм";
        if (emptyTemplateNames.size() == 1) {
            throw new ValidationException(
                    "За выбранный период нет данных для диаграммы «" + emptyTemplateNames.get(0) + "». " + suffix
            );
        }
        throw new ValidationException(
                "За выбранный период нет данных для " + emptyTemplateNames.size()
                        + " выбранных диаграмм. " + suffix
        );
    }
}
