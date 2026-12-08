package com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityKol;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import java.util.List;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.ai.EntityMoveHelper.Action;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityTenn extends EntityPPure {
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.createKey(EntityTenn.class, DataSerializers.BYTE);

   public EntityTenn(World worldIn) {
      super(worldIn);
      this.moveHelper = new EntityTenn.AIMoveControl(this);
      this.setSize(1.9F, 2.6F);
      this.setNoGravity(true);
      this.tasks.removeTask(this.folow);
      this.ignoreFrustumCheck = true;
      this.borderOrb = -1;
      this.totalP = SRPConfigMobs.alafhaTotalActiveMobs;
      this.mobID = new int[this.totalP + SRPConfigMobs.alafhaLimit];
      this.mobPT = new int[this.totalP + SRPConfigMobs.alafhaLimit];

      for (int i = 0; i < this.mobID.length; i++) {
         this.mobID[i] = -777;
      }

      if (SRPConfigMobs.alafhaMaxY != 256) {
         this.tasks.addTask(3, new EntityAIFlightLimits(this, SRPConfigMobs.alafhaMaxY, true));
      }

      this.adaptationCap = 0.95F;
   }

   @Override
   public int getParasiteIDRegister() {
      return 90;
   }

   protected void initEntityAI() {
      super.initEntityAI();
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, new Class[0]));
      this.tasks.addTask(3, new EntityAIFlightAttack(this, 64.0));
      this.tasks.addTask(6, new EntityTenn.AIMoveRandom());
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(SRPAttributes.ALAFHA_HEALTH);
      this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(SRPAttributes.ALAFHA_ARMOR);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(SRPAttributes.ALAFHA_KD_RESISTANCE);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(SRPConfig.pureFollow);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.ALAFHA_MELLE);
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (!this.world.isRemote) {
         if (this.onGround) {
            this.moveHelper.setMoveTo(this.posX, this.posY + 5.0, this.posZ, 0.5);
         }

         if (this.srpTicks == 10 && this.rand.nextInt(10) == 0) {
            if (!SRPConfigWorld.coloniesActivated) {
               return;
            }

            AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                  this.posX, this.posY, this.posZ, this.posX + 1.0, this.posY + 1.0, this.posZ + 1.0
               )
               .grow(16.0);
            List<EntityKol> moblist = this.world.getEntitiesWithinAABB(EntityKol.class, axisalignedbb);
            if (moblist.size() > 3) {
               return;
            }

            SRPWorldData data = SRPWorldData.get(this.world);
            BlockPos origin = data.nearestColonyPosition(this.getPosition(), false);
            if (origin != null) {
               EntityKol aaa = new EntityKol(this.world);
               aaa.copyLocationAndAnglesFrom(this);
               aaa.setTask(origin, data.getColonyDistanceSpreadByPosition(origin, false));
               this.world.spawnEntity(aaa);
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
      return 1.6F;
   }

   protected SoundEvent getAmbientSound() {
      return SRPSounds.ALAFHA_GROWL;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.rand.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE : SRPSounds.ALAFHA_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.ALAFHA_DEATH;
   }

   protected float getSoundVolume() {
      return 2.0F;
   }

   @Override
   public boolean getCanSpawnHere() {
      IBlockState iblockstate = this.world.getBlockState(new BlockPos(this).down());
      return iblockstate.canEntitySpawn(this)
         && this.world.getDifficulty() != EnumDifficulty.PEACEFUL
         && this.isValidLightLevelTwo()
         && SRPConfig.spawnDays <= (int)this.world.getWorldTime();
   }

   @Override
   public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, IEntityLivingData livingdata) {
      return super.onInitialSpawn(difficulty, livingdata);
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

   public static void registerFixesAlafha(DataFixer fixer) {
      EntityLiving.registerFixesMob(fixer, EntityTenn.class);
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

   class AIMoveControl extends EntityMoveHelper {
      public AIMoveControl(EntityTenn vex) {
         super(vex);
      }

      public void onUpdateMoveHelper() {
         if (this.action == Action.MOVE_TO) {
            double d0 = this.posX - EntityTenn.this.posX;
            double d1 = this.posY - EntityTenn.this.posY;
            double d2 = this.posZ - EntityTenn.this.posZ;
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double)MathHelper.sqrt(d3);
            if (d3 < EntityTenn.this.getEntityBoundingBox().getAverageEdgeLength()) {
               this.action = Action.WAIT;
               EntityTenn.this.motionX *= 0.5;
               EntityTenn.this.motionY *= 0.5;
               EntityTenn.this.motionZ *= 0.5;
            } else {
               EntityTenn.this.motionX = EntityTenn.this.motionX + d0 / d3 * 0.05 * this.speed;
               EntityTenn.this.motionY = EntityTenn.this.motionY + d1 / d3 * 0.05 * this.speed;
               EntityTenn.this.motionZ = EntityTenn.this.motionZ + d2 / d3 * 0.05 * this.speed;
               if (EntityTenn.this.getAttackTarget() == null) {
                  EntityTenn.this.rotationYaw = -((float)MathHelper.atan2(EntityTenn.this.motionX, EntityTenn.this.motionZ))
                     * (180.0F / (float)Math.PI);
                  EntityTenn.this.renderYawOffset = EntityTenn.this.rotationYaw;
               } else {
                  double d4 = EntityTenn.this.getAttackTarget().posX - EntityTenn.this.posX;
                  double d5 = EntityTenn.this.getAttackTarget().posZ - EntityTenn.this.posZ;
                  EntityTenn.this.rotationYaw = -((float)MathHelper.atan2(d4, d5)) * (180.0F / (float)Math.PI);
                  EntityTenn.this.renderYawOffset = EntityTenn.this.rotationYaw;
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
         EntityMoveHelper entitymovehelper = EntityTenn.this.getMoveHelper();
         if (!entitymovehelper.isUpdating()) {
            return true;
         } else {
            double d0 = entitymovehelper.getX() - EntityTenn.this.posX;
            double d1 = entitymovehelper.getY() - EntityTenn.this.posY;
            double d2 = entitymovehelper.getZ() - EntityTenn.this.posZ;
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            return d3 < 1.0 || d3 > 3600.0;
         }
      }

      public boolean shouldContinueExecuting() {
         return false;
      }

      public void updateTask() {
         if (EntityTenn.this.getAttackTarget() != null) {
            BlockPos blockpos = new BlockPos(EntityTenn.this);
            byte flag = 1;
            double speed = 0.11;
            if (EntityTenn.this.getDistanceSq(EntityTenn.this.getAttackTarget()) > 400.0) {
               blockpos = new BlockPos(EntityTenn.this.getAttackTarget());
               flag = 2;
               speed += 0.11;
            } else if (EntityTenn.this.getDistanceSq(EntityTenn.this.getAttackTarget()) < 100.0) {
               blockpos = new BlockPos(EntityTenn.this.getAttackTarget());
               flag = 3;
               speed += 0.11;
            }

            for (int i = 0; i < 3; i++) {
               BlockPos blockpos1 = blockpos.add(
                  EntityTenn.this.rand.nextInt(15) - 7, EntityTenn.this.rand.nextInt(9) - 5, EntityTenn.this.rand.nextInt(15) - 7
               );
               if (flag == 2) {
                  blockpos1 = blockpos.add(
                     EntityTenn.this.rand.nextInt(6) - 2, EntityTenn.this.rand.nextInt(7) - 2, EntityTenn.this.rand.nextInt(6) - 2
                  );
               } else if (flag == 3) {
                  blockpos1 = blockpos.add(
                     EntityTenn.this.rand.nextInt(4) + 3, EntityTenn.this.rand.nextInt(5) + 4, EntityTenn.this.rand.nextInt(4) + 3
                  );
               }

               if (EntityTenn.this.world.isAirBlock(blockpos1)) {
                  EntityTenn.this.moveHelper
                     .setMoveTo(
                        (double)blockpos1.getX() + 0.5, (double)blockpos1.getY() + 0.5, (double)blockpos1.getZ() + 0.5, speed
                     );
                  if (EntityTenn.this.getAttackTarget() == null) {
                     EntityTenn.this.getLookHelper()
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
         } else {
            Random random = EntityTenn.this.getRNG();
            double d0 = EntityTenn.this.posX + (double)((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d1 = EntityTenn.this.posY + (double)((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d2 = EntityTenn.this.posZ + (double)((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            EntityTenn.this.getMoveHelper().setMoveTo(d0, d1, d2, 0.5);
         }
      }
   }
}
