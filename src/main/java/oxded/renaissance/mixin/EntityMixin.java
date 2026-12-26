package oxded.renaissance.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import oxded.renaissance.LimboSystem;


@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    public abstract void playSound(SoundEvent soundEvent);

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

    @Inject(method = "playCombinationStepSounds", at = @At("HEAD"), cancellable = true)
    private void limboCombinationStep(BlockState blockState, BlockState blockState2, CallbackInfo ci) {
        if (!(((Entity) (Object) this) instanceof Player p)) return;
        this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15F, soundType.getPitch());
        this.playMuffledStepSound(blockState2);
        ci.cancel();
    }
    @Inject(method = "playMuffledStepSound", at = @At("HEAD"), cancellable = true)
    private void limboMuffledStep(BlockState blockState, CallbackInfo ci) {
        if (!(((Entity) (Object) this) instanceof Player p)) return;
        this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15F, soundType.getPitch());
        this.playMuffledStepSound(blockState2);
        ci.cancel();
    }
    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void limboStep(BlockPos blockPos, BlockState blockState, CallbackInfo ci) {
        if (!(((Entity) (Object) this) instanceof Player p)) return;
        this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15F, soundType.getPitch());
        this.playMuffledStepSound(blockState2);
        ci.cancel();
    }
}
