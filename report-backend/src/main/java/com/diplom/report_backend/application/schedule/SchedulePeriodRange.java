package com.diplom.report_backend.application.schedule;

import java.time.LocalDate;

public record SchedulePeriodRange(LocalDate from, LocalDate to, String label) {
}
