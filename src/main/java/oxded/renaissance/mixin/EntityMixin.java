package oxded.renaissance.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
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
}
