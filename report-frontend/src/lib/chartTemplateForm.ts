const MULTI_Y_CHART_TYPES = new Set(["LINE", "BAR", "AREA", "STACKED_BAR"]);

export const MULTI_Y_DELIMITER = "|";

export function chartTypeSupportsMultiY(chartType: string): boolean {
  return MULTI_Y_CHART_TYPES.has(chartType.trim().toUpperCase());
}

export function joinYFields(fields: string[]): string {
  return fields.join(MULTI_Y_DELIMITER);
}

export function parseYFields(yFieldRaw: string): string[] {
  const trimmed = yFieldRaw.trim();
  if (!trimmed) {
    return [];
  }
  if (!trimmed.includes(MULTI_Y_DELIMITER)) {
    return [trimmed];
  }
  return trimmed
    .split("|")
    .map((part) => part.trim())
    .filter(Boolean);
}

export function yFieldSeriesLabels(yField: string): string[] {
  const parts = parseYFields(yField);
  return parts.length > 1 ? parts : [];
}
