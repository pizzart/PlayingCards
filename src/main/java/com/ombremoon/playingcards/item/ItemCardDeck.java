package com.ombremoon.playingcards.item;

import com.ombremoon.playingcards.data.Decks;
import com.ombremoon.playingcards.data.Decks.Deck;
import com.ombremoon.playingcards.entity.EntityCardDeck;
import com.ombremoon.playingcards.item.base.ItemBase;
import com.ombremoon.playingcards.util.ItemHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemCardDeck extends ItemBase {
    public ItemCardDeck() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents,
            TooltipFlag pIsAdvanced) {
        CompoundTag nbt = ItemHelper.getNBT(pStack);
        byte skinId = nbt.getByte("SkinID");
        pTooltipComponents.add(Component.translatable("card.deck_size", Decks.getDeck(skinId).getSize())
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public Component getName(ItemStack stack) {
        Deck deck = Decks.getDeck(ItemHelper.getNBT(stack).getByte("SkinID"));
        return deck.name().copy().append(" ")
                .append(super.getName(stack)).withStyle(style -> style.withColor(deck.color()));
    }

    public void fillItemGroup(CreativeModeTab.Output output) {
        for (byte colorID = 0; colorID < Decks.size(); colorID++) {
            ItemStack stack = new ItemStack(this);
            CompoundTag nbt = ItemHelper.getNBT(stack);

            nbt.putByte("SkinID", colorID);
            output.accept(stack);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext pContext) {
        Level world = pContext.getLevel();
        if (!world.isClientSide) {
            CompoundTag nbt = ItemHelper.getNBT(pContext.getItemInHand());
            EntityCardDeck cardDeck = new EntityCardDeck(world, pContext.getClickLocation(), pContext.getRotation(),
                    nbt.getByte("SkinID"));
            world.addFreshEntity(cardDeck);
            pContext.getItemInHand().shrink(1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }
}
