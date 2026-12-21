package oxded.renaissance.client.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.joml.Quaternionf;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Renaissance;
import oxded.renaissance.client.interfaces.ChainsCountContainer;

public class ChainsLayer<S extends AvatarRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    public static final Identifier TEXTURE = Renaissance.id("textures/misc/chains.png");

    public ChainsLayer(RenderLayerParent<S, M> renderLayerParent, EntityRendererProvider.Context context) {
        super(renderLayerParent);
    }

    private static final float SCALE = 5/8f;
    private static final float MIN_X = -1* SCALE;
    private static final float MIN_Y = -7/32f* SCALE;
    private static final float MIN_Z = -1* SCALE;
    private static final float MAX_X = 1* SCALE;
    private static final float MAX_Y = 7/32f* SCALE;
    private static final float MAX_Z = 1* SCALE;
    private static final float CHAIN_SPACING = 0.35f;

    @Override
    public void submit(final @NonNull PoseStack poseStack, final @NonNull SubmitNodeCollector submitNodeCollector, final int lightCoords, final @NonNull S state, final float yRot, final float xRot) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.bodyRot));
        int chains = ((ChainsCountContainer)state).renaissance$chains();
        float t = Util.getMillis() / 1000f;
        for (int i = 0; i < chains; i++) {
            float y = i*CHAIN_SPACING - (chains *CHAIN_SPACING / 2);
            y += Mth.sin(t/2+i)*0.08f;
            poseStack.pushPose();
            poseStack.mulPose(new Quaternionf().rotationXYZ(0, t * (i % 2 == 0 ? -1 : 1)+10*i, 0));
            poseStack.translate(0, 0.4f-y, 0);
            submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityCutoutNoCull(TEXTURE), new RingShapeRenderer(
                    MIN_X, MIN_Y, MIN_Z,
                    MAX_X, MAX_Y, MAX_Z,
                    lightCoords
            ));
            poseStack.popPose();
        }
        poseStack.popPose();

    }
}
