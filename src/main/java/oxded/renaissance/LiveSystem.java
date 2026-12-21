package oxded.renaissance;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Position;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec2;
import org.joml.Vector2i;
import oxded.renaissance.blocks.TombstoneBlock;
import oxded.renaissance.blocks.TombstoneBlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class LiveSystem {
    public static void initialize() {
        ServerLivingEntityEvents.ALLOW_DEATH.register((LivingEntity entity, DamageSource damageSource, float damage) -> {
            if (entity instanceof ServerPlayer player) {
                onDeath(player);
            }
            return true;
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) -> {
            var uuid = newPlayer.getUUID();
            if (!banishLocation.containsKey(uuid)) return;
            var pos = banishLocation.remove(uuid);
            var level = newPlayer.level();
            var server = level.getServer();
            var newLevel = server.getLevel(pos.dimension());
            if (newLevel == null) return;
            var location = pos.pos().getBottomCenter();
            if (alive) oldPlayer.teleportTo(newLevel, location.x, location.y, location.z, Set.of(), 0, 0, false);
            newPlayer.teleportTo(newLevel, location.x, location.y, location.z, Set.of(), 0, 0, false);
            newPlayer.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.IMMEDIATE_RESPAWN, level.getGameRules().get(GameRules.IMMEDIATE_RESPAWN) ? 1f : 0f));
        });
        ServerPlayerEvents.JOIN.register((ServerPlayer player) -> {
            int lives = StorageSystem.getLives(player);
            if (lives > Config.MAX_LIVES || lives < -1) {
                if (lives == -2) {
                    LimboSystem.exit(player);
                    return;
                }
                LiveSystem.setLives(player, Math.clamp(lives, -1, Config.MAX_LIVES));
            }
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((LivingEntity entity, DamageSource damageSource) -> {
            var item = damageSource.getWeaponItem();
            if (item == null) return;
            if (!item.is(Items.REAPERS_SCYTHE)) return;
            if (!(damageSource.getEntity() instanceof ServerPlayer p)) return;
            if (!canGiveLife(entity)) return;
            LiveSystem.addLive(p);
        });
    }

    private final static Map<UUID, GlobalPos> banishLocation = new HashMap<>();

    public static boolean canGiveLife(Entity entity) {
        return entity instanceof Player || entity instanceof AbstractVillager || entity instanceof AbstractIllager || entity instanceof Witch;
    }

    public static void onDeath(ServerPlayer player) {
        int lives = getLives(player);
        if (lives <= 0) return;
        lives --;
        if (lives == 0) {
            banish(player, true);
        } else {
            setLives(player, lives);
        }
    }

    public static int getLives(Player player) {
        return Math.clamp(StorageSystem.getLives(player), -1, Config.MAX_LIVES);
    }
    public static void setLives(ServerPlayer player, int lives) {
        if (lives == 0) {
            LimboSystem.enter(player);
        } else {
            if (LimboSystem.isInLimbo(player)) LimboSystem.exit(player);
            StorageSystem.setLives(player, lives);
        }
    }
    public static void addLive(ServerPlayer p) {
        int lives = getLives(p);
        if (lives < 1 || lives >= Config.MAX_LIVES) return;
        setLives(p, lives+1);
    }

    public static void banish(ServerPlayer player, boolean onDeath) {
        if (onDeath) {
            player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.IMMEDIATE_RESPAWN, 1f));
            banishLocation.put(player.getUUID(), new GlobalPos(player.level().dimension(), player.blockPosition()));
        }
        placeTombstone(player, player.level(), player.blockPosition());
        LimboSystem.enter(player);
    }
    public static void revive(ServerPlayer player, ServerLevel level, BlockPos pos, float yRot) {
        var c = pos.getCenter();
        player.teleportTo(level, c.x, c.y, c.z, Set.of(), yRot, 0, false);
        level.removeBlock(pos, false);

        // Transition
        StorageSystem.setLives(player, -2);
        AnimationSystem.add(new AnimationSystem.CooldownAnimation<>(Config.TRANSITION_TIME) {
            @Override
            public void run(MinecraftServer server) {
                LimboSystem.exit(player);
            }
        });
    }

    private static void placeTombstone(ServerPlayer player, ServerLevel level, BlockPos pos) {
        Direction direction = player.getDirection();
        var placed = level.setBlock(pos, Blocks.TOMBSTONE.defaultBlockState().setValue(TombstoneBlock.FACING, direction), TombstoneBlock.UPDATE_ALL);
        if (placed && level.getBlockEntity(pos) instanceof TombstoneBlockEntity be) {
            be.setPlayer(player);
        }
    }
}
