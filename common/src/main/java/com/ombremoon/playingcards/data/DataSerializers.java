package com.ombremoon.playingcards.data;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.ombremoon.playingcards.util.ArrayHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;

public class DataSerializers {

    public static final EntityDataSerializer<Byte[]> STACK = new EntityDataSerializer<>() {

        @Override
        public void write(FriendlyByteBuf friendlyByteBuf, Byte[] bytes) {
            friendlyByteBuf.writeByteArray(ArrayHelper.toPrimitive(bytes));
        }

        @Override
        public Byte[] read(FriendlyByteBuf friendlyByteBuf) {
            return ArrayHelper.toObject(friendlyByteBuf.readByteArray());
        }

        @Override
        public Byte[] copy(Byte[] bytes) {
            return ArrayHelper.clone(bytes);
        }
    };

    public static final EntityDataSerializer<Set<UUID>> REFERENCES = new EntityDataSerializer<>() {

        @Override
        public void write(FriendlyByteBuf buf, Set<UUID> uuids) {
            buf.writeCollection(uuids, FriendlyByteBuf::writeUUID);
        }

        @Override
        public Set<UUID> read(FriendlyByteBuf buf) {
            return buf.readCollection(HashSet::new, FriendlyByteBuf::readUUID);
        }

        @Override
        public Set<UUID> copy(Set<UUID> uuids) {
            return new HashSet<>(uuids);
        }
    };

    public static void register() {
        EntityDataSerializers.registerSerializer(STACK);
        EntityDataSerializers.registerSerializer(REFERENCES);
    }
}
