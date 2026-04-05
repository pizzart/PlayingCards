package com.ombremoon.playingcards.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.ombremoon.playingcards.client.Sounds;
import com.ombremoon.playingcards.data.DataSerializers;
import com.ombremoon.playingcards.data.Decks;
import com.ombremoon.playingcards.entity.base.EntityStacked;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.registry.EntityTypes;
import com.ombremoon.playingcards.registry.Items;
import com.ombremoon.playingcards.util.ArrayHelper;
import com.ombremoon.playingcards.util.ChatHelper;
import com.ombremoon.playingcards.util.ItemHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EntityCardDeck extends EntityStacked {
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData
            .defineId(EntityCardDeck.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> ROTATION = SynchedEntityData.defineId(EntityCardDeck.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> SKIN_ID = SynchedEntityData.defineId(EntityCardDeck.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Set<UUID>> REFERENCES = SynchedEntityData.defineId(
            EntityCardDeck.class,
            DataSerializers.REFERENCES);

    public static final Item LOCK_ITEM = net.minecraft.world.item.Items.SLIME_BALL;

    public EntityCardDeck(EntityType<? extends EntityCardDeck> type, Level world) {
        super(type, world);
    }

    public EntityCardDeck(Level world, Vec3 position, float rotation, byte skinID) {
        super(EntityTypes.CARD_DECK.get(), world, position);

        byte[] cards = Decks.getDeck(skinID).getDeck();
        this.entityData.set(STACK, ArrayHelper.toObject(cards));
        shuffleStack();

        this.entityData.set(ROTATION, rotation);
        this.entityData.set(SKIN_ID, skinID);
        this.entityData.set(OWNER_UUID, Optional.empty());
        this.entityData.set(REFERENCES, new HashSet<>());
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

    public Set<UUID> getReferences() {
        return this.entityData.get(REFERENCES);
    }

    @Nullable
    public List<Entity> getReferenceEntities() {
        if (level().isClientSide())
            return null;
        return this.entityData.get(REFERENCES).stream().map(u -> ((ServerLevel) level()).getEntity(u))
                .filter(e -> e != null).toList();
    }

    public void addReference(UUID uuid) {
        Set<UUID> refs = this.entityData.get(REFERENCES);
        refs.add(uuid);
        this.entityData.set(REFERENCES, refs);
    }

    public void removeReference(UUID uuid) {
        Set<UUID> refs = this.entityData.get(REFERENCES);
        refs.remove(uuid);
        this.entityData.set(REFERENCES, refs);
    }

    @Override
    public InteractionResult interact(Player pPlayer, InteractionHand pHand) {
        if (pHand == InteractionHand.MAIN_HAND) {
            ItemStack stack = pPlayer.getItemInHand(pHand);
            CompoundTag nbt = stack.getTag();
            if (stack.getItem() instanceof ItemCardCovered && nbt != null && nbt.hasUUID("UUID")
                    && nbt.getUUID("UUID").equals(getUUID())
                    && getStackAmount() < Decks.getDeck(getSkinID()).getSize()) {
                addToTop((byte) stack.getDamageValue());
                ItemHelper.removeCard(pPlayer, stack);

                return InteractionResult.SUCCESS;
            } else if (stack.is(LOCK_ITEM)) {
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
                    ItemHelper.addCard(pPlayer, card);
                    this.addReference(pPlayer.getUUID());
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
        this.entityData.define(REFERENCES, new HashSet<>());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.entityData.set(ROTATION, compoundTag.getFloat("Rotation"));
        this.entityData.set(SKIN_ID, compoundTag.getByte("SkinID"));
        if (compoundTag.hasUUID("OwnerID"))
            this.entityData.set(OWNER_UUID, Optional.of(compoundTag.getUUID("OwnerID")));

        Set<UUID> refs = new HashSet<>();
        ListTag list = compoundTag.getList("References", Tag.TAG_INT_ARRAY);
        for (Tag tag : list) {
            refs.add(NbtUtils.loadUUID(tag));
        }
        this.entityData.set(REFERENCES, refs);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putFloat("Rotation", this.entityData.get(ROTATION));
        compoundTag.putByte("SkinID", this.entityData.get(SKIN_ID));
        UUID uuid = getOwnerUUID();
        if (uuid != null)
            compoundTag.putUUID("OwnerID", uuid);

        ListTag list = new ListTag();
        for (UUID u : this.entityData.get(REFERENCES)) {
            list.add(NbtUtils.createUUID(u));
        }
        compoundTag.put("References", list);
    }

    @Override
    public void remove(RemovalReason arg) {
        if (!level().isClientSide()) {
            for (Entity entity : getReferenceEntities()) {
                if (entity instanceof Player player) {
                    player.getInventory().clearOrCountMatchingItems(
                            stack -> stack.hasTag() && stack.getTag().hasUUID("UUID")
                                    && stack.getTag().getUUID("UUID").equals(getUUID()),
                            Integer.MAX_VALUE,
                            player.inventoryMenu.getCraftSlots());
                    ModNetworking.syncCardCountOf(player);
                } else {
                    entity.discard();
                }
            }
        }
        super.remove(arg);
    }
}
