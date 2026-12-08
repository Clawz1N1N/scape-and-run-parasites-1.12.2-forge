package com.dhanantry.scapeandrunparasites.entity;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.EntityBiomass;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityRof;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

public class EntityParasiticScent extends Entity {
   private byte scentState;
   private int lifeTicks = 200;
   private int currentL;
   private int dangerToUs;
   private byte active;
   private int delay;
   private int timerTick;
   private byte scentLevel;
   private byte scentReaction;
   private int minwave;
   private int maxwave;
   private int minmob;
   private int maxmob;
   private boolean followTargetScent = false;
   private boolean dieAfterKilling;
   private boolean hasCheckedForOthers;
   private byte loopLife = 103;
   private byte failing;
   private EntityLivingBase targetScent;

   public EntityParasiticScent(World worldIn) {
      super(worldIn);
   }

   public EntityParasiticScent(World worldIn, int status) {
      this(worldIn);
      this.scentState = (byte)status;
   }

   public EntityParasiticScent(World worldIn, int status, EntityLivingBase tar) {
      this(worldIn, status);
      this.setTargetToKill(tar, false);
   }

   protected void entityInit() {
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.world.isRemote) {
         if (!this.hasCheckedForOthers) {
            if (!this.checkIfScentAlone(this)) {
               this.setDead();
               return;
            }

            this.hasCheckedForOthers = true;
         }

         if (SRPConfigSystems.deleteifnoCC
            && SRPSaveData.get(this.world).getEvolutionPhase(this.world.provider.getDimension()) < SRPConfigSystems.evolutionOneMind) {
            this.setDead();
         } else {
            this.currentL++;
            if (this.currentL <= this.lifeTicks && this.world.getDifficulty() != EnumDifficulty.PEACEFUL && this.loopLife >= 0) {
               if (this.getTargetToKill() == null) {
                  if (this.scentState > 1) {
                     this.scentState = 1;
                     return;
                  }
               } else if (this.getTargetToKill().getDistanceSq(this) > 4096.0) {
                  if (this.dieAfterKilling) {
                     this.setDead();
                     return;
                  }

                  this.setTargetToKill(null, false);
                  this.scentState = 1;
                  return;
               }

               if (this.delay > 0) {
                  this.delay--;
               } else {
                  this.scentFollower();
                  if (this.getTargetToKill() instanceof EntityPlayer) {
                     EntityPlayer pa = (EntityPlayer)this.getTargetToKill();
                     if (pa.isSpectator() || pa.isCreative()) {
                        this.setTargetToKill(null, false);
                        return;
                     }
                  }

                  switch (this.scentState) {
                     case 0:
                        if (this.rand.nextInt(3) == 0) {
                           this.scentObserver();
                        }

                        this.scentListener();
                        break;
                     case 1:
                        this.scentObserver();
                        this.scentListener();
                     case 2:
                     case 3:
                     default:
                        break;
                     case 4:
                        this.scentTactical();
                        break;
                     case 5:
                        this.scentAttacker();
                        break;
                     case 6:
                        this.scentBuilder();
                  }
               }
            } else {
               this.setDead();
            }
         }
      }
   }

   private void scentListener() {
      if (this.active >= this.scentReaction && this.getTargetToKill() != null) {
         this.scentState = 4;
         this.active = 2;
         this.warnPlayers("Scent is active");
         this.lifeTicks = 20 * SRPConfigSystems.scentLifeTactical;
         this.currentL = 0;
      }
   }

   private void scentObserver() {
      if (this.ticksExisted % 20 == 0) {
         if (!this.followTargetScent) {
            if (this.getTargetToKill() != null) {
               this.active++;
               AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                     this.posX, this.posY, this.posZ, this.posX + 1.0, this.posY + 1.0, this.posZ + 1.0
                  )
                  .grow(80.0);

               for (EntityParasiteBase mob : this.world.getEntitiesWithinAABB(EntityParasiteBase.class, axisalignedbb)) {
                  if (mob.isEntityAlive()) {
                     if (mob.getAttackTarget() == null) {
                        double ra = mob.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getAttributeValue();
                        if (mob.getDistanceSq(this.getTargetToKill()) < ra * ra) {
                           mob.setAttackTarget(this.getTargetToKill());
                        }
                     } else if (!mob.getAttackTarget().isEntityAlive()) {
                        double ra = mob.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getAttributeValue();
                        if (mob.getDistanceSq(this.getTargetToKill()) < ra * ra) {
                           mob.setAttackTarget(this.getTargetToKill());
                        }
                     }
                  }
               }
            } else if (this.dieAfterKilling) {
               this.setDead();
            } else {
               AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                     this.posX, this.posY, this.posZ, this.posX + 1.0, this.posY + 1.0, this.posZ + 1.0
                  )
                  .grow(80.0);
               List<EntityLivingBase> moblist = this.world.getEntitiesWithinAABB(EntityParasiteBase.class, axisalignedbb);
               int parasites = moblist.size();
               moblist = this.world.getEntitiesWithinAABB(EntityLivingBase.class, axisalignedbb);
               if (parasites < moblist.size()) {
                  EntityLivingBase target = null;
                  double dis = 40000.0;

                  for (EntityLivingBase mobx : moblist) {
                     if (!(mobx instanceof EntityParasiteBase) && !(mobx instanceof EntityWaterMob) && !(mobx instanceof EntityCreeper)) {
                        double atm = mobx.getDistanceSq(this);
                        if (!(atm > 4096.0) && this.checkAttri(mobx)) {
                           if (mobx instanceof EntityPlayer) {
                              EntityPlayer qqq = (EntityPlayer)mobx;
                              if (qqq.isCreative() || qqq.isSpectator()) {
                                 continue;
                              }
                           }

                           if (atm < dis) {
                              dis = atm;
                              target = mobx;
                           }
                        }
                     }
                  }

                  this.setTargetToKill(target, false);
               } else {
                  this.currentL += 100;
               }
            }
         }
      }
   }

   private void scentTactical() {
      if (this.active >= SRPConfigSystems.scentSpawnWaves) {
         this.scentState = 5;
         this.active = (byte)(this.active - 5);
      } else {
         if (this.getTargetToKill() != null) {
            this.active++;
         } else {
            if (this.ticksExisted % 80 == 0) {
               this.active--;
               if (this.active <= 0) {
                  this.lifeTicks = 20 * SRPConfigSystems.scentLifeObserver;
                  this.currentL = 0;
                  this.scentState = 1;
                  return;
               }
            }

            if (this.dieAfterKilling) {
               this.setDead();
            }
         }
      }
   }

   private void scentAttacker() {
      if (this.checkNearby() <= 6) {
         this.scentState = 6;
      } else {
         this.delay = 100;
         this.lifeTicks += 100;
         this.scentState = 4;
      }
   }

   private void scentBuilder() {
      this.world
         .playSound(null, this.posX, this.posY, this.posZ, SRPSounds.SCENTWAVE, this.getSoundCategory(), 10.0F, 1.0F);
      this.world
         .playSound(
            null,
            this.getTargetToKill().posX,
            this.getTargetToKill().posY,
            this.getTargetToKill().posZ,
            SRPSounds.SCENTWAVE,
            this.getTargetToKill().getSoundCategory(),
            10.0F,
            1.0F
         );
      this.loopLife--;
      int a = 0;
      int limit = 0;
      int horde = this.maxMinInt(this.minwave, this.maxwave);

      while (limit < 10) {
         a += this.placeWaves(SRPConfigSystems.scentMiniDis, SRPConfigSystems.scentMaxDis);
         limit++;
         if (a >= horde) {
            this.delay = 100 + a * 20;
            this.lifeTicks = 20 * SRPConfigSystems.scentLifeTactical;
            this.currentL = 0;
            this.scentState = 4;
            return;
         }
      }

      this.delay = 200;
      if (a <= 0) {
         this.delay = 100;
      }
   }

   private void scentFollower() {
      if (this.followTargetScent) {
         if (this.getTargetToKill() == null) {
            if (this.dieAfterKilling) {
               this.setDead();
               return;
            }

            this.setTargetToKill(null, false);
            this.followTargetScent = false;
            return;
         }

         if (this.getTargetToKill().getDistanceSq(this) > 144.0 && this.getTargetToKill().isPotionActive(SRPPotions.PREY_E)) {
            this.copyLocationAndAnglesFrom(this.getTargetToKill());
         }
      }
   }

   public boolean getCanFollow() {
      return this.followTargetScent;
   }

   public void setCanFollow(boolean in) {
      this.followTargetScent = in;
   }

   public boolean getDieToE() {
      return this.dieAfterKilling;
   }

   public void setDieToE(boolean in) {
      this.dieAfterKilling = in;
   }

   public void setScentState(int in) {
      this.scentState = (byte)in;
   }

   public byte getScentState() {
      return this.scentState;
   }

   public void setScentLife(int in) {
      this.lifeTicks = in;
   }

   public int getScentLife() {
      return this.lifeTicks;
   }

   public boolean setTargetToKill(EntityLivingBase in, boolean checkATT) {
      if (this.followTargetScent) {
         return false;
      } else if (in == null) {
         return false;
      } else if (!in.isEntityAlive()) {
         return false;
      } else if (checkATT) {
         if (this.checkAttri(in)) {
            this.targetScent = in;
            return true;
         } else {
            return false;
         }
      } else {
         this.targetScent = in;
         return true;
      }
   }

   private boolean checkAttri(EntityLivingBase in) {
      if (in == null) {
         return false;
      } else {
         int cond = 0;
         if (in.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH) != null
            && in.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getAttributeValue() >= SRPConfigSystems.minAttriHealth) {
            cond++;
         }

         if (in.getEntityAttribute(SharedMonsterAttributes.ARMOR) != null
            && in.getEntityAttribute(SharedMonsterAttributes.ARMOR).getAttributeValue() >= SRPConfigSystems.minAttriArmor) {
            cond++;
         }

         if (in.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE) != null
            && in.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue() >= SRPConfigSystems.minAttriDamage) {
            cond++;
         }

         return cond >= SRPConfigSystems.minAttriFailCount || cond == 0;
      }
   }

   public EntityLivingBase getTargetToKill() {
      if (this.targetScent == null) {
         return null;
      } else if (!this.targetScent.isEntityAlive()) {
         if (this.dieAfterKilling) {
            this.setDead();
            return null;
         } else {
            this.targetScent = null;
            return null;
         }
      } else {
         return this.targetScent;
      }
   }

   public void increaseDanger(int in, boolean plus) {
      if (plus) {
         this.dangerToUs += in;
      } else {
         this.dangerToUs = in;
      }

      this.updateScentOLevel();
   }

   private void updateScentOLevel() {
      if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsEight) {
         this.scentLevel = 8;
         this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveEight;
         this.minmob = SRPConfigSystems.scentWaveMinMobWaveEight;
         this.maxwave = SRPConfigSystems.scentWaveMaximumEight;
         this.minwave = SRPConfigSystems.scentWaveMinimumEight;
      } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsSeven) {
         this.scentLevel = 7;
         this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveSeven;
         this.minmob = SRPConfigSystems.scentWaveMinMobWaveSeven;
         this.maxwave = SRPConfigSystems.scentWaveMaximumSeven;
         this.minwave = SRPConfigSystems.scentWaveMinimumSeven;
      } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsSix) {
         this.scentLevel = 6;
         this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveSix;
         this.minmob = SRPConfigSystems.scentWaveMinMobWaveSix;
         this.maxwave = SRPConfigSystems.scentWaveMaximumSix;
         this.minwave = SRPConfigSystems.scentWaveMinimumSix;
      } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsFive) {
         this.scentLevel = 5;
         this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveFive;
         this.minmob = SRPConfigSystems.scentWaveMinMobWaveFive;
         this.maxwave = SRPConfigSystems.scentWaveMaximumFive;
         this.minwave = SRPConfigSystems.scentWaveMinimumFive;
      } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsFour) {
         this.scentLevel = 4;
         this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveFour;
         this.minmob = SRPConfigSystems.scentWaveMinMobWaveFour;
         this.maxwave = SRPConfigSystems.scentWaveMaximumFour;
         this.minwave = SRPConfigSystems.scentWaveMinimumFour;
      } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsThree) {
         this.scentLevel = 3;
         this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveThree;
         this.minmob = SRPConfigSystems.scentWaveMinMobWaveThree;
         this.maxwave = SRPConfigSystems.scentWaveMaximumThree;
         this.minwave = SRPConfigSystems.scentWaveMinimumThree;
      } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsTwo) {
         this.scentLevel = 2;
         this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveTwo;
         this.minmob = SRPConfigSystems.scentWaveMinMobWaveTwo;
         this.maxwave = SRPConfigSystems.scentWaveMaximumTwo;
         this.minwave = SRPConfigSystems.scentWaveMinimumTwo;
      } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsOne) {
         this.scentLevel = 1;
         this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveOne;
         this.minmob = SRPConfigSystems.scentWaveMinMobWaveOne;
         this.maxwave = SRPConfigSystems.scentWaveMaximumOne;
         this.minwave = SRPConfigSystems.scentWaveMinimumOne;
      } else {
         this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveZero;
         this.minmob = SRPConfigSystems.scentWaveMinMobWaveZero;
         this.maxwave = SRPConfigSystems.scentWaveMaximumZero;
         this.minwave = SRPConfigSystems.scentWaveMinimumZero;
      }
   }

   public int getDanger() {
      return this.dangerToUs;
   }

   public void increaseActivity(int in, boolean plus) {
      if (in <= 100) {
         if (plus) {
            this.active += (byte)in;
         } else {
            this.active = (byte)in;
         }
      }
   }

   private int checkNearby() {
      int i = 0;
      AxisAlignedBB axisalignedbb = new AxisAlignedBB(
            this.posX, this.posY, this.posZ, this.posX + 1.0, this.posY + 1.0, this.posZ + 1.0
         )
         .grow(80.0);

      for (EntityParasiteBase mob : this.world.getEntitiesWithinAABB(EntityParasiteBase.class, axisalignedbb)) {
         if (mob.motionX != 0.0
            && mob.motionY != 0.0
            && mob.motionZ != 0.0
            && mob.getAttackTarget() == null
            && mob.isEntityAlive()
            && this.world.getLightFor(EnumSkyBlock.BLOCK, this.getPosition()) < 5
            && !(mob instanceof EntityPStationary)
            && !(mob instanceof EntityBiomass)
            && mob.hurtTime <= 0
            && this.moveMobToLoc(mob)) {
            mob.setAttackTarget(this.getTargetToKill());
            i++;
         }
      }

      List<Entity> serverList = this.world.loadedEntityList;
      int count = 0;

      for (Entity entity : serverList) {
         if (entity instanceof EntityParasiteBase) {
            count++;
         }
      }

      int players = this.world.playerEntities.size();
      players *= SRPConfig.worldMobCapPlusPlayer;
      return count > SRPConfig.worldMobCap + players ? 20 : i;
   }

   private boolean moveMobToLoc(EntityParasiteBase in) {
      int minDist = SRPConfigSystems.scentMiniDis;
      int maxDist = SRPConfigSystems.scentMaxDis;
      int loop = 0;
      if (loop < 7) {
         loop++;
         int range = maxDist * 2;
         int tryX = (int)Math.floor(this.getTargetToKill().posX - (double)range / 2.0 + (double)this.rand.nextInt(range));
         int tryY = (int)this.getTargetToKill().posY;
         int tryZ = (int)Math.floor(this.getTargetToKill().posZ - (double)range / 2.0 + (double)this.rand.nextInt(range));
         BlockPos poss = new BlockPos(tryX, tryY, tryZ);
         poss = ParasiteEventEntity.getFloor(this.world, poss, 10);
         if (poss == null) {
            return false;
         } else if (this.world.getLightFor(EnumSkyBlock.BLOCK, poss) > 4) {
            return false;
         } else {
            AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                  (double)tryX, (double)tryY, (double)tryZ, (double)(tryX + 1), (double)(tryY + 1), (double)(tryZ + 1)
               )
               .grow((double)minDist, 5.0, (double)minDist);

            for (EntityLivingBase mob : this.world.getEntitiesWithinAABB(EntityLivingBase.class, axisalignedbb)) {
               if (!(mob instanceof EntityParasiteBase)) {
                  return false;
               }
            }

            if (!(this.getDistance((double)poss.getX(), (double)poss.getY(), (double)poss.getZ()) < (double)minDist)
               && !(this.getDistance((double)poss.getX(), (double)poss.getY(), (double)poss.getZ()) > (double)maxDist)) {
               in.setPosition((double)poss.getX() + 0.5, (double)poss.getY(), (double)poss.getZ() + 0.5);
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public int placeWaves(int minDist, int maxDist) {
      if (this.getTargetToKill() == null) {
         return 0;
      } else if (!SRPConfigSystems.useScent) {
         this.setDead();
         return 0;
      } else {
         int range = maxDist * 2;
         int tryX = (int)Math.floor(this.getTargetToKill().posX - (double)range / 2.0 + (double)this.rand.nextInt(range));
         int tryY = (int)this.getTargetToKill().posY;
         int tryZ = (int)Math.floor(this.getTargetToKill().posZ - (double)range / 2.0 + (double)this.rand.nextInt(range));
         BlockPos poss = new BlockPos(tryX, tryY, tryZ);
         poss = ParasiteEventEntity.getFloor(this.world, poss, 10);
         if (poss == null) {
            return 0;
         } else if (!(this.getDistance((double)poss.getX(), (double)poss.getY(), (double)poss.getZ()) < (double)minDist)
            && !(
               this.getDistance((double)poss.getX(), (double)poss.getY(), (double)poss.getZ())
                  > (double)SRPConfigSystems.oneMinRangeCap
            )) {
            AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                  (double)poss.getX(),
                  (double)poss.getY(),
                  (double)poss.getZ(),
                  (double)(poss.getX() + 1),
                  (double)(poss.getY() + 1),
                  (double)(poss.getZ() + 1)
               )
               .grow((double)maxDist, 16.0, (double)maxDist);
            List<EntityLivingBase> moblist = this.world.getEntitiesWithinAABB(EntityLivingBase.class, axisalignedbb);
            int living = moblist.size();
            moblist = this.world.getEntitiesWithinAABB(EntityParasiteBase.class, axisalignedbb);
            List<Entity> serverList = this.world.loadedEntityList;
            int count = 0;

            for (Entity entity : serverList) {
               if (entity instanceof EntityParasiteBase) {
                  count++;
               }
            }

            int players = this.world.playerEntities.size();
            players *= SRPConfig.worldMobCapPlusPlayer;
            if (count > SRPConfig.worldMobCap + players) {
               return 0;
            } else if (living == moblist.size()) {
               return 0;
            } else {
               axisalignedbb = new AxisAlignedBB(
                     (double)poss.getX(),
                     (double)poss.getY(),
                     (double)poss.getZ(),
                     (double)(poss.getX() + 1),
                     (double)(poss.getY() + 1),
                     (double)(poss.getZ() + 1)
                  )
                  .grow((double)minDist, 5.0, (double)minDist);
               moblist = this.world.getEntitiesWithinAABB(EntityLivingBase.class, axisalignedbb);
               this.updateScentOLevel();
               EntityRof samuel = new EntityRof(this.world);
               samuel.setPosition((double)poss.getX() + 0.5, (double)poss.getY(), (double)poss.getZ() + 0.5);
               if (!samuel.world.getCollisionBoxes(samuel, samuel.getEntityBoundingBox().expand(1.0, 7.0, 1.0)).isEmpty()) {
                  samuel.setDead();
                  System.out.println("hitbox skill issue");
                  return 0;
               } else {
                  samuel.dangerArea = this.getareaValue();
                  samuel.maxmob = this.maxmob;
                  samuel.minmob = this.minmob;
                  samuel.setPeek(true);
                  samuel.setBuried();
                  samuel.setAttackTarget(this.getTargetToKill());
                  this.world.spawnEntity(samuel);
                  this.world.setEntityState(samuel, (byte)50);
                  samuel.targetScent = this.getTargetToKill();
                  return 1;
               }
            }
         } else {
            return 0;
         }
      }
   }

   private byte getareaValue() {
      byte i = this.scentLevel;
      AxisAlignedBB axisalignedbb = new AxisAlignedBB(
            this.posX, this.posY, this.posZ, this.posX + 1.0, this.posY + 1.0, this.posZ + 1.0
         )
         .grow(80.0);

      for (EntityParasiticScent mob : this.world.getEntitiesWithinAABB(EntityParasiticScent.class, axisalignedbb)) {
         if (mob.getScentLevel() > i) {
            i = mob.getScentLevel();
         }
      }

      return i;
   }

   public void setScentReaction(byte in, boolean override) {
      if (override) {
         this.scentReaction = in;
      } else if (in > this.scentReaction) {
         this.scentReaction = in;
      }
   }

   public byte getScentLevel() {
      return this.scentLevel;
   }

   public void setScentLevel(int in) {
      this.scentLevel = (byte)in;
   }

   public void warnPlayers(String in) {
      AxisAlignedBB axisalignedbb = new AxisAlignedBB(
            this.posX, this.posY, this.posZ, this.posX + 1.0, this.posY + 1.0, this.posZ + 1.0
         )
         .grow(80.0);

      for (EntityPlayer mob : this.world.getEntitiesWithinAABB(EntityPlayer.class, axisalignedbb)) {
         mob.sendStatusMessage(new TextComponentString(in), true);
      }
   }

   private int maxMinInt(int min, int max) {
      int atm = max - min + 1;
      return this.rand.nextInt(atm) + min;
   }

   public boolean checkIfScentAlone(EntityParasiticScent scent) {
      List<BlockPos> scentsLoadedPositions = new ArrayList<>();

      for (Entity entity : this.world.loadedEntityList) {
         if (entity instanceof EntityParasiticScent && entity != scent) {
            scentsLoadedPositions.add(entity.getPosition());
         }
      }

      for (BlockPos s : scentsLoadedPositions) {
         if (scent.getDistance((double)s.getX(), (double)s.getY(), (double)s.getZ()) <= (double)SRPConfigSystems.scentSpacing) {
            return false;
         }
      }

      return true;
   }

   public void applyEntityCollision(Entity entityIn) {
      super.applyEntityCollision(entityIn);
   }

   public void onCollideWithPlayer(EntityPlayer entityIn) {
      if (this.ticksExisted % 20 == 0 && !entityIn.world.isRemote) {
         System.out
            .println(
               "\n id "
                  + this.getEntityId()
                  + "\n scent state "
                  + this.scentState
                  + "\n active "
                  + this.active
                  + "\n danger "
                  + this.dangerToUs
                  + "\n delay "
                  + this.delay
                  + "\n total life "
                  + this.lifeTicks
                  + "\n current life "
                  + this.currentL
                  + "\n targetScent is null "
                  + (this.getTargetToKill() == null)
                  + "\n level "
                  + this.scentLevel
                  + "\n targetScent name "
                  + (this.getTargetToKill() != null ? this.getTargetToKill().getClass().toString() : " b ")
                  + "\n min max mob "
                  + this.minmob
                  + " "
                  + this.maxmob
                  + "\n loop "
                  + this.loopLife
                  + "\n fail "
                  + this.failing
            );
      }

      super.onCollideWithPlayer(entityIn);
   }

   protected void readEntityFromNBT(NBTTagCompound compound) {
      if (compound.hasKey("parasitescenttype", 99)) {
         this.scentState = compound.getByte("parasitescenttype");
      }

      if (compound.hasKey("parasitescentactive", 99)) {
         this.active = compound.getByte("parasitescentactive");
      }

      if (compound.hasKey("parasitescentlevel", 99)) {
         this.scentLevel = compound.getByte("parasitescentlevel");
      }

      if (compound.hasKey("parasitelifespan", 99)) {
         this.lifeTicks = compound.getInteger("parasitelifespan");
      }

      if (compound.hasKey("parasitelifecurrent", 99)) {
         this.currentL = compound.getInteger("parasitelifecurrent");
      }

      if (compound.hasKey("parasitedangerous", 99)) {
         this.dangerToUs = compound.getInteger("parasitedangerous");
      }

      if (compound.hasKey("parasitedelay", 99)) {
         this.delay = compound.getInteger("parasitedelay");
      }

      if (compound.hasKey("parasitescentreaction", 99)) {
         this.scentReaction = compound.getByte("parasitescentreaction");
      }

      if (compound.hasKey("parasitescentloopf", 99)) {
         this.loopLife = compound.getByte("parasitescentloopf");
      }

      if (compound.hasKey("parasitescentfailing", 99)) {
         this.failing = compound.getByte("parasitescentfailing");
      }

      if (compound.hasKey("parasitescentdyeing", 99)) {
         this.dieAfterKilling = compound.getBoolean("parasitescentdyeing");
      }

      if (compound.hasKey("parasitescentfollowing", 99)) {
         this.followTargetScent = compound.getBoolean("parasitescentfollowing");
      }
   }

   protected void writeEntityToNBT(NBTTagCompound compound) {
      compound.setByte("parasitescenttype", this.scentState);
      compound.setByte("parasitescentactive", this.active);
      compound.setByte("parasitescentlevel", this.scentLevel);
      compound.setInteger("parasitelifespan", this.lifeTicks);
      compound.setInteger("parasitelifecurrent", this.currentL);
      compound.setInteger("parasitedangerous", this.dangerToUs);
      compound.setInteger("parasitedelay", this.delay);
      compound.setByte("parasitescentreaction", this.scentReaction);
      compound.setByte("parasitescentloopf", this.loopLife);
      compound.setByte("parasitescentfailing", this.failing);
      compound.setBoolean("parasitescentdyeing", this.dieAfterKilling);
      compound.setBoolean("parasitescentfollowing", this.followTargetScent);
   }
}
