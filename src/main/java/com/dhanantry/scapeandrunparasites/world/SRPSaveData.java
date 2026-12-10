package com.dhanantry.scapeandrunparasites.world;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.network.SRPCommandEvolution;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.ArrayList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import org.apache.logging.log4j.Level;

public class SRPSaveData extends WorldSavedData {
   private ArrayList<Integer> dimEPid = new ArrayList<>();
   private ArrayList<Integer> dimEPtotalKills = new ArrayList<>();
   private ArrayList<Byte> dimEPevolution = new ArrayList<>();
   private ArrayList<Integer> dimEPtimeEvolution = new ArrayList<>();
   private ArrayList<Boolean> dimEPcanGainPoints = new ArrayList<>();
   private ArrayList<Boolean> dimEPcanLossPoints = new ArrayList<>();
   private static final String DATA_NAME = "srparasites_global_data";
   private static SRPSaveData instance;
   private ArrayList<Integer> lockedParasites = new ArrayList<>();
   private ArrayList<Byte> simRegId = new ArrayList<>();
   private ArrayList<Integer> simRegIdTimes = new ArrayList<>();

   public SRPSaveData() {
      super("srparasites_global_data");
   }

   public SRPSaveData(String name) {
      super(name);
   }

   private static SRPSaveData clientSRPData = null;

   public static SRPSaveData get(World world) {
      // SRPMixins fix: SRP allows clientside read of SRPSaveData, which due to the data setup
      // will overwrite the serverside data in singleplayer. Return a disposable default instance on the client.
      if (world.isRemote) {
         if (clientSRPData == null) {
            SRPSaveData tmpInstance = instance;
            instance = new SRPSaveData("SRPMixins_protects_your_phase");
            clientSRPData = createData(world, null);
            instance = tmpInstance;
         }

         return clientSRPData;
      }

      MapStorage storage = world.getMapStorage();
      instance = (SRPSaveData)storage.getOrLoadData(SRPSaveData.class, "srparasites_global_data");
      if (instance == null) {
         instance = new SRPSaveData();
         storage.setData("srparasites_global_data", instance);
         instance = createData(world, storage);
      }

      return instance;
   }

   private static SRPSaveData createData(World world, MapStorage storage) {
      int currentDim = world.provider.getDimension();
      String[] here = new String[3];
      int id = 0;

      for (int i = 0; i < SRPConfigSystems.evolutionParasiteLock.length; i++) {
         if (SRPConfigSystems.evolutionParasiteLock[i] != null) {
            here = SRPConfigSystems.evolutionParasiteLock[i].split(";");
            id = Integer.parseInt(here[2]);
            instance.lockedParasites.add(id);
         }
      }

      here = new String[3];

      for (int ix = 0; ix < SRPConfigSystems.evolutionDimStart.length; ix++) {
         here = SRPConfigSystems.evolutionDimStart[ix].split(";");
         int dim = Integer.parseInt(here[0]);
         int phase = Integer.parseInt(here[1]);
         int points = Integer.parseInt(here[2]);
         addDim(dim);
         instance.setEvolutionPhase(dim, (byte)phase, true, world, true);
         if (phase == -1) {
            points = Integer.parseInt(here[2]);
            instance.setTotalKills(dim, -points, false, world, true);
         } else if (phase == -2) {
            instance.setGaining(false, dim);
            instance.setLoss(true, dim);
         } else {
            instance.setTotalKills(dim, points, false, world, true);
         }
      }

      return instance;
   }

   private static void addDim(int id) {
      for (int i = 0; i < instance.dimEPid.size(); i++) {
         if (instance.dimEPid.get(i) == id) {
            return;
         }
      }

      instance.dimEPid.add(id);
      instance.dimEPcanGainPoints.add(true);
      instance.dimEPcanLossPoints.add(true);
      instance.dimEPevolution.add((byte)0);
      instance.dimEPtimeEvolution.add(0);
      instance.dimEPtotalKills.add(0);
      instance.markDirty();
   }

   public void readFromNBT(NBTTagCompound compound) {
      if (compound.hasKey("srpparasitepoints")) {
         NBTTagList kills = compound.getTagList("srpparasitepoints", 10);
         NBTTagList time = compound.getTagList("srpparasitetimeevoworld", 10);
         NBTTagList evolution = compound.getTagList("srpparasiteevolution", 10);
         NBTTagList gaining = compound.getTagList("srpevolutiongaining", 10);
         NBTTagList loss = compound.getTagList("srpevolutionloss", 10);
         NBTTagList dimid = compound.getTagList("srpevolutiondimid", 10);
         if (dimid.tagCount() == evolution.tagCount()
            && dimid.tagCount() == kills.tagCount()
            && dimid.tagCount() == gaining.tagCount()
            && dimid.tagCount() == loss.tagCount()
            && dimid.tagCount() == time.tagCount()) {
            for (int i = 0; i < dimid.tagCount(); i++) {
               NBTTagCompound tagA = kills.getCompoundTagAt(i);
               int k = tagA.getInteger("kills" + i);
               this.dimEPtotalKills.add(i, k);
               NBTTagCompound tagB = time.getCompoundTagAt(i);
               int t = tagB.getInteger("time" + i);
               this.dimEPtimeEvolution.add(i, t);
               NBTTagCompound tagC = evolution.getCompoundTagAt(i);
               int e = tagC.getInteger("ev" + i);
               this.dimEPevolution.add(i, (byte)e);
               NBTTagCompound tagD = gaining.getCompoundTagAt(i);
               boolean g = tagD.getBoolean("gain" + i);
               this.dimEPcanGainPoints.add(i, g);
               NBTTagCompound tagE = loss.getCompoundTagAt(i);
               boolean l = tagE.getBoolean("loss" + i);
               this.dimEPcanLossPoints.add(i, l);
               NBTTagCompound tagF = dimid.getCompoundTagAt(i);
               int d = tagF.getInteger("dimid" + i);
               this.dimEPid.add(i, d);
            }
         } else {
            SRPMain.logger.log(Level.ERROR, "Problem while reading ep");
         }
      }

      if (compound.hasKey("srplockedparasites")) {
         NBTTagList tagListX = compound.getTagList("srplockedparasites", 10);

         for (int i = 0; i < tagListX.tagCount(); i++) {
            NBTTagCompound tagX = tagListX.getCompoundTagAt(i);
            int id = tagX.getInteger("parasiteid" + i);
            this.lockedParasites.add(i, id);
         }
      }

      if (compound.hasKey("srpassimilatedtotal")) {
         NBTTagList tagListX = compound.getTagList("srpassimilatedtotal", 10);
         NBTTagList tagListY = compound.getTagList("srpassimilatedtotaltimes", 10);

         for (int i = 0; i < tagListX.tagCount(); i++) {
            NBTTagCompound tagX = tagListX.getCompoundTagAt(i);
            int ix = tagX.getInteger("srpassimilatedtotalid" + i);
            this.simRegId.add(i, (byte)ix);
            NBTTagCompound tagY = tagListY.getCompoundTagAt(i);
            int iy = tagY.getInteger("srpassimilatedtotalidtimes" + i);
            this.simRegIdTimes.add(i, iy);
         }
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound compound) {
      if (this.dimEPid.size() == this.dimEPevolution.size()
         && this.dimEPid.size() == this.dimEPtotalKills.size()
         && this.dimEPid.size() == this.dimEPcanGainPoints.size()
         && this.dimEPid.size() == this.dimEPcanLossPoints.size()
         && this.dimEPid.size() == this.dimEPtimeEvolution.size()) {
         NBTTagList kills = new NBTTagList();
         NBTTagList time = new NBTTagList();
         NBTTagList evolution = new NBTTagList();
         NBTTagList gaining = new NBTTagList();
         NBTTagList loss = new NBTTagList();
         NBTTagList dimid = new NBTTagList();

         for (int i = 0; i < this.dimEPid.size(); i++) {
            NBTTagCompound tagA = new NBTTagCompound();
            tagA.setInteger("kills" + i, this.dimEPtotalKills.get(i));
            kills.appendTag(tagA);
            NBTTagCompound tagB = new NBTTagCompound();
            tagB.setInteger("time" + i, this.dimEPtimeEvolution.get(i));
            time.appendTag(tagB);
            NBTTagCompound tagC = new NBTTagCompound();
            tagC.setInteger("ev" + i, this.dimEPevolution.get(i));
            evolution.appendTag(tagC);
            NBTTagCompound tagD = new NBTTagCompound();
            tagD.setBoolean("gain" + i, this.dimEPcanGainPoints.get(i));
            gaining.appendTag(tagD);
            NBTTagCompound tagE = new NBTTagCompound();
            tagE.setBoolean("loss" + i, this.dimEPcanLossPoints.get(i));
            loss.appendTag(tagE);
            NBTTagCompound tagF = new NBTTagCompound();
            tagF.setInteger("dimid" + i, this.dimEPid.get(i));
            dimid.appendTag(tagF);
         }

         compound.setTag("srpparasitepoints", kills);
         compound.setTag("srpparasitetimeevoworld", time);
         compound.setTag("srpparasiteevolution", evolution);
         compound.setTag("srpevolutiongaining", gaining);
         compound.setTag("srpevolutionloss", loss);
         compound.setTag("srpevolutiondimid", dimid);
      } else {
         SRPMain.logger.log(Level.ERROR, "Problem while writing ep");
      }

      NBTTagList tagListXX = new NBTTagList();

      for (int i = 0; i < this.lockedParasites.size(); i++) {
         int id = this.lockedParasites.get(i);
         NBTTagCompound tagX = new NBTTagCompound();
         tagX.setInteger("parasiteid" + i, id);
         tagListXX.appendTag(tagX);
      }

      compound.setTag("srplockedparasites", tagListXX);
      tagListXX = new NBTTagList();
      NBTTagList tagListYY = new NBTTagList();

      for (int i = 0; i < this.simRegId.size(); i++) {
         int ix = this.simRegId.get(i);
         NBTTagCompound tagX = new NBTTagCompound();
         tagX.setInteger("srpassimilatedtotalid" + i, ix);
         tagListXX.appendTag(tagX);
         int iy = this.simRegIdTimes.get(i);
         NBTTagCompound tagY = new NBTTagCompound();
         tagY.setInteger("srpassimilatedtotalidtimes" + i, iy);
         tagListYY.appendTag(tagY);
      }

      compound.setTag("srpassimilatedtotal", tagListXX);
      compound.setTag("srpassimilatedtotaltimes", tagListYY);
      return compound;
   }

   public boolean checkParasiteID(int in) {
      for (int i = 0; i < this.lockedParasites.size(); i++) {
         if (this.lockedParasites.get(i) == in) {
            return true;
         }
      }

      return false;
   }

   public ArrayList<Integer> getLockedList() {
      return this.lockedParasites;
   }

   public boolean unlockParasite(int in) {
      for (int i = 0; i < this.lockedParasites.size(); i++) {
         if (this.lockedParasites.get(i) == in) {
            this.lockedParasites.remove(i);
            this.markDirty();
            return true;
         }
      }

      return false;
   }

   public void resetLock() {
      ArrayList<Integer> aaa = new ArrayList<>();
      String[] here = new String[3];
      int id = 0;

      for (int i = 0; i < SRPConfigSystems.evolutionParasiteLock.length; i++) {
         if (SRPConfigSystems.evolutionParasiteLock[i] != null) {
            here = SRPConfigSystems.evolutionParasiteLock[i].split(";");
            id = Integer.parseInt(here[2]);
            aaa.add(id);
         }
      }

      this.lockedParasites = aaa;
      this.markDirty();
   }

   public void setGaining(boolean in, int id) {
      for (int i = 0; i < this.dimEPid.size(); i++) {
         if (this.dimEPid.get(i) == id) {
            this.dimEPcanGainPoints.set(i, in);
         }
      }

      this.markDirty();
   }

   public boolean getCanGain(int id) {
      for (int i = 0; i < this.dimEPid.size(); i++) {
         if (this.dimEPid.get(i) == id) {
            return this.dimEPcanGainPoints.get(i);
         }
      }

      return false;
   }

   public void setLoss(boolean in, int id) {
      for (int i = 0; i < this.dimEPid.size(); i++) {
         if (this.dimEPid.get(i) == id) {
            this.dimEPcanLossPoints.set(i, in);
         }
      }

      this.markDirty();
   }

   public boolean getCanLoss(int id) {
      for (int i = 0; i < this.dimEPid.size(); i++) {
         if (this.dimEPid.get(i) == id) {
            return this.dimEPcanLossPoints.get(i);
         }
      }

      return false;
   }

   public byte getEvolutionPhase(int id) {
      for (int i = 0; i < this.dimEPid.size(); i++) {
         if (this.dimEPid.get(i) == id) {
            return this.dimEPevolution.get(i);
         }
      }

      return 0;
   }

   public void setCooldown(int in, World worldIn, int id) {
      int currentWT = (int)worldIn.getWorldTime();

      for (int i = 0; i < this.dimEPid.size(); i++) {
         if (this.dimEPid.get(i) == id) {
            int timer = this.dimEPtimeEvolution.get(i);
            timer = currentWT - this.getDelay(this.getEvolutionPhase(id)) * 20 + in * 20;
            this.dimEPtimeEvolution.set(i, timer);
         }
      }

      this.markDirty();
   }

   public int getCooldown(World worldIn, int id) {
      for (int i = 0; i < this.dimEPid.size(); i++) {
         if (this.dimEPid.get(i) == id) {
            if (this.dimEPtimeEvolution.get(i) == 0) {
               return 0;
            }

            int currentWT = (int)worldIn.getWorldTime();
            return Math.max((this.getDelay(this.getEvolutionPhase(id)) * 20 - (currentWT - this.dimEPtimeEvolution.get(i))) / 20, 0);
         }
      }

      return 0;
   }

   // SRPMixins fix: minimum point value for each evolution phase (prevents phase decreasing on kills)
   public int getPhaseMinPoints(byte phase) {
      switch (phase) {
         case 1:
            return SRPConfigSystems.phaseKillsOne;
         case 2:
            return SRPConfigSystems.phaseKillsTwo;
         case 3:
            return SRPConfigSystems.phaseKillsThree;
         case 4:
            return SRPConfigSystems.phaseKillsFour;
         case 5:
            return SRPConfigSystems.phaseKillsFive;
         case 6:
            return SRPConfigSystems.phaseKillsSix;
         case 7:
            return SRPConfigSystems.phaseKillsSeven;
         case 8:
            return SRPConfigSystems.phaseKillsEight;
         case 9:
            return SRPConfigSystems.phaseKillsNine;
         case 10:
            return SRPConfigSystems.phaseKillsTen;
         default:
            return 0;
      }
   }

   public int getTotalKills(int id) {
      for (int i = 0; i < this.dimEPid.size(); i++) {
         if (this.dimEPid.get(i) == id) {
            return this.dimEPtotalKills.get(i);
         }
      }

      return 0;
   }

   public boolean setTotalKills(int id, int in, boolean plus, World worldIn, boolean canChangePhase) {
      if (SRPConfigSystems.evolutionNoPlayerMultipler && worldIn.playerEntities.isEmpty()) {
         return false;
      } else {
         for (int i = 0; i < this.dimEPid.size(); i++) {
            if (this.dimEPid.get(i) == id) {
               if (!this.getCanGain(id) && plus && in > 0) {
                  return false;
               }

               if (this.getCanLoss(id) && plus && in < 0) {
                  return false;
               }

               if (!SRPConfigSystems.useEvolution) {
                  return false;
               }

               if (this.getEvolutionPhase(id) == -2) {
                  return false;
               }

               if (this.getDelay(this.getEvolutionPhase(id)) != 0 && this.getCooldown(worldIn, id) != 0 && plus) {
                  // SRPMixins fix: no cooldown point-change block when reducing points (carcasses)
                  if (!(in < 0)) {
                     return false;
                  }
               }

               if (plus) {
                  int kills = this.dimEPtotalKills.get(i);
                  // SRPMixins fix: do not allow point reduction below the current phase minimum (prevents phase underflow)
                  if (in < 0 && this.getEvolutionPhase(id) >= 0) {
                     in = Math.max(in, this.getPhaseMinPoints(this.getEvolutionPhase(id)) - kills);
                  }

                  kills += in;
                  if (kills < 0 && this.getEvolutionPhase(id) >= 0) {
                     kills = 0;
                  }

                  if (kills > SRPConfigSystems.phaseTenTotalPoints) {
                     kills = SRPConfigSystems.phaseTenTotalPoints;
                  }

                  boolean ttt = true;

                  while (ttt) {
                     ttt = this.checkKills(id, kills, worldIn, canChangePhase);
                  }

                  this.dimEPtotalKills.set(i, kills);
               } else {
                  this.dimEPtotalKills.set(i, in);
               }
            }
         }

         this.markDirty();
         return true;
      }
   }

   private int getDelay(byte in) {
      switch (in) {
         case 1:
            return SRPConfigSystems.phaseDelayTicksOne;
         case 2:
            return SRPConfigSystems.phaseDelayTicksTwo;
         case 3:
            return SRPConfigSystems.phaseDelayTicksThree;
         case 4:
            return SRPConfigSystems.phaseDelayTicksFour;
         case 5:
            return SRPConfigSystems.phaseDelayTicksFive;
         case 6:
            return SRPConfigSystems.phaseDelayTicksSix;
         case 7:
            return SRPConfigSystems.phaseDelayTicksSeven;
         case 8:
            return SRPConfigSystems.phaseDelayTicksEight;
         default:
            return 0;
      }
   }

   private boolean checkKills(int id, int in, World worldIn, boolean canChangePhase) {
      boolean flag = false;
      switch (this.getEvolutionPhase(id)) {
         case -1:
            if (in > 0 && this.setEvolutionPhase(id, (byte)0, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningZero, 0);
            }
            break;
         case 0:
            if (in > SRPConfigSystems.phaseKillsOne && this.setEvolutionPhase(id, (byte)1, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningOne, 1);
            }
            break;
         case 1:
            if (in > SRPConfigSystems.phaseKillsTwo && this.setEvolutionPhase(id, (byte)2, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningTwo, 2);
            }

            if (in < SRPConfigSystems.phaseKillsOne && this.setEvolutionPhase(id, (byte)0, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
            break;
         case 2:
            if (in > SRPConfigSystems.phaseKillsThree && this.setEvolutionPhase(id, (byte)3, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningThree, 3);
            }

            if (in < SRPConfigSystems.phaseKillsTwo && this.setEvolutionPhase(id, (byte)1, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
            break;
         case 3:
            if (in > SRPConfigSystems.phaseKillsFour) {
               if (this.setEvolutionPhase(id, (byte)4, false, worldIn, canChangePhase)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningFour, 4);
               }
            } else if (in < SRPConfigSystems.phaseKillsThree && this.setEvolutionPhase(id, (byte)2, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
            break;
         case 4:
            if (in > SRPConfigSystems.phaseKillsFive && this.setEvolutionPhase(id, (byte)5, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningFive, 5);
            }

            if (in < SRPConfigSystems.phaseKillsFour && this.setEvolutionPhase(id, (byte)3, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
            break;
         case 5:
            if (in > SRPConfigSystems.phaseKillsSix && this.setEvolutionPhase(id, (byte)6, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningSix, 6);
            }

            if (in < SRPConfigSystems.phaseKillsFive && this.setEvolutionPhase(id, (byte)4, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
            break;
         case 6:
            if (in > SRPConfigSystems.phaseKillsSeven && this.setEvolutionPhase(id, (byte)7, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningSeven, 7);
            }

            if (in < SRPConfigSystems.phaseKillsSix && this.setEvolutionPhase(id, (byte)5, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
            break;
         case 7:
            if (in > SRPConfigSystems.phaseKillsEight && this.setEvolutionPhase(id, (byte)8, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningEight, 8);
            }

            if (in < SRPConfigSystems.phaseKillsSeven && this.setEvolutionPhase(id, (byte)6, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
            break;
         case 8:
            if (in > SRPConfigSystems.phaseKillsNine && this.setEvolutionPhase(id, (byte)9, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningNine, 9);
            }

            if (in < SRPConfigSystems.phaseKillsEight && this.setEvolutionPhase(id, (byte)7, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
            break;
         case 9:
            if (in > SRPConfigSystems.phaseKillsTen && this.setEvolutionPhase(id, (byte)10, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningTen, 10);
            }

            if (in < SRPConfigSystems.phaseKillsNine && this.setEvolutionPhase(id, (byte)8, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
            break;
         case 10:
            if (in < SRPConfigSystems.phaseKillsTen && this.setEvolutionPhase(id, (byte)9, false, worldIn, canChangePhase)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
               flag = true;
            }
      }

      return flag;
   }

   public boolean setEvolutionPhase(int id, byte in, boolean override, World worldIn, boolean canChangePhase) {
      for (int i = 0; i < this.dimEPid.size(); i++) {
         if (this.dimEPid.get(i) == id) {
            if (!canChangePhase) {
               this.dimEPtotalKills.set(i, SRPCommandEvolution.getNeededPoints(this.getEvolutionPhase(id)));
               this.markDirty();
               return false;
            }

            if (override) {
               this.dimEPevolution.set(i, in);
               this.checkPhase(id, in, worldIn);
            } else {
               this.dimEPevolution.set(i, in);
            }

            this.dimEPtimeEvolution.set(i, (int)worldIn.getWorldTime());
            this.checkForUnlock(this.getEvolutionPhase(id), id, worldIn);
         }
      }

      this.markDirty();
      return true;
   }

   private void checkForUnlock(byte phase, int worldId, World w) {
      String[] here = new String[3];
      int id = 0;
      int dim = 0;
      byte p = 0;

      for (int i = 0; i < SRPConfigSystems.evolutionParasiteLock.length; i++) {
         if (SRPConfigSystems.evolutionParasiteLock[i] != null) {
            here = SRPConfigSystems.evolutionParasiteLock[i].split(";");
            dim = Integer.parseInt(here[0]);
            if (worldId == dim) {
               p = Byte.parseByte(here[1]);
               // SRPMixins fix: check currphase >= lockphase instead of currphase == lockphase
               if (p <= phase) {
                  id = Integer.parseInt(here[2]);
                  if (this.unlockParasite(id)) {
                     ParasiteEventEntity.alertAllPlayerSer(SRPConfigSystems.evolutionParasiteLockMessage, w);
                  }
               }
            }
         }
      }
   }

   private void checkPhase(int id, byte in, World worldIn) {
      switch (in) {
         case -1:
            this.setTotalKills(id, -10, false, worldIn, true);
            break;
         case 0:
            this.setTotalKills(id, 0, false, worldIn, true);
            break;
         case 1:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsOne, false, worldIn, true);
            break;
         case 2:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsTwo, false, worldIn, true);
            break;
         case 3:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsThree, false, worldIn, true);
            break;
         case 4:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsFour, false, worldIn, true);
            break;
         case 5:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsFive, false, worldIn, true);
            break;
         case 6:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsSix, false, worldIn, true);
            break;
         case 7:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsSeven, false, worldIn, true);
            break;
         case 8:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsEight, false, worldIn, true);
            break;
         case 9:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsNine, false, worldIn, true);
            break;
         case 10:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsTen, false, worldIn, true);
      }
   }

   public int getNumberIDDataSpawn(int id) {
      for (int i = 0; i < this.simRegId.size(); i++) {
         if (this.simRegId.get(i) == id) {
            return this.simRegIdTimes.get(i);
         }
      }

      return -1;
   }

   public void addNumberIDDataSpawn(int id) {
      boolean flag = true;

      for (int i = 0; i < this.simRegId.size(); i++) {
         if (this.simRegId.get(i) == id) {
            int tt = this.simRegIdTimes.get(i);
            this.simRegIdTimes.set(i, tt + 1);
            flag = false;
         }
      }

      if (flag) {
         this.simRegId.add((byte)id);
         this.simRegIdTimes.add(1);
      }
   }
}
