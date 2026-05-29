package com.diplom.report_backend.application.schedule;

import com.diplom.report_backend.domain.schedule.PeriodOffsetAnchor;
import com.diplom.report_backend.domain.schedule.ScheduleFrequency;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulePeriodCalculatorTest {
    private static final ZoneId ZONE = ZoneId.of("Europe/Moscow");

    @Test
    void previousQuarter_onApril3_isQ1() {
        SchedulePeriodRange range = SchedulePeriodCalculator.resolvePreviousPeriod(
                ScheduleFrequency.QUARTERLY, LocalDate.of(2026, 4, 3)
        );
        assertEquals(LocalDate.of(2026, 1, 1), range.from());
        assertEquals(LocalDate.of(2026, 3, 31), range.to());
    }
    @Test
    void trigger_afterPeriodEnd_addsDays() {
        LocalDate trigger = SchedulePeriodCalculator.triggerDate(
                LocalDate.of(2026, 3, 31), 2, PeriodOffsetAnchor.AFTER_PERIOD_END
        );
        assertEquals(LocalDate.of(2026, 4, 2), trigger);
    }
    @Test
    void nextRun_quarterly_skipsPastTriggers() {
        Instant next = SchedulePeriodCalculator.computeNextRunAt(
                ScheduleFrequency.QUARTERLY, 2, PeriodOffsetAnchor.AFTER_PERIOD_END,
                ZONE, LocalDate.of(2026, 1, 3)
        );
        LocalDate trigger = next.atZone(ZONE).toLocalDate();
        assertEquals(LocalDate.of(2026, 4, 2), trigger);
    }
    @Test
    void previousHalfYear_inAugust_isFirstHalf() {
        SchedulePeriodRange range = SchedulePeriodCalculator.resolvePreviousPeriod(
                ScheduleFrequency.HALF_YEAR,
                LocalDate.of(2026, 8, 1)
        );
        assertEquals(LocalDate.of(2026, 1, 1), range.from());
        assertEquals(LocalDate.of(2026, 6, 30), range.to());
    }
    @Test
    void isDue_whenPast() {
        Instant past = Instant.parse("2020-01-01T00:00:00Z");
        assertTrue(SchedulePeriodCalculator.isDue(past, Instant.now()));
        assertFalse(SchedulePeriodCalculator.isDue(null, Instant.now()));
    }
}


