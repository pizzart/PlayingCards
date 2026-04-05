package com.ombremoon.playingcards.registry;

import com.ombremoon.playingcards.block.entity.BettingLineBlockEntity;
import com.ombremoon.playingcards.main.PCReference;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;

import com.ombremoon.playingcards.block.entity.PokerTableBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class BlockEntityTypes {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister
            .create(PCReference.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<PokerTableBlockEntity>> POKER_TABLE = BLOCK_ENTITY_TYPES
            .register("poker_table",
                    () -> BlockEntityType.Builder.of(PokerTableBlockEntity::new, Items.POKER_TABLE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<BettingLineBlockEntity>> BET_BLOCK = BLOCK_ENTITY_TYPES
            .register(
                    "bet_block",
                    () -> BlockEntityType.Builder.of(BettingLineBlockEntity::new, Items.BETTING_LINE.get())
                            .build(null));
}
