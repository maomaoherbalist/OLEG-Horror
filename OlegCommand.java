package dev.oleg.mod.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.oleg.mod.OlegMod;
import dev.oleg.mod.data.OlegSavedData;
import dev.oleg.mod.data.PlayerProgress;
import dev.oleg.mod.director.Hunt;
import dev.oleg.mod.director.WorldEvents;
import dev.oleg.mod.director.core.Director;
import dev.oleg.mod.director.core.HorrorEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

/** Operator-only test commands: /oleg status, /oleg trigger <event>. */
@Mod.EventBusSubscriber(modid = OlegMod.MOD_ID)
public final class OlegCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> trigger = Commands.literal("trigger");
        for (HorrorEvent e : HorrorEvent.values()) {
            trigger.then(Commands.literal(e.name().toLowerCase(Locale.ROOT)).executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                PlayerProgress progress = OlegSavedData.get(player.server).progress(player.getUUID());
                boolean done = WorldEvents.perform(e, player, progress);
                ctx.getSource().sendSuccess(() -> Component.literal(e.name() + (done ? ": ok" : ": no suitable place")), false);
                return done ? 1 : 0;
            }));
        }
        event.getDispatcher().register(Commands.literal("oleg")
                .requires(source -> source.hasPermission(2))
                .then(trigger)
                .then(Commands.literal("hunt").executes(ctx -> {
                    boolean done = Hunt.start(ctx.getSource().getPlayerOrException());
                    ctx.getSource().sendSuccess(() -> Component.literal(done ? "hunt: ok" : "hunt: no suitable place"), false);
                    return done ? 1 : 0;
                }))
                .then(Commands.literal("status").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    PlayerProgress p = OlegSavedData.get(player.server).progress(player.getUUID());
                    String text = "time=" + p.director.playSeconds + "s stage="
                            + Director.stage(p.director.playSeconds, p.notes.size())
                            + " tension=" + p.director.tension + " notes=" + p.notes
                            + " next=" + p.director.nextEventAt + "s";
                    ctx.getSource().sendSuccess(() -> Component.literal(text), false);
                    return 1;
                })));
    }

    private OlegCommand() {}
}
