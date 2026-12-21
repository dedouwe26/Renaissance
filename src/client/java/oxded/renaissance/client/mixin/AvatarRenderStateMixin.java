package oxded.renaissance.client.mixin;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import oxded.renaissance.client.interfaces.ChainsCountContainer;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements ChainsCountContainer {
    @Unique
    private int renaissance$chains = 0;

    @Override
    public int renaissance$chains() {
        return renaissance$chains;
    }
    @Override
    public void renaissance$chains(int amount) {
        renaissance$chains = amount;
    }
}
