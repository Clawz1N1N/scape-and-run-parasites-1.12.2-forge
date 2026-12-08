package com.dhanantry.scapeandrunparasites.item;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.network.SRPPacketCompass;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemNodeColonyCompass extends Item {
   private String name;
   private byte cType;
   public static BlockPos orig;

   public ItemNodeColonyCompass(String name, int type) {
      this.setRegistryName(name);
      this.setTranslationKey("srparasites." + name);
      this.setCreativeTab(SRPMain.SRP_CREATIVETAB);
      this.name = name;
      this.cType = (byte)type;
      this.addPropertyOverride(
         new ResourceLocation("angle"),
         new IItemPropertyGetter() {
            @SideOnly(Side.CLIENT)
            double rotation;
            @SideOnly(Side.CLIENT)
            double rota;
            @SideOnly(Side.CLIENT)
            long lastUpdateTick;

            @SideOnly(Side.CLIENT)
            public float apply(ItemStack stack, @Nullable World worldIn, @Nullable EntityLivingBase entityIn) {
               if (entityIn == null && !stack.isOnItemFrame()) {
                  return 0.0F;
               } else {
                  boolean flag = entityIn != null;
                  Entity entity = (Entity)(flag ? entityIn : stack.getItemFrame());
                  if (worldIn == null) {
                     worldIn = entity.world;
                  }

                  double d0;
                  if (worldIn.provider.isSurfaceWorld()) {
                     double d1 = flag ? (double)entity.rotationYaw : this.getFrameRotation((EntityItemFrame)entity);
                     d1 = MathHelper.positiveModulo(d1 / 360.0, 1.0);
                     double d2 = this.getSpawnToAngle(worldIn, entity) / (Math.PI * 2);
                     d0 = 0.5 - (d1 - 0.25 - d2);
                  } else {
                     d0 = Math.random();
                  }

                  if (flag) {
                     d0 = this.wobble(worldIn, d0);
                  }

                  return MathHelper.positiveModulo((float)d0, 1.0F);
               }
            }

            @SideOnly(Side.CLIENT)
            private double wobble(World worldIn, double ddd) {
               if (worldIn.getTotalWorldTime() != this.lastUpdateTick) {
                  this.lastUpdateTick = worldIn.getTotalWorldTime();
                  double d0 = ddd - this.rotation;
                  d0 = MathHelper.positiveModulo(d0 + 0.5, 1.0) - 0.5;
                  this.rota += d0 * 0.1;
                  this.rota *= 0.8;
                  this.rotation = MathHelper.positiveModulo(this.rotation + this.rota, 1.0);
               }

               return this.rotation;
            }

            @SideOnly(Side.CLIENT)
            private double getFrameRotation(EntityItemFrame en) {
               return (double)MathHelper.wrapDegrees(180 + en.facingDirection.getHorizontalIndex() * 90);
            }

            @SideOnly(Side.CLIENT)
            private double getSpawnToAngle(World world, Entity en) {
               return ItemNodeColonyCompass.orig == null
                  ? world.rand.nextDouble()
                  : Math.atan2(
                     (double)ItemNodeColonyCompass.orig.getZ() - en.posZ,
                     (double)ItemNodeColonyCompass.orig.getX() - en.posX
                  );
            }
         }
      );
   }

   public void onUpdate(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
      if (!worldIn.isRemote && entityIn.ticksExisted % 20 == 0) {
         SRPWorldData aaa = SRPWorldData.get(worldIn);
         if (aaa.getHeartPocition(entityIn.getPosition(), 0) != 1) {
            BlockPos posss = aaa.nearestHeartAgePosition(entityIn.getPosition(), 0);
            if (posss != null) {
               SRPMain.network.sendToAll(new SRPPacketCompass(posss.getX(), posss.getY(), posss.getZ()));
            } else {
               SRPMain.network
                  .sendToAll(new SRPPacketCompass(worldIn.rand.nextInt(), worldIn.rand.nextInt(), worldIn.rand.nextInt()));
            }
         } else {
            SRPMain.network.sendToAll(new SRPPacketCompass(worldIn.rand.nextInt(), worldIn.rand.nextInt(), worldIn.rand.nextInt()));
         }
      }
   }
}
