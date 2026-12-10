package com.dhanantry.scapeandrunparasites.entity.monster.primitive;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EntityWymo extends EntityPPrimitive implements EntityCutomAttack {
   private boolean open;
   private float buried;
   private int blockI;
   private int buriedC;
   private static final DataParameter<Boolean> UP = EntityDataManager.createKey(EntityWymo.class, DataSerializers.BOOLEAN);
   private float attackTimer;
   private boolean up;
   private int border;
   private boolean skillshockwave;

   public EntityWymo(World worldIn) {
      super(worldIn);
      this.setSize(0.9F, 0.25F);
      this.tasks.removeTask(this.folow);
      this.setPathPriority(PathNodeType.WATER, -1.0F);
      this.canModRender = 0;
      this.buried = 4.6F;
      this.stepHeight = 1.0F;
   }

   @Override
   public int getParasiteIDRegister() {
      return 37;
   }

   protected void initEntityAI() {
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, new Class[0]));
      this.tasks.addTask(3, new EntityAIAttackMeleeStatusAOE(this, 1.3, false, 0.0, 3.5, true));
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(UP, false);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(SRPAttributes.WYMO_HEALTH);
      this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(SRPAttributes.WYMO_ARMOR);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.26);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(SRPAttributes.WYMO_KD_RESISTANCE);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.WYMO_ATTACK_DAMAGE);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(SRPConfig.primitiveFollow);
   }

   @Override
   public void onLivingUpdate() {
      if (this.isAIDisabled()) {
         this.setParasiteStatus(3);
         this.setBurrowed(true);
         this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0);
         this.buriedC = 80;
         if (this.buriedC > 0) {
            this.buriedC--;
         }

         if (this.up) {
            this.attackTimer = (float)((double)this.attackTimer + 0.2);
            if (this.attackTimer > 1.0F) {
               this.up = false;
            }
         } else {
            this.attackTimer = (float)((double)this.attackTimer - 0.1);
         }

         this.checkBurrowed();
      } else {
         super.onLivingUpdate();
         if (this.buriedC > 0) {
            this.buriedC--;
         }

         if (this.up) {
            this.attackTimer = (float)((double)this.attackTimer + 0.2);
            if (this.attackTimer > 1.0F) {
               this.up = false;
            }
         } else {
            this.attackTimer = (float)((double)this.attackTimer - 0.1);
         }

         this.checkBurrowed();
         this.checkSpeed();
         this.teleportByGround();
         if (!this.getBurrowed() && (this.posX != this.prevPosX || this.posZ != this.prevPosZ)) {
            this.spawnGroundParticles();
         }
      }
   }

   private void checkBurrowed() {
      if (this.getBurrowed()) {
         if (this.height < 3.0F) {
            this.setSize(0.9F, this.height + 0.13F);
         }

         if (this.buried >= 0.0F) {
            this.buried -= 0.18F;
            this.spawnGroundParticles();
            this.open = false;
         } else {
            this.open = true;
         }
      } else {
         if (this.height > 0.25F) {
            this.setSize(0.9F, this.height - 0.15F);
         }

         if (this.buried < 4.6F) {
            this.buried += 0.18F;
            this.spawnGroundParticles();
            this.open = false;
         }
      }
   }

   private void checkSpeed() {
      if (!this.world.isRemote) {
         if (this.getAttackTarget() != null) {
            if (this.getDistanceSq(this.getAttackTarget()) <= 1.0) {
               this.setParasiteStatus(3);
               this.setBurrowed(true);
               this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0);
               this.buriedC = 40;
            } else if (this.buriedC <= 0) {
               this.setParasiteStatus(0);
               this.setBurrowed(false);
               this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.26);
            }
         } else if (this.getBurrowed() && this.buriedC <= 0) {
            this.setParasiteStatus(0);
            this.setBurrowed(false);
            this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.26);
         }
      }
   }

   private void spawnGroundParticles() {
      IBlockState state = this.world.getBlockState(this.getPosition().down());
      if (state.getBlock() != Blocks.AIR) {
         int id = Block.getStateId(state);

         for (int i = 0; i < 15; i++) {
            this.world
               .spawnParticle(
                  EnumParticleTypes.BLOCK_CRACK,
                  this.posX + (double)(this.rand.nextFloat() * this.width * 3.0F) - (double)this.width,
                  this.posY,
                  this.posZ + (double)(this.rand.nextFloat() * this.width * 3.0F) - (double)this.width,
                  this.rand.nextGaussian() * 0.02,
                  this.rand.nextGaussian() * 0.02,
                  this.rand.nextGaussian() * 0.02,
                  new int[]{id}
               );
         }
      }
   }

   private void teleportByGround() {
      if (this.srpTicks == 10) {
         if (!this.getBurrowed() && this.rand.nextInt(3) == 0 && this.height <= 0.25F) {
            EntityLivingBase target = this.getAttackTarget();
            if (target != null && target.getDistanceSq(this) > 49.0 && ParasiteEventEntity.teleportDigging(this, 10.0F, target.getPosition(), 4, 1)) {
               this.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 10, 30, false, false));
            }
         }
      }
   }

   public void addVelocity(double x, double y, double z) {
      if (this.getBurrowed()) {
         super.addVelocity(x, y, z);
      }
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      // SRPMixins fix: fully tunneled parasites are immune to everything except the void and /kill
      if (!this.world.isRemote && !this.getBurrowed() && this.height < 1.0F && source != DamageSource.OUT_OF_WORLD) {
         return false;
      }

      if (this.world.isRemote) {
         return false;
      } else if (source == DamageSource.IN_WALL) {
         return false;
      } else if (source == DamageSource.OUT_OF_WORLD) {
         return super.attackEntityFrom(source, amount);
      } else if (this.getBurrowed() || !(this.height < 1.0F)) {
         return super.attackEntityFrom(source, amount);
      } else if (source == DamageSource.DROWN) {
         return false;
      } else {
         return source.getTrueSource() == null ? super.attackEntityFrom(source, amount) : false;
      }
   }

   @Override
   public boolean attackEntityAsMob(Entity entityIn) {
      if (this.getBurrowed() && !(this.height < 1.0F)) {
         boolean flag = super.attackEntityAsMob(entityIn);
         if (flag) {
            this.buriedC += 40;
         }

         return flag;
      } else if (entityIn == null) {
         return false;
      } else if (this.getDistanceSq(entityIn) > 4.0) {
         return false;
      } else {
         this.setParasiteStatus(3);
         this.setBurrowed(true);
         this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0);
         this.buriedC = 40;
         return false;
      }
   }

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      if (this.borderOrb != 0) {
         return false;
      } else {
         this.up = true;
         this.attackTimer = 0.0F;
         boolean flag = false;
         this.playSound(SRPSounds.SWIPE, 2.0F, 1.0F);
         AxisAlignedBB axisalignedbb = new AxisAlignedBB(
               entityIn.posX,
               entityIn.posY,
               entityIn.posZ,
               entityIn.posX + 1.0,
               entityIn.posY + 1.0,
               entityIn.posZ + 1.0
            )
            .grow(1.5);

         for (EntityLivingBase mob : this.world.getEntitiesWithinAABB(EntityLivingBase.class, axisalignedbb)) {
            if (mob instanceof EntityParasiteBase) {
               if (this.getAttackTarget() == mob) {
                  this.setAttackTarget(null);
                  return false;
               }
            } else if (mob != this && this.canEntityBeSeen(mob) && this.attackEntityAsMob(mob)) {
               flag = true;
            }
         }

         return flag;
      }
   }

   public boolean isPushedByWater() {
      return super.isPushedByWater();
   }

   @Override
   public boolean isPotionApplicable(PotionEffect potioneffectIn) {
      return super.isPotionApplicable(potioneffectIn);
   }

   @Override
   public void onKillEntity(EntityLivingBase entityLivingIn) {
      super.onKillEntity(entityLivingIn);
      this.particleStatus((byte)5);
   }

   public float getEyeHeight() {
      return this.height;
   }

   public boolean getBurrowed() {
      return (Boolean)this.dataManager.get(UP);
   }

   public void setBurrowed(boolean in) {
      this.dataManager.set(UP, in);
   }

   public static void registerFixesBano(DataFixer fixer) {
      EntityLiving.registerFixesMob(fixer, EntityWymo.class);
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE : SRPSounds.MOBSILENCE;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.rand.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE : SRPSounds.MOBSILENCE;
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.MOBSILENCE;
   }

   @SideOnly(Side.CLIENT)
   public float getBurrowTimer() {
      return this.buried;
   }

   @SideOnly(Side.CLIENT)
   public boolean getOpen() {
      return this.open;
   }

   @SideOnly(Side.CLIENT)
   public float getAttackTimer() {
      return this.attackTimer;
   }
}
