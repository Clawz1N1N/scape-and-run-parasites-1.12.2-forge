package com.dhanantry.scapeandrunparasites.entity.monster.infected.head;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAISkill;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

public class EntityInfEndermanHead extends EntityPInfected {
   private static final DataParameter<Boolean> SCREAMING = EntityDataManager.createKey(EntityInfEndermanHead.class, DataSerializers.BOOLEAN);
   private static final UUID ATTACKING_SPEED_BOOST_ID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
   private static final AttributeModifier ATTACKING_SPEED_BOOST = new AttributeModifier(ATTACKING_SPEED_BOOST_ID, "Attacking speed boost", 0.15F, 0)
      .setSaved(false);
   private int lastCreepySound;
   private int targetChangeTime;
   private double targetX;
   private double targetY;
   private double targetZ;
   private int ally;
   private EntityParasiteBase toTele;

   public EntityInfEndermanHead(World worldIn) {
      super(worldIn);
      this.setSize(0.7F, 0.9F);
      this.killcount = -10.0;
   }

   @Override
   public int getParasiteIDRegister() {
      return 69;
   }

   @Override
   public int canSpawnByIDData() {
      return SRPConfigMobs.infendermanCanSpawnAssimilatedNat;
   }

   protected void initEntityAI() {
      this.tasks.addTask(0, new EntityAISkill(this, 40, 100, 3, true, 14));
      this.setskillLeapValues(0.7F, 1.5, 0);
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false, new Class[0]));
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.tasks.addTask(3, new EntityAIAttackMeleeStatus(this, 1.3, false, -1.0));
      this.targetTasks.addTask(5, new EntityAINearestAttackableTarget(this, EntityInhooM.class, true));
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(SRPAttributes.INFENDERMAN_HEADHEALTH);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.4);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.INFENDERMAN_HEADDAMAGE);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0);
   }

   @Override
   public void setAttackTarget(@Nullable EntityLivingBase entitylivingbaseIn) {
      super.setAttackTarget(entitylivingbaseIn);
      IAttributeInstance iattributeinstance = this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
      if (entitylivingbaseIn == null) {
         this.targetChangeTime = 0;
         this.dataManager.set(SCREAMING, false);
         iattributeinstance.removeModifier(ATTACKING_SPEED_BOOST);
      } else {
         this.targetChangeTime = this.ticksExisted;
         this.dataManager.set(SCREAMING, true);
         if (!iattributeinstance.hasModifier(ATTACKING_SPEED_BOOST)) {
            iattributeinstance.applyModifier(ATTACKING_SPEED_BOOST);
         }
      }
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(SCREAMING, false);
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (this.world.isRemote) {
         for (int i = 0; i < 2; i++) {
            this.world
               .spawnParticle(
                  EnumParticleTypes.PORTAL,
                  this.posX + (this.rand.nextDouble() - 0.5) * (double)this.width,
                  this.posY + this.rand.nextDouble() * (double)this.height - 0.25,
                  this.posZ + (this.rand.nextDouble() - 0.5) * (double)this.width,
                  (this.rand.nextDouble() - 0.5) * 2.0,
                  -this.rand.nextDouble(),
                  (this.rand.nextDouble() - 0.5) * 2.0,
                  new int[0]
               );
         }
      } else if (this.getAttackTarget() != null
         && this.ticksExisted % 20 == 0
         && this.getDistanceSq(this.getAttackTarget()) > 4.0
         && this.rand.nextInt(SRPConfigMobs.infendermantelefreq * 2) == 0
         && !this.teleportAllies()) {
         this.teleportRandomly();
      }

      if (this.ally > 0 && !this.world.isRemote) {
         this.ally++;
         this.teleportAlly();
      }

      this.isJumping = false;
   }

   protected boolean teleportAllies() {
      if (this.ally <= 0 && SRPConfigMobs.infendermanteleally) {
         EntityLivingBase target = this.getAttackTarget();
         if (target == null) {
            return false;
         } else {
            AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                  this.posX, this.posY, this.posZ, this.posX + 1.0, this.posY + 1.0, this.posZ + 1.0
               )
               .grow(64.0);
            List<EntityParasiteBase> moblist = this.world.getEntitiesWithinAABB(EntityParasiteBase.class, axisalignedbb);

            for (EntityParasiteBase mob : moblist) {
               if (mob instanceof EntityMudo && mob.getAttackTarget() == null && this.teleportToEntity(mob, 1.0)) {
                  this.setCoordTarget(target.posX, target.posY, target.posZ);
                  this.toTele = mob;
                  this.setWorkTask(false);
                  this.ally = 1;
                  return true;
               }
            }

            for (EntityParasiteBase mobx : moblist) {
               if (mobx instanceof EntityPInfected
                  && !(mobx.width > 0.7F)
                  && !(mobx.height > 0.9F)
                  && mobx != this
                  && mobx.getAttackTarget() == null
                  && mobx.getParasiteType() <= 15
                  && (!(mobx instanceof EntityCanMelt) || !((EntityCanMelt)mobx).isMelting())
                  && this.teleportToEntity(mobx, 1.0)) {
                  this.setCoordTarget(target.posX, target.posY, target.posZ);
                  this.toTele = mobx;
                  this.setWorkTask(false);
                  this.ally = 1;
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private void teleportAlly() {
      if (this.ally >= 8) {
         if (this.toTele != null) {
            if (!this.toTele.isEntityAlive()) {
               this.toTele = null;
               this.ally = 0;
               this.setWorkTask(true);
               boolean flag2 = false;

               for (int lag2 = 10; !flag2 && lag2 > 0; lag2--) {
                  flag2 = this.teleportToPos(this.targetX, this.targetY, this.targetZ, 8.0);
               }

               return;
            }

            boolean flag1 = false;

            for (int lag1 = 10; !flag1 && lag1 > 0; lag1--) {
               flag1 = this.teleportToPos(this.targetX, this.targetY, this.targetZ, 8.0);
               if (flag1) {
                  break;
               }
            }

            if (flag1) {
               boolean flag2 = false;
               int lag2 = 12;
               this.toTele.copyLocationAndAnglesFrom(this);
               if (this.toTele.getParasiteIDRegister() != 59 && this.toTele.getParasiteIDRegister() != 69) {
                  this.toTele.attackEntityFrom(DamageSource.FALL, SRPConfigMobs.infendermanTeleDamage);
               }

               if (this.isBurning() && this.rand.nextBoolean()) {
                  this.toTele.setFire(8);
               }

               this.world
                  .playSound(
                     (EntityPlayer)null,
                     this.toTele.prevPosX,
                     this.toTele.prevPosY,
                     this.toTele.prevPosZ,
                     SRPSounds.INFECTEDENDERMAN_PORTAL,
                     this.getSoundCategory(),
                     1.0F,
                     1.0F
                  );
               flag2 = true;
               if (flag2) {
                  EntityLivingBase target = this.getAttackTarget();
                  if (target != null && target.isEntityAlive()) {
                     this.toTele.setAttackTarget(target);
                  }
               }
            }
         } else {
            boolean flag2x = false;

            for (int lag2x = 10; !flag2x && lag2x > 0; lag2x--) {
               flag2x = this.teleportToPos(this.targetX, this.targetY, this.targetZ, 8.0);
            }
         }

         this.setWorkTask(true);
         this.ally = 0;
         this.toTele = null;
      }
   }

   protected boolean teleportRandomly() {
      double d0 = this.posX + (this.rand.nextDouble() - 0.5) * 64.0;
      double d1 = this.posY + (double)(this.rand.nextInt(64) - 32);
      double d2 = this.posZ + (this.rand.nextDouble() - 0.5) * 64.0;
      return this.teleportTo(d0, d1, d2);
   }

   protected boolean teleportToEntity(Entity in, double dis) {
      double d1 = in.posX + (this.rand.nextDouble() - 0.5) * dis;
      double d2 = in.posY + (double)(this.rand.nextInt(16) - 8) * dis;
      double d3 = in.posZ + (this.rand.nextDouble() - 0.5) * dis;
      return this.teleportTo(d1, d2, d3);
   }

   protected boolean teleportToPos(double x, double y, double z, double dis) {
      double d1 = x + (this.rand.nextDouble() - 0.5) * dis;
      double d2 = y + (double)(this.rand.nextInt(16) - 8) * dis;
      double d3 = z + (this.rand.nextDouble() - 0.5) * dis;
      return this.teleportTo(d1, d2, d3);
   }

   protected boolean teleportEntityTo(EntityParasiteBase in, double x, double y, double z, double dis) {
      double d1 = x + (this.rand.nextDouble() - 0.5) * dis;
      double d2 = y + (double)(this.rand.nextInt(16) - 8) * dis;
      double d3 = z + (this.rand.nextDouble() - 0.5) * dis;
      return this.teleportTo(in, d1, d2, d3);
   }

   private boolean teleportTo(double x, double y, double z) {
      EnderTeleportEvent event = new EnderTeleportEvent(this, x, y, z, 0.0F);
      if (MinecraftForge.EVENT_BUS.post(event)) {
         return false;
      } else {
         boolean flag = this.attemptTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ());
         if (flag) {
            this.world
               .playSound(
                  (EntityPlayer)null,
                  this.prevPosX,
                  this.prevPosY,
                  this.prevPosZ,
                  SRPSounds.INFECTEDENDERMAN_PORTAL,
                  this.getSoundCategory(),
                  1.0F,
                  1.0F
               );
            this.playSound(SRPSounds.INFECTEDENDERMAN_PORTAL, 1.0F, 1.0F);
         }

         return flag;
      }
   }

   public boolean attemptTeleport(double x, double y, double z) {
      double d0 = this.posX;
      double d1 = this.posY;
      double d2 = this.posZ;
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      boolean flag = false;
      BlockPos blockpos = new BlockPos(this);
      World world = this.world;
      Random random = this.getRNG();
      if (world.isBlockLoaded(blockpos)) {
         boolean flag1 = false;

         while (!flag1 && blockpos.getY() > 0) {
            BlockPos blockpos1 = blockpos.down();
            IBlockState iblockstate = world.getBlockState(blockpos1);
            if (!iblockstate.getMaterial().blocksMovement() && !(iblockstate.getBlock() instanceof BlockLiquid)) {
               this.posY--;
               blockpos = blockpos1;
            } else {
               flag1 = true;
            }
         }

         if (flag1) {
            this.setPositionAndUpdate(this.posX, this.posY, this.posZ);
            if (world.getCollisionBoxes(this, this.getEntityBoundingBox()).isEmpty() && !world.containsAnyLiquid(this.getEntityBoundingBox())) {
               flag = true;
            }
         }
      }

      if (!flag) {
         this.setPositionAndUpdate(d0, d1, d2);
         return false;
      } else {
         int i = 128;

         for (int j = 0; j < 128; j++) {
            double d6 = (double)j / 127.0;
            float f = (random.nextFloat() - 0.5F) * 0.2F;
            float f1 = (random.nextFloat() - 0.5F) * 0.2F;
            float f2 = (random.nextFloat() - 0.5F) * 0.2F;
            double d3 = d0 + (this.posX - d0) * d6 + (random.nextDouble() - 0.5) * (double)this.width * 2.0;
            double d4 = d1 + (this.posY - d1) * d6 + random.nextDouble() * (double)this.height;
            double d5 = d2 + (this.posZ - d2) * d6 + (random.nextDouble() - 0.5) * (double)this.width * 2.0;
            world.spawnParticle(EnumParticleTypes.PORTAL, d3, d4, d5, (double)f, (double)f1, (double)f2, new int[0]);
         }

         if (this instanceof EntityCreature) {
            this.getNavigator().clearPath();
         }

         return true;
      }
   }

   private boolean teleportTo(EntityParasiteBase in, double x, double y, double z) {
      EnderTeleportEvent event = new EnderTeleportEvent(this, x, y, z, 0.0F);
      if (MinecraftForge.EVENT_BUS.post(event)) {
         return false;
      } else {
         boolean flag = in.attemptTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ());
         if (flag) {
            in.world
               .playSound(
                  (EntityPlayer)null, in.prevPosX, in.prevPosY, in.prevPosZ, SoundEvents.ENTITY_ENDERMEN_TELEPORT, in.getSoundCategory(), 1.0F, 1.0F
               );
            in.playSound(SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.0F, 1.0F);
         }

         return flag;
      }
   }

   private void setCoordTarget(double x, double y, double z) {
      this.targetX = x;
      this.targetY = y;
      this.targetZ = z;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable(source)) {
         return false;
      } else if (source instanceof EntityDamageSourceIndirect) {
         for (int i = 0; i < 64; i++) {
            if (this.teleportRandomly()) {
               return true;
            }
         }

         return false;
      } else {
         boolean flag = super.attackEntityFrom(source, amount);
         if (source.isUnblockable() && this.rand.nextInt(SRPConfigMobs.infendermantelefreq * 2) == 0 && !this.teleportAllies()) {
            this.teleportRandomly();
         }

         return flag;
      }
   }

   @Override
   public boolean attackEntityAsMob(Entity entityIn) {
      if (entityIn instanceof EntityInhooM && entityIn.isEntityAlive() && this.isEntityAlive()) {
         ParasiteEventEntity.spawnNext(this, new EntityInfEnderman(this.world), true, false);
         ((EntityParasiteBase)entityIn).particleStatus((byte)7);
         entityIn.setDead();
         return true;
      } else {
         boolean flag = super.attackEntityAsMob(entityIn);
         if (flag) {
            if (this.rand.nextDouble() < (double)SRPConfig.infectedBleedingChance && entityIn instanceof EntityLivingBase) {
               SRPPotions.applyStackPotion(SRPPotions.BLEED_E, (EntityLivingBase)entityIn, 100, 0);
            }

            if (this.rand.nextInt(SRPConfigMobs.infendermantelefreq * 2) == 0 && !this.teleportAllies()) {
               this.teleportRandomly();
            }
         }

         return flag;
      }
   }

   public void setInWeb() {
   }

   public float getEyeHeight() {
      return 0.8F;
   }

   @Override
   public boolean canAttackClass(Class<? extends EntityLivingBase> cls) {
      if (cls != EntityPlayer.class && cls != EntityPlayerMP.class) {
         String name = null;

         try {
            name = EntityList.getKey(cls).toString();
         } catch (Exception var4) {
            return true;
         }

         if (name == null) {
            return true;
         } else {
            return name.contains("srparasites") && cls != EntityInhooM.class
               ? false
               : !SRPConfig.mobAttackingFull || !ParasiteEventEntity.checkName(name, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
         }
      } else {
         return true;
      }
   }

   public boolean isScreaming() {
      return (Boolean)this.dataManager.get(SCREAMING);
   }

   public static void registerFixesInfSheepHead(DataFixer fixer) {
      EntityLiving.registerFixesMob(fixer, EntityInfEndermanHead.class);
   }

   public void fall(float distance, float damageMultiplier) {
      super.fall(distance, damageMultiplier * 0.3F);
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(this.getStepSound(), this.getSoundVolume(), this.getSoundPitch());
   }

   protected SoundEvent getStepSound() {
      return SRPSounds.SMALL_STEPS;
   }
}
