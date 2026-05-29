export const CREATION_STATUS_MESSAGES = [
  "Создаем запись отчета…",
  "Подключаем датасеты и шаблоны диаграмм…",
  "Собираем визуализации и описания…",
  "Формируем документ…"
] as const;

export function isAbortError(error: unknown): boolean {
  return error instanceof DOMException && error.name === "AbortError";
}
