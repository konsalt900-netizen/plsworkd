package com.example.threelame;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/**
 * Draws the stalker as a flat billboard that always turns to face the player.
 * Texture: assets/threelame/textures/entity/stalker.png (transparent PNG works best).
 */
@SideOnly(Side.CLIENT)
public class RenderStalker extends Render<EntityStalker> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ThreeLameMod.MODID, "textures/entity/stalker.png");

    // Height in blocks, and width/height ratio of the image (390x472 = 0.826).
    private static final float HEIGHT = 2.2F;
    private static final float ASPECT = 0.826F;

    public RenderStalker(RenderManager manager) {
        super(manager);
        this.shadowSize = 0.0F;
    }

    @Override
    public void doRender(EntityStalker entity, double x, double y, double z, float yaw, float partialTicks) {
        bindEntityTexture(entity);

        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.rotate(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);

        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);

        // Pick up the world light level so it is dark in dark places.
        int light = entity.getBrightnessForRender();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        float h = HEIGHT;
        float w = h * ASPECT;
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buf.pos(w / 2, 0, 0).tex(0, 1).endVertex();
        buf.pos(-w / 2, 0, 0).tex(1, 1).endVertex();
        buf.pos(-w / 2, h, 0).tex(1, 0).endVertex();
        buf.pos(w / 2, h, 0).tex(0, 0).endVertex();
        tess.draw();

        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityStalker entity) {
        return TEXTURE;
    }
}
