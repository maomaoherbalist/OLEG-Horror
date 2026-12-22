package dev.oleg.mod.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Stored in the overworld save and keyed by player, so death and relogin keep progress. */
public final class OlegSavedData extends SavedData {
    private static final String NAME = "oleg_progress";
    private final Map<UUID, PlayerProgress> players = new HashMap<>();

    public static OlegSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(OlegSavedData::load, OlegSavedData::new, NAME);
    }

    public PlayerProgress progress(UUID id) {
        return players.computeIfAbsent(id, key -> new PlayerProgress());
    }

    private static OlegSavedData load(CompoundTag tag) {
        OlegSavedData data = new OlegSavedData();
        CompoundTag all = tag.getCompound("Players");
        for (String key : all.getAllKeys()) {
            data.players.put(UUID.fromString(key), PlayerProgress.load(all.getCompound(key)));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag all = new CompoundTag();
        players.forEach((id, progress) -> all.put(id.toString(), progress.save()));
        tag.put("Players", all);
        return tag;
    }
}
