package com.dhanantry.scapeandrunparasites.entity.monster.deterrent;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.world.World;

public class EntityLeemB extends EntityPStationary {
   public EntityLeemB(World worldIn) {
      super(worldIn);
      this.setSize(1.4F, 1.4F);
      this.experienceValue = 0;
      this.type = 40;
      this.MiniDamage = SRPConfig.turretMinDamage;
      this.valueEvDeath = 0;
   }

   @Override
   public int getParasiteIDRegister() {
      return 314;
   }

   protected void initEntityAI() {
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0);
      this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(10.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0);
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (!this.world.isRemote) {
         if (this.srpTicks == 5) {
            this.removeActivePotionEffect(SRPPotions.PIVOT_E);
         }
      }
   }

   @Override
   public int hasResistance(String damage, byte type) {
      return 0;
   }

   public float getEyeHeight() {
      return 1.8F;
   }
}
