package com.dhanantry.scapeandrunparasites.util.handlers;

import net.minecraftforge.event.entity.player.PlayerEvent.StartTracking;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * SRPMixins fix: sync destroyed tendril state to tracking clients.
 * Parasites with tendrils were having them visually regain them on chunk reload
 * because tracked players never got the entity status update.
 */
@EventBusSubscriber(modid = "srparasites")
public class SRPTendrilSync {
   public interface ISyncsTendrils {
      void srpmixins$onTracking();
   }

   @SubscribeEvent
   public static void onPlayerStartTracking(StartTracking event) {
      if (event.getTarget() instanceof ISyncsTendrils) {
         ((ISyncsTendrils)event.getTarget()).srpmixins$onTracking();
      }
   }
}
