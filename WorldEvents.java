package dev.oleg.mod.director;

import dev.oleg.mod.data.PlayerProgress;
import dev.oleg.mod.director.core.HorrorEvent;
import dev.oleg.mod.item.NoteItem;
import dev.oleg.mod.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Turns director decisions into things the player can notice. */
public final class WorldEvents {

    public static boolean perform(HorrorEvent event, ServerPlayer player, PlayerProgress progress) {
        return switch (event) {
            case FOOTSTEPS -> soundBehind(player, ModSounds.FOOTSTEPS.get(), 6, 0.9F);
            case KNOCK -> soundBehind(player, ModSounds.KNOCK.get(), 9, 1.0F);
            case WHISPER -> soundBehind(player, ModSounds.WHISPER.get(), 2, 0.7F);
            case DOOR -> openDoor(player);
            case NOTE -> leaveNote(player, progress);
            case MESSAGE -> message(player);
            case DARKNESS -> darkness(player);
        };
    }

    private static Vec3 behind(ServerPlayer player, double distance) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        if (flat.lengthSqr() < 1.0E-4) flat = new Vec3(1, 0, 0);
        return player.position().subtract(flat.normalize().scale(distance));
    }

    /** Sent to one player only, so others on a server do not hear it. */
    private static boolean soundBehind(ServerPlayer player, SoundEvent sound, double distance, float volume) {
        Vec3 pos = behind(player, distance);
        player.connection.send(new ClientboundSoundPacket(Holder.direct(sound), SoundSource.AMBIENT,
                pos.x, pos.y + 1, pos.z, volume, 1.0F, player.getRandom().nextLong()));
        return true;
    }

    private static boolean openDoor(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-8, -2, -8), origin.offset(8, 2, 8))) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(BlockTags.WOODEN_DOORS) || !(state.getBlock() instanceof DoorBlock door)) continue;
            if (door.isOpen(state) || pos.distSqr(origin) < 9) continue;
            door.setOpen(null, level, state, pos.immutable(), true);
            return true;
        }
        return false;
    }

    /** Drops the next unread note near the bed if the player is home, otherwise behind them. */
    private static boolean leaveNote(ServerPlayer player, PlayerProgress progress) {
        int next = 1;
        while (next <= NoteItem.COUNT && progress.notes.contains(next)) next++;
        if (next > NoteItem.COUNT) return false;
        // Do not hand out a second copy while the first one is still unread in the inventory.
        ItemStack wanted = NoteItem.create(next);
        if (player.getInventory().items.stream().anyMatch(s -> ItemStack.isSameItemSameTags(s, wanted))) return false;

        ServerLevel level = player.serverLevel();
        BlockPos home = player.getRespawnPosition();
        boolean atHome = home != null && player.getRespawnDimension() == level.dimension()
                && home.closerThan(player.blockPosition(), 32);
        BlockPos base = atHome ? home : BlockPos.containing(behind(player, 4));

        for (int dy = 2; dy >= -3; dy--) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos pos = base.relative(dir).above(dy);
                if (!level.getBlockState(pos).isAir()) continue;
                if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) continue;
                ItemEntity item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5,
                        wanted);
                item.setDeltaMovement(Vec3.ZERO);
                return level.addFreshEntity(item);
            }
        }
        return false;
    }

    private static boolean message(ServerPlayer player) {
        int variant = 1 + player.getRandom().nextInt(4);
        player.sendSystemMessage(Component.translatable("message.oleg." + variant)
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        return true;
    }

    private static boolean darkness(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, false, false, false));
        return soundBehind(player, ModSounds.DRONE.get(), 1, 0.8F);
    }

    private WorldEvents() {}
}
