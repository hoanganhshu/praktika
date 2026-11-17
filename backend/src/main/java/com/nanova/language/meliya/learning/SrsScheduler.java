package com.nanova.language.meliya.learning;

import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

/** Small, deterministic SM-2-inspired scheduler used by vocabulary review writes. */
@Component
public class SrsScheduler {
    public Schedule next(int quality, int repetitions, double ease, int oldInterval, OffsetDateTime now) {
        if (quality < 0 || quality > 5) {
            throw new IllegalArgumentException("quality must be between 0 and 5");
        }
        double nextEase = Math.max(1.3, ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)));
        nextEase = Math.round(nextEase * 100.0) / 100.0;
        if (quality < 3) {
            return new Schedule("LEARNING", 0, nextEase, 0, now.plusMinutes(10));
        }
        int nextRepetitions = repetitions + 1;
        int interval = nextRepetitions == 1 ? 1
                : nextRepetitions == 2 ? 6
                : Math.max(1, (int) Math.round(oldInterval * nextEase));
        String state = nextRepetitions >= 5 ? "MASTERED" : nextRepetitions >= 3 ? "REVIEW" : "LEARNING";
        return new Schedule(state, nextRepetitions, nextEase, interval, now.plusDays(interval));
    }

    public record Schedule(String state, int repetitions, double ease, int intervalDays, OffsetDateTime dueAt) {}
}
