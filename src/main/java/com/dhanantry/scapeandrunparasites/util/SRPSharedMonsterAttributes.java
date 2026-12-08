package com.dhanantry.scapeandrunparasites.util;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;

public class SRPSharedMonsterAttributes extends SharedMonsterAttributes {
   public static final IAttribute SRPMAX_HEALTH = new RangedAttribute((IAttribute)null, "generic.maxHealth", 20.0, Float.MIN_VALUE, Float.MAX_VALUE)
      .setDescription("Max Health")
      .setShouldWatch(true);
   public static final IAttribute SRPFOLLOW_RANGE = new RangedAttribute((IAttribute)null, "generic.followRange", 32.0, 0.0, 2048.0)
      .setDescription("Follow Range");
   public static final IAttribute SRPKNOCKBACK_RESISTANCE = new RangedAttribute((IAttribute)null, "generic.knockbackResistance", 0.0, 0.0, 1.0)
      .setDescription("Knockback Resistance");
   public static final IAttribute SRPMOVEMENT_SPEED = new RangedAttribute((IAttribute)null, "generic.movementSpeed", 0.7F, 0.0, 1024.0)
      .setDescription("Movement Speed")
      .setShouldWatch(true);
   public static final IAttribute SRPATTACK_DAMAGE = new RangedAttribute((IAttribute)null, "generic.attackDamage", 2.0, 0.0, Float.MAX_VALUE);
   public static final IAttribute SRPARMOR = new RangedAttribute((IAttribute)null, "generic.armor", 0.0, 0.0, 500.0).setShouldWatch(true);
   public static final IAttribute SRPARMOR_TOUGHNESS = new RangedAttribute((IAttribute)null, "generic.armorToughness", 0.0, 0.0, Float.MAX_VALUE)
      .setShouldWatch(true);
}
