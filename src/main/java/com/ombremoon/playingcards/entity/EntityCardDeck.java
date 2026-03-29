package com.ombremoon.playingcards.entity;

import java.util.Optional;
import java.util.UUID;

import com.ombremoon.playingcards.client.Sounds;
import com.ombremoon.playingcards.entity.base.EntityStacked;
import com.ombremoon.playingcards.item.ItemCardCovered;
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
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData
            .defineId(EntityCardDeck.class, EntityDataSerializers.OPTIONAL_UUID);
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
        this.entityData.set(OWNER_UUID, Optional.empty());
    }

    public float getRotation() {
        return this.entityData.get(ROTATION);
    }

    public byte getSkinID() {
        return this.entityData.get(SKIN_ID);
    }

    public UUID getOwnerUUID() {
        return this.entityData.get(OWNER_UUID).isPresent() ? this.entityData.get(OWNER_UUID).get() : null;
    }

    private void createAndFillDeck(int cards) {
        Byte[] newStack = new Byte[cards];
        switch (cards) {
            case 36:
                int skipStart = 4;
                int skipEnd = 20;
                int missingCards = skipEnd - skipStart;
                for (int index = 0; index < cards + missingCards; index++) {
                    if (index >= skipStart && index < skipEnd)
                        continue;
                    int cardIdx = index >= skipEnd ? index - missingCards : index;
                    newStack[cardIdx] = (byte) (index % MAX_CARD_VALUE);
                }
                break;
            default:
                for (int index = 0; index < cards; index++) {
                    newStack[index] = (byte) (index % MAX_CARD_VALUE);
                }
                break;
        }

        this.entityData.set(STACK, newStack);
    }

    @Override
    public InteractionResult interact(Player pPlayer, InteractionHand pHand) {
        if (pHand == InteractionHand.MAIN_HAND) {
            ItemStack stack = pPlayer.getItemInHand(pHand);
            CompoundTag nbt = stack.getTag();
            if (stack.getItem() instanceof ItemCardCovered && nbt != null && nbt.hasUUID("UUID")
                    && nbt.getUUID("UUID").equals(getUUID())
                    && getStackAmount() < CardHelper.getDeckSize(getSkinID())) {
                stack.shrink(1);
                addToTop((byte) stack.getDamageValue());
                return InteractionResult.SUCCESS;
            } else if (stack.is(net.minecraft.world.item.Items.SLIME_BALL)) {
                if (getOwnerUUID() == null) {
                    this.entityData.set(OWNER_UUID, Optional.of(pPlayer.getUUID()));
                    if (level().isClientSide()) {
                        ChatHelper.showActionBarMessage(
                                Component.translatable("message.owner_set").withStyle(ChatFormatting.GREEN));
                    }
                } else {
                    this.entityData.set(OWNER_UUID, Optional.empty());
                    if (level().isClientSide()) {
                        ChatHelper.showActionBarMessage(
                                Component.translatable("message.owner_unset").withStyle(ChatFormatting.GREEN));
                    }
                }
                return InteractionResult.SUCCESS;
            } else if (getStackAmount() > 0) {
                int cardID = getTopStackID();

                ItemStack card = new ItemStack(Items.CARD_COVERED.get());
                card.setDamageValue(cardID);
                ItemHelper.getNBT(card).putUUID("UUID", getUUID());
                ItemHelper.getNBT(card).putByte("SkinID", this.entityData.get(SKIN_ID));
                ItemHelper.getNBT(card).putBoolean("Covered", true);

                if (!level().isClientSide()) {
                    ItemHelper.addStackOrSpawn(level(), pPlayer, card);
                    ReferenceUtil.addReference(this, pPlayer);
                } else {
                    Sounds.playFlipSound(level(), getX(), getY(), getZ());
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
                if (getOwnerUUID() == null
                        || player.getUUID().equals(getOwnerUUID())) {
                    ItemStack deck = new ItemStack(Items.CARD_DECK.get());
                    ItemHelper.getNBT(deck).putByte("SkinID", this.entityData.get(SKIN_ID));

                    ItemHelper.addStackOrSpawn(level(), player, deck);
                    discard();
                } else if (level().isClientSide()) {
                    ChatHelper.showActionBarMessage(
                            Component.translatable("message.owner_remove_error").withStyle(ChatFormatting.RED));
                }
            } else {
                shuffleStack();
                if (level().isClientSide()) {
                    ChatHelper.showActionBarMessage(
                            Component.translatable("message.stack_shuffled").withStyle(ChatFormatting.BLUE));
                }
            }

            return false;
        }

        return false;
    }

    @Override
    public void moreData() {
        this.entityData.define(ROTATION, 0F);
        this.entityData.define(SKIN_ID, (byte) 0);
        this.entityData.define(OWNER_UUID, Optional.empty());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.entityData.set(ROTATION, compoundTag.getFloat("Rotation"));
        this.entityData.set(SKIN_ID, compoundTag.getByte("SkinID"));
        this.entityData.set(OWNER_UUID, Optional.of(compoundTag.getUUID("OwnerID")));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putFloat("Rotation", this.entityData.get(ROTATION));
        compoundTag.putByte("SkinID", this.entityData.get(SKIN_ID));
        compoundTag.putUUID("OwnerID", getOwnerUUID());
    }

    @Override
    public void remove(RemovalReason arg) {
        if (!level().isClientSide()) {
            for (Entity entity : ReferenceUtil.getReferencing((ServerLevel) level(), this)) {
                if (entity instanceof Player player) {
                    player.getInventory().clearOrCountMatchingItems(
                            stack -> stack.hasTag() && stack.getTag().hasUUID("UUID")
                                    && stack.getTag().getUUID("UUID").equals(getUUID()),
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
