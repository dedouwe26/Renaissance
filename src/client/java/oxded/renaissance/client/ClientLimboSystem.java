package oxded.renaissance.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import oxded.renaissance.LimboSystem;

import static oxded.renaissance.LimboSystem.isInLimbo;

public final class ClientLimboSystem {
    public static void initialize() {
        ClientTickEvents.START_CLIENT_TICK.register((Minecraft client) -> {
            var x = client.player.getX();
            var y = client.player.getY();
            var z = client.player.getZ();
            var aabb = new AABB(x-50, y-50, z-50, x+50, y+50, z+50);
            if (client.level == null) return;
            var ghosts = client.level.getEntitiesOfClass(Player.class, aabb, LimboSystem::isInLimbo);
            for (Player player : ghosts) {
                if (isInLimbo(player)) {
                    showGhostTick(player);
                }
            }
        });
    }

    private static void showGhostTick(Player player) {
        var level = player.level();
        var c = player.getBoundingBox().getCenter();
        double hw = player.getBbWidth() / 2;
        double hh = player.getBbHeight() / 2;
        level.addParticle(ParticleTypes.ASH, false, true, c.x, c.y, c.z, 5, hw, hh, hw, 0.02);
        hw -= 0.2;
        hh -= 0.2;
        level.addParticle(ParticleTypes.ASH, c.x, c.y, c.z, 5, hw, hh, hw, 0.02);
        ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = new ClientboundLevelParticlesPacket(
                ParticleTypes.SMOKE, false, false, c.x, c.y, c.z, (float) hw, (float) hh, (float) hw, 0.02f, 2
        );

        for (int m = 0; m < level.getServer().getPlayerList().getPlayers().size(); m++) {
            ServerPlayer serverPlayer = level.getServer().getPlayerList().getPlayers().get(m);
            if (serverPlayer == player) continue;
            level.sendParticles(serverPlayer, false, c.x, c.y, c.z, clientboundLevelParticlesPacket);
        }
    }
}
