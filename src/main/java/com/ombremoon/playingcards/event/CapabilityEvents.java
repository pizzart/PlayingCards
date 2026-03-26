package com.ombremoon.playingcards.event;

import com.ombremoon.playingcards.capabilities.ReferenceProvider;
import com.ombremoon.playingcards.entity.EntityCardDeck;
import com.ombremoon.playingcards.main.PCReference;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PCReference.MOD_ID)
public class CapabilityEvents {
    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityCardDeck) {
            event.addCapability(
                    ReferenceProvider.ID,
                    new ReferenceProvider()
            );
        }
    }
}
