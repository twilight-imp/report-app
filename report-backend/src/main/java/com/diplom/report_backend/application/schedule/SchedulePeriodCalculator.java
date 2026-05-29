package com.diplom.report_backend.application.schedule;

import com.diplom.report_backend.domain.schedule.PeriodOffsetAnchor;
import com.diplom.report_backend.domain.schedule.ScheduleFrequency;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class SchedulePeriodCalculator {

    public static final ZoneId DEFAULT_ZONE = ZoneId.of("Europe/Moscow");

    private SchedulePeriodCalculator() {
    }

    public static SchedulePeriodRange resolvePreviousPeriod(ScheduleFrequency frequency, LocalDate referenceDate) {
        if (referenceDate == null) {
            throw new IllegalArgumentException("referenceDate is required");
        }
        return switch (frequency) {
            case MONTHLY -> previousMonth(referenceDate);
            case QUARTERLY -> previousQuarter(referenceDate);
            case HALF_YEAR -> previousHalfYear(referenceDate);
            case YEARLY -> previousYear(referenceDate);
        };
    }

    public static LocalDate triggerDate(
            LocalDate periodEnd,
            int offsetDays,
            PeriodOffsetAnchor anchor
    ) {
        int safeOffset = Math.max(0, offsetDays);
        return switch (anchor) {
            case AFTER_PERIOD_END -> periodEnd.plusDays(safeOffset);
            case BEFORE_PERIOD_END -> periodEnd.minusDays(safeOffset);
        };
    }

    public static Instant computeNextRunAt(
            ScheduleFrequency frequency,
            int offsetDays,
            PeriodOffsetAnchor anchor,
            ZoneId zone,
            LocalDate notBeforeDate
    ) {
        ZoneId safeZone = zone == null ? DEFAULT_ZONE : zone;
        LocalDate cursor = notBeforeDate == null ? LocalDate.now(safeZone) : notBeforeDate;
        for (int attempt = 0; attempt < 400; attempt++) {
            SchedulePeriodRange period = resolvePreviousPeriod(frequency, cursor);
            LocalDate trigger = triggerDate(period.to(), offsetDays, anchor);
            if (!trigger.isBefore(notBeforeDate)) {
                return trigger.atTime(9, 0).atZone(safeZone).toInstant();
            }
            cursor = cursor.plusDays(1);
        }
        throw new IllegalStateException("Could not compute next run for frequency " + frequency);
    }

    public static Instant computeNextRunAfterExecution(
            ScheduleFrequency frequency,
            int offsetDays,
            PeriodOffsetAnchor anchor,
            ZoneId zone,
            SchedulePeriodRange executedPeriod
    ) {
        LocalDate searchFrom = executedPeriod.to().plusDays(1);
        return computeNextRunAt(frequency, offsetDays, anchor, zone, searchFrom);
    }

    private static SchedulePeriodRange previousMonth(LocalDate referenceDate) {
        YearMonth month = YearMonth.from(referenceDate).minusMonths(1);
        return new SchedulePeriodRange(
                month.atDay(1),
                month.atEndOfMonth(),
                monthLabel(month)
        );
    }

    private static SchedulePeriodRange previousQuarter(LocalDate referenceDate) {
        int year = referenceDate.getYear();
        int currentQuarter = (referenceDate.getMonthValue() - 1) / 3 + 1;
        int lastEndedQuarter = currentQuarter - 1;
        if (lastEndedQuarter == 0) {
            year--;
            lastEndedQuarter = 4;
        }
        LocalDate from = switch (lastEndedQuarter) {
            case 1 -> LocalDate.of(year, 1, 1);
            case 2 -> LocalDate.of(year, 4, 1);
            case 3 -> LocalDate.of(year, 7, 1);
            default -> LocalDate.of(year, 10, 1);
        };
        LocalDate to = switch (lastEndedQuarter) {
            case 1 -> LocalDate.of(year, 3, 31);
            case 2 -> LocalDate.of(year, 6, 30);
            case 3 -> LocalDate.of(year, 9, 30);
            default -> LocalDate.of(year, 12, 31);
        };
        return new SchedulePeriodRange(from, to, lastEndedQuarter + " квартал " + year + " года");
    }

    private static SchedulePeriodRange previousHalfYear(LocalDate referenceDate) {
        int year = referenceDate.getYear();
        if (referenceDate.getMonthValue() <= 6) {
            return new SchedulePeriodRange(
                    LocalDate.of(year - 1, 7, 1),
                    LocalDate.of(year - 1, 12, 31),
                    "2 полугодие " + (year - 1) + " года"
            );
        }
        return new SchedulePeriodRange(
                LocalDate.of(year, 1, 1),
                LocalDate.of(year, 6, 30),
                "1 полугодие " + year + " года"
        );
    }

    private static SchedulePeriodRange previousYear(LocalDate referenceDate) {
        int year = referenceDate.getYear() - 1;
        return new SchedulePeriodRange(
                LocalDate.of(year, 1, 1),
                LocalDate.of(year, 12, 31),
                year + " год"
        );
    }

    private static String monthLabel(YearMonth month) {
        String name = switch (month.getMonthValue()) {
            case 1 -> "январь";
            case 2 -> "февраль";
            case 3 -> "март";
            case 4 -> "апрель";
            case 5 -> "май";
            case 6 -> "июнь";
            case 7 -> "июль";
            case 8 -> "август";
            case 9 -> "сентябрь";
            case 10 -> "октябрь";
            case 11 -> "ноябрь";
            default -> "декабрь";
        };
        return name + " " + month.getYear() + " года";
    }

    public static boolean isDue(Instant nextRunAt, Instant now) {
        return nextRunAt != null && !nextRunAt.isAfter(now);
    }

    public static LocalDate today(ZoneId zone) {
        return ZonedDateTime.now(zone == null ? DEFAULT_ZONE : zone).toLocalDate();
    }
}
