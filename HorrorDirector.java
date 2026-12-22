package dev.oleg.mod.director;

import dev.oleg.mod.OlegConfig;
import dev.oleg.mod.OlegMod;
import dev.oleg.mod.data.OlegSavedData;
import dev.oleg.mod.data.PlayerProgress;
import dev.oleg.mod.director.core.Director;
import dev.oleg.mod.director.core.HorrorEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = OlegMod.MOD_ID)
public final class HorrorDirector {
    private static final Random RANDOM = new Random();

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        MinecraftServer server = event.getServer();
        // Once a second is enough; nothing here runs every tick.
        if (event.phase != TickEvent.Phase.END || server.getTickCount() % 20 != 0 || !OlegConfig.ENABLED.get()) return;

        Director director = new Director(OlegConfig.FIRST_DELAY.get(),
                OlegConfig.MIN_INTERVAL.get(), OlegConfig.MAX_INTERVAL.get());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.isAlive() || player.isSpectator() || player.level().dimension() != Level.OVERWORLD) continue;

            OlegSavedData data = OlegSavedData.get(server);
            PlayerProgress progress = data.progress(player.getUUID());
            director.tick(progress.director, progress.notes.size(), RANDOM).ifPresent(e -> run(director, player, progress, e));
            hunt(player, progress);
            data.setDirty();
        }
    }

    private static void hunt(ServerPlayer player, PlayerProgress progress) {
        long now = progress.director.playSeconds;
        if (progress.nextHuntAt < 0) progress.nextHuntAt = now + OlegConfig.FIRST_HUNT.get();
        if (now < progress.nextHuntAt || !Hunt.canHunt(player)) return;
        boolean started = !Hunt.isHunted(player) && Hunt.start(player);
        progress.nextHuntAt = now + (started ? OlegConfig.HUNT_INTERVAL.get() : 5);
    }

    private static void run(Director director, ServerPlayer player, PlayerProgress progress, HorrorEvent e) {
        if (WorldEvents.perform(e, player, progress)) {
            boolean dark = player.level().getMaxLocalRawBrightness(player.blockPosition()) < 7;
            director.commit(progress.director, e, dark, RANDOM);
        } else {
            director.skip(progress.director, e);
        }
    }

    private HorrorDirector() {}
}
