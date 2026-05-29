package com.diplom.report_backend.application.schedule;

import com.diplom.report_backend.application.schedule.dto.ReportScheduleView;
import com.diplom.report_backend.domain.schedule.ReportSchedule;

public final class ReportScheduleViews {

    private ReportScheduleViews() {
    }

    public static ReportScheduleView toView(ReportSchedule schedule) {
        return new ReportScheduleView(
                schedule.id(),
                schedule.name(),
                schedule.enabled(),
                schedule.archived(),
                schedule.frequency(),
                SchedulePresentation.frequencyRu(schedule.frequency()),
                schedule.periodOffsetDays(),
                schedule.periodOffsetAnchor(),
                SchedulePresentation.offsetDescriptionRu(
                        schedule.periodOffsetDays(),
                        schedule.periodOffsetAnchor()
                ),
                schedule.outputFormat(),
                schedule.outputFormat().displayNameRu(),
                schedule.datasetIds(),
                schedule.datasetNames(),
                schedule.chartTemplateIds(),
                schedule.chartTemplateNames(),
                schedule.createdByExternalId(),
                schedule.createdByDisplayName(),
                schedule.lastRunAt(),
                schedule.nextRunAt(),
                schedule.createdAt(),
                schedule.updatedAt()
        );
    }
}
