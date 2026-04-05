package com.ombremoon.playingcards.block.entity;

import com.ombremoon.playingcards.registry.BlockEntityTypes;
import com.ombremoon.playingcards.block.entity.base.BlockEntityBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public class PokerTableBlockEntity extends BlockEntityBase {

    private UUID ownerID;
    private String ownerName;

    public PokerTableBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
    }

    public PokerTableBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntityTypes.POKER_TABLE.get(), pPos, pBlockState);
    }

    public void setOwner(Player player) {
        this.ownerID = player.getUUID();
        this.ownerName = player.getDisplayName().getString();
    }

    public UUID getOwnerID() {
        return this.ownerID;
    }

    @Override
    public void load(CompoundTag pTag) {
        ownerID = pTag.getUUID("OwnerID");
        ownerName = pTag.getString("OwnerName");
        super.load(pTag);
    }

    @Override
    public void saveAdditional(CompoundTag nbt) {
        nbt.putUUID("OwnerID", ownerID);
        nbt.putString("OwnerName", ownerName);
        super.saveAdditional(nbt);
    }

    @Override
    protected Component getDefaultName() {
        return null;
    }

    @Override
    protected AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory) {
        return null;
    }

    @Override
    public int getContainerSize() {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public ItemStack getItem(int pSlot) {
        return null;
    }

    @Override
    public ItemStack removeItem(int pSlot, int pAmount) {
        return null;
    }

    @Override
    public ItemStack removeItemNoUpdate(int pSlot) {
        return null;
    }

    @Override
    public void setItem(int pSlot, ItemStack pStack) {

    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return false;
    }

    @Override
    public void clearContent() {

    }
}
