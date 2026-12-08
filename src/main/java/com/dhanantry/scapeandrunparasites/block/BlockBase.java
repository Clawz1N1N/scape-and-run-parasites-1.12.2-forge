package com.dhanantry.scapeandrunparasites.block;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

public class BlockBase extends Block {
   public BlockBase(Material material, String name, float hardness, boolean creative, boolean tickRandom) {
      super(material);
      this.setRegistryName(name);
      this.setTranslationKey("srparasites." + name);
      this.setHardness(hardness);
      this.setTickRandomly(tickRandom);
      if (creative) {
         this.setCreativeTab(SRPMain.SRP_CREATIVETAB);
      }

      SRPBlocks.SRP_BLOCKS.add(this);
      Item itemBlock;
      if (this instanceof IMetaName) {
         itemBlock = ((IMetaName)this).getItemBlock();
      } else {
         itemBlock = new ItemBlock(this);
      }

      SRPItems.SRP_ITEMS.add(itemBlock.setRegistryName(Objects.requireNonNull(this.getRegistryName())));
   }

   public BlockBase(Material material, String name, float hardness, boolean creative, boolean tickRandom, float resistance) {
      this(material, name, hardness, creative, tickRandom);
      this.setResistance(resistance);
   }
}
