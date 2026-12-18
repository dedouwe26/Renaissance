package oxded.renaissance.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import oxded.renaissance.LimboSystem;


@Mixin(Entity.class)
public abstract class EntityMixin {
    @ModifyReturnValue(method = "isInvisibleTo", at = @At("RETURN"))
    private boolean isInLimbo(boolean original) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Player p) {
            return LimboSystem.isInLimbo(p);
        }
        return original;
    }

    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void isInTransition(MoverType moverType, Vec3 vec3, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Player p && LimboSystem.isInTransition(p)) {
            ci.cancel();
        }
    }
}
