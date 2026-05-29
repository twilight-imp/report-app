export function localDateInputString(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

export function todayLocalDateInputString(): string {
  return localDateInputString(new Date());
}

export function validateReportPeriodBounds(periodFrom: string, periodTo: string): string | null {
  const from = periodFrom.trim();
  const to = periodTo.trim();
  if (!from || !to) {
    return null;
  }
  const today = todayLocalDateInputString();
  if (to < from) {
    return "Дата окончания не может быть раньше даты начала";
  }
  if (to > today) {
    return "Дата окончания не может быть позже сегодняшнего дня – в отчет попадают только уже произошедшие данные";
  }
  if (from > today) {
    return "Дата начала не может быть позже сегодняшнего дня";
  }
  return null;
}
