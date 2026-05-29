package com.diplom.report_backend.application.report.llm;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


public final class LlmPeriodPhraseFormatter {

    private static final DateTimeFormatter DATE_RU = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.forLanguageTag("ru"));

    private LlmPeriodPhraseFormatter() {
    }

    public static String format(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return "за выбранный период";
        }
        if (from.isAfter(to)) {
            LocalDate tmp = from;
            from = to;
            to = tmp;
        }

        String calendarYear = tryCalendarYear(from, to);
        if (calendarYear != null) {
            return calendarYear;
        }
        String halfYear = tryHalfYear(from, to);
        if (halfYear != null) {
            return halfYear;
        }
        String quarter = tryQuarter(from, to);
        if (quarter != null) {
            return quarter;
        }
        String month = tryCalendarMonth(from, to);
        if (month != null) {
            return month;
        }
        return "за период с " + DATE_RU.format(from) + " по " + DATE_RU.format(to);
    }

    private static String tryCalendarYear(LocalDate from, LocalDate to) {
        if (from.getYear() != to.getYear()) {
            return null;
        }
        if (from.getMonthValue() == 1 && from.getDayOfMonth() == 1
                && to.getMonthValue() == 12 && to.getDayOfMonth() == 31) {
            return "за " + from.getYear() + " год";
        }
        return null;
    }

    private static String tryHalfYear(LocalDate from, LocalDate to) {
        if (from.getYear() != to.getYear()) {
            return null;
        }
        int year = from.getYear();
        if (from.equals(LocalDate.of(year, 1, 1)) && to.equals(LocalDate.of(year, 6, 30))) {
            return "за 1 полугодие " + year + " года";
        }
        if (from.equals(LocalDate.of(year, 7, 1)) && to.equals(LocalDate.of(year, 12, 31))) {
            return "за 2 полугодие " + year + " года";
        }
        return null;
    }

    private static String tryQuarter(LocalDate from, LocalDate to) {
        if (from.getYear() != to.getYear()) {
            return null;
        }
        int year = from.getYear();
        LocalDate[][] quarters = {
                {LocalDate.of(year, 1, 1), LocalDate.of(year, 3, 31)},
                {LocalDate.of(year, 4, 1), LocalDate.of(year, 6, 30)},
                {LocalDate.of(year, 7, 1), LocalDate.of(year, 9, 30)},
                {LocalDate.of(year, 10, 1), LocalDate.of(year, 12, 31)}
        };
        for (int q = 0; q < quarters.length; q++) {
            if (from.equals(quarters[q][0]) && to.equals(quarters[q][1])) {
                return "за " + (q + 1) + " квартал " + year + " года";
            }
        }
        return null;
    }

    private static String tryCalendarMonth(LocalDate from, LocalDate to) {
        if (!from.getMonth().equals(to.getMonth()) || from.getYear() != to.getYear()) {
            return null;
        }
        if (from.getDayOfMonth() != 1 || to.getDayOfMonth() != to.lengthOfMonth()) {
            return null;
        }
        return "за " + monthNameNominative(from.getMonth()) + " " + from.getYear() + " года";
    }

    private static String monthNameNominative(Month month) {
        return switch (month) {
            case JANUARY -> "январь";
            case FEBRUARY -> "февраль";
            case MARCH -> "март";
            case APRIL -> "апрель";
            case MAY -> "май";
            case JUNE -> "июнь";
            case JULY -> "июль";
            case AUGUST -> "август";
            case SEPTEMBER -> "сентябрь";
            case OCTOBER -> "октябрь";
            case NOVEMBER -> "ноябрь";
            case DECEMBER -> "декабрь";
        };
    }
}
