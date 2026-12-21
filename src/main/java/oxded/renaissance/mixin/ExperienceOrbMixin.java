package oxded.renaissance.mixin;

import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import oxded.renaissance.LimboSystem;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
    @Redirect(method = "followNearbyPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isSpectator()Z"))
    private boolean limboSystem(Player instance) {
        return instance.isSpectator() || LimboSystem.isInLimbo(instance);
    }
}
