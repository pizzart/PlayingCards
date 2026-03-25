package com.ombremoon.playingcards.registry;

import com.ombremoon.playingcards.block.entity.BetBlockEntity;
import com.ombremoon.playingcards.main.PCReference;
import com.ombremoon.playingcards.block.entity.TileEntityPokerTable;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BlockEntityTypes {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PCReference.MOD_ID);

    public static final RegistryObject<BlockEntityType<TileEntityPokerTable>> POKER_TABLE = BLOCK_ENTITY_TYPES.register("poker_table", () -> BlockEntityType.Builder.of(TileEntityPokerTable::new, Items.POKER_TABLE.get()).build(null));
    public static final RegistryObject<BlockEntityType<BetBlockEntity>> BET_BLOCK = BLOCK_ENTITY_TYPES.register("bet_block", () -> BlockEntityType.Builder.of(BetBlockEntity::new, Items.BET_BLOCK.get()).build(null));

    public static void init(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
