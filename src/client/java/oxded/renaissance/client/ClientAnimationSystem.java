package oxded.renaissance.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import oxded.renaissance.AnimationSystem;

import java.util.ArrayList;

public final class ClientAnimationSystem {
    public static void initialize() {
        ClientTickEvents.START_CLIENT_TICK.register(ClientAnimationSystem::tick);
    }

    private static final ArrayList<AnimationSystem.Animation<Minecraft>> animations = new ArrayList<>(1);

    public static void add(AnimationSystem.Animation<Minecraft> animation) {
        animations.add(animation);
    }

    private static void tick(Minecraft client) {
        animations.removeIf((a) -> a.tick(client));
    }
}
