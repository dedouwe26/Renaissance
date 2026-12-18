package oxded.renaissance.mixin;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import oxded.renaissance.MotionSystem;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerPacketListenerMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleMovePlayer", at = @At("TAIL"))
    private void teleport(ServerboundMovePlayerPacket serverboundMovePlayerPacket, CallbackInfo ci) {
        if (serverboundMovePlayerPacket.hasRotation())
            MotionSystem.clientMove(this.player, serverboundMovePlayerPacket.getXRot(0));
    }
}
