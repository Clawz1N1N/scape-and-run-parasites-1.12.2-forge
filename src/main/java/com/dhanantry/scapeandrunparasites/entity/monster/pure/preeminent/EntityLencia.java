package com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent;

import com.dhanantry.scapeandrunparasites.entity.EntityDamage;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileLenciaBall;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.ai.EntityMoveHelper.Action;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EntityLencia extends EntityPPreeminent implements EntityCanShoot {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.createKey(EntityLencia.class, DataSerializers.BYTE);
   private int timer = 0;
   private boolean camu;

   public EntityLencia(World worldIn) {
      super(worldIn);
      this.setSize(4.0F, 4.0F);
      this.moveHelper = new EntityLencia.AIMoveControl(this);
      this.setNoGravity(true);
      this.tasks.removeTask(this.aiWander);
      this.adaptationCap = 0.95F;
      this.ignoreFrustumCheck = true;
   }

   @Override
   public int getParasiteIDRegister() {
      return 86;
   }

   protected void initEntityAI() {
      super.initEntityAI();
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, new Class[0]));
      this.tasks.addTask(3, new EntityAIFlightAttack(this, SRPConfig.preeminentFollow, true, 3));
      this.tasks.addTask(5, new EntityAIAttackProjectile(this, 60, 30, 3, true));
      this.tasks.addTask(4, new EntityLencia.AIChargeAttack());
      this.tasks.addTask(6, new EntityLencia.AIMoveRandom());
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.tasks.addTask(4, new EntityAIFlightLimits(this, 10, false));
      this.tasks.addTask(4, new EntityAIFlightLimits(this, 30, true));
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(SRPAttributes.LENCIA_HEALTH);
      this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(SRPAttributes.LENCIA_ARMOR);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(2.0);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(SRPConfig.preeminentFollow);
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (!this.world.isRemote) {
         if (this.onGround) {
            this.moveHelper.setMoveTo(this.posX, this.posY + 5.0, this.posZ, 0.5);
         }

         if (this.srpTicks == 10) {
            if (this.getAttackTarget() != null) {
               for (EntityLivingBase entitylivingbase : this.world
                  .getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().grow(3.0, 3.0, 3.0))) {
                  if (entitylivingbase != this && !(entitylivingbase instanceof EntityParasiteBase)) {
                     float f = (float)MathHelper.atan2(
                        entitylivingbase.posZ - this.posZ, entitylivingbase.posX - this.posX
                     );
                     EntityDamage damage = new EntityDamage(
                        this.world,
                        entitylivingbase.posX,
                        entitylivingbase.posY,
                        entitylivingbase.posZ,
                        f,
                        this,
                        1.0F,
                        false,
                        2.5F
                     );
                     this.world.spawnEntity(damage);
                  }
               }
            }

            if ((
                  this.world.getBlockState(this.getPosition().down(1)).getBlock() != Blocks.AIR
                     || this.world.getBlockState(this.getPosition().down(2)).getBlock() != Blocks.AIR
               )
               && this.getAttackTarget() != null) {
               this.motionY = 0.5;
            }

            float currentH = this.getHealth() / this.getMaxHealth();
            if (this.getSSS()) {
               this.addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY, 25, 1, false, false));
               if ((double)currentH < SRPConfigMobs.lencianeededhealth) {
                  this.setSSS(false);
               }
            } else if ((double)currentH >= SRPConfigMobs.lencianeededhealth) {
               this.timer++;
               if (this.timer > 2) {
                  this.setSSS(true);
                  this.particleStatus((byte)6);
                  this.timer = 0;
               }
            }
         }
      }
   }

   public boolean getSSS() {
      return this.camu;
   }

   public void setSSS(boolean in) {
      this.camu = in;
   }

   @Override
   protected boolean summonFlam(EntityLivingBase in) {
      return super.summonFlam(in);
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      this.setSSS(false);
      this.timer = 0;
      return super.attackEntityFrom(source, amount);
   }

   public void onUpdate() {
      super.onUpdate();
      this.setNoGravity(true);
   }

   @Override
   protected void updateAITasks() {
      super.updateAITasks();
   }

   public int getHorizontalFaceSpeed() {
      return 3;
   }

   public float getEyeHeight() {
      return 2.1F;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE : SRPSounds.LENCIA_GROWL;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.rand.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE : SRPSounds.LENCIA_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.LENCIA_DEATH;
   }

   @Override
   public boolean scaryOrbEffect(EntityLivingBase in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.lenciaOrbEffects, mobs);
      }

      return flag;
   }

   protected float getSoundVolume() {
      return 5.0F;
   }

   public static void registerFixesOronco(DataFixer fixer) {
      EntityLiving.registerFixesMob(fixer, EntityLencia.class);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound compound) {
      super.writeEntityToNBT(compound);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound compound) {
      super.readEntityFromNBT(compound);
   }

   @Override
   public void fall(float distance, float damageMultiplier) {
   }

   public boolean isOnLadder() {
      return false;
   }

   public void move(MoverType type, double x, double y, double z) {
      super.move(type, x, y, z);
      this.doBlockCollisions();
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(VEX_FLAGS, (byte)0);
   }

   public static void registerFixesButhol(DataFixer fixer) {
      EntityLiving.registerFixesMob(fixer, EntityLencia.class);
   }

   private boolean getVexFlag(int mask) {
      int i = (Byte)this.dataManager.get(VEX_FLAGS);
      return (i & mask) != 0;
   }

   private void setVexFlag(int mask, boolean value) {
      int i = (Byte)this.dataManager.get(VEX_FLAGS);
      if (value) {
         i |= mask;
      } else {
         i &= ~mask;
      }

      this.dataManager.set(VEX_FLAGS, (byte)(i & 0xFF));
   }

   public boolean isCharging() {
      return this.getVexFlag(1);
   }

   public void setCharging(boolean charging) {
      this.setVexFlag(1, charging);
   }

   public EntityFireball getProj(double accelX, double accelY, double accelZ) {
      this.setSSS(false);
      this.timer = 0;
      return new EntityProjectileLenciaBall(this.world, this, accelX, accelY, accelZ);
   }

   @Override
   public void playProjSound() {
      this.setSSS(false);
      this.timer = 0;
   }

   class AIBomb extends EntityAIBase {
      private final EntityLiving parent;
      private int ccc;

      public AIBomb(EntityLiving parentIn) {
         this.parent = parentIn;
         this.ccc = 0;
      }

      public boolean shouldExecute() {
         this.ccc++;
         if (this.ccc >= 100) {
            this.ccc = 0;
            if (this.parent.getAttackTarget() != null) {
               EntityLivingBase target = this.parent.getAttackTarget();
               if (target.getDistanceSq(this.parent.posX, target.posY, this.parent.posZ) < 256.0) {
                  return true;
               }
            }
         }

         return false;
      }

      public void updateTask() {
      }
   }

   class AIChargeAttack extends EntityAIBase {
      public AIChargeAttack() {
         this.setMutexBits(1);
      }

      public boolean shouldExecute() {
         return EntityLencia.this.getAttackTarget() != null && EntityLencia.this.rand.nextInt(5) == 0
            ? EntityLencia.this.getDistanceSq(EntityLencia.this.getAttackTarget()) > 4.0
            : false;
      }

      public boolean shouldContinueExecuting() {
         return EntityLencia.this.getMoveHelper().isUpdating()
            && EntityLencia.this.isCharging()
            && EntityLencia.this.getAttackTarget() != null
            && EntityLencia.this.getAttackTarget().isEntityAlive();
      }

      public void startExecuting() {
         EntityLivingBase entitylivingbase = EntityLencia.this.getAttackTarget();
         Vec3d vec3d = entitylivingbase.getPositionEyes(1.0F);
         EntityLencia.this.moveHelper.setMoveTo(vec3d.x, entitylivingbase.posY + 20.0, vec3d.z, 0.7);
         EntityLencia.this.setCharging(true);
      }

      public void resetTask() {
         EntityLencia.this.setCharging(false);
      }

      public void updateTask() {
         EntityLivingBase entitylivingbase = EntityLencia.this.getAttackTarget();
         if (entitylivingbase != null && entitylivingbase.isEntityAlive()) {
            if (EntityLencia.this.getEntityBoundingBox().intersects(entitylivingbase.getEntityBoundingBox())) {
               EntityLencia.this.attackEntityAsMob(entitylivingbase);
               EntityLencia.this.setCharging(false);
            } else {
               double d0 = EntityLencia.this.getDistanceSq(entitylivingbase);
               if (d0 < 9.0) {
                  if (EntityLencia.this.canEntityBeSeen(entitylivingbase)) {
                     Vec3d vec3d = entitylivingbase.getPositionEyes(1.0F);
                     EntityLencia.this.moveHelper.setMoveTo(vec3d.x, vec3d.y + 20.0, vec3d.z, 0.7);
                  } else {
                     Vec3d vec3d = entitylivingbase.getPositionEyes(1.0F);
                     EntityLencia.this.moveHelper.setMoveTo(vec3d.x, vec3d.y, vec3d.z, 1.1);
                  }
               } else {
                  Vec3d vec3d = entitylivingbase.getPositionEyes(1.0F);
                  EntityLencia.this.moveHelper.setMoveTo(vec3d.x, entitylivingbase.posY + 20.0, vec3d.z, 1.1);
               }
            }
         }
      }
   }

   class AIMoveControl extends EntityMoveHelper {
      public AIMoveControl(EntityLencia vex) {
         super(vex);
      }

      public void onUpdateMoveHelper() {
         if (this.action == Action.MOVE_TO) {
            double d0 = this.posX - EntityLencia.this.posX;
            double d1 = this.posY - EntityLencia.this.posY;
            double d2 = this.posZ - EntityLencia.this.posZ;
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double)MathHelper.sqrt(d3);
            if (d3 < EntityLencia.this.getEntityBoundingBox().getAverageEdgeLength()) {
               this.action = Action.WAIT;
               EntityLencia.this.motionX *= 0.5;
               EntityLencia.this.motionY *= 0.5;
               EntityLencia.this.motionZ *= 0.5;
            } else {
               EntityLencia.this.motionX = EntityLencia.this.motionX + d0 / d3 * 0.05 * this.speed;
               EntityLencia.this.motionY = EntityLencia.this.motionY + d1 / d3 * 0.05 * this.speed;
               EntityLencia.this.motionZ = EntityLencia.this.motionZ + d2 / d3 * 0.05 * this.speed;
               if (EntityLencia.this.getAttackTarget() == null) {
                  EntityLencia.this.rotationYaw = -((float)MathHelper.atan2(EntityLencia.this.motionX, EntityLencia.this.motionZ))
                     * (180.0F / (float)Math.PI);
                  EntityLencia.this.renderYawOffset = EntityLencia.this.rotationYaw;
               } else {
                  double d4 = EntityLencia.this.getAttackTarget().posX - EntityLencia.this.posX;
                  double d5 = EntityLencia.this.getAttackTarget().posZ - EntityLencia.this.posZ;
                  EntityLencia.this.rotationYaw = -((float)MathHelper.atan2(d4, d5)) * (180.0F / (float)Math.PI);
                  EntityLencia.this.renderYawOffset = EntityLencia.this.rotationYaw;
               }
            }
         }
      }
   }

   class AIMoveRandom extends EntityAIBase {
      public AIMoveRandom() {
         this.setMutexBits(1);
      }

      public boolean shouldExecute() {
         return !EntityLencia.this.getMoveHelper().isUpdating() && EntityLencia.this.rand.nextInt(7) == 0;
      }

      public boolean shouldContinueExecuting() {
         return false;
      }

      public void updateTask() {
         BlockPos blockpos = new BlockPos(EntityLencia.this);
         byte flag = 1;
         double speed = 0.6;
         if (EntityLencia.this.getAttackTarget() != null) {
            if (EntityLencia.this.getDistanceSq(EntityLencia.this.getAttackTarget()) > 100.0) {
               blockpos = new BlockPos(EntityLencia.this.getAttackTarget());
               flag = 2;
               speed += 0.1;
            } else if (EntityLencia.this.getDistanceSq(EntityLencia.this.getAttackTarget()) < 36.0) {
               blockpos = new BlockPos(EntityLencia.this.getAttackTarget());
               flag = 3;
               speed += 0.15;
            }
         }

         for (int i = 0; i < 3; i++) {
            BlockPos blockpos1 = blockpos.add(
               EntityLencia.this.rand.nextInt(15) - 7,
               EntityLencia.this.rand.nextInt(11) - 5,
               EntityLencia.this.rand.nextInt(15) - 7
            );
            if (flag == 2) {
               blockpos1 = blockpos.add(
                  EntityLencia.this.rand.nextInt(6) - 2,
                  EntityLencia.this.rand.nextInt(7) - 2,
                  EntityLencia.this.rand.nextInt(6) - 2
               );
            } else if (flag == 3) {
               blockpos1 = blockpos.add(
                  EntityLencia.this.rand.nextInt(4) + 3,
                  EntityLencia.this.rand.nextInt(5) + 4,
                  EntityLencia.this.rand.nextInt(4) + 3
               );
            }

            if (EntityLencia.this.world.isAirBlock(blockpos1)) {
               EntityLencia.this.moveHelper
                  .setMoveTo(
                     (double)blockpos1.getX() + 0.5, (double)blockpos1.getY() + 1.0, (double)blockpos1.getZ() + 0.5, speed
                  );
               if (EntityLencia.this.getAttackTarget() == null) {
                  EntityLencia.this.getLookHelper()
                     .setLookPosition(
                        (double)blockpos1.getX() + 0.5,
                        (double)blockpos1.getY() + 1.0,
                        (double)blockpos1.getZ() + 0.5,
                        180.0F,
                        20.0F
                     );
               }
               break;
            }
         }
      }
   }
}
