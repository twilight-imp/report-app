import { getAccessToken } from "../auth/accessToken";
import type {
  ChartTemplate,
  CreateChartTemplatePayload,
  CreateReportPayload,
  CreateReportSchedulePayload,
  Dataset,
  DatasetField,
  PagedReports,
  PagedReportSchedules,
  Report,
  ReportResult,
  ReportSchedule,
  UpdateChartTemplatePayload,
  UpdateReportSchedulePayload
} from "../model";
import type { AppNotification, UnreadNotificationsCount } from "../model/notification";
import { reportTerminalTracker } from "../lib/reportTerminalTracker";

function resolveApiBaseUrl(): string {
  const fromEnv = import.meta.env.VITE_API_BASE_URL?.trim();
  if (fromEnv) {
    return fromEnv.replace(/\/$/, "");
  }
  if (typeof window !== "undefined" && window.location.port === "8088") {
    return "/api";
  }
  return "http://localhost:8080/api";
}

const API_BASE_URL = resolveApiBaseUrl();

async function apiFetch(input: string, init?: RequestInit): Promise<Response> {
  const headers = new Headers(init?.headers);
  const token = getAccessToken();
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }
  return fetch(input, { ...init, headers });
}

function extractErrorMessage(raw: string): string {
  const trimmed = raw.trim();
  if (!trimmed) {
    return "Request failed";
  }
  try {
    const parsed = JSON.parse(trimmed) as { detail?: unknown; message?: unknown };
    if (typeof parsed.detail === "string" && parsed.detail.trim()) {
      return parsed.detail.trim();
    }
    if (typeof parsed.message === "string" && parsed.message.trim()) {
      return parsed.message.trim();
    }
  } catch {
  }
  return trimmed;
}

async function handleJson<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const message = await response.text();
    throw new Error(extractErrorMessage(message));
  }
  return response.json() as Promise<T>;
}

function normalizePagedReports(raw: unknown, requestedPage: number, requestedSize: number): PagedReports {
  if (Array.isArray(raw)) {
    const content = raw as Report[];
    const n = content.length;
    return {
      content,
      totalElements: n,
      totalPages: n === 0 ? 0 : 1,
      page: 0,
      size: requestedSize
    };
  }
  if (raw && typeof raw === "object") {
    const o = raw as Record<string, unknown>;
    const content = Array.isArray(o.content) ? (o.content as Report[]) : [];
    const totalElements = typeof o.totalElements === "number" ? o.totalElements : content.length;
    const totalPages = typeof o.totalPages === "number" ? o.totalPages : content.length === 0 ? 0 : 1;
    const page = typeof o.page === "number" ? o.page : requestedPage;
    const size = typeof o.size === "number" ? o.size : requestedSize;
    return { content, totalElements, totalPages, page, size };
  }
  return {
    content: [],
    totalElements: 0,
    totalPages: 0,
    page: requestedPage,
    size: requestedSize
  };
}

export type FetchOptions = {
  signal?: AbortSignal;
};

export type ReportOriginFilter = "all" | "manual" | "scheduled";

export async function fetchReportsPage(
  scope: "active" | "archived" | "all",
  page: number,
  size: number,
  order: "newest" | "oldest" = "newest",
  options?: FetchOptions & { origin?: ReportOriginFilter; scheduleId?: string }
): Promise<PagedReports> {
  const params = new URLSearchParams({
    scope,
    page: String(page),
    size: String(size),
    order
  });
  if (options?.origin && options.origin !== "all") {
    params.set("origin", options.origin);
  }
  if (options?.scheduleId) {
    params.set("scheduleId", options.scheduleId);
  }
  const response = await apiFetch(`${API_BASE_URL}/reports?${params.toString()}`, {
    cache: "no-store",
    signal: options?.signal
  });
  const raw = await handleJson<unknown>(response);
  return normalizePagedReports(raw, page, size);
}

export async function fetchDatasets(): Promise<Dataset[]> {
  const response = await apiFetch(`${API_BASE_URL}/catalog/datasets`);
  return handleJson<Dataset[]>(response);
}

function normalizeChartTemplate(raw: unknown): ChartTemplate {
  const o = raw as Record<string, unknown>;
  return {
    id: String(o.id),
    datasetId: String(o.datasetId),
    name: String(o.name ?? ""),
    chartType: String(o.chartType ?? "LINE"),
    xField: String(o.xField ?? ""),
    yField: String(o.yField ?? ""),
    aggregation: String(o.aggregation ?? "SUM"),
    active: Boolean(o.active)
  };
}

export async function fetchChartTemplates(scope: "active" | "archived" | "all" = "active"): Promise<ChartTemplate[]> {
  const response = await apiFetch(`${API_BASE_URL}/catalog/chart-templates?scope=${scope}`, { cache: "no-store" });
  const raw = await handleJson<unknown[]>(response);
  return Array.isArray(raw) ? raw.map(normalizeChartTemplate) : [];
}

export async function createChartTemplate(payload: CreateChartTemplatePayload): Promise<ChartTemplate> {
  const response = await apiFetch(`${API_BASE_URL}/catalog/chart-templates`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(payload)
  });
  const raw = await handleJson<unknown>(response);
  return normalizeChartTemplate(raw);
}

export async function updateChartTemplate(templateId: string, payload: UpdateChartTemplatePayload): Promise<ChartTemplate> {
  const response = await apiFetch(`${API_BASE_URL}/catalog/chart-templates/${templateId}`, {
    method: "PATCH",
    cache: "no-store",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(payload)
  });
  const raw = await handleJson<unknown>(response);
  return normalizeChartTemplate(raw);
}

export async function archiveChartTemplate(templateId: string): Promise<ChartTemplate> {
  const response = await apiFetch(`${API_BASE_URL}/catalog/chart-templates/${templateId}/archive`, {
    method: "POST"
  });
  const raw = await handleJson<unknown>(response);
  return normalizeChartTemplate(raw);
}

export async function restoreChartTemplate(templateId: string): Promise<ChartTemplate> {
  const response = await apiFetch(`${API_BASE_URL}/catalog/chart-templates/${templateId}/restore`, {
    method: "POST"
  });
  const raw = await handleJson<unknown>(response);
  return normalizeChartTemplate(raw);
}

export async function fetchDatasetFields(datasetId: string): Promise<DatasetField[]> {
  const response = await apiFetch(`${API_BASE_URL}/catalog/datasets/${datasetId}/fields`);
  return handleJson<DatasetField[]>(response);
}

export async function fetchReport(reportId: string, options?: FetchOptions): Promise<Report> {
  const response = await apiFetch(`${API_BASE_URL}/reports/${reportId}`, {
    cache: "no-store",
    signal: options?.signal
  });
  return handleJson<Report>(response);
}

export async function createReport(payload: CreateReportPayload): Promise<Report> {
  const response = await apiFetch(`${API_BASE_URL}/reports`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(payload)
  });
  const report = await handleJson<Report>(response);
  if (report.status === "CREATED" || report.status === "IN_PROGRESS") {
    reportTerminalTracker.watch(report.id);
  }
  return report;
}

export async function runReport(reportId: string): Promise<Report> {
  const response = await apiFetch(`${API_BASE_URL}/reports/${reportId}/run`, {
    method: "POST"
  });
  const report = await handleJson<Report>(response);
  reportTerminalTracker.watch(reportId);
  return report;
}

export async function archiveReport(reportId: string): Promise<Report> {
  const response = await apiFetch(`${API_BASE_URL}/reports/${reportId}/archive`, {
    method: "POST"
  });
  return handleJson<Report>(response);
}

export async function restoreReport(reportId: string): Promise<Report> {
  const response = await apiFetch(`${API_BASE_URL}/reports/${reportId}/restore`, {
    method: "POST"
  });
  return handleJson<Report>(response);
}

export async function fetchReportResult(reportId: string): Promise<ReportResult> {
  const response = await apiFetch(`${API_BASE_URL}/reports/${reportId}/result`);
  return handleJson<ReportResult>(response);
}

function normalizePagedSchedules(raw: unknown, requestedPage: number, requestedSize: number): PagedReportSchedules {
  if (raw && typeof raw === "object") {
    const o = raw as Record<string, unknown>;
    const content = Array.isArray(o.content) ? (o.content as ReportSchedule[]) : [];
    return {
      content,
      totalElements: typeof o.totalElements === "number" ? o.totalElements : content.length,
      totalPages: typeof o.totalPages === "number" ? o.totalPages : content.length === 0 ? 0 : 1,
      page: typeof o.page === "number" ? o.page : requestedPage,
      size: typeof o.size === "number" ? o.size : requestedSize
    };
  }
  return { content: [], totalElements: 0, totalPages: 0, page: requestedPage, size: requestedSize };
}

export async function fetchReportSchedulesPage(
  scope: "active" | "archived",
  page: number,
  size: number,
  order: "newest" | "oldest" = "newest",
  options?: FetchOptions
): Promise<PagedReportSchedules> {
  const params = new URLSearchParams({
    scope,
    page: String(page),
    size: String(size),
    order
  });
  const response = await apiFetch(`${API_BASE_URL}/report-schedules?${params.toString()}`, {
    cache: "no-store",
    signal: options?.signal
  });
  const raw = await handleJson<unknown>(response);
  return normalizePagedSchedules(raw, page, size);
}

export async function fetchReportSchedule(scheduleId: string): Promise<ReportSchedule> {
  const response = await apiFetch(`${API_BASE_URL}/report-schedules/${scheduleId}`, { cache: "no-store" });
  return handleJson<ReportSchedule>(response);
}

export async function createReportSchedule(payload: CreateReportSchedulePayload): Promise<ReportSchedule> {
  const response = await apiFetch(`${API_BASE_URL}/report-schedules`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
  return handleJson<ReportSchedule>(response);
}

export async function updateReportSchedule(
  scheduleId: string,
  payload: UpdateReportSchedulePayload
): Promise<ReportSchedule> {
  const response = await apiFetch(`${API_BASE_URL}/report-schedules/${scheduleId}`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
  return handleJson<ReportSchedule>(response);
}

export async function archiveReportSchedule(scheduleId: string): Promise<ReportSchedule> {
  const response = await apiFetch(`${API_BASE_URL}/report-schedules/${scheduleId}/archive`, { method: "POST" });
  return handleJson<ReportSchedule>(response);
}

export async function restoreReportSchedule(scheduleId: string): Promise<ReportSchedule> {
  const response = await apiFetch(`${API_BASE_URL}/report-schedules/${scheduleId}/restore`, { method: "POST" });
  return handleJson<ReportSchedule>(response);
}

export async function fetchScheduleReportsPage(
  scheduleId: string,
  page: number,
  size: number,
  order: "newest" | "oldest" = "newest",
  options?: FetchOptions
): Promise<PagedReports> {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
    order
  });
  const response = await apiFetch(
    `${API_BASE_URL}/report-schedules/${scheduleId}/reports?${params.toString()}`,
    { cache: "no-store", signal: options?.signal }
  );
  const raw = await handleJson<unknown>(response);
  return normalizePagedReports(raw, page, size);
}

export async function fetchUnreadNotifications(limit = 20): Promise<AppNotification[]> {
  const params = new URLSearchParams({ limit: String(limit) });
  const response = await apiFetch(`${API_BASE_URL}/notifications/unread?${params.toString()}`, {
    cache: "no-store"
  });
  return handleJson<AppNotification[]>(response);
}

export async function fetchUnreadNotificationsCount(): Promise<UnreadNotificationsCount> {
  const response = await apiFetch(`${API_BASE_URL}/notifications/unread-count`, { cache: "no-store" });
  return handleJson<UnreadNotificationsCount>(response);
}

export async function markNotificationRead(notificationId: string): Promise<void> {
  const response = await apiFetch(`${API_BASE_URL}/notifications/${notificationId}/read`, { method: "POST" });
  if (!response.ok) {
    throw new Error(await response.text());
  }
}

export async function markAllNotificationsRead(): Promise<void> {
  const response = await apiFetch(`${API_BASE_URL}/notifications/read-all`, { method: "POST" });
  if (!response.ok) {
    throw new Error(await response.text());
  }
}

export async function downloadReportFile(reportId: string, fileId: string, fileName: string): Promise<void> {
  const response = await apiFetch(`${API_BASE_URL}/reports/${reportId}/files/${fileId}`);
  if (!response.ok) {
    throw new Error(await response.text());
  }
  const blob = await response.blob();
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = fileName;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}
