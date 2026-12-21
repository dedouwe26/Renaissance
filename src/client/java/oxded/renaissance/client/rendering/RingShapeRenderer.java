package oxded.renaissance.client.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jspecify.annotations.NonNull;

public class RingShapeRenderer implements SubmitNodeCollector.CustomGeometryRenderer {
    private final float minY;
    private final float minZ;
    private final float maxZ;
    private final float minX;
    private final float maxY;
    private final float maxX;
    private final int lightCoords;

    public RingShapeRenderer(float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int lightCoords) {
        this.minZ = minZ;
        this.minY = minY;
        this.maxZ = maxZ;
        this.minX = minX;
        this.maxY = maxY;
        this.maxX = maxX;
        this.lightCoords = lightCoords;
    }

    @Override
    public void render(PoseStack.@NonNull Pose pose, VertexConsumer vertexConsumer) {
        vertexConsumer.addVertex(pose, minX, minY, minZ).setColor(255, 255, 255, 255).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(1, 0, 0);
        vertexConsumer.addVertex(pose, minX, minY, maxZ).setColor(255, 255, 255, 255).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(1, 0, 0);
        vertexConsumer.addVertex(pose, minX, maxY, maxZ).setColor(255, 255, 255, 255).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(1, 0, 0);
        vertexConsumer.addVertex(pose, minX, maxY, minZ).setColor(255, 255, 255, 255).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(1, 0, 0);

        vertexConsumer.addVertex(pose, maxX, minY, maxZ).setColor(255, 255, 255, 255).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(-1, 0, 0);
        vertexConsumer.addVertex(pose, maxX, minY, minZ).setColor(255, 255, 255, 255).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(-1, 0, 0);
        vertexConsumer.addVertex(pose, maxX, maxY, minZ).setColor(255, 255, 255, 255).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(-1, 0, 0);
        vertexConsumer.addVertex(pose, maxX, maxY, maxZ).setColor(255, 255, 255, 255).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(-1, 0, 0);

        vertexConsumer.addVertex(pose, maxX, minY, minZ).setColor(255, 255, 255, 255).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(0, 0, 1);
        vertexConsumer.addVertex(pose, minX, minY, minZ).setColor(255, 255, 255, 255).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(0, 0, 1);
        vertexConsumer.addVertex(pose, minX, maxY, minZ).setColor(255, 255, 255, 255).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(0, 0, 1);
        vertexConsumer.addVertex(pose, maxX, maxY, minZ).setColor(255, 255, 255, 255).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(0, 0, 1);

        vertexConsumer.addVertex(pose, minX, minY, maxZ).setColor(255, 255, 255, 255).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(0, 0, -1);
        vertexConsumer.addVertex(pose, maxX, minY, maxZ).setColor(255, 255, 255, 255).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(0, 0, -1);
        vertexConsumer.addVertex(pose, maxX, maxY, maxZ).setColor(255, 255, 255, 255).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(0, 0, -1);
        vertexConsumer.addVertex(pose, minX, maxY, maxZ).setColor(255, 255, 255, 255).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(0, 0, -1);
    }
}
