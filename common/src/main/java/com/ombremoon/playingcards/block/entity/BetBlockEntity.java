package com.ombremoon.playingcards.block.entity;

import com.ombremoon.playingcards.block.BetBlock;
import com.ombremoon.playingcards.registry.BlockEntityTypes;
import com.ombremoon.playingcards.menus.BetBlockMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public class BetBlockEntity extends BaseContainerBlockEntity {
    private final ItemStackHandlerExt items = createUnSidedHandler();
    private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
        protected void onOpen(Level p_155062_, BlockPos p_155063_, BlockState p_155064_) {
            BetBlockEntity.this.playSound(p_155064_, SoundEvents.BARREL_OPEN);
            BetBlockEntity.this.updateBlockState(p_155064_, true);
        }

        protected void onClose(Level p_155072_, BlockPos p_155073_, BlockState p_155074_) {
            BetBlockEntity.this.playSound(p_155074_, SoundEvents.BARREL_CLOSE);
            BetBlockEntity.this.updateBlockState(p_155074_, false);
        }

        protected void openerCountChanged(Level p_155066_, BlockPos p_155067_, BlockState p_155068_, int p_155069_, int p_155070_) {
        }

        protected boolean isOwnContainer(Player p_155060_) {
            if (p_155060_.containerMenu instanceof BetBlockMenu) {
                Container container = ((BetBlockMenu)p_155060_.containerMenu).getContainer();
                return container == BetBlockEntity.this;
            } else {
                return false;
            }
        }
    };

    public BetBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntityTypes.BET_BLOCK.get(), pPos, pBlockState);
    }

    @Override
    protected ItemStackHandlerExt createUnSidedHandler() {
        return new ItemStackHandlerExt(this.getContainerSize());
    }

    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        pTag.put("Items", this.items.serializeNBT());
//        ContainerHelper.saveAllItems(pTag, this.items);
    }

    public void load(CompoundTag pTag) {
        super.load(pTag);
        if (pTag.contains("Items")) this.items.deserializeNBT(pTag.getCompound("Items"));
//        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
//        ContainerHelper.loadAllItems(pTag, this.items);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        if (tag != null) {
            load(tag);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public boolean isEmpty() {
        return this.getItems().isEmpty();
    }

    @Override
    public ItemStack getItem(int i) {
        return this.getItems().getStackInSlot(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        ItemStack itemStack = i >= 0 && i < this.items.getSlots() && !this.items.getStackInSlot(i).isEmpty() && j > 0 ? this.items.getStackInSlot(i).split(j) : ItemStack.EMPTY;
        if (!itemStack.isEmpty()) {
            this.setChanged();
        }

        return itemStack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int i) {
        ItemStack prev = this.items.getStackInSlot(i);
        this.items.setStackInSlot(i, ItemStack.EMPTY);
        return prev;
    }

    @Override
    public void setItem(int i, ItemStack arg) {
        if (arg.getCount() > this.getMaxStackSize()) {
            arg.setCount(this.getMaxStackSize());
        }
        this.getItems().setStackInSlot(i, arg);
//        this.getItems().set(i, arg);
//        if (arg.getCount() > this.getMaxStackSize()) {
//            arg.setCount(this.getMaxStackSize());
//        }
//
//        this.setChanged();
    }

    @Override
    public boolean stillValid(Player arg) {
        return Container.stillValidBlockEntity(this, arg);
    }

    /**
     * Returns the number of slots in the inventory.
     */
    public int getContainerSize() {
        return 54;
    }

    protected ItemStackHandlerExt getItems() {
        return this.items;
    }

    protected Component getDefaultName() {
        return Component.translatable("container.bet");
    }

    protected AbstractContainerMenu createMenu(int pId, Inventory pPlayer) {
        return new BetBlockMenu(pId, pPlayer, this);
    }

    public void startOpen(Player pPlayer) {
        if (!this.remove && !pPlayer.isSpectator()) {
            this.openersCounter.incrementOpeners(pPlayer, this.getLevel(), this.getBlockPos(), this.getBlockState());
        }

    }

    public void stopOpen(Player pPlayer) {
        if (!this.remove && !pPlayer.isSpectator()) {
            this.openersCounter.decrementOpeners(pPlayer, this.getLevel(), this.getBlockPos(), this.getBlockState());
        }

    }

    public void recheckOpen() {
        if (!this.remove) {
            this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
        }

    }

    void updateBlockState(BlockState pState, boolean pOpen) {
        this.level.setBlock(this.getBlockPos(), pState.setValue(BetBlock.OPEN, Boolean.valueOf(pOpen)), 3);
    }

    void playSound(BlockState pState, SoundEvent pSound) {
        Vec3i vec3i = pState.getValue(BetBlock.FACING).getNormal();
        double d0 = (double)this.worldPosition.getX() + 0.5D + (double)vec3i.getX() / 2.0D;
        double d1 = (double)this.worldPosition.getY() + 0.5D + (double)vec3i.getY() / 2.0D;
        double d2 = (double)this.worldPosition.getZ() + 0.5D + (double)vec3i.getZ() / 2.0D;
        this.level.playSound(null, d0, d1, d2, pSound, SoundSource.BLOCKS, 0.5F, this.level.random.nextFloat() * 0.1F + 0.9F);
    }

    @Override
    public void clearContent() {
        this.getItems().clear();
    }

    public class ItemStackHandlerExt extends ItemStackHandler {
        public ItemStackHandlerExt(int containerSize) {
            super(containerSize);
        }

        @Override
        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }

        public boolean isEmpty() {
            return stacks.stream().allMatch(ItemStack::isEmpty);
        }

        public void clear() {
            stacks.clear();
        }
    }
}
