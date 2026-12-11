package oxded.renaissance.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import oxded.renaissance.LimboSystem;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyReturnValue(method = "canBeSeenByAnyone", at = @At("RETURN"))
    private boolean isInLimbo(boolean original) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player p) {
            return !LimboSystem.isInLimbo(p);
        }
        return original;
    }
}
