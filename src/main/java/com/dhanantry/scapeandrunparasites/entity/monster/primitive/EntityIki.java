package com.dhanantry.scapeandrunparasites.entity.monster.primitive;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityAta;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityBomb;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileNade;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileSpineball;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.network.SRPPacketParticle;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.ai.EntityMoveHelper.Action;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EntityIki extends EntityPPrimitive implements EntityCanShoot {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.createKey(EntityIki.class, DataSerializers.BYTE);
   private int count;

   public EntityIki(World worldIn) {
      super(worldIn);
      this.moveHelper = new EntityIki.AIMoveControl(this);
      this.setSize(1.1F, 1.4F);
      this.setNoGravity(true);
      this.tasks.removeTask(this.folow);
      this.borderOrb = -1;
      this.ignoreFrustumCheck = true;
      if (SRPConfigMobs.emanaMaxY != 256) {
         this.tasks.addTask(3, new EntityAIFlightLimits(this, SRPConfigMobs.emanaMaxY, true));
      }
   }

   @Override
   public int getParasiteIDRegister() {
      return 92;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE : SRPSounds.IKI_GROWL;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.rand.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE : SRPSounds.IKI_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.IKI_DEATH;
   }

   protected void initEntityAI() {
      super.initEntityAI();
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, new Class[0]));
      this.tasks.addTask(3, new EntityAIFlightAttack(this, SRPConfig.primitiveFollow));
      this.tasks.addTask(6, new EntityIki.AIMoveRandom());
      this.tasks.addTask(4, new EntityIki.AIChargeAttack());
      this.tasks.addTask(5, new EntityIki.AIBomb(this));
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(SRPAttributes.IKI_HEALTH);
      this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(SRPAttributes.IKI_A_ARMOR);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.IKI_A_ATTACK_DAMAGE);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(SRPAttributes.IKI_A_KD_RESISTANCE);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(SRPConfig.primitiveFollow);
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (!this.world.isRemote) {
         if (this.srpTicks == 10) {
            if (this.onGround && !this.world.isRemote) {
               this.moveHelper.setMoveTo(this.posX, this.posY + 5.0, this.posZ, 0.5);
            }

            if ((
                  this.world.getBlockState(this.getPosition().down(1)).getBlock() != Blocks.AIR
                     || this.world.getBlockState(this.getPosition().down(2)).getBlock() != Blocks.AIR
               )
               && this.getAttackTarget() != null) {
               this.motionY = 0.5;
            }
         }
      } else if (this.rand.nextInt(25) == 0) {
         for (int i = 0; i <= 20; i++) {
            if (i % 5 == 0) {
               this.spawnParticlesGoreMouth(SRPEnumParticle.GSPLASH, 0, -1, -1, 0.2, 0.0);
            }
         }
      }
   }

   public void onUpdate() {
      super.onUpdate();
      this.setNoGravity(true);
   }

   @Override
   public void fall(float distance, float damageMultiplier) {
   }

   public float getEyeHeight() {
      return 0.7F;
   }

   @Override
   public void onDeath(DamageSource cause) {
      if (!this.world.isRemote) {
         if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
            super.onDeath(cause);
         } else if (ParasiteEventWorld.numberofColonies(this.world) < 1 && !this.canChangeVariant) {
            super.onDeath(cause);
         } else {
            ParasiteEventEntity.checkColony(this.world, cause, this);
            ParasiteEventEntity.spawnNext(this, new EntityLesh(this.world), true, false);
         }
      }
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

   public static void registerFixesEmana(DataFixer fixer) {
      EntityLiving.registerFixesMob(fixer, EntityIki.class);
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

   @SideOnly(Side.CLIENT)
   @Override
   public void handleStatusUpdate(byte id) {
      if (id == 100) {
         for (int i = 0; i <= 1; i++) {
            this.spawnParticles(EnumParticleTypes.FLAME);
         }
      } else {
         super.handleStatusUpdate(id);
      }
   }

   public EntityFireball getProj(double accelX, double accelY, double accelZ) {
      float pit = 1.0F;
      if (this.count == 4) {
         pit = 2.0F;
      }

      this.playSound(SRPSounds.EMANA_SHOOTING, 2.0F, pit);
      if (this.count >= 4) {
         this.count = 0;
         return new EntityProjectileNade(this.world, this, accelX, accelY, accelZ, 3, 60);
      } else {
         EntityProjectileSpineball ball = new EntityProjectileSpineball(this.world, this, accelX, accelY, accelZ, SRPAttributes.EMANA_RANGED_DAMAGE);
         ball.setDurationAmplifier(SRPConfigMobs.emanaPoisonDuration, SRPConfigMobs.emanaPoisonAmplifier);
         ball.setGearDamage(SRPConfigMobs.emanaGearD);
         return ball;
      }
   }

   @Override
   public void playProjSound() {
      this.count++;
      if (this.count == 4) {
         this.world.setEntityState(this, (byte)100);
         float v = (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F + 2.0F;
         this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
      } else {
         this.playSound(SRPSounds.EMANA_SHOOTINGPOST, 2.0F, 1.0F);
      }
   }

   public boolean isCharging() {
      return this.getVexFlag(1);
   }

   public void setCharging(boolean charging) {
      this.setVexFlag(1, charging);
   }

   class AIBomb extends EntityAIBase {
      private final EntityParasiteBase parent;
      private int ccc;

      public AIBomb(EntityParasiteBase parentIn) {
         this.parent = parentIn;
         this.ccc = 0;
      }

      public boolean shouldExecute() {
         this.ccc++;
         if (this.ccc >= 20) {
            this.ccc = 0;
            if (this.parent.getAttackTarget() != null) {
               EntityLivingBase target = this.parent.getAttackTarget();
               if (!target.onGround) {
                  this.ccc = 10;
                  return false;
               }

               if (target.getDistanceSq(this.parent.posX, target.posY, this.parent.posZ) < 256.0) {
                  return true;
               }
            }
         }

         return false;
      }

      public void updateTask() {
         List<Entity> serverList = this.parent.world.loadedEntityList;
         int count = 0;

         for (int x = 0; x < serverList.size(); x++) {
            if (serverList.get(x) instanceof EntityAta) {
               count++;
            }
         }

         if (count < SRPConfig.worldGnatCap) {
            EntityAta out = new EntityAta(this.parent.world);
            if (this.parent.getAttackTarget() != null) {
               out.copyLocationAndAnglesFrom(this.parent);
               this.parent.world.spawnEntity(out);
               SRPMain.network
                  .sendToAll(new SRPPacketParticle(this.parent.posX, this.parent.posY, this.parent.posZ, 0.5F, 0.5F, (byte)10));
            }
         } else {
            EntityBomb bomb = new EntityBomb(this.parent.world, this.parent, false);
            if (this.parent.getAttackTarget() != null) {
               if (this.parent.getAttackTarget().posY > this.parent.posY) {
                  return;
               }

               bomb.copyLocationAndAnglesFrom(this.parent);
               bomb.setFuse(60);
               bomb.setStren(0.0F);
               bomb.setSkin(1);
               bomb.setDamage((float)this.parent.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getBaseValue(), 2);
               bomb.rotationPitch -= -20.0F;
               this.parent.world.spawnEntity(bomb);
               bomb.updateSTR();
               SRPMain.network
                  .sendToAll(new SRPPacketParticle(this.parent.posX, this.parent.posY, this.parent.posZ, 0.5F, 0.5F, (byte)10));
            }
         }
      }
   }

   class AIChargeAttack extends EntityAIBase {
      public AIChargeAttack() {
         this.setMutexBits(1);
      }

      public boolean shouldExecute() {
         return EntityIki.this.getAttackTarget() != null && EntityIki.this.rand.nextInt(5) == 0
            ? EntityIki.this.getDistanceSq(EntityIki.this.getAttackTarget()) > 4.0
            : false;
      }

      public boolean shouldContinueExecuting() {
         return EntityIki.this.getMoveHelper().isUpdating()
            && EntityIki.this.isCharging()
            && EntityIki.this.getAttackTarget() != null
            && EntityIki.this.getAttackTarget().isEntityAlive();
      }

      public void startExecuting() {
         EntityLivingBase entitylivingbase = EntityIki.this.getAttackTarget();
         Vec3d vec3d = entitylivingbase.getPositionEyes(1.0F);
         EntityIki.this.moveHelper.setMoveTo(vec3d.x, entitylivingbase.posY + 7.0, vec3d.z, 0.2);
         EntityIki.this.setCharging(true);
      }

      public void resetTask() {
         EntityIki.this.setCharging(false);
      }

      public void updateTask() {
         EntityLivingBase entitylivingbase = EntityIki.this.getAttackTarget();
         if (entitylivingbase != null && entitylivingbase.isEntityAlive()) {
            if (EntityIki.this.getEntityBoundingBox().intersects(entitylivingbase.getEntityBoundingBox())) {
               EntityIki.this.attackEntityAsMob(entitylivingbase);
               EntityIki.this.setCharging(false);
            } else {
               double d0 = EntityIki.this.getDistanceSq(entitylivingbase);
               if (d0 < 9.0) {
                  Vec3d vec3d = entitylivingbase.getPositionEyes(1.0F);
                  EntityIki.this.moveHelper.setMoveTo(vec3d.x, entitylivingbase.posY + 7.0, vec3d.z, 1.0);
               } else {
                  Vec3d vec3d = entitylivingbase.getPositionEyes(1.0F);
                  EntityIki.this.moveHelper.setMoveTo(vec3d.x, entitylivingbase.posY + 7.0, vec3d.z, 1.1);
               }
            }
         }
      }
   }

   class AIMoveControl extends EntityMoveHelper {
      public AIMoveControl(EntityIki vex) {
         super(vex);
      }

      public void onUpdateMoveHelper() {
         if (this.action == Action.MOVE_TO) {
            double d0 = this.posX - EntityIki.this.posX;
            double d1 = this.posY - EntityIki.this.posY;
            double d2 = this.posZ - EntityIki.this.posZ;
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double)MathHelper.sqrt(d3);
            if (d3 < EntityIki.this.getEntityBoundingBox().getAverageEdgeLength()) {
               this.action = Action.WAIT;
               EntityIki.this.motionX *= 0.5;
               EntityIki.this.motionY *= 0.5;
               EntityIki.this.motionZ *= 0.5;
            } else {
               EntityIki.this.motionX = EntityIki.this.motionX + d0 / d3 * 0.05 * this.speed;
               EntityIki.this.motionY = EntityIki.this.motionY + d1 / d3 * 0.05 * this.speed;
               EntityIki.this.motionZ = EntityIki.this.motionZ + d2 / d3 * 0.05 * this.speed;
               if (EntityIki.this.getAttackTarget() == null) {
                  EntityIki.this.rotationYaw = -((float)MathHelper.atan2(EntityIki.this.motionX, EntityIki.this.motionZ))
                     * (180.0F / (float)Math.PI);
                  EntityIki.this.renderYawOffset = EntityIki.this.rotationYaw;
               } else {
                  double d4 = EntityIki.this.getAttackTarget().posX - EntityIki.this.posX;
                  double d5 = EntityIki.this.getAttackTarget().posZ - EntityIki.this.posZ;
                  EntityIki.this.rotationYaw = -((float)MathHelper.atan2(d4, d5)) * (180.0F / (float)Math.PI);
                  EntityIki.this.renderYawOffset = EntityIki.this.rotationYaw;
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
         return !EntityIki.this.getMoveHelper().isUpdating() && EntityIki.this.rand.nextInt(7) == 0;
      }

      public boolean shouldContinueExecuting() {
         return false;
      }

      public void updateTask() {
         BlockPos blockpos = new BlockPos(EntityIki.this);
         byte flag = 1;
         double speed = 0.5;
         if (EntityIki.this.getAttackTarget() != null) {
            if (EntityIki.this.getDistanceSq(EntityIki.this.getAttackTarget()) > 100.0) {
               blockpos = new BlockPos(EntityIki.this.getAttackTarget());
               flag = 2;
               speed += 0.25;
            } else if (EntityIki.this.getDistanceSq(EntityIki.this.getAttackTarget()) < 36.0) {
               blockpos = new BlockPos(EntityIki.this.getAttackTarget());
               flag = 3;
               speed += 0.25;
            }
         }

         for (int i = 0; i < 3; i++) {
            BlockPos blockpos1 = blockpos.add(
               EntityIki.this.rand.nextInt(15) - 7, EntityIki.this.rand.nextInt(11) - 5, EntityIki.this.rand.nextInt(15) - 7
            );
            if (flag == 2) {
               blockpos1 = blockpos.add(
                  EntityIki.this.rand.nextInt(6) - 2, EntityIki.this.rand.nextInt(7) - 2, EntityIki.this.rand.nextInt(6) - 2
               );
            } else if (flag == 3) {
               blockpos1 = blockpos.add(
                  EntityIki.this.rand.nextInt(4) + 3, EntityIki.this.rand.nextInt(5) + 4, EntityIki.this.rand.nextInt(4) + 3
               );
            }

            if (EntityIki.this.world.isAirBlock(blockpos1)) {
               EntityIki.this.moveHelper
                  .setMoveTo(
                     (double)blockpos1.getX() + 0.5, (double)blockpos1.getY() + 0.5, (double)blockpos1.getZ() + 0.5, speed
                  );
               if (EntityIki.this.getAttackTarget() == null) {
                  EntityIki.this.getLookHelper()
                     .setLookPosition(
                        (double)blockpos1.getX() + 0.5,
                        (double)blockpos1.getY() + 0.5,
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
