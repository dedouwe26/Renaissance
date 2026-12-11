package oxded.renaissance;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.portal.TeleportTransition;
import oxded.renaissance.blocks.TombstoneBlock;
import oxded.renaissance.blocks.TombstoneBlockEntity;

import java.util.Set;

public final class LiveSystem {
    public static void initialize() {
        ServerLivingEntityEvents.AFTER_DEATH.register((LivingEntity entity, DamageSource damageSource) -> {
            if (entity instanceof ServerPlayer player) {
                onDeath(player);
            }
        });
    }

    public static void onDeath(ServerPlayer player) {
        int lives = getLives(player);
        if (lives <= 0) return;
        lives --;
        if (lives == 0) {
            banish(player);
        } else {
            setLives(player, lives);
            Renaissance.LOGGER.info("{} {}", lives, getLives(player));
        }
    }

    public static int getLives(Player player) {
        return StorageSystem.getLives(player);
    }
    public static void setLives(ServerPlayer player, int lives) {
        if (lives == 0) {
            LimboSystem.enter(player);
        } else {
            if (LimboSystem.isInLimbo(player)) LimboSystem.exit(player);
            StorageSystem.setLives(player, lives);
        }
    }

    public static void banish(ServerPlayer player) {
        placeTombstone(player, player.level(), player.blockPosition());
        LimboSystem.enter(player);
    }
    public static void revive(ServerPlayer player, ServerLevel level, BlockPos pos, float yRot) {
        var c = pos.getCenter();
        player.teleportTo(level, c.x, c.y, c.z, Set.of(), yRot, 0, false);
        c = player.getBoundingBox().getCenter();
        double hw = player.getBbWidth() / 2;
        double hh = player.getBbHeight() / 2;
        level.sendParticles(ParticleTypes.WHITE_SMOKE, c.x, c.y, c.z, 20, hw, hh, hw, 0.05);
        LimboSystem.exit(player);
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), TombstoneBlock.UPDATE_ALL);
    }

    private static void placeTombstone(ServerPlayer player, ServerLevel level, BlockPos pos) {
        var placed = level.setBlock(pos, Blocks.TOMBSTONE.defaultBlockState(), TombstoneBlock.UPDATE_ALL);
        if (placed && level.getBlockEntity(pos) instanceof TombstoneBlockEntity be) {
            be.setPlayer(player);
        }
    }
}
