package com.diplom.report_backend.application.schedule;

import com.diplom.report_backend.domain.schedule.PeriodOffsetAnchor;
import com.diplom.report_backend.domain.schedule.ScheduleFrequency;

public final class SchedulePresentation {

    private SchedulePresentation() {
    }

    public static String frequencyRu(ScheduleFrequency frequency) {
        if (frequency == null) {
            return "";
        }
        return switch (frequency) {
            case MONTHLY -> "Ежемесячно";
            case QUARTERLY -> "Ежеквартально";
            case HALF_YEAR -> "Раз в полугодие";
            case YEARLY -> "Ежегодно";
        };
    }

    public static String offsetDescriptionRu(int days, PeriodOffsetAnchor anchor) {
        int safeDays = Math.max(0, days);
        String dayWord = dayLabel(safeDays);
        String when = anchor == PeriodOffsetAnchor.BEFORE_PERIOD_END
                ? "до конца периода"
                : "после конца периода";
        if (safeDays == 0) {
            return "в день " + (anchor == PeriodOffsetAnchor.BEFORE_PERIOD_END ? "окончания" : "окончания") + " периода";
        }
        return safeDays + " " + dayWord + " " + when;
    }

    private static String dayLabel(int days) {
        int mod100 = days % 100;
        int mod10 = days % 10;
        if (mod100 >= 11 && mod100 <= 14) {
            return "дней";
        }
        return switch (mod10) {
            case 1 -> "день";
            case 2, 3, 4 -> "дня";
            default -> "дней";
        };
    }
}
