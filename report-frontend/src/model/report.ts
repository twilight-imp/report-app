export type ReportStatus = "CREATED" | "IN_PROGRESS" | "COMPLETED" | "FAILED";
export type ReportOutputFormat = "PDF" | "DOCX";

export type Report = {
  id: string;
  reportName: string;
  outputFormat: ReportOutputFormat;
  status: ReportStatus;
  statusRu?: string;
  periodFrom: string;
  periodTo: string;
  createdByDisplayName: string;
  datasetIds: string[];
  chartTemplateIds: string[];
  fileNames: string[];
  archived: boolean;
  createdAt?: string;
  startedAt: string | null;
  finishedAt: string | null;
  scheduleId?: string | null;
  scheduleName?: string | null;
  scheduled?: boolean;
};

export type CreateReportPayload = {
  createdByExternalId: string;
  createdByDisplayName: string;
  reportName: string;
  outputFormat: ReportOutputFormat;
  periodFrom: string;
  periodTo: string;
  datasetIds: string[];
  chartTemplateIds: string[];
};

export type ReportResult = {
  reportId: string;
  charts: { templateId: string; title: string; dataRef: string; createdAt: string }[];
  descriptions: { templateId: string; llmModel: string; content: string; createdAt: string }[];
  files: { fileId: string; fileName: string; mimeType: string; fileSizeBytes: number; createdAt: string }[];
};

export type PagedReports = {
  content: Report[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
};
