package oxded.renaissance.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.Music;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import oxded.renaissance.LimboSystem;
import oxded.renaissance.Sounds;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    @Nullable
    public LocalPlayer player;

    @Inject(method = "getSituationalMusic", at = @At("HEAD"), cancellable = true)
    private void limboState(CallbackInfoReturnable<Music> cir) {
        if (player != null && LimboSystem.isInLimbo(this.player)) {
            cir.setReturnValue(Sounds.LIMBO_MUSIC);
        }
    }
}
