package com.ombremoon.playingcards.entity;

import com.ombremoon.playingcards.entity.base.EntityStacked;
import com.ombremoon.playingcards.registry.EntityTypes;
import com.ombremoon.playingcards.registry.Items;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.util.ChatHelper;
import com.ombremoon.playingcards.util.ItemHelper;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.lang.ref.WeakReference;
import java.util.Optional;
import java.util.UUID;

public class EntityCard extends EntityStacked {
    private static final EntityDataAccessor<Float> ROTATION = SynchedEntityData.defineId(EntityCard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> SKIN_ID = SynchedEntityData.defineId(EntityCard.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Optional<UUID>> DECK_UUID = SynchedEntityData.defineId(EntityCard.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> COVERED = SynchedEntityData.defineId(EntityCard.class, EntityDataSerializers.BOOLEAN);

    private WeakReference<EntityCardDeck> deck = null;

    public EntityCard(EntityType<? extends EntityCard> type, Level world) {
        super(type, world);
    }

    public EntityCard(Level world, Vec3 position, float rotation, byte skinID, UUID deckUUID, boolean covered, byte firstCardID) {
        super(EntityTypes.CARD.get(), world, position);

        createStack();
        addToTop(firstCardID);
        this.entityData.set(ROTATION, rotation);
        this.entityData.set(SKIN_ID, skinID);
        this.entityData.set(DECK_UUID, Optional.of(deckUUID));
        this.entityData.set(COVERED, covered);
        setCustomNameVisible(!covered);

        if (!world.isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) world;
            this.deck = new WeakReference<>((EntityCardDeck) serverLevel.getEntity(deckUUID));
        }
    }

    public float getRotation() {
        return this.entityData.get(ROTATION);
    }

    public byte getSkinID() {
        return this.entityData.get(SKIN_ID);
    }

    public UUID getDeckUUID() {
        return (this.entityData.get(DECK_UUID).isPresent()) ? this.entityData.get(DECK_UUID).get() : null;
    }

    public boolean isCover() {
        return this.entityData.get(COVERED);
    }

    private void takeCard(Player player) {
        ItemStack card = new ItemStack(Items.CARD.get());
        if (this.entityData.get(COVERED)) card = new ItemStack(Items.CARD_COVERED.get());

        card.setDamageValue(getTopStackID());
        ItemHelper.getNBT(card).putUUID("UUID", getDeckUUID());
        ItemHelper.getNBT(card).putByte("SkinID", this.entityData.get(SKIN_ID));
        ItemHelper.getNBT(card).putBoolean("Covered", this.entityData.get(COVERED));

        if (!level().isClientSide()) {
            boolean added = player.getInventory().add(player.getInventory().getSlotWithRemainingSpace(card), card);
            if (!added) ItemHelper.spawnStackAtEntity(level(), player, card);
        }

        removeFromTop();
        if (getStackAmount() <= 0) discard();
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide()) {
            if (deck == null) {
                if (level().getGameTime() % 20 == 0) {
                    EntityCardDeck d = (EntityCardDeck) ((ServerLevel) level()).getEntity(getDeckUUID());
                    if (d != null) this.deck = new WeakReference<>(d);
                    else {
                        discard();
                        super.onRemovedFromWorld();
                    }
                }
            } else if (deck.get() == null) {
                discard();
                super.onRemovedFromWorld();
            }
        }
    }

    @Override
    public InteractionResult interact(Player pPlayer, InteractionHand pHand) {
        ItemStack stack = pPlayer.getItemInHand(pHand);
        if (stack.getItem() instanceof ItemCardCovered) {
            if (getStackAmount() < MAX_STACK_SIZE) {
                addToTop((byte) stack.getDamageValue());
                stack.shrink(1);
            } else if (level().isClientSide())
                ChatHelper.showActionBarMessage(Component.translatable("message.stack_full").withStyle(ChatFormatting.RED));
        } else takeCard(pPlayer);

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean b = !this.entityData.get(COVERED);
        this.entityData.set(COVERED, b);
        setCustomNameVisible(!b);
        return false;
    }

    @Override
    public void moreData() {
        this.entityData.define(ROTATION, 0F);
        this.entityData.define(SKIN_ID, (byte) 0);
        this.entityData.define(DECK_UUID, Optional.empty());
        this.entityData.define(COVERED, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.entityData.set(ROTATION, compoundTag.getFloat("Rotation"));
        this.entityData.set(SKIN_ID, compoundTag.getByte("SkinID"));
        this.entityData.set(DECK_UUID, Optional.of(compoundTag.getUUID("DeckID")));
        this.entityData.set(COVERED, compoundTag.getBoolean("Covered"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putFloat("Rotation", this.entityData.get(ROTATION));
        compoundTag.putByte("SkinID", this.entityData.get(SKIN_ID));
        compoundTag.putUUID("DeckID", getDeckUUID());
        compoundTag.putBoolean("Covered", this.entityData.get(COVERED));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
