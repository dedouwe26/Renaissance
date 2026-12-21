package oxded.renaissance.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import oxded.renaissance.Config;
import oxded.renaissance.LimboSystem;
import oxded.renaissance.LiveSystem;
import oxded.renaissance.Renaissance;

public final class HUDSystem {
    private static final Identifier CHAIN = Renaissance.id("textures/gui/chain.png");

    public static void initialize() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Renaissance.id("hud/chains"), HUDSystem::extract);
    }

    private static void blit(GuiGraphics graphics, Identifier texture, int screenX, int screenY, float textureU, float textureV, int screenWidth, int screenHeight, int textureWidth, int textureHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, screenX, screenY, textureU, textureV, screenWidth, screenHeight, textureWidth, textureHeight);
    }

    static int guiWidth;
    static int guiHeight;
    static int texWidth;
    static int texHeight;
    static boolean limbo;
    static double t;

    private static void renderChain(GuiGraphics graphics, int n) {
        int x;
        int y;
        if (limbo) {
            var angle = t+n*Math.PI*0.2f;
            x = guiWidth-texWidth-ClientConfig.HUD_RIGHT_START + Math.round(Mth.sin(angle)*0.6f);
            y = guiHeight-texHeight-ClientConfig.HUD_BOTTOM_START + Math.round(Mth.cos(angle)*0.3f-texHeight*0.55f*n);
        } else {
            x = guiWidth-texWidth-ClientConfig.HUD_RIGHT_START;
            y = guiHeight-texHeight-Mth.ceil(texHeight*0.55f*n)-ClientConfig.HUD_BOTTOM_START;
        }
        blit(graphics, CHAIN, x, y, 0, 0, texWidth, texHeight, texWidth, texHeight);
    }

    private static void extract(GuiGraphics graphics, DeltaTracker tickCounter) {
        t = Util.getMillis() / 500.0 * Math.PI;

        var player = graphics.minecraft.player;
        guiWidth = graphics.guiWidth();
        guiHeight = graphics.guiHeight();
        var gpuTexture = graphics.minecraft.getTextureManager().getTexture(CHAIN).getTexture();
        texWidth = gpuTexture.getWidth(0);
        texHeight = gpuTexture.getHeight(0);
        limbo = LimboSystem.isInLimbo(player);

        for (int i = Config.MAX_LIVES - LiveSystem.getLives(player) - 1; i >= 0; i--) {
            renderChain(graphics, i);
        }
    }
}
