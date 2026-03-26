package com.ombremoon.playingcards.capabilities;

import com.ombremoon.playingcards.main.PCReference;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

import java.util.UUID;

public class ReferenceProvider implements ICapabilitySerializable<CompoundTag> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(PCReference.MOD_ID, "reverse_refs");

    public static final Capability<ReferenceData> CAP =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private final ReferenceData data = new ReferenceData();

    private final LazyOptional<ReferenceData> optional =
            LazyOptional.of(() -> data);

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == CAP ? optional.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();

        for (UUID uuid : data.getAll()) {
            list.add(NbtUtils.createUUID(uuid));
        }

        tag.put("refs", list);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        data.clear();

        ListTag list = tag.getList("refs", Tag.TAG_INT_ARRAY);

        for (int i = 0; i < list.size(); i++) {
            data.add(NbtUtils.loadUUID(list.get(i)));
        }
    }
}
