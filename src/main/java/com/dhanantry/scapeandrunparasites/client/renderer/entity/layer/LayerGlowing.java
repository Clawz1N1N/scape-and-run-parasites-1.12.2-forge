package com.dhanantry.scapeandrunparasites.client.renderer.entity.layer;

import com.dhanantry.scapeandrunparasites.client.renderer.RenderMalleable;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class LayerGlowing<T extends EntityPMalleable> implements LayerRenderer<T> {
   protected final RenderMalleable<T> entity;

   public LayerGlowing(RenderMalleable<T> parasite) {
      this.entity = parasite;
   }

   public void doRenderLayer(
      T entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale
   ) {
      this.entity.bindTexture(this.entity.getGlowTexture(this.entity.getBaseTexture(entitylivingbaseIn)));
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(SourceFactor.ONE, DestFactor.ONE);
      GlStateManager.disableLighting();
      GlStateManager.depthMask(!entitylivingbaseIn.isInvisible());
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 61680.0F, 0.0F);
      GlStateManager.enableLighting();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().entityRenderer.setupFogColor(true);
      this.entity.getMainModel().render(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
      Minecraft.getMinecraft().entityRenderer.setupFogColor(false);
      this.entity.setLightmap(entitylivingbaseIn);
      GlStateManager.disableBlend();
   }

   public boolean shouldCombineTextures() {
      return false;
   }
}
