package com.ombremoon.playingcards.network;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.ombremoon.playingcards.data.Costs;

import dev.architectury.networking.NetworkManager.PacketContext;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

public class SyncCostsPacket {
    private final JsonElement costs;

    public SyncCostsPacket(FriendlyByteBuf buf) {
        this.costs = JsonParser.parseString(buf.readUtf());
    }

    public SyncCostsPacket(Costs costs) {
        this.costs = compress(costs);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(new Gson().toJson(this.costs), 100000);
    }

    public static JsonElement compress(Costs costs) {
        return Costs.CODEC.encodeStart(JsonOps.COMPRESSED, costs).result().orElseThrow();
    }

    public void apply(Supplier<PacketContext> ctx) {
        ctx.get().queue(() -> {
            Costs costs = Costs.CODEC.parse(JsonOps.COMPRESSED, this.costs).result().orElseThrow();
            Costs.COSTS.clear();
            Costs.COSTS.merge(costs);
        });
    }
}
