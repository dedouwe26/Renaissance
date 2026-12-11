package oxded.renaissance;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class StorageSystem {
    public static void initialize() {

    }


    public static int getLives(Player player) {
        if (!player.hasAttached(Data.LIVES_ATTACHMENT)) return Config.MAX_LIVES;
        return player.getAttached(Data.LIVES_ATTACHMENT);
    }
    public static void setLives(Player player, int lives) {
        if (!(player instanceof ServerPlayer)) return;
        player.setAttached(Data.LIVES_ATTACHMENT, lives);
    }
}
