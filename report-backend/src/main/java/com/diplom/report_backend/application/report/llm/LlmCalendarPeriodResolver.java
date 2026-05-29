package com.diplom.report_backend.application.report.llm;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;

public final class LlmCalendarPeriodResolver {

    private LlmCalendarPeriodResolver() {
    }

    public static LlmCalendarPeriod resolve(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return none();
        }
        if (from.isAfter(to)) {
            LocalDate tmp = from;
            from = to;
            to = tmp;
        }

        Optional<LlmCalendarPeriod> year = tryYear(from, to);
        if (year.isPresent()) {
            return year.get();
        }
        Optional<LlmCalendarPeriod> quarter = tryQuarter(from, to);
        if (quarter.isPresent()) {
            return quarter.get();
        }
        Optional<LlmCalendarPeriod> month = tryMonth(from, to);
        return month.orElseGet(LlmCalendarPeriodResolver::none);
    }

    private static Optional<LlmCalendarPeriod> tryYear(LocalDate from, LocalDate to) {
        if (from.getYear() != to.getYear()) {
            return Optional.empty();
        }
        if (from.getMonthValue() != 1 || from.getDayOfMonth() != 1
                || to.getMonthValue() != 12 || to.getDayOfMonth() != 31) {
            return Optional.empty();
        }
        int prevYear = from.getYear() - 1;
        return Optional.of(new LlmCalendarPeriod(
                LlmCalendarPeriod.Kind.YEAR,
                LocalDate.of(prevYear, 1, 1),
                LocalDate.of(prevYear, 12, 31),
                "за " + prevYear + " год"));
    }

    private static Optional<LlmCalendarPeriod> tryQuarter(LocalDate from, LocalDate to) {
        if (from.getYear() != to.getYear()) {
            return Optional.empty();
        }
        int year = from.getYear();
        LocalDate[][] quarters = {
                {LocalDate.of(year, 1, 1), LocalDate.of(year, 3, 31)},
                {LocalDate.of(year, 4, 1), LocalDate.of(year, 6, 30)},
                {LocalDate.of(year, 7, 1), LocalDate.of(year, 9, 30)},
                {LocalDate.of(year, 10, 1), LocalDate.of(year, 12, 31)}
        };
        for (int q = 0; q < quarters.length; q++) {
            if (!from.equals(quarters[q][0]) || !to.equals(quarters[q][1])) {
                continue;
            }
            if (q == 0) {
                int prevYear = year - 1;
                return Optional.of(new LlmCalendarPeriod(
                        LlmCalendarPeriod.Kind.QUARTER,
                        LocalDate.of(prevYear, 10, 1),
                        LocalDate.of(prevYear, 12, 31),
                        "за 4 квартал " + prevYear + " года"));
            }
            LocalDate[] prev = quarters[q - 1];
            return Optional.of(new LlmCalendarPeriod(
                    LlmCalendarPeriod.Kind.QUARTER,
                    prev[0],
                    prev[1],
                    "за " + q + " квартал " + year + " года"));
        }
        return Optional.empty();
    }

    private static Optional<LlmCalendarPeriod> tryMonth(LocalDate from, LocalDate to) {
        if (!from.getMonth().equals(to.getMonth()) || from.getYear() != to.getYear()) {
            return Optional.empty();
        }
        if (from.getDayOfMonth() != 1 || to.getDayOfMonth() != to.lengthOfMonth()) {
            return Optional.empty();
        }
        YearMonth previous = YearMonth.from(from).minusMonths(1);
        String phrase = "за " + monthNameNominative(previous.getMonthValue()) + " " + previous.getYear() + " года";
        return Optional.of(new LlmCalendarPeriod(
                LlmCalendarPeriod.Kind.MONTH,
                previous.atDay(1),
                previous.atEndOfMonth(),
                phrase));
    }

    private static String monthNameNominative(int monthValue) {
        return switch (monthValue) {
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
            case 12 -> "декабрь";
            default -> "месяц";
        };
    }

    private static LlmCalendarPeriod none() {
        return new LlmCalendarPeriod(LlmCalendarPeriod.Kind.NONE, null, null, "");
    }
}
