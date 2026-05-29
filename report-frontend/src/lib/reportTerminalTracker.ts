import { waitForReportTerminal } from "./waitForReport";

const STORAGE_KEY = "report-app.pending-report-ids";

type TerminalListener = (reportId: string) => void;

const active = new Set<string>();
let listener: TerminalListener | null = null;

function loadStoredIds(): string[] {
  if (typeof sessionStorage === "undefined") {
    return [];
  }
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return [];
    }
    const parsed = JSON.parse(raw) as unknown;
    return Array.isArray(parsed) ? parsed.filter((id): id is string => typeof id === "string") : [];
  } catch {
    return [];
  }
}

function persistIds() {
  if (typeof sessionStorage === "undefined") {
    return;
  }
  sessionStorage.setItem(STORAGE_KEY, JSON.stringify([...active]));
}

function clearStoredId(reportId: string) {
  if (typeof sessionStorage === "undefined") {
    return;
  }
  const remaining = loadStoredIds().filter((id) => id !== reportId);
  if (remaining.length === 0) {
    sessionStorage.removeItem(STORAGE_KEY);
  } else {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(remaining));
  }
}

function finishWatch(reportId: string) {
  active.delete(reportId);
  clearStoredId(reportId);
}

function startWatch(reportId: string) {
  if (active.has(reportId)) {
    return;
  }
  active.add(reportId);
  persistIds();

  void (async () => {
    try {
      await waitForReportTerminal(reportId, { intervalMs: 2500 });
    } catch {
    } finally {
      finishWatch(reportId);
      listener?.(reportId);
    }
  })();
}

export const reportTerminalTracker = {
  setListener(next: TerminalListener | null) {
    listener = next;
  },

  watch(reportId: string) {
    if (!reportId) {
      return;
    }
    startWatch(reportId);
  },

  resumePending() {
    for (const reportId of loadStoredIds()) {
      startWatch(reportId);
    }
  }
};
