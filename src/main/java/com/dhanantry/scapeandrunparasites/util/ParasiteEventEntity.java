package com.dhanantry.scapeandrunparasites.util;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.compatibility.ModCompatibility;
import com.dhanantry.scapeandrunparasites.entity.EntityParasiticScent;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPHijacked;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.EntityBiomass;
import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityInhooS;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityTonro;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityUnvo;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSII;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIII;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityKol;
import com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityCanra;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityDropPod;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileBiomass;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.network.SRPPacketMovingSound;
import com.dhanantry.scapeandrunparasites.network.SRPPacketParticle;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.world.SRPExplosion;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import org.apache.logging.log4j.Level;

public class ParasiteEventEntity {
   public static boolean canSpawnNext = true;

   public static int entityChunkCount(World world, BlockPos pos, Class<? extends EntityLivingBase> mobC) {
      ClassInheritanceMultiMap<Entity>[] arrayE = world.getChunk(pos).getEntityLists();
      int v = 0;

      for (ClassInheritanceMultiMap<Entity> entities : arrayE) {
         if (entities != null) {
            Object[] arrayO = entities.toArray();

            for (Object o : arrayO) {
               if (o != null && mobC.isInstance(o)) {
                  v++;
               }
            }
         }
      }

      return v;
   }

   public static boolean checkEntity(EntityLivingBase entity, String[] list, boolean inverted) {
      ResourceLocation enti = EntityList.getKey(entity);
      return enti != null ? checkName(enti.toString(), list, inverted) : false;
   }

   public static boolean checkName(String name, String[] list, boolean inverted) {
      // SRPMixins fix: empty whitelist must not act as a blacklist entry for every entity
      if (list.length == 0) {
         return false;
      }

      boolean inv = inverted;
      for (String i : list) {
         if (inverted) {
            if (name.contains(i)) {
               return false;
            }
         } else if (name.contains(i)) {
            return true;
         }
      }

      return inv;
   }

   public static void orbApplyEffects(EntityLivingBase target, EntityParasiteBase in, String[] effects, int mobs) {
      for (String i : effects) {
         String[] here = i.split(";");

         try {
            if (here[5] == null) {
               return;
            }
         } catch (Exception var15) {
            return;
         }

         Potion potionE = Potion.getPotionFromResourceLocation(here[3]);
         if (potionE != null) {
            int self = Integer.parseInt(here[0]);
            int duration = Integer.parseInt(here[1]) * 20;
            int amp = Integer.parseInt(here[2]);
            int enemiesA = Integer.parseInt(here[4]);
            int enemiesD = Integer.parseInt(here[5]);
            if (enemiesA != 0) {
               amp += mobs / enemiesA;
            }

            if (enemiesD != 0) {
               duration += mobs / enemiesD * 20;
            }

            if (self == 1) {
               in.addPotionEffect(new PotionEffect(potionE, duration, amp, false, false));
            } else if (self == 2) {
               if (target instanceof EntityParasiteBase) {
                  SRPPotions.applyStackPotion(potionE, target, duration, amp);
               }
            } else if (!(target instanceof EntityParasiteBase)) {
               SRPPotions.applyStackPotion(potionE, target, duration, amp);
            }
         }
      }
   }

   public static void spawnNext(EntityParasiteBase entityin, EntityParasiteBase entityout, boolean effects, boolean thunder) {
      if (!entityin.isDead) {
         boolean flag = entityin.isBurning();
         entityin.setDead();
         entityout.setLocationAndAngles(entityin.posX, entityin.posY, entityin.posZ, entityin.rotationYaw, entityin.rotationPitch);
         entityout.onInitialSpawn(entityin.world.getDifficultyForLocation(new BlockPos(entityout)), null);
         entityout.cannotDespawn(entityin.canDespawn());
         if (entityin.hasCustomName()) {
            entityout.setCustomNameTag(entityin.getCustomNameTag());
            entityout.setAlwaysRenderNameTag(entityin.getAlwaysRenderNameTag());
         }

         entityin.world.spawnEntity(entityout);
         if (entityin instanceof EntityPMalleable && entityout instanceof EntityPMalleable) {
            ((EntityPMalleable)entityout).copyResistancesFrom((EntityPMalleable)entityin);
         }

         if (effects) {
            entityout.particleStatus((byte)7);
         }

         if (thunder && SRPConfig.thunderEnable) {
            entityout.world
               .addWeatherEffect(new EntityLightningBolt(entityout.world, entityout.posX, entityout.posY, entityout.posZ, true));
         }

         if (flag) {
            entityout.setHealth(entityout.getMaxHealth() * 0.5F);
            entityout.setFire(8);
         }
      }
   }

   public static void spawnM(EntityParasiteBase entityin, String[] out, int particle, boolean cannotDespawn, String name) {
      if (!entityin.world.isRemote) {
         Random rand = new Random();
         double x = entityin.posX;
         double y = entityin.posY;
         double z = entityin.posZ;

         for (String s : out) {
            if (s != null) {
               String[] entityC = s.split(";");
               int max = Integer.parseInt(entityC[1]);
               int min = Integer.parseInt(entityC[2]);
               int count = 0;
               int total;
               if (min == max) {
                  total = min;
               } else {
                  total = rand.nextInt(max - min + 1) + min;
               }

               for (ResourceLocation entityR = new ResourceLocation(entityC[0]); count < total; count++) {
                  EntityLiving entityout = (EntityLiving)EntityList.createEntityByIDFromName(entityR, entityin.world);
                  if (entityout == null) {
                     return;
                  }

                  entityout.setLocationAndAngles(x, y + (double)(entityin.height / 2.0F) + 0.5, z, entityin.rotationYaw, entityin.rotationPitch);
                  entityout.onInitialSpawn(entityin.world.getDifficultyForLocation(new BlockPos(entityout)), null);
                  if (entityout instanceof EntityParasiteBase && cannotDespawn) {
                     EntityParasiteBase parasite = (EntityParasiteBase)entityout;
                     parasite.cannotDespawn(SRPConfig.convertedDespawn);
                     entityin.world.spawnEntity(parasite);
                  } else {
                     entityin.world.spawnEntity(entityout);
                  }
               }
            }
         }
      }
   }

   public static boolean SummonM(EntityParasiteBase entityin, String[] out, int range, @Nullable EntityLivingBase target) {
      if (!entityin.world.isRemote) {
         Random rand = new Random();
         double x = entityin.posX;
         double y = entityin.posY;
         double z = entityin.posZ;
         double randomx = (double)rand.nextInt(range);
         double randomz = (double)rand.nextInt(range);
         double negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomx *= -1.0;
         }

         negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomz *= -1.0;
         }

         int index = rand.nextInt(out.length);
         int limit = 0;
         boolean flag = true;

         while (flag) {
            if (index >= out.length) {
               index = 0;
               limit++;
            }

            if (limit == 2) {
               return false;
            }

            if (out[index] != null) {
               String[] entityC = out[index].split(";");
               double chance = Double.parseDouble(entityC[1]);
               if (rand.nextDouble() <= chance) {
                  if (entityin.world.getBlockState(new BlockPos(x + randomx, y, z + randomz)).getBlock() == Blocks.AIR
                     && entityin.world.getBlockState(new BlockPos(x + randomx, y - 1.0, z + randomz)).getBlock() != Blocks.AIR) {
                     EntityLiving entityout = (EntityLiving)EntityList.createEntityByIDFromName(new ResourceLocation(entityC[0]), entityin.world);
                     if (entityout == null) {
                        return false;
                     }

                     entityout.setLocationAndAngles(x + randomx, y, z + randomz, entityin.rotationYaw, entityin.rotationPitch);
                     if (!entityin.world.getCollisionBoxes(entityout, entityout.getEntityBoundingBox()).isEmpty()) {
                        entityout.setDead();
                        index++;
                        continue;
                     }

                     entityout.onInitialSpawn(entityin.world.getDifficultyForLocation(new BlockPos(entityout)), null);
                     if (entityin instanceof EntityCanSummon) {
                        EntityCanSummon father = (EntityCanSummon)entityin;
                        int points = Integer.parseInt(entityC[2]);
                        if (father.getTotalParasites() - father.getActualParasites() < points) {
                           entityout.setDead();
                           index++;
                           continue;
                        }

                        father.setActualParasites(points);
                        father.addID(entityout.getEntityId(), points);
                     }

                     if (!(entityout instanceof EntityPStationaryArchitect)) {
                        entityin.world.spawnEntity(entityout);
                        if (target != null) {
                           entityout.setAttackTarget(target);
                        }

                        flag = false;
                        return true;
                     }

                     if (SRPConfigSystems.rsSky
                        && !entityout.world
                           .canSeeSky(
                              new BlockPos(entityout.posX, entityout.posY + (double)entityout.getEyeHeight(), entityout.posZ)
                           )) {
                        randomx = (double)rand.nextInt(range);
                        randomz = (double)rand.nextInt(range);
                        negative = (double)rand.nextInt(2);
                        if (negative == 0.0) {
                           randomx *= -1.0;
                        }

                        negative = (double)rand.nextInt(2);
                        if (negative == 0.0) {
                           randomz *= -1.0;
                        }

                        entityout.setDead();
                        index++;
                        continue;
                     }

                     Block looking = entityin.world.getBlockState(entityout.getPosition().down()).getBlock();
                     if (looking == SRPBlocks.InfestedStain) {
                        entityout.setDead();
                        return false;
                     }

                     switch (((EntityPStationaryArchitect)entityout).getParasiteIDRegister()) {
                        case 16:
                           EntityVenkrol vOut = (EntityVenkrol)entityout;
                           vOut.setRSSpawned(true);
                           entityin.world.spawnEntity(vOut);
                           if (target != null) {
                              vOut.setAttackTarget(target);
                           }

                           entityin.world.setEntityState(vOut, (byte)50);
                           flag = false;
                        case 17:
                        default:
                           break;
                        case 18:
                           EntityVenkrolSII vOutii = (EntityVenkrolSII)entityout;
                           vOutii.setRSSpawned(true);
                           entityin.world.spawnEntity(vOutii);
                           if (target != null) {
                              vOutii.setAttackTarget(target);
                           }

                           entityin.world.setEntityState(vOutii, (byte)50);
                           flag = false;
                           break;
                        case 19:
                           EntityVenkrolSIII vOutiii = (EntityVenkrolSIII)entityout;
                           vOutiii.setRSSpawned(true);
                           entityin.world.spawnEntity(vOutiii);
                           if (target != null) {
                              vOutiii.setAttackTarget(target);
                           }

                           entityin.world.setEntityState(vOutiii, (byte)50);
                           flag = false;
                     }

                     return true;
                  }

                  randomx = (double)rand.nextInt(range);
                  randomz = (double)rand.nextInt(range);
                  negative = (double)rand.nextInt(2);
                  if (negative == 0.0) {
                     randomx *= -1.0;
                  }

                  negative = (double)rand.nextInt(2);
                  if (negative == 0.0) {
                     randomz *= -1.0;
                  }
               }
            }

            index++;
         }
      }

      return false;
   }

   public static boolean SummonM(
      EntityParasiteBase entityin, String[] out, int range, double tx, double ty, double tz, @Nullable EntityLivingBase target, boolean pod
   ) {
      if (!entityin.world.isRemote) {
         Random rand = new Random();
         double randomx = (double)rand.nextInt(range);
         double randomz = (double)rand.nextInt(range);
         double negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomx *= -1.0;
         }

         negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomz *= -1.0;
         }

         int index = rand.nextInt(out.length);
         int limit = 0;
         boolean flag = true;

         while (flag) {
            if (index >= out.length) {
               index = 0;
               limit++;
            }

            if (limit == 2) {
               return false;
            }

            if (out[index] != null) {
               String[] entityC = out[index].split(";");
               double chance = Double.parseDouble(entityC[1]);
               if (rand.nextDouble() <= chance) {
                  if (entityin.world.getBlockState(new BlockPos(tx + randomx, ty, tz + randomz)).getBlock() == Blocks.AIR
                        && entityin.world.getBlockState(new BlockPos(tx + randomx, ty - 1.0, tz + randomz)).getBlock() != Blocks.AIR
                     || pod) {
                     if (pod) {
                        EntityDropPod entityout2 = new EntityDropPod(entityin.world);
                        entityout2.setLocationAndAngles(tx + randomx, ty, tz + randomz, entityin.rotationYaw, entityin.rotationPitch);
                        entityout2.setOwner(entityin.getParasiteType());
                        entityin.world.spawnEntity(entityout2);
                        flag = false;
                        return true;
                     }

                     EntityLiving entityout = (EntityLiving)EntityList.createEntityByIDFromName(new ResourceLocation(entityC[0]), entityin.world);
                     if (entityout == null) {
                        return false;
                     }

                     entityout.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0);
                     entityout.setLocationAndAngles(tx + randomx, ty, tz + randomz, entityin.rotationYaw, entityin.rotationPitch);
                     entityout.onInitialSpawn(entityin.world.getDifficultyForLocation(new BlockPos(entityout)), null);
                     if (entityin instanceof EntityCanSummon) {
                        EntityCanSummon father = (EntityCanSummon)entityin;
                        int points = Integer.parseInt(entityC[2]);
                        if (father.getTotalParasites() - father.getActualParasites() < points) {
                           index++;
                           continue;
                        }

                        father.setActualParasites(points);
                        father.addID(entityout.getEntityId(), points);
                     }

                     if (entityout instanceof EntityVenkrol) {
                        Block looking = entityin.world.getBlockState(entityout.getPosition().down()).getBlock();
                        if (looking == SRPBlocks.InfestedStain) {
                           return false;
                        }

                        if (entityin.getParasiteIDRegister() == 41) {
                           EntityPStationaryArchitect out2 = (EntityPStationaryArchitect)entityout;
                           out2.setCanGrowTo(false);
                        }
                     }

                     entityin.world.spawnEntity(entityout);
                     if (target != null) {
                        entityout.setAttackTarget(target);
                     }

                     flag = false;
                     if (entityout instanceof EntityParasiteBase) {
                        EntityParasiteBase eOut = (EntityParasiteBase)entityout;
                        eOut.setParasiteToFollow(entityin);
                     }

                     return true;
                  }

                  randomx = (double)rand.nextInt(range);
                  randomz = (double)rand.nextInt(range);
                  negative = (double)rand.nextInt(2);
                  if (negative == 0.0) {
                     randomx *= -1.0;
                  }

                  negative = (double)rand.nextInt(2);
                  if (negative == 0.0) {
                     randomz *= -1.0;
                  }
               }
            }

            index++;
         }
      }

      return false;
   }

   public static void spawnFromList(Entity entityin, String[] out, @Nullable EntityLivingBase target) {
      EntityLiving entityout = (EntityLiving)EntityList.createEntityByIDFromName(
         new ResourceLocation(out[entityin.world.rand.nextInt(out.length)]), entityin.world
      );
      if (entityout != null) {
         entityout.copyLocationAndAnglesFrom(entityin);
         entityout.onInitialSpawn(entityin.world.getDifficultyForLocation(new BlockPos(entityout)), null);
         entityin.world.spawnEntity(entityout);
         if (target != null) {
            entityout.setAttackTarget(target);
         }
      }
   }

   public static boolean spawnBiomassFromProjectile(EntityParasiteBase entityin, String[] out, @Nullable EntityLivingBase target) {
      if (!entityin.world.isRemote) {
         Random rand = new Random();
         int index = rand.nextInt(out.length);
         int limit = 0;
         boolean flag = true;

         while (flag) {
            if (index >= out.length) {
               index = 0;
               limit++;
            }

            if (limit == 2) {
               return false;
            }

            if (out[index] != null) {
               String[] entityC = out[index].split(";");
               double chance = Double.parseDouble(entityC[1]);
               if (rand.nextDouble() <= chance) {
                  EntityCanSummon father = (EntityCanSummon)entityin;
                  int points = Integer.parseInt(entityC[2]);
                  if (father.getTotalParasites() - father.getActualParasites() >= points) {
                     if (target == null) {
                        return false;
                     }

                     Vec3d vec3d = entityin.getLook(1.0F);
                     double d2 = target.posX - (entityin.posX + vec3d.x);
                     double d3 = target.getEntityBoundingBox().minY
                        + (double)(target.height / 2.0F)
                        - (0.5 + entityin.posY + (double)(entityin.height / 2.0F));
                     double d4 = target.posZ - (entityin.posZ + vec3d.z);
                     EntityProjectileBiomass entityout = new EntityProjectileBiomass(entityin.world, entityin, d2, d3, d4);
                     entityout.posX = entityin.posX + vec3d.x;
                     entityout.posY = entityin.posY + (double)entityin.getEyeHeight() - 0.2;
                     entityout.posZ = entityin.posZ + vec3d.z;
                     entityout.setParasite(entityC[0], points, 4);
                     father.setActualParasites(points);
                     father.addID(entityout.getEntityId(), points);
                     entityin.world.spawnEntity(entityout);
                     flag = false;
                     return true;
                  }

                  index++;
                  continue;
               }
            }

            index++;
         }
      }

      return false;
   }

   public static boolean spawnBiomassFromVomit(EntityParasiteBase entityin, String[] out, @Nullable EntityLivingBase target) {
      if (!entityin.world.isRemote) {
         Random rand = new Random();
         int index = rand.nextInt(out.length);
         int limit = 0;
         boolean flag = true;

         while (flag) {
            if (index >= out.length) {
               index = 0;
               limit++;
            }

            if (limit == 2) {
               return false;
            }

            if (out[index] != null) {
               String[] entityC = out[index].split(";");
               double chance = Double.parseDouble(entityC[1]);
               if (rand.nextDouble() <= chance) {
                  EntityCanSummon father = (EntityCanSummon)entityin;
                  int points = Integer.parseInt(entityC[2]);
                  if (father.getTotalParasites() - father.getActualParasites() >= points) {
                     EntityBiomass entityout = new EntityBiomass(entityin.world, entityin, target);
                     entityout.setLocationAndAngles(
                        entityin.posX, entityin.posY, entityin.posZ, entityin.rotationYaw, entityin.rotationPitch
                     );
                     float f19 = MathHelper.sin(entityin.rotationYaw * (float) (Math.PI / 180.0) - entityin.randomYawVelocity * 0.01F);
                     float f14 = (float) (Math.PI / 18);
                     float f16 = MathHelper.cos(f14);
                     float f4 = MathHelper.cos(entityin.rotationYaw * (float) (Math.PI / 180.0) - entityin.randomYawVelocity * 0.01F);
                     entityout.rotationYaw = entityin.rotationYaw;
                     if (entityout.world
                           .getBlockState(
                              new BlockPos(
                                 entityin.posX + -1.0 * (double)(f19 * 3.0F * f16),
                                 entityin.posY + (double)entityin.getEyeHeight(),
                                 entityin.posZ - -1.0 * (double)(f4 * 3.0F * f16)
                              )
                           )
                           .getBlock()
                        != Blocks.AIR) {
                        entityout.setDead();
                        return false;
                     }

                     entityout.setPosition(
                        entityin.posX + -1.0 * (double)(f19 * 3.0F * f16),
                        entityin.posY + (double)entityin.getEyeHeight(),
                        entityin.posZ - -1.0 * (double)(f4 * 3.0F * f16)
                     );
                     entityout.setFuse(80);
                     entityout.setParasite(entityC[0], points);
                     if (entityin instanceof EntityCanra) {
                        entityout.setSkin(5);
                     } else {
                        entityout.setSkin(6);
                     }

                     father.setActualParasites(points);
                     father.addID(entityout.getEntityId(), points);
                     if (entityin.isBurning()) {
                        entityout.setFire(8);
                     }

                     entityin.world.spawnEntity(entityout);
                     flag = false;
                     return true;
                  }

                  index++;
                  continue;
               }
            }

            index++;
         }
      }

      return false;
   }

   public static boolean spawnBiomassFromBeckon(
      EntityParasiteBase entityin, int stage, EntityLivingBase target, boolean payfather, String[] ground, String[] air
   ) {
      if (!entityin.world.isRemote) {
         String[] mobListG = ground;
         if (entityin.posY + 3.0 <= target.posY) {
            if (stage == 1) {
               return false;
            }

            mobListG = air;
         }

         Random rand = new Random();
         int index = rand.nextInt(mobListG.length);
         int limit = 0;
         boolean flag = true;

         while (flag) {
            if (index >= mobListG.length) {
               index = 0;
               limit++;
            }

            if (limit == 2) {
               return false;
            }

            if (mobListG[index] != null) {
               String[] entityC = mobListG[index].split(";");
               double chance = Double.parseDouble(entityC[1]);
               if (rand.nextDouble() <= chance) {
                  EntityCanSummon father = (EntityCanSummon)entityin;
                  int points = Integer.parseInt(entityC[2]);
                  if (father.getTotalParasites() - father.getActualParasites() >= points || !payfather) {
                     double b = 0.0;
                     if (stage == 3) {
                        b = 0.5;
                     }

                     EntityBiomass entityout = new EntityBiomass(entityin.world, entityin, (float)stage, target, payfather);
                     entityout.setLocationAndAngles(
                        entityin.posX,
                        entityin.posY + (double)entityin.getEyeHeight() + b,
                        entityin.posZ,
                        entityin.rotationYaw,
                        entityin.rotationPitch
                     );
                     double d0 = (double)((float)entityin.posX + entityin.world.rand.nextFloat());
                     double d1 = (double)((float)entityin.posY + entityin.getEyeHeight() + entityin.world.rand.nextFloat());
                     double d2 = (double)((float)entityin.posZ + entityin.world.rand.nextFloat());
                     double d3 = d0 - entityin.posX;
                     double d4 = d1 - entityin.posY;
                     double d5 = d2 - entityin.posZ;
                     double d6 = (double)MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
                     d3 /= d6;
                     d4 /= d6;
                     d5 /= d6;
                     double d7 = 0.5 / (d6 / 4.0 + 0.1);
                     d7 *= (double)(entityin.world.rand.nextFloat() * entityin.world.rand.nextFloat() + 1.7F);
                     double k = 3.0;
                     if (stage == 3) {
                        k = 5.0;
                     }

                     d3 *= d7 * k;
                     d4 *= d7 * 2.0;
                     d5 *= d7 * k;
                     entityout.setMotion(d3, d4, d5, 0.4, 0.5);
                     entityout.setFuse(80);
                     entityout.setParasite(entityC[0], points);
                     entityout.setSkin(stage);
                     if (entityin.isBurning()) {
                        entityout.setFire(8);
                     }

                     entityin.world.spawnEntity(entityout);
                     if (payfather) {
                        father.setActualParasites(points);
                        father.addID(entityout.getEntityId(), points);
                     }

                     flag = false;
                     return true;
                  }

                  index++;
                  continue;
               }
            }

            index++;
         }
      }

      return false;
   }

   public static void convertEntity(EntityLivingBase entityin, NBTTagCompound tags, boolean ignoreKey, String[] list) {
      if (entityin != null) {
         if (SRPSaveData.get(entityin.world).getEvolutionPhase(entityin.dimension) < SRPConfigSystems.evolutionFeralNoSim
            || !convertEntityFeral(entityin, tags, true, list)) {
            if (tags.hasKey("srpcothimmunity")) {
               int key = tags.getInteger("srpcothimmunity");
               if (key == 0 && !ignoreKey) {
                  entityin.removeActivePotionEffect(SRPPotions.COTH_E);
                  return;
               }

               entityin.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100, 3, false, false));
               SRPMain.network
                  .sendToAll(
                     new SRPPacketParticle(
                        entityin.posX, entityin.posY, entityin.posZ, entityin.width, entityin.height, (byte)1
                     )
                  );
               tags.setInteger("srpcothimmunity", ++key);
               if (key < 3 && !ignoreKey) {
                  return;
               }

               World world = entityin.world;
               if (world.isRemote) {
                  return;
               }

               String mobname;
               try {
                  mobname = EntityList.getKey(entityin).toString();
               } catch (Exception var15) {
                  SRPMain.logger.log(Level.ERROR, "Problem while converting entity", var15);
                  spawnInsider(entityin, world, tags);
                  return;
               }

               boolean flag = true;

               for (String s : list) {
                  String[] here = s.split(";");

                  try {
                     if (here[0] == null || here[1] == null) {
                        spawnInsider(entityin, world, tags);
                        return;
                     }
                  } catch (Exception var16) {
                     SRPMain.logger.log(Level.ERROR, "Problem while converting entity", var16);
                     spawnInsider(entityin, world, tags);
                     return;
                  }

                  if (here[0].equals(mobname)) {
                     Entity outOne = EntityList.createEntityByIDFromName(new ResourceLocation(here[1]), world);
                     if (outOne == null) {
                        spawnInsider(entityin, world, tags);
                        return;
                     }

                     if (outOne instanceof EntityPInfected) {
                        EntityPInfected entityout = (EntityPInfected)outOne;
                        SRPSaveData.get(world).addNumberIDDataSpawn(entityout.getParasiteIDRegister());
                        entityout.copyLocationAndAnglesFrom(entityin);
                        world.removeEntity(entityin);
                        entityout.setHost(mobname);
                        entityout.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityout)), null);
                        if (entityin.hasCustomName()) {
                           entityout.setCustomNameTag(entityin.getCustomNameTag());
                           entityout.setAlwaysRenderNameTag(entityin.getAlwaysRenderNameTag());
                        }

                        world.spawnEntity(entityout);
                        world.playEvent(null, 1026, new BlockPos(entityout), 0);
                        entityout.particleStatus((byte)7);
                        entityout.cannotDespawn(SRPConfig.convertedDespawn);
                        if (key >= 10) {
                           entityout.addPotionEffect(new PotionEffect(SRPPotions.EPEL_E, 600, 0, false, false));
                        }
                     } else if (outOne instanceof EntityLiving) {
                        EntityLiving entityoutx = (EntityLiving)outOne;
                        entityoutx.copyLocationAndAnglesFrom(entityin);
                        world.removeEntity(entityin);
                        entityoutx.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityoutx)), null);
                        if (entityin.hasCustomName()) {
                           entityoutx.setCustomNameTag(entityin.getCustomNameTag());
                           entityoutx.setAlwaysRenderNameTag(entityin.getAlwaysRenderNameTag());
                        }

                        world.spawnEntity(entityoutx);
                        world.playEvent(null, 1026, new BlockPos(entityoutx), 0);
                     }

                     flag = false;
                  }
               }

               if (flag && !ignoreKey) {
                  spawnInsider(entityin, world, tags);
               }
            }
         }
      }
   }

   public static void spawnInsider(EntityLivingBase entity, World world, NBTTagCompound tags) {
      if (SRPConfigMobs.inhooSEnabled && SRPConfigMobs.inhooMEnabled) {
         List<Entity> serverList = world.loadedEntityList;
         int count = 0;

         for (Entity value : serverList) {
            if (value instanceof EntityInhooM || value instanceof EntityInhooS) {
               count++;
            }
         }

         if (count > SRPConfig.incompleteCap) {
            world.removeEntity(entity);
         } else {
            if (tags.hasKey("srpcothimmunity")) {
               int key = tags.getInteger("srpcothimmunity");
               if (key == 0) {
                  entity.removeActivePotionEffect(SRPPotions.COTH_E);
                  return;
               }

               entity.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100, 3, false, false));
               SRPMain.network
                  .sendToAll(
                     new SRPPacketParticle(
                        entity.posX, entity.posY, entity.posZ, entity.width, entity.height, (byte)1
                     )
                  );
               tags.setInteger("srpcothimmunity", ++key);
               if (key < 3) {
                  return;
               }

               EntityParasiteBase out = new EntityInhooS(world);
               float mass = getEntityArea(entity);
               if ((double)mass > 0.517) {
                  out = new EntityInhooM(world);
               }

               out.copyLocationAndAnglesFrom(entity);
               world.removeEntity(entity);
               world.spawnEntity(out);
               world.playEvent(null, 1026, new BlockPos(out), 0);
               out.particleStatus((byte)7);
               out.cannotDespawn(SRPConfig.convertedDespawn);
            }
         }
      }
   }

   private static float getEntityArea(EntityLivingBase entity) {
      return entity.width * entity.width * entity.height;
   }

   public static boolean convertEntityFeral(EntityLivingBase entityin, NBTTagCompound tags, boolean ignoreKey, String[] list) {
      if (entityin == null) {
         return false;
      } else {
         if (tags.hasKey("srpcothimmunity")) {
            int key = tags.getInteger("srpcothimmunity");
            if (key == 0 && !ignoreKey) {
               entityin.removeActivePotionEffect(SRPPotions.COTH_E);
               return false;
            }

            entityin.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100, 3, false, false));
            SRPMain.network
               .sendToAll(
                  new SRPPacketParticle(
                     entityin.posX, entityin.posY, entityin.posZ, entityin.width, entityin.height, (byte)1
                  )
               );
            tags.setInteger("srpcothimmunity", ++key);
            if (key < 3 && !ignoreKey) {
               return false;
            }

            World world = entityin.world;
            if (world.isRemote) {
               return false;
            }

            String mobname;
            try {
               mobname = EntityList.getKey(entityin).toString();
            } catch (Exception var16) {
               SRPMain.logger.log(Level.ERROR, "Problem while converting entity", var16);
               spawnInsider(entityin, world, tags);
               return false;
            }

            boolean flag = true;

            for (String s : list) {
               String[] here = s.split(";");

               try {
                  if (here[0] == null || here[1] == null) {
                     spawnInsider(entityin, world, tags);
                     return false;
                  }
               } catch (Exception var17) {
                  SRPMain.logger.log(Level.ERROR, "Problem while converting entity", var17);
                  spawnInsider(entityin, world, tags);
                  return false;
               }

               if (here[0].equals(mobname)) {
                  Entity outOne = EntityList.createEntityByIDFromName(new ResourceLocation(here[1]), world);
                  if (outOne == null) {
                     spawnInsider(entityin, world, tags);
                     return false;
                  }

                  if (outOne instanceof EntityPInfected) {
                     EntityPFeral gaa = ((EntityPInfected)outOne).getFeral();
                     if (gaa != null) {
                        outOne.setDead();
                        gaa.copyLocationAndAnglesFrom(entityin);
                        world.removeEntity(entityin);
                        gaa.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(gaa)), null);
                        if (entityin.hasCustomName()) {
                           gaa.setCustomNameTag(entityin.getCustomNameTag());
                           gaa.setAlwaysRenderNameTag(entityin.getAlwaysRenderNameTag());
                        }

                        world.spawnEntity(gaa);
                        world.playEvent(null, 1026, new BlockPos(gaa), 0);
                        gaa.particleStatus((byte)7);
                        gaa.cannotDespawn(SRPConfig.convertedDespawn);
                     } else {
                        EntityPInfected entityout = (EntityPInfected)outOne;
                        SRPSaveData.get(world).addNumberIDDataSpawn(entityout.getParasiteIDRegister());
                        entityout.copyLocationAndAnglesFrom(entityin);
                        world.removeEntity(entityin);
                        entityout.setHost(mobname);
                        entityout.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityout)), null);
                        if (entityin.hasCustomName()) {
                           entityout.setCustomNameTag(entityin.getCustomNameTag());
                           entityout.setAlwaysRenderNameTag(entityin.getAlwaysRenderNameTag());
                        }

                        world.spawnEntity(entityout);
                        world.playEvent(null, 1026, new BlockPos(entityout), 0);
                        entityout.particleStatus((byte)7);
                        entityout.cannotDespawn(SRPConfig.convertedDespawn);
                        if (key >= 10) {
                           entityout.addPotionEffect(new PotionEffect(SRPPotions.EPEL_E, 600, 0, false, false));
                        }
                     }

                     return true;
                  }

                  if (outOne instanceof EntityLiving) {
                     EntityLiving entityoutx = (EntityLiving)outOne;
                     entityoutx.copyLocationAndAnglesFrom(entityin);
                     world.removeEntity(entityin);
                     entityoutx.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityoutx)), null);
                     if (entityin.hasCustomName()) {
                        entityoutx.setCustomNameTag(entityin.getCustomNameTag());
                        entityoutx.setAlwaysRenderNameTag(entityin.getAlwaysRenderNameTag());
                     }

                     world.spawnEntity(entityoutx);
                     world.playEvent(null, 1026, new BlockPos(entityoutx), 0);
                     return true;
                  }

                  flag = false;
               }
            }

            if (flag && !ignoreKey) {
               spawnInsider(entityin, world, tags);
            }
         }

         return false;
      }
   }

   public static boolean hijackEntity(EntityLivingBase entityin, String[] list) {
      if (entityin == null) {
         return false;
      } else {
         World world = entityin.world;
         if (world.isRemote) {
            return false;
         } else {
            String mobname;
            try {
               mobname = EntityList.getKey(entityin).toString();
            } catch (Exception var12) {
               SRPMain.logger.log(Level.ERROR, "Problem while converting entity", var12);
               return false;
            }

            boolean flag = true;

            for (String s : list) {
               String[] here = s.split(";");

               try {
                  if (here[0] == null || here[1] == null) {
                     return false;
                  }
               } catch (Exception var13) {
                  SRPMain.logger.log(Level.ERROR, "Problem while converting entity", var13);
                  return false;
               }

               if (here[0].equals(mobname)) {
                  Entity outOne = EntityList.createEntityByIDFromName(new ResourceLocation(here[1]), world);
                  if (outOne == null) {
                     return false;
                  }

                  if (outOne instanceof EntityPHijacked) {
                     EntityPHijacked entityout = (EntityPHijacked)outOne;
                     SRPSaveData.get(world).addNumberIDDataSpawn(entityout.getParasiteIDRegister());
                     entityout.copyLocationAndAnglesFrom(entityin);
                     world.removeEntity(entityin);
                     entityout.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityout)), null);
                     if (entityin.hasCustomName()) {
                        entityout.setCustomNameTag(entityin.getCustomNameTag());
                        entityout.setAlwaysRenderNameTag(entityin.getAlwaysRenderNameTag());
                     }

                     world.spawnEntity(entityout);
                     world.playEvent(null, 1026, new BlockPos(entityout), 0);
                     entityout.particleStatus((byte)7);
                     entityout.cannotDespawn(SRPConfig.convertedDespawn);
                  } else if (outOne instanceof EntityLiving) {
                     EntityLiving entityout = (EntityLiving)outOne;
                     entityout.copyLocationAndAnglesFrom(entityin);
                     world.removeEntity(entityin);
                     entityout.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityout)), null);
                     if (entityin.hasCustomName()) {
                        entityout.setCustomNameTag(entityin.getCustomNameTag());
                        entityout.setAlwaysRenderNameTag(entityin.getAlwaysRenderNameTag());
                     }

                     world.spawnEntity(entityout);
                     world.playEvent(null, 1026, new BlockPos(entityout), 0);
                  }

                  flag = false;
               }
            }

            return false;
         }
      }
   }

   public static boolean merge(EntityParasiteBase entityin, int code, String name) {
      if (SRPConfigSystems.mergeRandom) {
         entityin.particleStatus((byte)7);
         Random rand = new Random();
         int index = rand.nextInt(SRPConfigSystems.mergeMobTable.length);
         boolean flag = true;

         for (int limit = 0; flag; index++) {
            if (index >= SRPConfigSystems.mergeMobTable.length) {
               index = 0;
               limit++;
            }

            if (limit == 2) {
               return false;
            }

            if (SRPConfigSystems.mergeMobTable[index] != null) {
               String[] entityC = SRPConfigSystems.mergeMobTable[index].split(";");
               spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
               flag = false;
               if (SRPConfigSystems.useEvolution) {
                  SRPWorldData data = SRPWorldData.get(entityin.world);
                  SRPSaveData.get(entityin.world)
                     .setTotalKills(entityin.world.provider.getDimension(), SRPConfigSystems.valueMerge, true, entityin.world, true);
               }

               return true;
            }
         }
      } else {
         for (int i = 0; i < SRPConfigSystems.mergeMobTable.length; i++) {
            if (SRPConfigSystems.mergeMobTable[i] != null) {
               String[] entityC = SRPConfigSystems.mergeMobTable[i].split(";");
               int points = Integer.parseInt(entityC[1]);
               if (points == code) {
                  spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
                  if (SRPConfigSystems.useEvolution) {
                     SRPSaveData.get(entityin.world)
                        .setTotalKills(entityin.world.provider.getDimension(), SRPConfigSystems.valueMerge, true, entityin.world, true);
                  }

                  return true;
               }
            }
         }

         Random rand = new Random();
         int index = rand.nextInt(SRPConfigSystems.mergeMobTable.length);
         boolean flag = true;

         for (int limit = 0; flag; index++) {
            if (index >= SRPConfigSystems.mergeMobTable.length) {
               index = 0;
               limit++;
            }

            if (limit == 2) {
               return false;
            }

            if (SRPConfigSystems.mergeMobTable[index] != null) {
               String[] entityC = SRPConfigSystems.mergeMobTable[index].split(";");
               spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
               flag = false;
               if (SRPConfigSystems.useEvolution) {
                  SRPSaveData.get(entityin.world)
                     .setTotalKills(entityin.world.provider.getDimension(), SRPConfigSystems.valueMerge, true, entityin.world, true);
               }

               return true;
            }
         }
      }

      return false;
   }

   public static BlockPos getFloor(World worldIn, BlockPos pos, int loop) {
      if (loop <= 0) {
         return null;
      } else {
         loop--;
         if (worldIn.getBlockState(pos).getBlock() == Blocks.AIR) {
            return worldIn.getBlockState(pos.down()).getBlock() != Blocks.AIR ? pos : getFloor(worldIn, pos.down(), loop);
         } else {
            return getFloor(worldIn, pos.up(), loop);
         }
      }
   }

   public static BlockPos getFloorBuilding(World worldIn, BlockPos pos, int loop) {
      if (loop <= 0) {
         return null;
      } else {
         loop--;
         if (!worldIn.getBlockState(pos).isFullBlock()) {
            return worldIn.getBlockState(pos.down()).isFullBlock()
                  && !(worldIn.getBlockState(pos.down()).getBlock() instanceof BlockBush)
                  && !(worldIn.getBlockState(pos.down()).getBlock() instanceof BlockLeaves)
                  && !(worldIn.getBlockState(pos.down()).getBlock() instanceof BlockLog)
               ? pos
               : getFloorBuilding(worldIn, pos.down(), loop);
         } else {
            return !(worldIn.getBlockState(pos).getBlock() instanceof BlockBush)
                  && !(worldIn.getBlockState(pos).getBlock() instanceof BlockLeaves)
                  && !(worldIn.getBlockState(pos).getBlock() instanceof BlockLog)
               ? getFloorBuilding(worldIn, pos.up(), loop)
               : getFloorBuilding(worldIn, pos.down(1), loop);
         }
      }
   }

   public static boolean spawnTurrets(EntityLivingBase entityin, int range, byte type, int stage) {
      if (stage <= 2) {
         return false;
      } else if (entityin.world.getDifficulty() == EnumDifficulty.PEACEFUL) {
         return false;
      } else {
         Random rand = new Random();
         World world = entityin.world;
         double randomx = (double)rand.nextInt(range);
         double randomz = (double)rand.nextInt(range);
         double negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomx *= -1.0;
         }

         negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomz *= -1.0;
         }

         int index = 5;
         int limit = 0;

         for (boolean flag = true; flag; limit++) {
            if (limit >= 5) {
               return false;
            }

            BlockPos floor = getFloor(world, new BlockPos(entityin.posX + randomx, entityin.posY, entityin.posZ + randomz), 5);
            if (floor != null && world.getBlockState(floor.down()).getBlock() == SRPBlocks.InfestedStain) {
               int flag2 = 0;
               AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                     (double)floor.getX(),
                     (double)floor.getY(),
                     (double)floor.getZ(),
                     (double)(floor.getX() + 1),
                     (double)(floor.getY() + 1),
                     (double)(floor.getZ() + 1)
                  )
                  .grow(42.0, 5.0, 42.0);

               for (EntityParasiteBase mob : world.getEntitiesWithinAABB(EntityParasiteBase.class, axisalignedbb)) {
                  if (mob.isEntityAlive() && mob.getParasiteType() == 40) {
                     flag2++;
                  }
               }

               if (flag2 >= 3) {
                  return false;
               }

               if (type == 1) {
                  if (!SRPConfigMobs.unvoEnabled) {
                     return false;
                  }

                  EntityUnvo out = new EntityUnvo(world);
                  out.setLocationAndAngles((double)floor.getX(), (double)floor.getY(), (double)floor.getZ(), 0.0F, 0.0F);
                  world.spawnEntity(out);
                  out.setAttackTarget(entityin);
                  return true;
               }

               if (type == 2) {
                  if (!SRPConfigMobs.tonroEnabled) {
                     return false;
                  }

                  EntityTonro out = new EntityTonro(world);
                  out.setLocationAndAngles((double)floor.getX(), (double)floor.getY(), (double)floor.getZ(), 0.0F, 0.0F);
                  world.spawnEntity(out);
                  out.setAttackTarget(entityin);
                  return true;
               }
            }

            randomx = (double)rand.nextInt(range);
            randomz = (double)rand.nextInt(range);
            negative = (double)rand.nextInt(2);
            if (negative == 0.0) {
               randomx *= -1.0;
            }

            negative = (double)rand.nextInt(2);
            if (negative == 0.0) {
               randomz *= -1.0;
            }
         }

         return false;
      }
   }

   public static void alertAllPlayerDim(World worldIn, String message, int warning) {
      // SRPMixins fix: the moving sound packet was sent once per player instead of once per dimension
      boolean alreadySentMovingSound = false;

      for (EntityPlayer entityPlayer : worldIn.playerEntities) {
         entityPlayer.sendMessage(new TextComponentString(message));
         if (!alreadySentMovingSound) {
            SRPMain.network.sendToDimension(new SRPPacketMovingSound(warning), worldIn.provider.getDimension());
            alreadySentMovingSound = true;
         }
      }

      if (warning == -7 && message.equals("Phase decreased")) {
         for (Entity entity : worldIn.loadedEntityList) {
            if (entity instanceof EntityParasiteBase) {
               ((EntityParasiteBase)entity).addPotionEffect(new PotionEffect(SRPPotions.RAGE_E, 2400, 1, false, false));
            }
         }
      }
   }

   public static void alertAllPlayerSer(String message, World w) {
      for (EntityPlayerMP entityPlayerMP : w.getMinecraftServer().getPlayerList().getPlayers()) {
         entityPlayerMP.sendMessage(new TextComponentString(message));
      }
   }

   public static boolean spawnFromBlock(World world, String[] out, int range, BlockPos pos) {
      if (!world.isRemote) {
         Random rand = new Random();
         double x = (double)pos.getX();
         double y = (double)pos.getY();
         double z = (double)pos.getZ();
         double randomx = (double)rand.nextInt(range);
         double randomz = (double)rand.nextInt(range);
         double negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomx *= -1.0;
         }

         negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomz *= -1.0;
         }

         int index = rand.nextInt(out.length);
         int limit = 0;

         for (boolean flag = true; flag; index++) {
            if (index >= out.length) {
               index = 0;
               limit++;
            }

            if (limit == 2) {
               return false;
            }

            if (out[index] != null) {
               String[] entityC = out[index].split(";");
               double chance = Double.parseDouble(entityC[1]);
               if (rand.nextDouble() <= chance) {
                  BlockPos helper = getFloor(world, new BlockPos(x + randomx, y, z + randomz), 3);
                  if (helper != null) {
                     EntityLiving entityout = (EntityLiving)EntityList.createEntityByIDFromName(new ResourceLocation(entityC[0]), world);
                     if (entityout == null) {
                        return false;
                     }

                     entityout.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0);
                     entityout.setLocationAndAngles((double)helper.getX(), (double)helper.getY(), (double)helper.getZ(), 0.0F, 0.0F);
                     entityout.onInitialSpawn(world.getDifficultyForLocation(helper), null);
                     if (entityout instanceof EntityKol) {
                        EntityKol kol = (EntityKol)entityout;
                        SRPWorldData data = SRPWorldData.get(world);
                        BlockPos origin = data.nearestColonyPosition(helper, false);
                        if (origin == null) {
                           return false;
                        }

                        kol.setTask(origin, data.getColonyDistanceSpreadByPosition(origin, false));
                     }

                     world.spawnEntity(entityout);
                     flag = false;
                     return true;
                  }

                  randomx = (double)rand.nextInt(range);
                  randomz = (double)rand.nextInt(range);
                  negative = (double)rand.nextInt(2);
                  if (negative == 0.0) {
                     randomx *= -1.0;
                  }

                  negative = (double)rand.nextInt(2);
                  if (negative == 0.0) {
                     randomz *= -1.0;
                  }
               }
            }
         }
      }

      return false;
   }

   public static void spawnBeckon(World world, DamageSource cause, EntityParasiteBase in) {
      if (!(in.width <= 1.0F) || !(in.height <= 1.0F)) {
         if (SRPConfigSystems.rsEnabled) {
            AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                  in.posX, in.posY, in.posZ, in.posX + 1.0, in.posY + 1.0, in.posZ + 1.0
               )
               .grow(
                  (double)(SRPConfigMobs.venkrolsiiiRange - 1), (double)SRPConfigMobs.venkrolsiiiRangeY, (double)(SRPConfigMobs.venkrolsiiiRange - 1)
               );
            List<EntityPStationaryArchitect> moblist = world.getEntitiesWithinAABB(EntityPStationaryArchitect.class, axisalignedbb);
            if (!moblist.isEmpty()) {
               return;
            }

            if (entityChunkCount(world, in.getPosition(), EntityPStationaryArchitect.class) >= SRPConfigSystems.rsMaxVenkrolChunk) {
               return;
            }

            SRPWorldData data = SRPWorldData.get(world);
            if (SRPConfigSystems.rsPlayer) {
               if (cause.getTrueSource() instanceof EntityPlayer) {
                  if (SRPConfigSystems.useEvolution) {
                     spawnBeckonE(data, world, in);
                  } else {
                     spawnBeckonNE(data, (double)SRPConfigSystems.rschance, world, in);
                  }
               }
            } else if (SRPConfigSystems.useEvolution) {
               spawnBeckonE(data, world, in);
            } else {
               spawnBeckonNE(data, (double)SRPConfigSystems.rschance, world, in);
            }
         }
      }
   }

   public static void spawnBeckonNE(SRPWorldData data, double chance, World world, EntityParasiteBase in) {
      long worldT = world.getWorldTime();
      long seconds = (worldT - SRPAttributes.lastTimeD1) / 20L;
      Random rand = new Random();
      if (rand.nextDouble() < chance
         && data.getCurrentV() < SRPConfigSystems.rsMaxVenkrols
         && (long)SRPConfigSystems.rsCooldown < Math.abs(seconds)
         && SummonM(in, new String[]{getRSColony(data)}, 7, in.getAttackTarget())) {
         if (SRPConfigSystems.rsSounds) {
            in.playSound(SRPSounds.VENKROLSI, 4.0F, 1.0F);
         }

         data.setCurrentV(1);
         SRPAttributes.lastTimeD1 = worldT;
      }
   }

   public static String getRSColony(SRPWorldData data) {
      if (SRPConfigWorld.coloniesActivated) {
         int totalColonyPoints = data.totalColonyPoints(0);
         double bonus = (double)((float)totalColonyPoints / SRPConfigWorld.colonyExtraRSChancePoint * SRPConfigWorld.colonyExtraRSChanceValue);
         if (bonus > 2.0) {
            return "srparasites:beckon_siii;1;1";
         }

         if (bonus > 1.0) {
            return "srparasites:beckon_sii;1;1";
         }
      }

      return "srparasites:beckon_si;1;1";
   }

   public static void spawnBeckonE(SRPWorldData data, World world, EntityParasiteBase in) {
      switch (SRPSaveData.get(world).getEvolutionPhase(world.provider.getDimension())) {
         case 1:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceOne, world, in);
            break;
         case 2:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceTwo, world, in);
            break;
         case 3:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceThree, world, in);
            break;
         case 4:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceFour, world, in);
            break;
         case 5:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceFive, world, in);
            break;
         case 6:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceSix, world, in);
            break;
         case 7:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceSeven, world, in);
            break;
         case 8:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceEight, world, in);
      }
   }

   public static double getRSchance(World world) {
      switch (SRPSaveData.get(world).getEvolutionPhase(world.provider.getDimension())) {
         case 1:
            return SRPConfigSystems.reinforcementSystemChanceOne;
         case 2:
            return SRPConfigSystems.reinforcementSystemChanceTwo;
         case 3:
            return SRPConfigSystems.reinforcementSystemChanceThree;
         case 4:
            return SRPConfigSystems.reinforcementSystemChanceFour;
         case 5:
            return SRPConfigSystems.reinforcementSystemChanceFive;
         case 6:
            return SRPConfigSystems.reinforcementSystemChanceSix;
         case 7:
            return SRPConfigSystems.reinforcementSystemChanceSeven;
         case 8:
            return SRPConfigSystems.reinforcementSystemChanceEight;
         default:
            return 0.0;
      }
   }

   public static boolean alertOthers(EntityParasiteBase pin, EntityLivingBase target, World world, int loop) {
      if (target == null) {
         return false;
      } else if (!(target instanceof EntityPlayer) && SRPConfigSystems.oneMindPlayer) {
         return false;
      } else if (!target.isEntityAlive()) {
         return false;
      } else if (loop <= 0) {
         return false;
      } else if (SRPConfigSystems.useEvolution && pin.getPhaseCreated() < SRPConfigSystems.evolutionOneMind) {
         return false;
      } else {
         loop--;
         int cap = SRPConfigSystems.oneMinRangeCap;
         double d0 = pin.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getAttributeValue();

         for (EntityParasiteBase entitycreature : world.getEntitiesWithinAABB(
            EntityParasiteBase.class,
            new AxisAlignedBB(
                  pin.posX, pin.posY, pin.posZ, pin.posX + 1.0, pin.posY + 1.0, pin.posZ + 1.0
               )
               .grow(d0, 10.0, d0)
         )) {
            if (pin != entitycreature
               && entitycreature.isEntityAlive()
               && !(entitycreature instanceof IRangedAttackMob)
               && !(entitycreature instanceof EntityPStationary)
               && !(entitycreature instanceof EntityBiomass)
               && !(entitycreature instanceof EntityCanFly)
               && (entitycreature.getAttackTarget() == null || !entitycreature.getAttackTarget().isEntityAlive())) {
               if (entitycreature.canEntityBeSeen(target)) {
                  if (SRPPotions.applySense(entitycreature, 200, entitycreature.getDistanceSq(target), cap)) {
                     entitycreature.setAttackTarget(target);
                     alertOthers(entitycreature, target, world, loop);
                  } else if (SRPPotions.applySense(entitycreature, 200, entitycreature.getDistanceSq(pin), cap)) {
                     entitycreature.setAttackTarget(pin);
                     alertOthers(entitycreature, target, world, loop);
                  }
               } else if (SRPPotions.applySense(entitycreature, 200, entitycreature.getDistanceSq(pin), cap)) {
                  entitycreature.setAttackTarget(pin);
                  alertOthers(entitycreature, target, world, loop);
               }
            }
         }

         return false;
      }
   }

   public static void leaveScent(World world, DamageSource cause, EntityParasiteBase in) {
      if (SRPConfigSystems.useScent) {
         if (SRPConfigSystems.scentPlayer) {
            if (!(cause.getTrueSource() instanceof EntityPlayer)) {
               return;
            }
         } else if (!(cause.getTrueSource() instanceof EntityLivingBase)) {
            return;
         }

         if (!(world.rand.nextDouble() < SRPConfigSystems.scentDeathSpawning)) {
            if (!SRPConfigSystems.useEvolution || in.getPhaseCreated() >= SRPConfigSystems.evolutionOneMind) {
               List<Entity> serverList = world.loadedEntityList;
               int count = 0;

               for (Entity entity : serverList) {
                  if (entity instanceof EntityParasiticScent) {
                     count++;
                  }
               }

               if (count <= SRPConfigSystems.scentCap) {
                  AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                        in.posX, in.posY, in.posZ, in.posX + 1.0, in.posY + 1.0, in.posZ + 1.0
                     )
                     .grow(64.0);

                  for (EntityParasiticScent mob : world.getEntitiesWithinAABB(EntityParasiticScent.class, axisalignedbb)) {
                     if (in.canEntityBeSeen(mob)) {
                        mob.increaseDanger(in.getCCDeathValue(), true);
                        mob.increaseActivity(1, true);
                        mob.setScentLife(mob.getScentLife() + 20 * SRPConfigSystems.scentLifeDeath);
                        mob.setScentReaction(getScentReactionBonus(in.getPhaseCreated()), false);
                        mob.setTargetToKill((EntityLivingBase)cause.getTrueSource(), true);
                        if (cause.getTrueSource() instanceof EntityPlayer) {
                           ((EntityPlayer)cause.getTrueSource()).sendStatusMessage(new TextComponentString("Closest Scent was notified"), true);
                        }

                        return;
                     }
                  }

                  axisalignedbb = new AxisAlignedBB(
                        in.posX, in.posY, in.posZ, in.posX + 1.0, in.posY + 1.0, in.posZ + 1.0
                     )
                     .grow(64.0);
                  List<Entity> moblist2 = world.getEntitiesWithinAABB(EntityParasiteBase.class, axisalignedbb);
                  int dangerValue = in.getCCDeathValue() + getScentBonus(in.getPhaseCreated());
                  if (moblist2.size() <= 3 && in.getPhaseCreated() >= 0 && in.getCCDeathValue() > 2) {
                     EntityParasiticScent nut = new EntityParasiticScent(world, 0, (EntityLivingBase)cause.getTrueSource());
                     nut.copyLocationAndAnglesFrom(cause.getTrueSource());
                     nut.setScentLife(SRPConfigSystems.scentLifeObserver * 20);
                     nut.increaseDanger(dangerValue, true);
                     nut.setScentReaction(getScentReactionBonus(in.getPhaseCreated()), false);
                     world.spawnEntity(nut);
                     nut.warnPlayers("A Scent has been deployed in this area");
                  }
               }
            }
         }
      }
   }

   public static int getScentBonus(byte in) {
      int q = 1;
      if (SRPConfigSystems.useEvolution) {
         switch (in) {
            case 0:
               q = SRPConfigSystems.phaseScentBonusZero;
               break;
            case 1:
               q = SRPConfigSystems.phaseScentBonusOne;
               break;
            case 2:
               q = SRPConfigSystems.phaseScentBonusTwo;
               break;
            case 3:
               q = SRPConfigSystems.phaseScentBonusThree;
               break;
            case 4:
               q = SRPConfigSystems.phaseScentBonusFour;
               break;
            case 5:
               q = SRPConfigSystems.phaseScentBonusFive;
               break;
            case 6:
               q = SRPConfigSystems.phaseScentBonusSix;
               break;
            case 7:
               q = SRPConfigSystems.phaseScentBonusSeven;
               break;
            case 8:
               q = SRPConfigSystems.phaseScentBonusEight;
         }
      }

      return q;
   }

   public static byte getScentReactionBonus(byte in) {
      byte q = SRPConfigSystems.scentGoActive;
      if (SRPConfigSystems.useEvolution) {
         switch (in) {
            case 0:
               q = SRPConfigSystems.phaseScentReactionZero;
               break;
            case 1:
               q = SRPConfigSystems.phaseScentReactionOne;
               break;
            case 2:
               q = SRPConfigSystems.phaseScentReactionTwo;
               break;
            case 3:
               q = SRPConfigSystems.phaseScentReactionThree;
               break;
            case 4:
               q = SRPConfigSystems.phaseScentReactionFour;
               break;
            case 5:
               q = SRPConfigSystems.phaseScentReactionFive;
               break;
            case 6:
               q = SRPConfigSystems.phaseScentReactionSix;
               break;
            case 7:
               q = SRPConfigSystems.phaseScentReactionSeven;
               break;
            case 8:
               q = SRPConfigSystems.phaseScentReactionEight;
         }
      }

      return q;
   }

   public static void checkColony(World world, DamageSource cause, EntityPMalleable in) {
      if (!in.isBurning() && SRPConfigWorld.coloniesActivated) {
         if (ParasiteEventWorld.numberofColonies(world) > 0) {
            double chance = 0.0;
            if (in.isPotionActive(SRPPotions.LINK_E)) {
               chance = (double)(in.getActivePotionEffect(SRPPotions.LINK_E).getAmplifier() + 1) * SRPConfigSystems.adapsChance;
            }

            if (ParasiteEventWorld.rangeOfColony(world, in.getPosition(), true) != null || world.rand.nextDouble() < chance) {
               SRPWorldData data = SRPWorldData.get(world);
               if (in.colonySpawned) {
                  in.removeCommonDamage(data.getMostCommonDamageS(), data.getMostCommonDamageI());
               }

               String da = in.getMostCommonDamage();
               if (da == null) {
                  return;
               }

               data.addGlobalResistance(da);
               SRPMain.network
                  .sendToAll(new SRPPacketParticle(in.posX, in.posY, in.posZ, in.width, in.height, (byte)4));
            }
         }
      }
   }

   @Deprecated
   public static SRPExplosion createExplotion(World worldIn, @Nullable Entity entityIn, double x, double y, double z, float strength, boolean isSmoking) {
      ModCompatibility.warnAddonDeprecatedFunction(
         "createExplotion(World worldIn,@Nullable Entity entityIn, double x, double y, double z, float strength, boolean isSmoking)",
         "createExplosion(World worldIn,@Nullable Entity entityIn, double x, double y, double z, float strength, boolean isSmoking)"
      );
      SRPExplosion explosion = new SRPExplosion(worldIn, entityIn, x, y, z, strength, false, isSmoking);
      if (ForgeEventFactory.onExplosionStart(worldIn, explosion)) {
         return explosion;
      } else {
         explosion.doExplosionA();
         explosion.doExplosionB(false);
         return explosion;
      }
   }

   public static SRPExplosion createExplosion(World worldIn, @Nullable Entity entityIn, double x, double y, double z, float strength, boolean isSmoking) {
      SRPExplosion explosion = new SRPExplosion(worldIn, entityIn, x, y, z, strength, false, isSmoking);
      if (ForgeEventFactory.onExplosionStart(worldIn, explosion)) {
         return explosion;
      } else {
         explosion.doExplosionA();
         explosion.doExplosionB(false);
         return explosion;
      }
   }

   public static boolean teleportDigging(EntityParasiteBase in, float maxHardness, BlockPos posIn, int range, int mini) {
      if (!in.isPotionActive(MobEffects.SLOWNESS)) {
         in.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 80, 4, false, false));
         return false;
      } else {
         Random rand = new Random();
         double x = (double)posIn.getX();
         double y = (double)posIn.getY();
         double z = (double)posIn.getZ();
         double randomx = (double)(rand.nextInt(range) + mini);
         double randomz = (double)(rand.nextInt(range) + mini);
         double negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomx *= -1.0;
         }

         negative = (double)rand.nextInt(2);
         if (negative == 0.0) {
            randomz *= -1.0;
         }

         int limit = 0;

         for (boolean flag = true; flag; limit++) {
            if (limit >= 5) {
               return false;
            }

            BlockPos pos = new BlockPos(x + randomx, y, z + randomz);
            pos = getFloor(in.world, pos, 5);
            if (pos != null && in.world.getBlockState(pos.down()).isFullCube()) {
               float bHard = 0.0F;

               for (int i = 1; i < 4; i++) {
                  IBlockState state = in.world.getBlockState(pos.down(i));
                  float atm = state.getBlockHardness(in.world, pos.down(i));
                  if (atm <= 0.0F) {
                     return false;
                  }

                  bHard += atm;
               }

               if (bHard >= maxHardness) {
                  return false;
               }

               AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                     (double)pos.getX(),
                     (double)pos.getY(),
                     (double)pos.getZ(),
                     (double)(pos.getX() + 1),
                     (double)(pos.getY() + 1),
                     (double)(pos.getZ() + 1)
                  )
                  .grow(1.0);
               List<EntityLivingBase> moblist = in.world.getEntitiesWithinAABB(EntityNak.class, axisalignedbb);
               if (moblist.isEmpty()) {
                  in.setLocationAndAngles(
                     (double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5, in.rotationYaw, in.rotationPitch
                  );
                  flag = false;
                  return true;
               }
            }

            randomx = (double)(rand.nextInt(range) + mini);
            randomz = (double)(rand.nextInt(range) + mini);
            negative = (double)rand.nextInt(2);
            if (negative == 0.0) {
               randomx *= -1.0;
            }

            negative = (double)rand.nextInt(2);
            if (negative == 0.0) {
               randomz *= -1.0;
            }
         }

         return false;
      }
   }
}
