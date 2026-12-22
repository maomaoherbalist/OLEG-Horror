package dev.oleg.mod.director.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/** Scheduling rules. Call tick once per second of play, then commit or skip the returned event. */
public final class Director {
    private static final int DECAY_EVERY_SECONDS = 6;
    private static final int MAX_TENSION = 100;
    private static final int RETRY_SECONDS = 20;

    private final int firstDelay;
    private final int minInterval;
    private final int maxInterval;

    public Director(int firstDelay, int minInterval, int maxInterval) {
        this.firstDelay = firstDelay;
        this.minInterval = minInterval;
        this.maxInterval = Math.max(minInterval, maxInterval);
    }

    public static int stage(long playSeconds, int notesFound) {
        if (playSeconds < 900) return 0;
        if (playSeconds < 2400 && notesFound < 2) return 1;
        return 2;
    }

    public Optional<HorrorEvent> tick(DirectorState s, int notesFound, Random random) {
        s.playSeconds++;
        if (s.playSeconds % DECAY_EVERY_SECONDS == 0 && s.tension > 0) s.tension--;
        if (s.nextEventAt < 0) s.nextEventAt = s.playSeconds + firstDelay;
        if (s.playSeconds < s.nextEventAt) return Optional.empty();

        int stage = stage(s.playSeconds, notesFound);
        List<HorrorEvent> candidates = new ArrayList<>();
        int total = 0;
        for (HorrorEvent e : HorrorEvent.values()) {
            Long last = s.lastFired.get(e);
            boolean coolingDown = last != null && s.playSeconds - last < e.cooldownSeconds;
            if (e.minStage > stage || e == s.lastEvent || coolingDown || s.tension + e.tension > MAX_TENSION) continue;
            candidates.add(e);
            total += e.weight;
        }
        if (candidates.isEmpty()) return Optional.empty();

        int roll = random.nextInt(total);
        for (HorrorEvent e : candidates) {
            roll -= e.weight;
            if (roll < 0) return Optional.of(e);
        }
        throw new IllegalStateException("unreachable");
    }

    /** The event really happened. In darkness the next one comes sooner. */
    public void commit(DirectorState s, HorrorEvent e, boolean dark, Random random) {
        int delay = minInterval + random.nextInt(maxInterval - minInterval + 1);
        if (dark) delay = Math.max(minInterval, delay * 7 / 10);
        s.lastFired.put(e, s.playSeconds);
        s.lastEvent = e;
        s.tension = Math.min(MAX_TENSION, s.tension + e.tension);
        s.nextEventAt = s.playSeconds + delay;
    }

    /** The world had no place for the event (for example, no door nearby). */
    public void skip(DirectorState s, HorrorEvent e) {
        s.lastFired.put(e, s.playSeconds);
        s.nextEventAt = s.playSeconds + RETRY_SECONDS;
    }
}
