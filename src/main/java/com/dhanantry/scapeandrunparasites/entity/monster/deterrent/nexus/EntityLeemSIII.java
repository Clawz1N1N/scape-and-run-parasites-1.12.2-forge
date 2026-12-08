package com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.dhanantry.scapeandrunparasites.entity.EntityBody;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPRooster;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

public class EntityLeemSIII extends EntityPRooster implements EntityBodyParts {
   private EntityBody head;

   public EntityLeemSIII(World worldIn) {
      super(worldIn);
      this.setSize(1.5F, 5.2F);
      this.buriedT = 2.6;
      this.ignoreFrustumCheck = true;
      this.experienceValue = SRPAttributes.XP_ADAPTED * 2;
      this.buried = 0.1;
      this.setParasiteStatus(3);
      this.damageCap = SRPConfig.nexussiCap;
      this.pointCap = SRPConfig.nexussiPointCap;
      this.pointReduction = SRPConfig.nexussiPointRed;
      this.chanceLearn = SRPConfig.nexussiChanceLe;
      this.chanceLearnFire = SRPConfig.nexussiChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussiPointDamCap;
      this.stage = 3;
      this.experienceValue = SRPAttributes.XP_INFECTED * 2;
      this.totalP = SRPConfigMobs.leemsiiilimit;
      this.mobID = new int[SRPConfigMobs.leemsiiilimit];
      this.mobPT = new int[SRPConfigMobs.leemsiiilimit];
      this.leemRange = SRPConfigMobs.leemsiiiRange;
      this.leemRangeEffect = SRPConfigMobs.leemsiiiRangeEffect;
      this.leemBalls = SRPConfigMobs.leemsiiilimit;
      this.leemCooldownReset = SRPConfigMobs.leemsiiiCooldown;

      for (int i = 0; i < this.mobID.length; i++) {
         this.mobID[i] = -777;
      }

      this.neededTime = this.setGT(SRPConfig.nexusMinGrowTime, SRPConfig.nexusMaxGrowTime);
      this.head = new EntityBody(this, 3.2F, 2.5F, 1.0F, 0.0F, 5.25F, -1, 1, false, 0.2F);
      this.valueEvDeath = SRPConfig.nexussiiiLoosingEPValue;
   }

   @Override
   public int getParasiteIDRegister() {
      return 312;
   }

   protected void initEntityAI() {
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, new Class[0]));
      this.tasks.addTask(4, new EntityAINexusGrow(this, 3, (byte)3));
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(SRPAttributes.VENKROL_HEALTH);
      this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(SRPAttributes.VENKROL_ARMOR);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.VENKROL_ATTACK_DAMAGE);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(SRPConfig.nexussiFollow);
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      this.head.onUpdate();
   }

   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      if (this.rand.nextBoolean()) {
         SRPPotions.applyStackPotion(SRPPotions.BLEED_E, this, 80, 0);
      }

      return this.attackEntityFrom(source, amount * 3.0F);
   }

   public void setDead() {
      if (this.head != null) {
         this.world.removeEntityDangerously(this.head);
      }

      super.setDead();
   }

   @Override
   public void setBodyPartDead(int id) {
   }

   public float getEyeHeight() {
      return 1.4F;
   }

   protected SoundEvent getAmbientSound() {
      return SRPSounds.MOBSILENCE;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.rand.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE : SRPSounds.MOBSILENCE;
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.MOBSILENCE;
   }

   @Override
   public float getBombDamage() {
      return (float)SRPAttributes.VENKROL_ATTACK_DAMAGE;
   }
}
