package com.ombremoon.playingcards.registry;

import com.google.common.base.Suppliers;
import com.ombremoon.playingcards.entity.*;
import com.ombremoon.playingcards.main.CommonClass;
import com.ombremoon.playingcards.main.PCReference;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class EntityTypes {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(PCReference.MOD_ID,
            Registries.ENTITY_TYPE);

    public static final RegistrySupplier<EntityType<EntityCard>> CARD = ENTITY_TYPES.register("card",
            Suppliers.memoize(
                    () -> EntityType.Builder.<EntityCard>of(EntityCard::new, MobCategory.MISC).sized(0.5F, 0.5F)
                            .build(CommonClass.customLocation("card").toString())));
    public static final RegistrySupplier<EntityType<EntityCardDeck>> CARD_DECK = ENTITY_TYPES.register("card_deck",
            Suppliers.memoize(
                    () -> EntityType.Builder.<EntityCardDeck>of(EntityCardDeck::new, MobCategory.MISC).sized(0.5F, 0.5F)
                            .build(CommonClass.customLocation("card_deck").toString())));
    public static final RegistrySupplier<EntityType<EntityPokerChip>> POKER_CHIP = ENTITY_TYPES.register("poker_chip",
            Suppliers.memoize(
                    () -> EntityType.Builder.<EntityPokerChip>of(EntityPokerChip::new, MobCategory.MISC)
                            .sized(0.3F, 0.3F)
                            .build(CommonClass.customLocation("poker_chip").toString())));
    public static final RegistrySupplier<EntityType<EntityDice>> DICE = ENTITY_TYPES.register("dice",
            Suppliers.memoize(
                    () -> EntityType.Builder.<EntityDice>of(EntityDice::new, MobCategory.MISC).sized(0.3F, 0.3F)
                            .build(CommonClass.customLocation("dice").toString())));
    public static final RegistrySupplier<EntityType<EntitySeat>> SEAT = ENTITY_TYPES.register("seat",
            Suppliers.memoize(
                    () -> EntityType.Builder.<EntitySeat>of(EntitySeat::new, MobCategory.MISC).sized(0, 0)
                            .build(CommonClass.customLocation("seat").toString())));
}
