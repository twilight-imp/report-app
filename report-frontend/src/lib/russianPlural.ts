export function russianDayWord(count: number): string {
  const n = Math.abs(Math.trunc(count));
  const mod100 = n % 100;
  const mod10 = n % 10;
  if (mod100 >= 11 && mod100 <= 14) {
    return "дней";
  }
  if (mod10 === 1) {
    return "день";
  }
  if (mod10 >= 2 && mod10 <= 4) {
    return "дня";
  }
  return "дней";
}

export function formatRussianDaysCount(count: number): string {
  const n = Math.max(0, Math.trunc(count));
  return `${n} ${russianDayWord(n)}`;
}
