package dev.oleg.mod.director.core;

import java.util.EnumMap;
import java.util.Map;

public final class DirectorState {
    public long playSeconds;
    public long nextEventAt = -1;
    public int tension;
    public HorrorEvent lastEvent;
    public final Map<HorrorEvent, Long> lastFired = new EnumMap<>(HorrorEvent.class);
}
