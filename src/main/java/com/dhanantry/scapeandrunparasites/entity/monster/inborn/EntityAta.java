package com.dhanantry.scapeandrunparasites.entity.monster.inborn;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAISkill;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.network.SRPPacketParticle;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateClimber;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityAta extends EntityParasiteBase {
   private static final DataParameter<Byte> CLIMBING = EntityDataManager.createKey(EntityAta.class, DataSerializers.BYTE);
   private int lifespan = 0;

   public EntityAta(World worldIn) {
      super(worldIn);
      this.setSize(0.85F, 1.0F);
      this.type = 5;
      this.lifespan = 0;
      this.tasks.removeTask(this.folow);
      this.targetTasks
         .addTask(
            4, new EntityAINearestAttackableTargetStatus(this, EntityPlayer.class, 0, true, false, null, SRPConfig.pureSneakPen, SRPConfig.pureInviPen)
         );
      if (SRPConfig.mobattacking) {
         this.targetTasks
            .addTask(
               4,
               new EntityAINearestAttackableTargetStatus(
                  this,
                  EntityLiving.class,
                  0,
                  true,
                  false,
                  new Predicate<EntityLiving>() {
                     public boolean apply(@Nullable EntityLiving entity) {
                        return !(entity instanceof EntityWaterMob)
                           && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                     }
                  },
                  SRPConfig.pureSneakPen,
                  SRPConfig.pureInviPen
               )
            );
      }
   }

   @Override
   public int getParasiteIDRegister() {
      return 91;
   }

   protected void initEntityAI() {
      this.tasks.addTask(0, new EntityAISkill(this, 20, 100, 5, true, 14));
      this.setskillLeapValues(0.4F, 1.0, 0);
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false, new Class[0]));
      this.tasks.addTask(0, new EntityAISwimmingDiving(this, 0.12));
      this.tasks.addTask(3, new EntityAIAttackMeleeStatus(this, 1.3, false, -1.0, 6));
      this.tasks.addTask(3, new EntityAILeapAtTarget(this, 0.4F));
      this.tasks.addTask(8, new EntityAILookIdle(this));
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      this.lifespan++;
      if (this.lifespan > 1200) {
         SRPMain.network.sendToAll(new SRPPacketParticle(this.posX, this.posY, this.posZ, 0.5F, 0.5F, (byte)11));
         this.setDead();
      }
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(SRPAttributes.ATA_HEALTH);
      this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(SRPAttributes.ATA_ARMOR);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.34559);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.ATA_ATTACK_DAMAGE);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(SRPAttributes.ATA_KD_RESISTANCE);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0);
   }

   @Override
   public boolean attackEntityAsMob(Entity entityIn) {
      return false;
   }

   @Override
   protected void collideWithEntity(Entity entityIn) {
      super.collideWithEntity(entityIn);
      if (entityIn == this.getAttackTarget()) {
         EntityLivingBase target = (EntityLivingBase)entityIn;
         if (target.getHealth() <= target.getMaxHealth() * SRPConfigSystems.hijackHealth) {
            if (!ParasiteEventEntity.convertEntityFeral((EntityLivingBase)entityIn, entityIn.getEntityData(), true, SRPConfigSystems.COTHVictimParasite)
               && !ParasiteEventEntity.hijackEntity((EntityLivingBase)entityIn, SRPConfigSystems.HIJACKVictimParasite)) {
               entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), (float)this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue());
               SRPMain.network.sendToAll(new SRPPacketParticle(this.posX, this.posY, this.posZ, 0.5F, 0.5F, (byte)10));
            } else {
               SRPMain.network.sendToAll(new SRPPacketParticle(this.posX, this.posY, this.posZ, 0.5F, 0.5F, (byte)11));
               SRPMain.network.sendToAll(new SRPPacketParticle(this.posX, this.posY, this.posZ, 0.5F, 0.5F, (byte)11));
            }
         } else {
            entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), (float)this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue());
            SRPMain.network.sendToAll(new SRPPacketParticle(this.posX, this.posY, this.posZ, 0.5F, 0.5F, (byte)10));
         }

         SRPMain.network.sendToAll(new SRPPacketParticle(this.posX, this.posY, this.posZ, 0.5F, 0.5F, (byte)10));
         SRPMain.network.sendToAll(new SRPPacketParticle(this.posX, this.posY, this.posZ, 0.5F, 0.5F, (byte)10));
         SRPMain.network.sendToAll(new SRPPacketParticle(this.posX, this.posY, this.posZ, 0.5F, 0.5F, (byte)10));
         SRPPotions.applyStackPotion(SRPPotions.VIRA_E, (EntityLivingBase)entityIn, 120, 2);
         this.setDead();
      }
   }

   @Override
   protected void onDeathUpdate() {
      SRPMain.network.sendToAll(new SRPPacketParticle(this.posX, this.posY, this.posZ, 0.5F, 0.5F, (byte)10));
      this.setDead();
   }

   @Override
   public void onKillEntity(EntityLivingBase entityLivingIn) {
   }

   public void fall(float distance, float damageMultiplier) {
      if (distance >= 60.0F) {
         super.fall(distance, damageMultiplier);
      }
   }

   public double getMountedYOffset() {
      return (double)(this.height * 0.5F);
   }

   protected PathNavigate createNavigator(World worldIn) {
      return new PathNavigateClimber(this, worldIn);
   }

   public void onUpdate() {
      super.onUpdate();
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(CLIMBING, (byte)0);
   }

   public boolean isOnLadder() {
      return this.isBesideClimbableBlock();
   }

   public boolean isBesideClimbableBlock() {
      return ((Byte)this.dataManager.get(CLIMBING) & 1) != 0;
   }

   public void setBesideClimbableBlock(boolean climbing) {
      byte b0 = (Byte)this.dataManager.get(CLIMBING);
      if (this.getAttackTarget() != null) {
         if (!this.canEntityBeSeen(this.getAttackTarget())) {
            if (this.getDistanceSq(this.getAttackTarget()) < 100.0) {
               b0 = (byte)(b0 & -2);
               this.dataManager.set(CLIMBING, b0);
               return;
            }
         } else if (this.getAttackTarget().posY + 1.0 < this.posY) {
            b0 = (byte)(b0 & -2);
            this.dataManager.set(CLIMBING, b0);
            return;
         }
      }

      if (climbing) {
         b0 = (byte)(b0 | 1);
      } else {
         b0 = (byte)(b0 & -2);
      }

      this.dataManager.set(CLIMBING, b0);
   }

   public float getEyeHeight() {
      return 0.8F;
   }

   @Override
   public void onDeath(DamageSource cause) {
      super.onDeath(cause);
   }

   public static void registerFixesMudo(DataFixer fixer) {
      EntityLiving.registerFixesMob(fixer, EntityAta.class);
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE : SRPSounds.MOBSILENCE;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.MOBSILENCE;
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.MOBSILENCE;
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(this.getStepSound(), this.getSoundVolume(), this.getSoundPitch());
   }

   protected SoundEvent getStepSound() {
      return SRPSounds.SMALL_STEPS;
   }
}
