package oxded.renaissance.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import oxded.renaissance.LimboSystem;
import oxded.renaissance.Renaissance;
import oxded.renaissance.Sounds;

public final class ClientLimboSystem {
    public static final Identifier LIMBO_POST_EFFECT = Renaissance.id("limbo");

    public static void initialize() {
        ClientTickEvents.START_CLIENT_TICK.register((Minecraft client) -> {
            if (client.player == null) return;
            if (client.level == null) return;
            if (client.isPaused()) return;
            var x = client.player.getX();
            var y = client.player.getY();
            var z = client.player.getZ();
            var aabb = new AABB(x-50, y-50, z-50, x+50, y+50, z+50);
            var nearbyPlayers = client.level.getEntitiesOfClass(Player.class, aabb, (p) -> true);
            for (Player player : nearbyPlayers) {
                showPlayerStatus(player, player != client.player);
            }
            localTick(client);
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

    private static void showPlayerStatus(Player player, boolean externalPlayer) {
        var level = player.level();
        var c = player.getBoundingBox().getCenter();
        float hw = player.getBbWidth() / 2;
        float hh = player.getBbHeight() / 2;
        if (LimboSystem.isInTransition(player)) {
            showParticle(level, ParticleTypes.WHITE_SMOKE, c.x, c.y, c.z, 6, hw, hh, hw, 0.05f);
        } else if (LimboSystem.isInLimbo(player)) {
            showParticle(level, ParticleTypes.ASH, c.x, c.y, c.z, 5, hw, hh, hw, 0.02f);
            if (externalPlayer) {
                hw -= 0.2f;
                hh -= 0.2f;
                showParticle(level, ParticleTypes.SMOKE, c.x, c.y, c.z, 2, hw, hh, hw, 0.02f);
            }
        }
    }

    private static void localTick(Minecraft client) {
        var renderer = client.gameRenderer;
        if (LimboSystem.isInLimbo(client.player)) {
            if (renderer.currentPostEffect() != LIMBO_POST_EFFECT)
                client.gameRenderer.setPostEffect(LIMBO_POST_EFFECT);
        } else {
            if (renderer.currentPostEffect() == LIMBO_POST_EFFECT)
                client.gameRenderer.clearPostEffect();
            if (client.getMusicManager().isPlayingMusic(Sounds.LIMBO_MUSIC))
                client.getMusicManager().stopPlaying(Sounds.LIMBO_MUSIC);
        }
    }
}
