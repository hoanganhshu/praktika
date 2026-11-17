package com.nanova.language.meliya.learning;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class SrsSchedulerTest {
    private final SrsScheduler scheduler = new SrsScheduler();
    private final OffsetDateTime now = OffsetDateTime.of(2026, 11, 4, 10, 0, 0, 0, ZoneOffset.UTC);

    @Test
    void successfulReviewsGrowIntervalsAndReachMastered() {
        SrsScheduler.Schedule first = scheduler.next(5, 0, 2.5, 0, now);
        SrsScheduler.Schedule second = scheduler.next(5, 1, first.ease(), first.intervalDays(), now);
        SrsScheduler.Schedule review = scheduler.next(5, 2, second.ease(), second.intervalDays(), now);
        SrsScheduler.Schedule mastered = scheduler.next(5, 4, review.ease(), review.intervalDays(), now);

        assertEquals(1, first.intervalDays());
        assertEquals(6, second.intervalDays());
        assertEquals("REVIEW", review.state());
        assertEquals("MASTERED", mastered.state());
    }

    @Test
    void failedReviewReturnsToLearningSoon() {
        SrsScheduler.Schedule failed = scheduler.next(1, 4, 2.5, 12, now);

        assertEquals("LEARNING", failed.state());
        assertEquals(0, failed.repetitions());
        assertEquals(now.plusMinutes(10), failed.dueAt());
    }
}
