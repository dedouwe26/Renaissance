package oxded.renaissance;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;

public class AnimationSystem {
    public interface Animation<T> {
        boolean tick(T obj);
    }

    public static abstract class ExpiringAnimation<T> implements Animation<T> {
        int ticksProcessed = 0;
        int amountOfTicks;

        public ExpiringAnimation(int amountOfTicks) {
            this.amountOfTicks = amountOfTicks;
        }

        @Override
        public boolean tick(T obj) {
            run(obj, ticksProcessed);
            ticksProcessed++;
            return ticksProcessed >= amountOfTicks;
        }
        protected abstract void run(T obj, int ticksProcessed);
    }

    public static abstract class CooldownAnimation<T> implements Animation<T> {
        int ticksToGo = 0;

        public CooldownAnimation(int ticksToGo) {
            this.ticksToGo = ticksToGo;
        }

        @Override
        public boolean tick(T obj) {
            if ((ticksToGo--) <= 0) {
                run(obj);
                return true;
            }
            return false;
        }

        protected abstract void run(T obj);
    }

    public static abstract class ImmediateAnimation<T> implements Animation<T> {
        protected abstract void run(T obj);
        @Override
        public boolean tick(T obj) {
            run(obj);
            return true;
        }
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(AnimationSystem::animate);
    }

    private static final Object mutex = new Object();
    private static final ArrayList<Animation<MinecraftServer>> animations = new ArrayList<>(1);

    public static int add(Animation<MinecraftServer> animation) {
        synchronized (mutex) {
            animations.add(animation);
            return animations.size() - 1;
        }
    }

    public static void remove(int index) {
        synchronized (mutex) {
            if (animations.size() <= index || index < 0) return;
            animations.remove(index);
        }
    }

    private static void animate(MinecraftServer server) {
        if (animations.isEmpty()) return;
        int size = animations.size();
        ArrayList<Integer> toRemove = new ArrayList<>(animations.size());
        // Loop is reverse, because otherwise when the first index is removed,
        // the next indices are invalidated.
        for (int i = animations.size() - 1; i >= 0; i--) {
            if (animations.get(i).tick(server)) toRemove.add(i);
        }
        synchronized (mutex) {
            for (int i : toRemove) {
                animations.remove(i);
            }
        }
    }
}
