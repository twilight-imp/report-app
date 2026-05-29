import type { ReportOutputFormat } from "./report";

export type ScheduleFrequency = "MONTHLY" | "QUARTERLY" | "HALF_YEAR" | "YEARLY";
export type PeriodOffsetAnchor = "BEFORE_PERIOD_END" | "AFTER_PERIOD_END";

export type ReportSchedule = {
  id: string;
  name: string;
  enabled: boolean;
  archived: boolean;
  frequency: ScheduleFrequency;
  frequencyRu: string;
  periodOffsetDays: number;
  periodOffsetAnchor: PeriodOffsetAnchor;
  periodOffsetDescriptionRu: string;
  outputFormat: ReportOutputFormat;
  outputFormatRu: string;
  datasetIds: string[];
  datasetNames: string[];
  chartTemplateIds: string[];
  chartTemplateNames: string[];
  createdByDisplayName: string;
  lastRunAt: string | null;
  nextRunAt: string | null;
  createdAt: string;
  updatedAt: string;
};

export type PagedReportSchedules = {
  content: ReportSchedule[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
};

export type CreateReportSchedulePayload = {
  name: string;
  frequency: ScheduleFrequency;
  periodOffsetAnchor: PeriodOffsetAnchor;
  periodOffsetDays: number;
  outputFormat: ReportOutputFormat;
  datasetIds: string[];
  chartTemplateIds: string[];
};

export type UpdateReportSchedulePayload = CreateReportSchedulePayload;
