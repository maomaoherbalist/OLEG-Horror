package dev.oleg.mod.director;

import dev.oleg.mod.entity.HunterEntity;
import dev.oleg.mod.registry.ModEntities;
import dev.oleg.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;

/** Puts one hunter near a player and sends it after them. */
public final class Hunt {

    public static boolean canHunt(ServerPlayer player) {
        return !player.isCreative() && !player.isSpectator()
                && player.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    public static boolean isHunted(ServerPlayer player) {
        return !player.serverLevel()
                .getEntitiesOfClass(HunterEntity.class, player.getBoundingBox().inflate(64)).isEmpty();
    }

    public static boolean start(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        for (int attempt = 0; attempt < 24; attempt++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2;
            double distance = 10 + player.getRandom().nextInt(8);
            BlockPos column = BlockPos.containing(player.getX() + Math.cos(angle) * distance,
                    player.getY(), player.getZ() + Math.sin(angle) * distance);
            for (int dy = 6; dy >= -6; dy--) {
                BlockPos pos = column.above(dy);
                if (!level.hasChunkAt(pos)
                        || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                        || !level.getFluidState(pos).isEmpty()) continue;
                HunterEntity hunter = ModEntities.HUNTER.get().create(level);
                if (hunter == null) return false;
                hunter.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), 0);
                if (!level.noCollision(hunter)) continue;
                hunter.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
                hunter.setTarget(player);
                if (!level.addFreshEntity(hunter)) return false;
                level.playSound(null, pos, ModSounds.HUNTER_SCREECH.get(), SoundSource.HOSTILE, 2.0F, 1.0F);
                return true;
            }
        }
        return false;
    }

    private Hunt() {}
}
