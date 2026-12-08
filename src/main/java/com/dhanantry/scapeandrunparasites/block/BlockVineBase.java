package com.dhanantry.scapeandrunparasites.block;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.BlockVine;
import net.minecraft.item.ItemBlock;

public class BlockVineBase extends BlockVine {
   public BlockVineBase(String name, float hardness, boolean creative, boolean tickRandom) {
      this.setRegistryName(name);
      this.setTranslationKey("srparasites." + name);
      this.setHardness(hardness);
      this.setTickRandomly(tickRandom);
      if (creative) {
         this.setCreativeTab(SRPMain.SRP_CREATIVETAB);
      }

      SRPBlocks.SRP_BLOCKS.add(this);
      SRPItems.SRP_ITEMS.add(new ItemBlock(this).setRegistryName(Objects.requireNonNull(this.getRegistryName())));
   }
}
