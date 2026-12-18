package oxded.renaissance;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import oxded.renaissance.blocks.StatueBlock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;

public final class MotionSystem {
    private static final byte UP = 1;
    public static final byte STATE_START = 0;
    public static final byte STATE_END = 5;
    public static void initialize() {

    }

    record Motion(byte state, int animation, ServerLevel level, BlockPos statue) {

    }

    private static class Cooldown extends AnimationSystem.CooldownAnimation<MinecraftServer> {
        private final UUID uuid;

        public Cooldown(UUID uuid) {
            super(5*20);
            this.uuid = uuid;
        }

        @Override
        public void run(MinecraftServer obj) {
            states.remove(uuid);
        }
    }

    public static void clientMove(ServerPlayer player, float yRot) {
        var uuid = player.getUUID();
        if (!states.containsKey(uuid)) return;
        Motion motion = states.get(uuid);
        byte state = motion.state;

        if ((state & UP) == 1) {
            // The player should look down now.
            if (yRot >= 89)
                state++;
        } else {
            // The player should look up now.
            if (yRot <= -89)
                state++;
            else
                return;
        }
        AnimationSystem.remove(motion.animation);
        if (state == STATE_END) {
            supply(player, motion);
            return;
        }
        states.put(uuid, new Motion(state, AnimationSystem.add(new Cooldown(uuid)), motion.level, motion.statue));
    }

    private static final HashMap<UUID, Motion> states = new HashMap<>(1);

    public static void startFor(ServerPlayer player, ServerLevel level, BlockPos statue) {
        var uuid = player.getUUID();
        states.put(uuid, new Motion(STATE_START, AnimationSystem.add(new Cooldown(uuid)), level, statue));
    }

    private static void supply(ServerPlayer player, Motion motion) {
        var state = motion.level.getBlockState(motion.statue);
        var direction = StatueBlock.getDirection(state);
        var pos = direction.multiply(0.5, 0.5, 0.5).add(motion.statue.getCenter());
        var vel = direction.multiply(0.1, 0.1, 0.1).add(0, 0.1, 0);
        ItemEntity item = new ItemEntity(motion.level, pos.x, pos.y, pos.z, new ItemStack(Items.FLASK_OF_LIFE), vel.x, vel.y, vel.z);
        item.setThrower(player);
        motion.level.addFreshEntity(item);
        player.setAttached(Data.PRAYING_DAY_ATTACHMENT, player.level().getDayCount()+1);
        states.remove(player.getUUID());
    }
}
