import type { PeriodOffsetAnchor } from "../model/reportSchedule";
import { russianDayWord } from "./russianPlural";

export function formatScheduleOffsetLabel(
  periodOffsetDays: number,
  periodOffsetAnchor: PeriodOffsetAnchor
): string {
  if (periodOffsetDays === 0) {
    return "в день окончания периода";
  }
  const when = periodOffsetAnchor === "AFTER_PERIOD_END" ? "после" : "до";
  return `${periodOffsetDays} ${russianDayWord(periodOffsetDays)} ${when} конца периода`;
}
