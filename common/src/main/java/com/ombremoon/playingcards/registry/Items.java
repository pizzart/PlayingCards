package com.ombremoon.playingcards.registry;

import java.util.Iterator;

import com.ombremoon.playingcards.block.BettingLineBlock;
import com.ombremoon.playingcards.block.BarStoolBlock;
import com.ombremoon.playingcards.block.PokerTableBlock;
import com.ombremoon.playingcards.block.base.BlockItemBase;
import com.ombremoon.playingcards.item.ItemCard;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.item.ItemCardDeck;
import com.ombremoon.playingcards.item.ItemPokerChip;
import com.ombremoon.playingcards.main.PCReference;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class Items {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(PCReference.MOD_ID,
            Registries.BLOCK);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(PCReference.MOD_ID, Registries.ITEM);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(PCReference.MOD_ID,
            Registries.CREATIVE_MODE_TAB);

    // ----- BLOCKS ------\\

    public static final RegistrySupplier<Block> POKER_TABLE = BLOCKS.register("poker_table", PokerTableBlock::new);
    public static final RegistrySupplier<Block> BETTING_LINE = BLOCKS.register("betting_line", BettingLineBlock::new);
    public static final RegistrySupplier<Block> BAR_STOOL = BLOCKS.register("bar_stool", BarStoolBlock::new);
    public static final RegistrySupplier<Item> POKER_TABLE_ITEM = ITEMS.register("poker_table",
            () -> new BlockItemBase(POKER_TABLE.get()));
    public static final RegistrySupplier<Item> BET_BLOCK_ITEM = ITEMS.register("bet_block",
            () -> new BlockItemBase(BETTING_LINE.get()));
    public static final RegistrySupplier<Item> BAR_STOOL_ITEM = ITEMS.register("bar_stool",
            () -> new BlockItemBase(BAR_STOOL.get()));

    // public static final RegistryObject<Block> CASINO_CARPET_SPACE =
    // BLOCKS.register("casino_carpet_space", BlockCasinoCarpet::new);
    // public static final RegistryObject<Item> CASINO_CARPET_SPACE_ITEM =
    // ITEMS.register("casino_carpet_space", () -> new
    // BlockItemBase(CASINO_CARPET_SPACE.get()));

    // ----- ITEMS ------\\

    public static final RegistrySupplier<Item> CARD_DECK = ITEMS.register("card_deck", ItemCardDeck::new);
    public static final RegistrySupplier<Item> CARD_COVERED = ITEMS.register("card_covered", ItemCardCovered::new);
    public static final RegistrySupplier<Item> CARD = ITEMS.register("card", ItemCard::new);

    public static final RegistrySupplier<Item> POKER_CHIP_WHITE = ITEMS.register("poker_chip_white",
            () -> new ItemPokerChip((byte) 0, 1));
    public static final RegistrySupplier<Item> POKER_CHIP_RED = ITEMS.register("poker_chip_red",
            () -> new ItemPokerChip((byte) 1, 5));
    public static final RegistrySupplier<Item> POKER_CHIP_BLUE = ITEMS.register("poker_chip_blue",
            () -> new ItemPokerChip((byte) 2, 10));
    public static final RegistrySupplier<Item> POKER_CHIP_GREEN = ITEMS.register("poker_chip_green",
            () -> new ItemPokerChip((byte) 3, 25));
    public static final RegistrySupplier<Item> POKER_CHIP_BLACK = ITEMS.register("poker_chip_black",
            () -> new ItemPokerChip((byte) 4, 100));

    public static final RegistrySupplier<CreativeModeTab> TAB = TABS.register(PCReference.MOD_ID,
            () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup." + PCReference.MOD_ID + ".tab"))
                    .icon(() -> new ItemStack(CARD.get()))
                    .displayItems(
                            (itemDisplayParameters, output) -> {
                                Iterator<RegistrySupplier<Item>> it = ITEMS.iterator();
                                while (it.hasNext()) {
                                    var i = it.next();
                                    if (i.get() instanceof ItemCardCovered)
                                        continue;

                                    if (i.get() instanceof ItemCardDeck deck) {
                                        deck.fillItemGroup(output);
                                    } else {
                                        output.accept(new ItemStack(i.get()));
                                    }
                                }
                            })
                    .build());

    // public static final RegistryObject<Item> DICE_WHITE =
    // ITEMS.register("dice_white", ItemDice::new);
}
