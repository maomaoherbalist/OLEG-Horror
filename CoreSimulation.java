package dev.oleg.mod;

import dev.oleg.mod.director.core.Director;
import dev.oleg.mod.director.core.DirectorState;
import dev.oleg.mod.director.core.HorrorEvent;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/** Simulates many 5-hour sessions and checks the scheduling rules. */
public final class CoreSimulation {
    public static void main(String[] args) {
        Map<HorrorEvent, Integer> counts = new EnumMap<>(HorrorEvent.class);
        int total = 0;
        for (int seed = 0; seed < 200; seed++) {
            Random random = new Random(seed);
            Director director = new Director(300, 150, 330);
            DirectorState s = new DirectorState();
            HorrorEvent previous = null;
            long previousAt = 0;
            for (int second = 0; second < 5 * 3600; second++) {
                var picked = director.tick(s, 0, random);
                if (picked.isEmpty()) continue;
                HorrorEvent e = picked.get();
                Long last = s.lastFired.get(e);
                check(s.playSeconds >= 301, "event during quiet start");
                check(e != previous, "same event twice in a row");
                check(e.minStage <= Director.stage(s.playSeconds, 0), "stage too early");
                check(last == null || s.playSeconds - last >= e.cooldownSeconds, "cooldown ignored");
                check(previous == null || s.playSeconds - previousAt >= 150, "events too close");
                director.commit(s, e, second % 2 == 0, random);
                check(s.tension <= 100, "tension overflow");
                previous = e;
                previousAt = s.playSeconds;
                counts.merge(e, 1, Integer::sum);
                total++;
            }
        }
        check(counts.size() == HorrorEvent.values().length, "some event never fires");

        DirectorState s = new DirectorState();
        Director director = new Director(0, 90, 240);
        HorrorEvent e = director.tick(s, 0, new Random(1)).orElseThrow();
        director.skip(s, e);
        check(s.tension == 0 && s.nextEventAt == s.playSeconds + 20, "skip rule");

        System.out.println("OK: events per 5h session = " + total / 200.0);
        System.out.println(counts);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
