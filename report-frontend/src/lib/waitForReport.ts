import type { Report } from "../model";
import { fetchReport } from "../infrastructure/api";

function sleep(ms: number, signal?: AbortSignal): Promise<void> {
  return new Promise((resolve, reject) => {
    if (signal?.aborted) {
      reject(new DOMException("Aborted", "AbortError"));
      return;
    }
    const timer = window.setTimeout(resolve, ms);
    const onAbort = () => {
      window.clearTimeout(timer);
      reject(new DOMException("Aborted", "AbortError"));
    };
    signal?.addEventListener("abort", onAbort, { once: true });
  });
}

export type WaitForReportOptions = {
  intervalMs?: number;
  timeoutMs?: number;
  signal?: AbortSignal;
};

export async function waitForReportTerminal(
  reportId: string,
  options?: WaitForReportOptions
): Promise<Report> {
  const intervalMs = options?.intervalMs ?? 2000;
  const timeoutMs = options?.timeoutMs ?? 600_000;
  const started = Date.now();

  while (true) {
    const report = await fetchReport(reportId, { signal: options?.signal });
    if (report.status === "COMPLETED" || report.status === "FAILED") {
      return report;
    }
    if (Date.now() - started > timeoutMs) {
      throw new Error("Превышено время ожидания генерации отчёта");
    }
    await sleep(intervalMs, options?.signal);
  }
}
