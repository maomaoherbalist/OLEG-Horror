package dev.oleg.mod.data;

import dev.oleg.mod.director.core.DirectorState;
import dev.oleg.mod.director.core.HorrorEvent;
import net.minecraft.nbt.CompoundTag;

import java.util.Set;
import java.util.TreeSet;

public final class PlayerProgress {
    public final Set<Integer> notes = new TreeSet<>();
    public final DirectorState director = new DirectorState();

    /** Play time of the next attack, -1 until scheduled. */
    public long nextHuntAt = -1;

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("Notes", notes.stream().mapToInt(Integer::intValue).toArray());
        tag.putLong("PlaySeconds", director.playSeconds);
        tag.putLong("NextEventAt", director.nextEventAt);
        tag.putInt("Tension", director.tension);
        if (director.lastEvent != null) tag.putString("LastEvent", director.lastEvent.name());
        CompoundTag fired = new CompoundTag();
        director.lastFired.forEach((event, time) -> fired.putLong(event.name(), time));
        tag.put("LastFired", fired);
        tag.putLong("NextHuntAt", nextHuntAt);
        return tag;
    }

    static PlayerProgress load(CompoundTag tag) {
        PlayerProgress p = new PlayerProgress();
        for (int id : tag.getIntArray("Notes")) p.notes.add(id);
        p.director.playSeconds = tag.getLong("PlaySeconds");
        p.director.nextEventAt = tag.getLong("NextEventAt");
        p.director.tension = tag.getInt("Tension");
        CompoundTag fired = tag.getCompound("LastFired");
        for (HorrorEvent event : HorrorEvent.values()) {
            if (fired.contains(event.name())) p.director.lastFired.put(event, fired.getLong(event.name()));
            if (event.name().equals(tag.getString("LastEvent"))) p.director.lastEvent = event;
        }
        if (tag.contains("NextHuntAt")) p.nextHuntAt = tag.getLong("NextHuntAt");
        return p;
    }
}
