package com.ombremoon.playingcards.entity;

import com.ombremoon.playingcards.entity.base.EntityStacked;
import com.ombremoon.playingcards.registry.EntityTypes;
import com.ombremoon.playingcards.registry.Items;
import com.ombremoon.playingcards.util.CardHelper;
import com.ombremoon.playingcards.util.ChatHelper;
import com.ombremoon.playingcards.util.ItemHelper;
import com.ombremoon.playingcards.util.ReferenceUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class EntityCardDeck extends EntityStacked {
    private static final EntityDataAccessor<Float> ROTATION = SynchedEntityData.defineId(EntityCardDeck.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> SKIN_ID = SynchedEntityData.defineId(EntityCardDeck.class,
            EntityDataSerializers.BYTE);

    public EntityCardDeck(EntityType<? extends EntityCardDeck> type, Level world) {
        super(type, world);
    }

    public EntityCardDeck(Level world, Vec3 position, float rotation, byte skinID) {
        super(EntityTypes.CARD_DECK.get(), world, position);

        int cards = CardHelper.getDeckSize(skinID);
        createAndFillDeck(cards);
        shuffleStack();

        this.entityData.set(ROTATION, rotation);
        this.entityData.set(SKIN_ID, skinID);
    }

    public float getRotation() {
        return this.entityData.get(ROTATION);
    }

    public byte getSkinID() {
        return this.entityData.get(SKIN_ID);
    }

    private void createAndFillDeck(int cards) {
        Byte[] newStack = new Byte[cards];
        // kind of hacky, will add an array/map if more are needed
        if (cards == 36) {
            for (byte index = 0; index < 4; index++) {
                newStack[index] = index;
            }
            for (byte index = 20; index < cards; index++) {
                newStack[index] = index;
            }
        } else {
            for (byte index = 0; index < cards; index++) {
                newStack[index] = index;
            }
        }

        this.entityData.set(STACK, newStack);
    }

    @Override
    public InteractionResult interact(Player pPlayer, InteractionHand pHand) {
        if (pHand == InteractionHand.MAIN_HAND) {
            ItemStack item = pPlayer.getItemInHand(pHand);
            CompoundTag nbt = item.getTag();
            if (nbt.hasUUID("UUID") && nbt.getUUID("UUID") == getUUID()
                    && getStackAmount() < CardHelper.getDeckSize(getSkinID())) {
                addToTop((byte) item.getDamageValue());
            } else if (getStackAmount() > 0) {
                int cardID = getTopStackID();

                ItemStack card = new ItemStack(Items.CARD_COVERED.get());
                card.setDamageValue(cardID);
                ItemHelper.getNBT(card).putUUID("UUID", getUUID());
                ItemHelper.getNBT(card).putByte("SkinID", this.entityData.get(SKIN_ID));
                ItemHelper.getNBT(card).putBoolean("Covered", true);

                if (!level().isClientSide) {
                    ItemHelper.addStackOrSpawn(level(), pPlayer, card);
                    ReferenceUtil.addReference(this, pPlayer);
                }

                removeFromTop();

                return InteractionResult.SUCCESS;
            } else if (level().isClientSide())
                ChatHelper.showActionBarMessage(
                        Component.translatable("message.stack_empty").withStyle(ChatFormatting.RED));
        }

        return InteractionResult.FAIL;
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (pSource.getDirectEntity() instanceof Player player) {
            if (player.isCrouching()) {
                ItemStack deck = new ItemStack(Items.CARD_DECK.get());
                ItemHelper.getNBT(deck).putByte("SkinID", this.entityData.get(SKIN_ID));

                ItemHelper.addStackOrSpawn(level(), player, deck);
                discard();
            } else {
                shuffleStack();
                if (level().isClientSide())
                    ChatHelper.showActionBarMessage(
                            Component.translatable("message.stack_shuffled").withStyle(ChatFormatting.BLUE));
            }

            return false;
        }

        return false;
    }

    @Override
    public void moreData() {
        this.entityData.define(ROTATION, 0F);
        this.entityData.define(SKIN_ID, (byte) 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.entityData.set(ROTATION, compoundTag.getFloat("Rotation"));
        this.entityData.set(SKIN_ID, compoundTag.getByte("SkinID"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putFloat("Rotation", this.entityData.get(ROTATION));
        compoundTag.putByte("SkinID", this.entityData.get(SKIN_ID));
    }

    @Override
    public void remove(RemovalReason arg) {
        if (!level().isClientSide()) {
            for (Entity entity : ReferenceUtil.getReferencing((ServerLevel) level(), this)) {
                if (entity instanceof Player player) {
                    player.getInventory().clearOrCountMatchingItems(
                            stack -> stack.hasTag() && stack.getTag().hasUUID("UUID")
                                    && stack.getTag().getUUID("UUID") == getUUID(),
                            Integer.MAX_VALUE,
                            player.inventoryMenu.getCraftSlots());
                } else {
                    entity.discard();
                    entity.onRemovedFromWorld();
                }
            }
        }
        super.remove(arg);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
