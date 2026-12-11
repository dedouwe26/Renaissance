package oxded.renaissance.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import oxded.renaissance.LimboSystem;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
//    @ModifyReturnValue(method = "broadcastToPlayer", at = @At("RETURN"))
//    private boolean isInLimbo(boolean original) {
//        ServerPlayer self = (ServerPlayer) (Object) this;
//        return original && !LimboSystem.isInLimbo(self);
//    }

    @Redirect(method = "updateInvisibilityStatus", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSpectator()Z"))
    private boolean isSpectator(ServerPlayer player) {
        return player.isSpectator() || LimboSystem.isInLimbo(player);
    }
}
