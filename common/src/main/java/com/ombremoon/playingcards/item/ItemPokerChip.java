package com.ombremoon.playingcards.item;

import com.ombremoon.playingcards.entity.EntityPokerChip;
import com.ombremoon.playingcards.registry.Items;
import com.ombremoon.playingcards.item.base.ItemBase;
import com.ombremoon.playingcards.block.entity.PokerTableBlockEntity;
import com.ombremoon.playingcards.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class ItemPokerChip extends ItemBase {

    private final byte chipID;
    private final int value;

    public ItemPokerChip(byte chipID, int value) {
        super(new Properties());
        this.chipID = chipID;
        this.value = value;
    }

    public byte getChipID() {
        return this.chipID;
    }

    public static Item getPokerChip(byte pokerChipID) {
        return switch (pokerChipID) {
            case 1 -> Items.POKER_CHIP_RED.get();
            case 2 -> Items.POKER_CHIP_BLUE.get();
            case 3 -> Items.POKER_CHIP_GREEN.get();
            case 4 -> Items.POKER_CHIP_BLACK.get();
            default -> Items.POKER_CHIP_WHITE.get();
        };

    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents,
            TooltipFlag pIsAdvanced) {
        CompoundTag nbt = ItemHelper.getNBT(pStack);

        if (nbt.hasUUID("OwnerID")) {
            pTooltipComponents.add(Component
                    .literal(ChatFormatting.GRAY + "Owner: " + ChatFormatting.GOLD + nbt.getString("OwnerName")));
        }

        else
            pTooltipComponents
                    .add(Component.literal(ChatFormatting.GRAY + "Owner: " + ChatFormatting.GOLD + "Not set"));

        pTooltipComponents.add(Component.literal(ChatFormatting.GRAY + "Value (1): " + ChatFormatting.GOLD + value));

        if (pStack.getCount() > 1) {
            pTooltipComponents.add(Component.literal(ChatFormatting.GRAY + "Value (" + pStack.getCount() + "): "
                    + ChatFormatting.GOLD + StringHelper.printCommas(value * pStack.getCount())));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack heldItem = pPlayer.getItemInHand(pUsedHand);

        if (pPlayer.isCrouching()) {
            CompoundTag nbt = ItemHelper.getNBT(heldItem);

            if (!nbt.hasUUID("OwnerID")) {
                nbt.putUUID("OwnerID", pPlayer.getUUID());
                nbt.putString("OwnerName", pPlayer.getDisplayName().getString());

                if (pLevel.isClientSide)
                    ChatHelper.showActionBarMessage(
                            Component.translatable("message.poker_chip_owner_set").withStyle(ChatFormatting.GREEN));
            } else if (pLevel.isClientSide)
                ChatHelper.showActionBarMessage(
                        Component.translatable("message.poker_chip_owner_error").withStyle(ChatFormatting.RED));
            return InteractionResultHolder.success(heldItem);
        }

        return InteractionResultHolder.fail(heldItem);
    }

    @Override
    public InteractionResult useOn(UseOnContext pContext) {

        Player player = pContext.getPlayer();

        if (player != null) {

            if (!player.isCrouching()) {

                Level world = pContext.getLevel();
                Location location = new Location(world, pContext.getClickedPos());

                CompoundTag nbt = ItemHelper.getNBT(pContext.getItemInHand());

                if (nbt.hasUUID("OwnerID")) {

                    UUID ownerID = nbt.getUUID("OwnerID");
                    String ownerName = nbt.getString("OwnerName");

                    if (location.getBlockState().hasBlockEntity()) {

                        BlockEntity tileEntity = location.getTileEntity();

                        if (tileEntity instanceof PokerTableBlockEntity pokerTable) {

                            if (!ownerID.equals(pokerTable.getOwnerID())) {

                                if (world.isClientSide)
                                    ChatHelper.showActionBarMessage(
                                            Component.translatable("message.poker_chip_table_error")
                                                    .withStyle(ChatFormatting.RED));
                                return InteractionResult.PASS;
                            }
                        }
                    }

                    EntityPokerChip chip = new EntityPokerChip(world, pContext.getClickLocation(), ownerID, ownerName,
                            chipID);
                    world.addFreshEntity(chip);
                    pContext.getItemInHand().shrink(1);
                }

                else if (world.isClientSide)
                    ChatHelper.showActionBarMessage(
                            Component.translatable("message.poker_chip_owner_missing").withStyle(ChatFormatting.RED));

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }
}
