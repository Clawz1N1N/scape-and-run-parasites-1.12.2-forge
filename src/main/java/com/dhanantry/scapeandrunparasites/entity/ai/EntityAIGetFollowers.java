package com.dhanantry.scapeandrunparasites.entity.ai;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import java.util.List;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.AxisAlignedBB;

public class EntityAIGetFollowers extends EntityAIBase {
   private final EntityParasiteBase parent;
   private int version;
   private int searchRange;

   public EntityAIGetFollowers(EntityParasiteBase in, int mobVersion, int range) {
      this.parent = in;
      this.version = mobVersion;
      this.searchRange = range;
   }

   public boolean shouldExecute() {
      return this.parent.ticksExisted % 20 == 0 && this.parent.getParasiteFollowing() == null && this.parent.getAttackTarget() == null;
   }

   public void updateTask() {
      AxisAlignedBB axisalignedbb = new AxisAlignedBB(
            this.parent.posX,
            this.parent.posY,
            this.parent.posZ,
            this.parent.posX + 1.0,
            this.parent.posY + 1.0,
            this.parent.posZ + 1.0
         )
         .grow((double)this.searchRange, 2.0, (double)this.searchRange);
      List<EntityParasiteBase> moblist = this.parent.world.getEntitiesWithinAABB(EntityParasiteBase.class, axisalignedbb);
      switch (this.version) {
         case 1:
            for (EntityParasiteBase mobxxx : moblist) {
               if (mobxxx != this.parent && this.parent.canEntityBeSeen(mobxxx) && mobxxx.isEntityAlive() && mobxxx.getParasiteType() < 31) {
                  if (mobxxx.getParasiteFollowing() == null) {
                     mobxxx.setParasiteToFollow(this.parent);
                     break;
                  }

                  if (mobxxx.getParasiteFollowing().getParasiteType() <= 10) {
                     mobxxx.setParasiteToFollow(this.parent);
                     break;
                  }
               }
            }
            break;
         case 2:
            for (EntityParasiteBase mobxx : moblist) {
               if (mobxx != this.parent && this.parent.canEntityBeSeen(mobxx) && mobxx.isEntityAlive() && mobxx.getParasiteType() < 41) {
                  if (mobxx.getParasiteFollowing() == null) {
                     mobxx.setParasiteToFollow(this.parent);
                     break;
                  }

                  if (mobxx.getParasiteFollowing().getParasiteType() <= 30) {
                     mobxx.setParasiteToFollow(this.parent);
                     break;
                  }
               }
            }
            break;
         case 3:
            for (EntityParasiteBase mobx : moblist) {
               if (mobx != this.parent && this.parent.canEntityBeSeen(mobx) && mobx.isEntityAlive() && mobx.getParasiteType() < 41) {
                  if (mobx.getParasiteFollowing() == null) {
                     mobx.setParasiteToFollow(this.parent);
                     break;
                  }

                  if (mobx.getParasiteFollowing().getParasiteType() <= 40) {
                     mobx.setParasiteToFollow(this.parent);
                     break;
                  }
               }
            }
            break;
         case 4:
            for (EntityParasiteBase mob : moblist) {
               if (mob != this.parent && this.parent.canEntityBeSeen(mob) && mob.isEntityAlive() && mob.getParasiteType() < 61) {
                  if (mob.getParasiteFollowing() == null) {
                     mob.setParasiteToFollow(this.parent);
                     break;
                  }

                  if (mob.getParasiteFollowing().getParasiteType() <= 60) {
                     mob.setParasiteToFollow(this.parent);
                     break;
                  }
               }
            }
      }
   }
}
