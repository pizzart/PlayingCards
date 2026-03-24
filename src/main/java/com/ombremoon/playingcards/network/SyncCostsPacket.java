package com.ombremoon.playingcards.network;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.ombremoon.playingcards.main.Costs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncCostsPacket {
    private final JsonElement costs;

    public SyncCostsPacket(JsonElement costs) {
        this.costs = costs;
    }

    public SyncCostsPacket(Costs costs) {
        this.costs = compress(costs);
    }

    public static void encode(SyncCostsPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(new Gson().toJson(packet.costs), 100000);
    }

    public static SyncCostsPacket decode(FriendlyByteBuf buf) {
        return new SyncCostsPacket(JsonParser.parseString(buf.readUtf()));
    }

    public static JsonElement compress(Costs costs) {
        System.out.println("compressing");
        return Costs.CODEC.encodeStart(JsonOps.COMPRESSED, costs).result().orElseThrow();
    }

    public static void handle(SyncCostsPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            System.out.println("handling on the client");
            Costs costs = Costs.CODEC.parse(JsonOps.COMPRESSED, packet.costs).result().orElseThrow();
            Costs.COSTS.clear();
            Costs.COSTS.merge(costs);
        });
        ctx.get().setPacketHandled(true);
    }
}