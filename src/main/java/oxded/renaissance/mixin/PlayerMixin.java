package oxded.renaissance.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import oxded.renaissance.LimboSystem;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @WrapWithCondition(
            method = "touch",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;playerTouch(Lnet/minecraft/world/entity/player/Player;)V"
            )
    )
    private boolean preventPickup(Entity entity, Player player) {
        return !LimboSystem.isInLimbo(player);
    }

    @ModifyReturnValue(
            method = "canBeHitByProjectile",
            at = @At("RETURN")
    )
    public boolean preventProjectileHits(boolean original) {
        if (original) {
            return !LimboSystem.isInLimbo((Player) (Object) this);
        }
        return false;
    }
}
