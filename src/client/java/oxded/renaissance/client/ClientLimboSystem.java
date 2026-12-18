package oxded.renaissance.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.impl.attachment.client.AttachmentSyncClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import oxded.renaissance.LimboSystem;

import static oxded.renaissance.LimboSystem.isInLimbo;

public final class ClientLimboSystem {
    public static void initialize() {
        ClientTickEvents.START_CLIENT_TICK.register((Minecraft client) -> {
            if (client.player == null) return;
            if (client.level == null) return;
            var x = client.player.getX();
            var y = client.player.getY();
            var z = client.player.getZ();
            var aabb = new AABB(x-50, y-50, z-50, x+50, y+50, z+50);
            var ghosts = client.level.getEntitiesOfClass(Player.class, aabb, LimboSystem::isInLimbo);
            for (Player player : ghosts) {
                showGhostTick(player, player != client.player);
            }
        });
    }

    private static final RandomSource random = RandomSource.create();

    private static void showParticle(Level level, ParticleOptions particleOptions, double x, double y, double z, int count, float dx, float dy, float dz, float maxSpeed) {
        for (int i = 0; i < count; i++) {
            double g = random.nextGaussian() * dx;
            double h = random.nextGaussian() * dy;
            double j = random.nextGaussian() * dz;
            double k = random.nextGaussian() * maxSpeed;
            double l = random.nextGaussian() * maxSpeed;
            double m = random.nextGaussian() * maxSpeed;

            try {
                level
                        .addParticle(
                                particleOptions,
                                false,
                                false,
                                x + g,
                                y + h,
                                z + j,
                                k,
                                l,
                                m
                        );
            } catch (Throwable ignored) {
            }
        }
    }

    private static void showGhostTick(Player player, boolean externalPlayer) {
        var level = player.level();
        var c = player.getBoundingBox().getCenter();
        float hw = player.getBbWidth() / 2;
        float hh = player.getBbHeight() / 2;
        if (LimboSystem.isInTransition(player)) {
            showParticle(level, ParticleTypes.WHITE_SMOKE, c.x, c.y, c.z, 6, hw, hh, hw, 0.05f);
            return;
        }
        showParticle(level, ParticleTypes.ASH, c.x, c.y, c.z, 5, hw, hh, hw, 0.02f);
        if (externalPlayer) {
            hw -= 0.2f;
            hh -= 0.2f;
            showParticle(level, ParticleTypes.SMOKE, c.x, c.y, c.z, 2, hw, hh, hw, 0.02f);
        }
    }
}
