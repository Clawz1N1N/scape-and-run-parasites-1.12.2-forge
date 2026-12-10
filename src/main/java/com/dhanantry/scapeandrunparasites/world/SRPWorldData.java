package com.dhanantry.scapeandrunparasites.world;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.ArrayList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import org.apache.logging.log4j.Level;

public class SRPWorldData extends WorldSavedData {
   private static final String DATA_NAME = "srparasites_data";
   private static SRPWorldData instance;
   private int currentVenkrol;
   private ArrayList<Integer> nodeX = new ArrayList<>();
   private ArrayList<Integer> nodeY = new ArrayList<>();
   private ArrayList<Integer> nodeZ = new ArrayList<>();
   private ArrayList<Integer> nodeA = new ArrayList<>();
   private ArrayList<Integer> colonyX = new ArrayList<>();
   private ArrayList<Integer> colonyY = new ArrayList<>();
   private ArrayList<Integer> colonyZ = new ArrayList<>();
   private ArrayList<Integer> colonyA = new ArrayList<>();
   private ArrayList<Integer> resistanceI = new ArrayList<>();
   private ArrayList<String> resistanceS = new ArrayList<>();

   public SRPWorldData() {
      super("srparasites_data");
   }

   public SRPWorldData(String name) {
      super(name);
   }

   private static SRPWorldData clientSRPData = null;

   public static SRPWorldData get(World world) {
      // SRPMixins fix: SRP allows clientside read of SRPWorldData which would overwrite server data in singleplayer
      if (world.isRemote) {
         if (clientSRPData == null) {
            clientSRPData = new SRPWorldData("SRPMixins_protects_your_nodes");
         }

         return clientSRPData;
      }

      MapStorage storage = world.getPerWorldStorage();
      instance = (SRPWorldData)storage.getOrLoadData(SRPWorldData.class, "srparasites_data");
      if (instance == null) {
         instance = create(world, storage);
      }

      return instance;
   }

   private static SRPWorldData create(World world, MapStorage storage) {
      instance = new SRPWorldData();
      storage.setData("srparasites_data", instance);
      int currentDim = world.provider.getDimension();
      return instance;
   }

   public void resetInstance(World world) {
      MapStorage storage = world.getPerWorldStorage();
      instance = create(world, storage);
   }

   public void readFromNBT(NBTTagCompound compound) {
      if (compound.hasKey("srpcurrentbeckons")) {
         this.currentVenkrol = compound.getInteger("srpcurrentbeckons");
      }

      if (compound.hasKey("srpnodescoordsx")) {
         NBTTagList tagListX = compound.getTagList("srpnodescoordsx", 10);
         NBTTagList tagListY = compound.getTagList("srpnodescoordsy", 10);
         NBTTagList tagListZ = compound.getTagList("srpnodescoordsz", 10);
         NBTTagList tagListA = compound.getTagList("srpnodesages", 10);
         if (tagListX.tagCount() == tagListY.tagCount()
            && tagListX.tagCount() == tagListZ.tagCount()
            && tagListX.tagCount() == tagListA.tagCount()) {
            for (int i = 0; i < tagListX.tagCount(); i++) {
               NBTTagCompound tagX = tagListX.getCompoundTagAt(i);
               int coordx = tagX.getInteger("nodex" + i);
               this.nodeX.add(i, coordx);
               NBTTagCompound tagY = tagListY.getCompoundTagAt(i);
               int coordy = tagY.getInteger("nodey" + i);
               this.nodeY.add(i, coordy);
               NBTTagCompound tagZ = tagListZ.getCompoundTagAt(i);
               int coordz = tagZ.getInteger("nodez" + i);
               this.nodeZ.add(i, coordz);
               NBTTagCompound tagA = tagListA.getCompoundTagAt(i);
               int age = tagA.getInteger("nodea" + i);
               this.nodeA.add(i, age);
            }
         } else {
            SRPMain.logger.log(Level.ERROR, "Problem while reading nodes coords");
         }
      }

      if (compound.hasKey("srpcoloniescoordsx")) {
         NBTTagList tagListX = compound.getTagList("srpcoloniescoordsx", 10);
         NBTTagList tagListY = compound.getTagList("srpcoloniescoordsy", 10);
         NBTTagList tagListZ = compound.getTagList("srpcoloniescoordsz", 10);
         NBTTagList tagListA = compound.getTagList("srpcoloniesages", 10);
         if (tagListX.tagCount() == tagListY.tagCount()
            && tagListX.tagCount() == tagListZ.tagCount()
            && tagListX.tagCount() == tagListA.tagCount()) {
            for (int i = 0; i < tagListX.tagCount(); i++) {
               NBTTagCompound tagX = tagListX.getCompoundTagAt(i);
               int coordx = tagX.getInteger("colonyx" + i);
               this.colonyX.add(i, coordx);
               NBTTagCompound tagY = tagListY.getCompoundTagAt(i);
               int coordy = tagY.getInteger("colonyy" + i);
               this.colonyY.add(i, coordy);
               NBTTagCompound tagZ = tagListZ.getCompoundTagAt(i);
               int coordz = tagZ.getInteger("colonyz" + i);
               this.colonyZ.add(i, coordz);
               NBTTagCompound tagA = tagListA.getCompoundTagAt(i);
               int age = tagA.getInteger("colonya" + i);
               this.colonyA.add(i, age);
            }
         } else {
            SRPMain.logger.log(Level.ERROR, "Problem while reading colonies coords");
         }
      }

      if (compound.hasKey("srpcolonyresistances")) {
         NBTTagList tagListX = compound.getTagList("srpcolonyresistancei", 10);
         NBTTagList tagListY = compound.getTagList("srpcolonyresistances", 10);
         if (tagListX.tagCount() != tagListY.tagCount()) {
            SRPMain.logger.log(Level.ERROR, "Problem while reading resistance");
         } else {
            for (int i = 0; i < tagListX.tagCount(); i++) {
               NBTTagCompound tagX = tagListX.getCompoundTagAt(i);
               int coordx = tagX.getInteger("resistance" + i);
               this.resistanceI.add(i, coordx);
               NBTTagCompound tagY = tagListY.getCompoundTagAt(i);
               String coordy = tagY.getString("resistance" + i);
               this.resistanceS.add(i, coordy);
            }
         }
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound compound) {
      compound.setInteger("srpcurrentbeckons", this.currentVenkrol);
      if (this.nodeX.size() == this.nodeY.size() && this.nodeX.size() == this.nodeZ.size() && this.nodeX.size() == this.nodeA.size()) {
         NBTTagList tagListX = new NBTTagList();
         NBTTagList tagListY = new NBTTagList();
         NBTTagList tagListZ = new NBTTagList();
         NBTTagList tagListA = new NBTTagList();

         for (int i = 0; i < this.nodeX.size(); i++) {
            int coordx = this.nodeX.get(i);
            int coordy = this.nodeY.get(i);
            int coordz = this.nodeZ.get(i);
            int age = this.nodeA.get(i);
            NBTTagCompound tagX = new NBTTagCompound();
            tagX.setInteger("nodex" + i, coordx);
            tagListX.appendTag(tagX);
            NBTTagCompound tagY = new NBTTagCompound();
            tagY.setInteger("nodey" + i, coordy);
            tagListY.appendTag(tagY);
            NBTTagCompound tagZ = new NBTTagCompound();
            tagZ.setInteger("nodez" + i, coordz);
            tagListZ.appendTag(tagZ);
            NBTTagCompound tagA = new NBTTagCompound();
            tagA.setInteger("nodea" + i, age);
            tagListA.appendTag(tagA);
         }

         compound.setTag("srpnodescoordsx", tagListX);
         compound.setTag("srpnodescoordsy", tagListY);
         compound.setTag("srpnodescoordsz", tagListZ);
         compound.setTag("srpnodesages", tagListA);
      } else {
         SRPMain.logger.log(Level.ERROR, "Problem while writing nodes coords");
      }

      if (this.colonyX.size() == this.colonyY.size() && this.colonyX.size() == this.colonyZ.size() && this.colonyX.size() == this.colonyA.size()) {
         NBTTagList tagListX = new NBTTagList();
         NBTTagList tagListY = new NBTTagList();
         NBTTagList tagListZ = new NBTTagList();
         NBTTagList tagListA = new NBTTagList();

         for (int i = 0; i < this.colonyX.size(); i++) {
            int coordx = this.colonyX.get(i);
            int coordy = this.colonyY.get(i);
            int coordz = this.colonyZ.get(i);
            int age = this.colonyA.get(i);
            NBTTagCompound tagX = new NBTTagCompound();
            tagX.setInteger("colonyx" + i, coordx);
            tagListX.appendTag(tagX);
            NBTTagCompound tagY = new NBTTagCompound();
            tagY.setInteger("colonyy" + i, coordy);
            tagListY.appendTag(tagY);
            NBTTagCompound tagZ = new NBTTagCompound();
            tagZ.setInteger("colonyz" + i, coordz);
            tagListZ.appendTag(tagZ);
            NBTTagCompound tagA = new NBTTagCompound();
            tagA.setInteger("colonya" + i, age);
            tagListA.appendTag(tagA);
         }

         compound.setTag("srpcoloniescoordsx", tagListX);
         compound.setTag("srpcoloniescoordsy", tagListY);
         compound.setTag("srpcoloniescoordsz", tagListZ);
         compound.setTag("srpcoloniesages", tagListA);
      } else {
         SRPMain.logger.log(Level.ERROR, "Problem while writing colonies coords");
      }

      if (this.resistanceI.size() != this.resistanceS.size()) {
         SRPMain.logger.log(Level.ERROR, "Problem while writing resistance");
      } else {
         NBTTagList tagListX = new NBTTagList();
         NBTTagList tagListY = new NBTTagList();

         for (int i = 0; i < this.resistanceI.size(); i++) {
            int coordx = this.resistanceI.get(i);
            String coordy = this.resistanceS.get(i);
            NBTTagCompound tagX = new NBTTagCompound();
            tagX.setInteger("resistance" + i, coordx);
            tagListX.appendTag(tagX);
            NBTTagCompound tagY = new NBTTagCompound();
            tagY.setString("resistance" + i, coordy);
            tagListY.appendTag(tagY);
         }

         compound.setTag("srpcolonyresistancei", tagListX);
         compound.setTag("srpcolonyresistances", tagListY);
      }

      return compound;
   }

   public void setCurrentV(int in) {
      this.currentVenkrol += in;
      this.markDirty();
   }

   public int getCurrentV() {
      return this.currentVenkrol;
   }

   private double getDistanceSQ(double rootx, double rooty, double rootz, double standingx, double standingy, double standingz) {
      double d0 = rootx - standingx;
      double d1 = rooty - standingy;
      double d2 = rootz - standingz;
      return d0 * d0 + d1 * d1 + d2 * d2;
   }

   public void clearNodeList() {
      this.nodeX = new ArrayList<>();
      this.nodeY = new ArrayList<>();
      this.nodeZ = new ArrayList<>();
      this.nodeA = new ArrayList<>();
      this.markDirty();
   }

   public ArrayList<Integer> getNodes(String i) {
      if (i.equals("x")) {
         return this.nodeX;
      } else if (i.equals("y")) {
         return this.nodeY;
      } else if (i.equals("z")) {
         return this.nodeZ;
      } else {
         return i.equals("a") ? this.nodeA : null;
      }
   }

   public int setNode(int x, int y, int z) {
      if (!this.canNodeBeMade(new BlockPos(x, y, z))) {
         return 8;
      } else if (this.nodeX.size() >= SRPConfigWorld.maximumNumberNodes) {
         return 9;
      } else {
         int canAdd = 1;

         for (int i = 0; i < this.nodeX.size(); i++) {
            if (this.nodeX.get(i) == x && this.nodeY.get(i) == y && this.nodeZ.get(i) == z) {
               if (this.nodeA.get(i) != 1) {
                  this.removeNode(x, y, z);
                  this.setNode(x, y, z);
               }

               canAdd = 10;
            }
         }

         if (canAdd == 1) {
            this.nodeX.add(x);
            this.nodeY.add(y);
            this.nodeZ.add(z);
            this.nodeA.add(1);
            this.markDirty();
         }

         return canAdd;
      }
   }

   public boolean canNodeBeMade(BlockPos pos) {
      int distance = SRPConfigWorld.minimumDistanceBetweenNodes * SRPConfigWorld.minimumDistanceBetweenNodes;

      for (int i = 0; i < this.nodeX.size(); i++) {
         double distanceSQ = this.getDistanceSQ(
            (double)this.nodeX.get(i).intValue(),
            (double)this.nodeY.get(i).intValue(),
            (double)this.nodeZ.get(i).intValue(),
            (double)pos.getX(),
            (double)pos.getY(),
            (double)pos.getZ()
         );
         if (distanceSQ <= (double)distance) {
            return false;
         }
      }

      return true;
   }

   public boolean removeNode(int x, int y, int z) {
      for (int i = 0; i < this.nodeX.size(); i++) {
         if (this.nodeX.get(i) == x && this.nodeY.get(i) == y && this.nodeZ.get(i) == z) {
            this.nodeX.remove(i);
            this.nodeY.remove(i);
            this.nodeZ.remove(i);
            this.nodeA.remove(i);
            this.markDirty();
            return true;
         }
      }

      return false;
   }

   public int isInRangeOfHeart(BlockPos pos, double distance) {
      distance++;

      for (int i = 0; i < this.nodeX.size(); i++) {
         double distanceSQ = this.getDistanceSQ(
            (double)this.nodeX.get(i).intValue(),
            (double)this.nodeY.get(i).intValue(),
            (double)this.nodeZ.get(i).intValue(),
            (double)pos.getX(),
            (double)pos.getY(),
            (double)pos.getZ()
         );
         if (distanceSQ < distance * distance) {
            return (int)distanceSQ;
         }
      }

      return -1;
   }

   public int nearestHeartAge(BlockPos pos, boolean spread, int currentDay) {
      int heart = -1;
      double distance = -1.0;

      for (int i = 0; i < this.nodeX.size(); i++) {
         double distanceSQ = this.getDistanceSQ(
            (double)this.nodeX.get(i).intValue(),
            (double)this.nodeY.get(i).intValue(),
            (double)this.nodeZ.get(i).intValue(),
            (double)pos.getX(),
            (double)pos.getY(),
            (double)pos.getZ()
         );
         int ageDistance = this.convertDayToAgeNode(currentDay, this.nodeA.get(i));
         if (spread) {
            ageDistance = this.getDistanceSpreadByAge(ageDistance, true);
         } else {
            ageDistance = this.getDistanceEffectByAge(ageDistance, true);
         }

         if (distanceSQ <= (double)ageDistance) {
            if (distance == -1.0) {
               heart = ageDistance;
               distance = distanceSQ;
            } else if (distance <= distanceSQ) {
               heart = ageDistance;
               distance = distanceSQ;
            }
         }
      }

      return heart;
   }

   public BlockPos nearestHeartAgePosition(BlockPos pos, int currentDay) {
      BlockPos heart = null;
      double distance = -1.0;

      for (int i = 0; i < this.nodeX.size(); i++) {
         double distanceSQ = this.getDistanceSQ(
            (double)this.nodeX.get(i).intValue(),
            (double)this.nodeY.get(i).intValue(),
            (double)this.nodeZ.get(i).intValue(),
            (double)pos.getX(),
            (double)pos.getY(),
            (double)pos.getZ()
         );
         int ageDistance = this.convertDayToAgeNode(currentDay, this.nodeA.get(i));
         ageDistance = this.getDistanceEffectByAge(ageDistance, true);
         if (distanceSQ <= (double)ageDistance) {
            if (distance == -1.0) {
               heart = new BlockPos(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
               distance = distanceSQ;
            } else if (distance <= distanceSQ) {
               heart = new BlockPos(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
               distance = distanceSQ;
            }
         }
      }

      return heart;
   }

   private int convertDayToAgeNode(int currentDay, int nodeBirthday) {
      if (nodeBirthday >= SRPConfigWorld.timeNeedeToNodeThree) {
         return 3;
      } else {
         return nodeBirthday >= SRPConfigWorld.timeNeedeToNodeTwo ? 2 : 1;
      }
   }

   public int getDistanceSpreadByAge(int age, boolean sq) {
      switch (age) {
         case 1:
            if (sq) {
               return SRPConfigWorld.nodeRangeSpreadOne * SRPConfigWorld.nodeRangeSpreadOne;
            }

            return SRPConfigWorld.nodeRangeSpreadOne;
         case 2:
            if (sq) {
               return SRPConfigWorld.nodeRangeSpreadTwo * SRPConfigWorld.nodeRangeSpreadTwo;
            }

            return SRPConfigWorld.nodeRangeSpreadTwo;
         case 3:
            if (sq) {
               return SRPConfigWorld.nodeRangeSpreadThree * SRPConfigWorld.nodeRangeSpreadThree;
            }

            return SRPConfigWorld.nodeRangeSpreadThree;
         default:
            return -1;
      }
   }

   public int getDistanceEffectByAge(int age, boolean sq) {
      switch (age) {
         case 1:
            if (sq) {
               return SRPConfigWorld.nodeRangeEffectsOne * SRPConfigWorld.nodeRangeEffectsOne;
            }

            return SRPConfigWorld.nodeRangeEffectsOne;
         case 2:
            if (sq) {
               return SRPConfigWorld.nodeRangeEffectsTwo * SRPConfigWorld.nodeRangeEffectsTwo;
            }

            return SRPConfigWorld.nodeRangeEffectsTwo;
         case 3:
            if (sq) {
               return SRPConfigWorld.nodeRangeEffectsThree * SRPConfigWorld.nodeRangeEffectsThree;
            }

            return SRPConfigWorld.nodeRangeEffectsThree;
         default:
            return -1;
      }
   }

   public void checkHeartExistance(World worldIn) {
      for (int i = 0; i < this.nodeX.size(); i++) {
         BlockPos pos = new BlockPos(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
         if (worldIn.isAreaLoaded(pos, 3)) {
            if (worldIn.getBlockState(pos).getBlock() != SRPBlocks.BiomeHeart) {
               this.removeNode(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
            } else {
               int in = this.nodeA.get(i) + 1;
               this.nodeA.set(i, in);
            }
         }
      }
   }

   public int getHeartPocition(BlockPos pos, int currentDay) {
      for (int i = 0; i < this.nodeX.size(); i++) {
         if (this.nodeX.get(i) == pos.getX() && this.nodeY.get(i) == pos.getY() && this.nodeZ.get(i) == pos.getZ()) {
            return this.convertDayToAgeNode(currentDay, this.nodeA.get(i));
         }
      }

      return -1;
   }

   public int totalNodePoints(int currentDay) {
      int points = 0;

      for (int i = 0; i < this.nodeX.size(); i++) {
         int age = this.convertDayToAgeNode(currentDay, this.nodeA.get(i));
         points += age;
      }

      return points;
   }

   public void clearColonyList() {
      this.colonyX = new ArrayList<>();
      this.colonyY = new ArrayList<>();
      this.colonyZ = new ArrayList<>();
      this.colonyA = new ArrayList<>();
      this.markDirty();
   }

   public ArrayList<Integer> getColonies(String i) {
      if (i.equals("x")) {
         return this.colonyX;
      } else if (i.equals("y")) {
         return this.colonyY;
      } else if (i.equals("z")) {
         return this.colonyZ;
      } else {
         return i.equals("a") ? this.colonyA : null;
      }
   }

   public int setColony(int x, int y, int z) {
      if (!this.canColonyBeMade(new BlockPos(x, y, z))) {
         return 6;
      } else if (this.colonyX.size() >= SRPConfigWorld.maximumNumberColonies) {
         return 7;
      } else {
         int canAdd = 1;

         for (int i = 0; i < this.colonyX.size(); i++) {
            if (this.colonyX.get(i) == x && this.colonyY.get(i) == y && this.colonyZ.get(i) == z) {
               if (this.colonyA.get(i) != 1) {
                  this.removeColony(x, y, z);
                  this.setColony(x, y, z);
               }

               canAdd = 10;
            }
         }

         if (canAdd == 1) {
            this.colonyX.add(x);
            this.colonyY.add(y);
            this.colonyZ.add(z);
            this.colonyA.add(1);
            this.markDirty();
         }

         return canAdd;
      }
   }

   public boolean canColonyBeMade(BlockPos pos) {
      int distance = SRPConfigWorld.minimumDistanceBetweenColonies * SRPConfigWorld.minimumDistanceBetweenColonies;

      for (int i = 0; i < this.colonyX.size(); i++) {
         double distanceSQ = this.getDistanceSQ(
            (double)this.colonyX.get(i).intValue(),
            (double)this.colonyY.get(i).intValue(),
            (double)this.colonyZ.get(i).intValue(),
            (double)pos.getX(),
            (double)pos.getY(),
            (double)pos.getZ()
         );
         if (distanceSQ <= (double)distance) {
            return false;
         }
      }

      return true;
   }

   public boolean removeColony(int x, int y, int z) {
      for (int i = 0; i < this.colonyX.size(); i++) {
         if (this.colonyX.get(i) == x && this.colonyY.get(i) == y && this.colonyZ.get(i) == z) {
            this.colonyX.remove(i);
            this.colonyY.remove(i);
            this.colonyZ.remove(i);
            this.colonyA.remove(i);
            this.markDirty();
            return true;
         }
      }

      return false;
   }

   public BlockPos nearestColonyPosition(BlockPos pos, boolean effect) {
      BlockPos posColony = null;
      double distance = -1.0;

      for (int i = 0; i < this.colonyX.size(); i++) {
         double distanceSQ = this.getDistanceSQ(
            (double)this.colonyX.get(i).intValue(),
            (double)this.colonyY.get(i).intValue(),
            (double)this.colonyZ.get(i).intValue(),
            (double)pos.getX(),
            (double)pos.getY(),
            (double)pos.getZ()
         );
         int ageDistance = this.convertDayToPointsColony(this.colonyA.get(i));
         ageDistance = this.getColonyDistanceSpreadByPoints(ageDistance, true, effect);
         if (distanceSQ <= (double)ageDistance) {
            if (distance == -1.0) {
               posColony = new BlockPos(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i));
               distance = distanceSQ;
            } else if (distance <= distanceSQ) {
               posColony = new BlockPos(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i));
               distance = distanceSQ;
            }
         }
      }

      return posColony;
   }

   private int convertDayToPointsColony(int nodeBirthday) {
      return Math.min(nodeBirthday, SRPConfigWorld.colonyPointCap);
   }

   public int colonunumber() {
      return this.colonyA.size();
   }

   public int getColonyDistanceSpreadByPoints(int points, boolean sq, boolean effect) {
      if (effect) {
         int baseRange = SRPConfigWorld.colonyBaseEffectRadiusValue;
         int a = points / SRPConfigWorld.colonySpreadEffectPoint;
         int b = a * SRPConfigWorld.colonySpreadEffectValue + baseRange;
         return sq ? b * b : b;
      } else {
         int baseRange = SRPConfigWorld.colonyBaseRadiusValue;
         int a = points / SRPConfigWorld.colonySpreadPoint;
         int b = a * SRPConfigWorld.colonySpreadValue + baseRange;
         return sq ? b * b : b;
      }
   }

   public int getColonyDistanceSpreadByPosition(BlockPos pos, boolean sq) {
      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();

      for (int i = 0; i < this.colonyX.size(); i++) {
         if (this.colonyX.get(i) == x && this.colonyY.get(i) == y && this.colonyZ.get(i) == z) {
            int ageDistance = this.convertDayToPointsColony(this.colonyA.get(i));
            return this.getColonyDistanceSpreadByPoints(ageDistance, sq, false);
         }
      }

      return 0;
   }

   public BlockPos isInRangeOfColony(BlockPos pos, double distance) {
      distance++;

      for (int i = 0; i < this.nodeX.size(); i++) {
         double distanceSQ = this.getDistanceSQ(
            (double)this.nodeX.get(i).intValue(),
            (double)this.nodeY.get(i).intValue(),
            (double)this.nodeZ.get(i).intValue(),
            (double)pos.getX(),
            (double)pos.getY(),
            (double)pos.getZ()
         );
         if (distanceSQ < distance * distance) {
            return new BlockPos(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
         }
      }

      return null;
   }

   public int totalColonyPoints(int currentDay) {
      int points = 0;

      for (int i = 0; i < this.colonyX.size(); i++) {
         int age = this.convertDayToPointsColony(this.colonyA.get(i));
         points += age;
      }

      return Math.min(points, SRPConfigWorld.colonyTotalPointCap);
   }

   public void checkColonyExistance(World worldIn) {
      for (int i = 0; i < this.colonyX.size(); i++) {
         BlockPos pos = new BlockPos(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i));
         if (worldIn.isAreaLoaded(pos, 3)) {
            if (worldIn.getBlockState(pos).getBlock() != SRPBlocks.ColonyHeart) {
               this.removeColony(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i));
            } else {
               int in = this.colonyA.get(i) + 1;
               this.colonyA.set(i, in);
            }
         }
      }
   }

   public void addGlobalResistance(String damage) {
      boolean flag = true;

      for (int i = 0; i < this.resistanceS.size(); i++) {
         if (this.resistanceS.get(i).equals(damage)) {
            int iiii = this.resistanceI.get(i) + 1;
            this.resistanceI.set(i, iiii);
            flag = false;
            break;
         }
      }

      if (flag) {
         this.resistanceS.add(damage);
         this.resistanceI.add(1);
      }

      this.markDirty();
   }

   public String getMostCommonDamageS() {
      ArrayList<String> resistanceAAAS = this.resistanceS;
      ArrayList<Integer> resistanceAAAI = this.resistanceI;
      String atm = null;
      int times = 0;

      for (int i = 0; i < resistanceAAAI.size(); i++) {
         if (resistanceAAAI.get(i) > times) {
            times = resistanceAAAI.get(i);
            atm = resistanceAAAS.get(i);
         }
      }

      return atm;
   }

   public int getMostCommonDamageI() {
      ArrayList<Integer> resistanceAAAI = this.resistanceI;
      int times = 0;

      for (int i = 0; i < resistanceAAAI.size(); i++) {
         if (resistanceAAAI.get(i) > times) {
            times = resistanceAAAI.get(i);
         }
      }

      return times;
   }

   public void resetGlobalAdaptation() {
      this.resistanceI = new ArrayList<>();
      this.resistanceS = new ArrayList<>();
      this.markDirty();
   }

   public ArrayList<String> getAdaptationS() {
      return this.resistanceS;
   }

   public ArrayList<Integer> getAdaptationI() {
      return this.resistanceI;
   }
}
