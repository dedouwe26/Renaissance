package oxded.renaissance.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import oxded.renaissance.LimboSystem;

@Mixin(value = {FarmBlock.class, TurtleEggBlock.class})
public abstract class FallOnBlockMixin {
    @Inject(method = "fallOn", at = @At("HEAD"), cancellable = true)
    private void cancelEntityFallOnBlock(Level level, BlockState blockState, BlockPos blockPos, Entity entity, double d, CallbackInfo ci) {
        if (!(entity instanceof Player player)) return;
        if (LimboSystem.isInLimbo(player)) ci.cancel();
    }

}