package com.dhanantry.scapeandrunparasites.block;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.entity.EntityParasiticScent;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.item.ItemBlockVariant;
import com.dhanantry.scapeandrunparasites.network.SRPPacketParticle;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class BlockEvolutionLure extends BlockBase implements IMetaName {
   public static final PropertyEnum<BlockEvolutionLure.EnumType> VARIANT = PropertyEnum.create("variant", BlockEvolutionLure.EnumType.class);

   public BlockEvolutionLure(Material material, String name, float hardness, boolean creative, boolean tickRandom) {
      super(material, name, hardness, creative, tickRandom);
      this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, BlockEvolutionLure.EnumType.ONE));
   }

   public boolean onBlockActivated(
      World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ
   ) {
      if (!worldIn.isRemote && SRPConfigSystems.useEvolution) {
         ItemStack head = new ItemStack(playerIn.getItemStackFromSlot(EntityEquipmentSlot.MAINHAND).getItem());
         if (head.getItem() != Items.AIR) {
            return false;
         }

         if (this.checkBlocks(worldIn, pos, (BlockEvolutionLure.EnumType)state.getValue(VARIANT))) {
            worldIn.setBlockState(pos.north(3).east(3), Blocks.AIR.getDefaultState());
            worldIn.setBlockState(pos.north(3).west(3), Blocks.AIR.getDefaultState());
            worldIn.setBlockState(pos.south(3).east(3), Blocks.AIR.getDefaultState());
            worldIn.setBlockState(pos.south(3).west(3), Blocks.AIR.getDefaultState());
            SRPMain.network
               .sendToAll(
                  new SRPPacketParticle(
                     (double)pos.north(3).east(3).getX() + 0.5,
                     (double)pos.getY(),
                     (double)pos.north(3).east(3).getZ() + 0.5,
                     0.5F,
                     0.5F,
                     (byte)2
                  )
               );
            SRPMain.network
               .sendToAll(
                  new SRPPacketParticle(
                     (double)pos.north(3).west(3).getX() + 0.5,
                     (double)pos.getY(),
                     (double)pos.north(3).west(3).getZ() + 0.5,
                     0.5F,
                     0.5F,
                     (byte)2
                  )
               );
            SRPMain.network
               .sendToAll(
                  new SRPPacketParticle(
                     (double)pos.south(3).east(3).getX() + 0.5,
                     (double)pos.getY(),
                     (double)pos.south(3).east(3).getZ() + 0.5,
                     0.5F,
                     0.5F,
                     (byte)2
                  )
               );
            SRPMain.network
               .sendToAll(
                  new SRPPacketParticle(
                     (double)pos.south(3).west(3).getX() + 0.5,
                     (double)pos.getY(),
                     (double)pos.south(3).west(3).getZ() + 0.5,
                     0.5F,
                     0.5F,
                     (byte)2
                  )
               );
            playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lurec", new Object[0]), true);
            SRPSaveData data = SRPSaveData.get(worldIn);
            switch ((BlockEvolutionLure.EnumType)state.getValue(VARIANT)) {
               case EIGHT:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueEightCool, true, worldIn, true);
                  break;
               case FIVE:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueFiveCool, true, worldIn, true);
                  break;
               case FOUR:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueFourCool, true, worldIn, true);
                  break;
               case ONE:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueOneCool, true, worldIn, true);
                  break;
               case SEVEN:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueSevenCool, true, worldIn, true);
                  break;
               case SIX:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueSixCool, true, worldIn, true);
                  break;
               case THREE:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueThreeCool, true, worldIn, true);
                  break;
               case TWO:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueTwoCool, true, worldIn, true);
                  break;
               case NINE:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueNineCool, true, worldIn, true);
                  break;
               case TEN:
                  data.setTotalKills(worldIn.provider.getDimension(), -SRPConfigSystems.luredValueTenCool, true, worldIn, true);
            }

            if (!playerIn.capabilities.disableDamage && SRPConfigSystems.useScent) {
               EntityParasiticScent sss = new EntityParasiticScent(worldIn);
               sss.setScentLevel(this.getLevelByPhase(state));
               sss.copyLocationAndAnglesFrom(playerIn);
               sss.setTargetToKill(playerIn, false);
               sss.setDieToE(true);
               sss.setCanFollow(true);
               worldIn.spawnEntity(sss);
            }

            worldIn.addWeatherEffect(
               new EntityLightningBolt(worldIn, (double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5, true)
            );
         } else {
            SRPSaveData data = SRPSaveData.get(worldIn);
            if (data.getEvolutionPhase(worldIn.provider.getDimension()) <= -1) {
               return false;
            }

            switch ((BlockEvolutionLure.EnumType)state.getValue(VARIANT)) {
               case EIGHT:
                  data.setCooldown(SRPConfigSystems.luredValueEight + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
                  break;
               case FIVE:
                  data.setCooldown(SRPConfigSystems.luredValueFive + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
                  break;
               case FOUR:
                  data.setCooldown(SRPConfigSystems.luredValueFour + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
                  break;
               case ONE:
                  data.setCooldown(SRPConfigSystems.luredValueOne + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
                  break;
               case SEVEN:
                  data.setCooldown(SRPConfigSystems.luredValueSeven + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
                  break;
               case SIX:
                  data.setCooldown(SRPConfigSystems.luredValueSix + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
                  break;
               case THREE:
                  data.setCooldown(SRPConfigSystems.luredValueThree + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
                  break;
               case TWO:
                  data.setCooldown(SRPConfigSystems.luredValueTwo + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
               case NINE:
                  data.setCooldown(SRPConfigSystems.luredValueNine + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
               case TEN:
                  data.setCooldown(SRPConfigSystems.luredValueTen + data.getCooldown(worldIn, worldIn.provider.getDimension()), worldIn, worldIn.provider.getDimension());
                  playerIn.sendStatusMessage(new TextComponentTranslation("message.srparasites.lureb", new Object[0]), true);
            }
         }

         worldIn.setBlockState(pos, Blocks.AIR.getDefaultState());

         for (int i = 0; i <= 3; i++) {
            SRPMain.network
               .sendToAll(
                  new SRPPacketParticle((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5, 0.5F, 0.5F, (byte)2)
               );
         }
      }

      return super.onBlockActivated(worldIn, pos, state, playerIn, hand, facing, hitX, hitY, hitZ);
   }

   public int damageDropped(IBlockState state) {
      return this.getMetaFromState(state);
   }

   public void getSubBlocks(CreativeTabs itemIn, NonNullList<ItemStack> items) {
      for (BlockEvolutionLure.EnumType variant : BlockEvolutionLure.EnumType.values()) {
         items.add(new ItemStack(this, 1, variant.ordinal()));
      }
   }

   public IBlockState getStateFromMeta(int meta) {
      return this.getDefaultState().withProperty(VARIANT, BlockEvolutionLure.EnumType.values()[meta]);
   }

   public int getMetaFromState(IBlockState state) {
      return ((BlockEvolutionLure.EnumType)state.getValue(VARIANT)).ordinal();
   }

   public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
      return new ItemStack(Item.getItemFromBlock(this), 1, this.getMetaFromState(world.getBlockState(pos)));
   }

   protected BlockStateContainer createBlockState() {
      return new BlockStateContainer(this, new IProperty[]{VARIANT});
   }

   @Override
   public Enum[] getVariants() {
      return BlockEvolutionLure.EnumType.values();
   }

   @Override
   public ItemBlock getItemBlock() {
      return new ItemBlockVariant(this);
   }

   public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand) {
   }

   public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      IBlockState data = this.getStateFromMeta(stack.getMetadata());
      int i = 0;
      switch ((BlockEvolutionLure.EnumType)data.getValue(VARIANT)) {
         case EIGHT:
            i = SRPConfigSystems.luredValueEight;
            break;
         case FIVE:
            i = SRPConfigSystems.luredValueFive;
            break;
         case FOUR:
            i = SRPConfigSystems.luredValueFour;
            break;
         case ONE:
            i = SRPConfigSystems.luredValueOne;
            break;
         case SEVEN:
            i = SRPConfigSystems.luredValueSeven;
            break;
         case SIX:
            i = SRPConfigSystems.luredValueSix;
            break;
         case THREE:
            i = SRPConfigSystems.luredValueThree;
            break;
         case TWO:
            i = SRPConfigSystems.luredValueTwo;
            break;
         case NINE:
            i = SRPConfigSystems.luredValueEight;
            break;
         case TEN:
            i = SRPConfigSystems.luredValueEight;
      }

      tooltip.add(I18n.format("tooltip." + this.getTranslationKey(), new Object[]{i}));
   }

   private int getLevelByPhase(IBlockState state) {
      switch ((BlockEvolutionLure.EnumType)state.getValue(VARIANT)) {
         case EIGHT:
            return SRPConfigSystems.eightLevelDeploy;
         case FIVE:
            return SRPConfigSystems.fiveLevelDeploy;
         case FOUR:
            return SRPConfigSystems.fourLevelDeploy;
         case ONE:
            return SRPConfigSystems.oneLevelDeploy;
         case SEVEN:
            return SRPConfigSystems.sevenLevelDeploy;
         case SIX:
            return SRPConfigSystems.sixLevelDeploy;
         case THREE:
            return SRPConfigSystems.threeLevelDeploy;
         case TWO:
            return SRPConfigSystems.twoLevelDeploy;
         case NINE:
            return SRPConfigSystems.nineLevelDeploy;
         case TEN:
            return SRPConfigSystems.tenLevelDeploy;
         default:
            return 0;
      }
   }

   private boolean checkBlocks(World worldIn, BlockPos pos, BlockEvolutionLure.EnumType t) {
      // SRPMixins fix: carcass needs all lures to be the same type
      return srpmixins$isLureOfType(worldIn, pos.north(3).east(3), t)
         && srpmixins$isLureOfType(worldIn, pos.north(3).west(3), t)
         && srpmixins$isLureOfType(worldIn, pos.south(3).east(3), t)
         && srpmixins$isLureOfType(worldIn, pos.south(3).west(3), t);
   }

   private static boolean srpmixins$isLureOfType(World worldIn, BlockPos pos, BlockEvolutionLure.EnumType t) {
      IBlockState state = worldIn.getBlockState(pos);
      return state.getBlock() == SRPBlocks.evolutionLure && state.getValue(VARIANT) == t;
   }

   public static enum EnumType implements IStringSerializable {
      ONE,
      TWO,
      THREE,
      FOUR,
      FIVE,
      SIX,
      SEVEN,
      EIGHT,
      NINE,
      TEN;

      public String getName() {
         return this.name().toLowerCase();
      }

      @Override
      public String toString() {
         return this.getName();
      }
   }
}
