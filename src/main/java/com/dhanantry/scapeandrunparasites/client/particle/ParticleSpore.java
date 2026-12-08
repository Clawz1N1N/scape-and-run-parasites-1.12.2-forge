package com.dhanantry.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ParticleSpore extends Particle {
   public static final ResourceLocation PARTICLES_TEXTURE = new ResourceLocation("srparasites", "particle/spore");

   public ParticleSpore(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn) {
      super(worldIn, xCoordIn + 0.0, yCoordIn, zCoordIn + 0.0, xSpeedIn, ySpeedIn, zSpeedIn);
      this.setParticleTexture(Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(PARTICLES_TEXTURE.toString()));
      this.motionX = xSpeedIn * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
      this.motionY = ySpeedIn * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
      this.motionZ = zSpeedIn * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
      this.particleScale = 0.0F;
      this.particleMaxAge = 200;
      this.particleGravity = 0.0F;
   }

   public Particle multiplyVelocity(float multiplier) {
      this.motionX *= (double)multiplier;
      this.motionY *= (double)multiplier;
      this.motionZ *= (double)multiplier;
      return this;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if ((double)this.particleScale < 1.0 && this.particleAge < 175) {
         this.particleScale = (float)((double)this.particleScale + 0.05);
      }

      if (this.particleAge++ >= this.particleMaxAge) {
         this.setExpired();
      }

      if (this.particleAge >= 175) {
         this.particleScale = (float)((double)this.particleScale - 0.05);
      }

      this.motionY = this.motionY - 0.04 * (double)this.particleGravity;
      this.move(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.98F;
      this.motionY += 1.0E-16;
      this.motionZ *= 0.98F;
      if (this.onGround) {
         this.motionX *= 0.7F;
         this.motionZ *= 0.7F;
         this.motionY += 1.0E-5;
      }
   }

   public int getFXLayer() {
      return 1;
   }

   public boolean shouldDisableDepth() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public static class Factory implements IParticleFactory {
      public Particle createParticle(
         int particleID,
         World worldIn,
         double xCoordIn,
         double yCoordIn,
         double zCoordIn,
         double xSpeedIn,
         double ySpeedIn,
         double zSpeedIn,
         int... p_178902_15_
      ) {
         return new ParticleSpore(worldIn, xCoordIn, yCoordIn, zCoordIn, (double)((float)xSpeedIn), (double)((float)ySpeedIn), (double)((float)zSpeedIn));
      }
   }
}
