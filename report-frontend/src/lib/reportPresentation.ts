import type { Report, ReportOutputFormat, ReportStatus } from "../model";

export const REPORT_STATUS_RU: Record<ReportStatus, string> = {
  CREATED: "Создан",
  IN_PROGRESS: "Формируется",
  COMPLETED: "Сформирован",
  FAILED: "Ошибка"
};

export function reportStatusLabel(report: Report): string {
  const fromApi = report.statusRu?.trim();
  if (fromApi) {
    return fromApi;
  }
  return REPORT_STATUS_RU[report.status] ?? report.status;
}

export function reportFormatLabel(format: ReportOutputFormat): string {
  return format === "DOCX" ? "DOCX" : "PDF";
}

export function canRetryReportGeneration(status: ReportStatus): boolean {
  return status === "CREATED" || status === "FAILED";
}

export function formatReportDate(value: string): string {
  const parts = value.split("-");
  if (parts.length !== 3) {
    return value;
  }
  const [year, month, day] = parts;
  return `${day}.${month}.${year}`;
}

export type SelectedDiagramGroup = {
  datasetName: string;
  templateNames: string[];
};

export function groupSelectedDiagrams(
  lines: { datasetName: string; templateName: string }[]
): SelectedDiagramGroup[] {
  const grouped = new Map<string, string[]>();
  for (const line of lines) {
    const names = grouped.get(line.datasetName) ?? [];
    names.push(line.templateName);
    grouped.set(line.datasetName, names);
  }
  return Array.from(grouped.entries()).map(([datasetName, templateNames]) => ({
    datasetName,
    templateNames
  }));
}

export function formatInstantAsLocalDate(iso: string): string {
  const parsed = new Date(iso);
  if (Number.isNaN(parsed.getTime())) {
    return "";
  }
  const pad = (n: number) => String(n).padStart(2, "0");
  return `${pad(parsed.getDate())}.${pad(parsed.getMonth() + 1)}.${parsed.getFullYear()}`;
}
