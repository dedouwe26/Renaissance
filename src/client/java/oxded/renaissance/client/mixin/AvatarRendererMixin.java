package oxded.renaissance.client.mixin;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import oxded.renaissance.Config;
import oxded.renaissance.LiveSystem;
import oxded.renaissance.client.interfaces.ChainsCountContainer;
import oxded.renaissance.client.rendering.ChainsLayer;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin<AvatarlikeEntity extends Avatar> extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {
    public AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel entityModel, float f) {
        super(context, entityModel, f);
    }


    @Inject(method = "<init>", at = @At("TAIL"))
    private void addChainsLayer(EntityRendererProvider.Context context, boolean bl, CallbackInfo ci) {
        this.addLayer(new ChainsLayer<>(this, context));
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void extractRenderState(AvatarlikeEntity avatar, AvatarRenderState state, float f, CallbackInfo ci) {
        if (avatar instanceof Player p) {
            int rings = Config.MAX_LIVES - LiveSystem.getLives(p);
            if (rings >= Config.MAX_LIVES || rings < 0) rings = 0;
            ((ChainsCountContainer) state).renaissance$chains(rings);
        }
    }
}
