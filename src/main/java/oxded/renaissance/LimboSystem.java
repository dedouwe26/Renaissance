package oxded.renaissance;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.*;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;

import java.util.Collections;

public final class LimboSystem {
    public static void initialize() {
        AttackBlockCallback.EVENT.register((Player player, Level world, InteractionHand hand, BlockPos pos, Direction direction) ->
                isInLimbo(player) ? InteractionResult.FAIL : InteractionResult.PASS);
        AttackEntityCallback.EVENT.register((Player player, Level world, InteractionHand hand, Entity entity, @Nullable EntityHitResult hitResult) ->
                isInLimbo(player) ? InteractionResult.FAIL : InteractionResult.PASS);
        UseBlockCallback.EVENT.register((Player player, Level world, InteractionHand hand, BlockHitResult hitResult) -> {
            if (!isInLimbo(player)) return InteractionResult.PASS;
            return world.getBlockState(hitResult.getBlockPos()).getBlock() == Blocks.TOMBSTONE ? InteractionResult.PASS : InteractionResult.FAIL;
        });
        UseEntityCallback.EVENT.register((Player player, Level world, InteractionHand hand, Entity entity, @Nullable EntityHitResult hitResult) ->
                isInLimbo(player) ? InteractionResult.FAIL : InteractionResult.PASS);
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) ->
                !isInLimbo(player));
        ServerPlayerEvents.AFTER_RESPAWN.register((ServerPlayer old, ServerPlayer newP, boolean alive) -> {
            if (isInLimbo(newP) || isInLimbo(old)) {
                enter(newP);
            }
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((LivingEntity entity, DamageSource source, float amount) ->
                !((entity instanceof Player p) && isInLimbo(p)));
        ServerLivingEntityEvents.ALLOW_DEATH.register((LivingEntity entity, DamageSource source, float amount) ->
                !((entity instanceof Player p) && isInLimbo(p)));

    }

    public static boolean isInLimbo(Player player) {
        return StorageSystem.getLives(player) == 0 || isInTransition(player);
    }
    public static boolean isInTransition(Player player) {
        return StorageSystem.getLives(player) == -2;
    }

    public static void enter(ServerPlayer player) {
        StorageSystem.setLives(player, 0);
        player.setGameMode(GameType.ADVENTURE);
        player.removeEntitiesOnShoulder();
        player.stopRiding();
        player.stopUsingItem();
        EnchantmentHelper.stopLocationBasedEffects(player);
        player.setInvulnerable(true);
        player.setInvisible(true);
        player.getAbilities().invulnerable = true;
        vanish(player);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, -1, 0, true, false, false));
    }

    private static void finalExit(ServerPlayer player) {
        StorageSystem.setLives(player, Config.MAX_LIVES);
        player.setInvisible(false);
        player.setInvulnerable(false);
        unvanish(player);
        player.getAbilities().invulnerable = false;
        player.setGameMode(player.level().getServer().getDefaultGameType());
        player.removeEffect(MobEffects.DARKNESS);
    }

    public static void exit(ServerPlayer player) {
        StorageSystem.setLives(player, -2);
        AnimationSystem.add(new AnimationSystem.CooldownAnimation<>(5 * 20) {
            @Override
            public void run(MinecraftServer server) {
                finalExit(player);
            }
        });
    }

    private static void unvanish(ServerPlayer player) {
        broadcast(player.level().getServer(), ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(Collections.singletonList(player)));
    }
    private static void vanish(ServerPlayer player) {
        broadcast(player.level().getServer(), new ClientboundPlayerInfoRemovePacket(Collections.singletonList(player.getUUID())));
    }
    private static void broadcast(MinecraftServer server, Packet<?> packet) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(packet);
        }
    }
}
