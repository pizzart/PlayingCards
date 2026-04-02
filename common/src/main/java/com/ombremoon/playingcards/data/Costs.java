package com.ombremoon.playingcards.data;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.*;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;

public class Costs {
    public static final Codec<Costs> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(CostKey.CODEC, Codec.INT)
                    .fieldOf("costs")
                    .forGetter(Costs::serialize))
            .apply(instance, Costs::deserialize));

    private final Map<ResourceLocation, CostItem> costs;
    private final Map<ResourceLocation, BasicCost> cachedItems;
    public static final Costs COSTS = Empty();

    private static Costs Empty() {
        return new Costs(new HashMap<>(), new HashMap<>());
    }

    private Costs(Map<ResourceLocation, CostItem> costs, Map<ResourceLocation, BasicCost> cachedItems) {
        this.costs = costs;
        this.cachedItems = cachedItems;
    }

    private static Costs deserialize(Map<CostKey, Integer> raw) {
        Map<ResourceLocation, CostItem> costItems = raw.entrySet().stream()
                .map(e -> new CostItem(e.getKey(), e.getValue())).collect(Collectors.toMap(
                        c -> c.key.location,
                        c -> c));
        return new Costs(costItems, new HashMap<>());
    }

    private Map<CostKey, Integer> serialize() {
        return costs.entrySet().stream().collect(Collectors.toMap(
                i -> i.getValue().key,
                i -> i.getValue().value));
    }

    public void addMissingRandom(long seed) {
        RandomSource random = RandomSource.create(seed);
        BuiltInRegistries.BLOCK.getTagNames().forEach(r -> {
            ResourceLocation location = r.location();
            costs.putIfAbsent(location, new CostItem(new CostKey("#" + location, location, CostSource.RANDOM),
                    random.nextIntBetweenInclusive(1, 5)));
        });
        BuiltInRegistries.BLOCK.getTagNames().forEach(r -> {
            ResourceLocation location = r.location();
            costs.putIfAbsent(location, new CostItem(new CostKey("#" + location, location, CostSource.RANDOM),
                    random.nextIntBetweenInclusive(1, 5)));
        });
    }

    @Nullable
    public BasicCost getItemCost(ItemStack itemStack) {
        ResourceLocation itemLocation = BuiltInRegistries.ITEM.getKey(itemStack.getItem());
        if (cachedItems.get(itemLocation) == null) {
            CostItem i = costs.get(itemLocation);
            if (i != null) {
                BasicCost c = new BasicCost(i.value, i.key.source);
                cachedItems.put(itemLocation, c);
                return c;
            }
            Set<ResourceLocation> tags = itemStack.getTags().map(TagKey::location).collect(Collectors.toSet());
            tags.retainAll(costs.keySet());
            if (!tags.isEmpty()) {
                CostItem costItem = costs.get(tags.stream().findFirst().get());
                BasicCost c = new BasicCost(costItem.value, costItem.key.source);
                costItem.key.getItems().forEach(r -> cachedItems.put(r, c));
                return c;
            }
        }
        return cachedItems.get(itemLocation);
    }

    public void addCostItems(Map<ResourceLocation, CostItem> items) {
        costs.putAll(items);
    }

    public void merge(Costs costs) {
        addCostItems(costs.costs);
    }

    public void clear() {
        costs.clear();
        cachedItems.clear();
    }

    public static Costs load(JsonElement json) {
        return CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(msg -> System.err.println("Failed to parse Costs JSON: " + msg))
                .orElseThrow(() -> new IllegalArgumentException("Invalid Costs JSON"));
    }

    public record BasicCost(int value, CostSource source) {
    }

    public static class CostItem {
        public CostKey key;
        public int value;

        public CostItem(CostKey key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    public static class CostKey {
        public static final Codec<CostKey> CODEC = Codec.STRING.xmap(
                CostKey::new,
                k -> k.key);

        public String key;
        public ResourceLocation location;
        private final Set<ResourceLocation> keys;
        private boolean initialized = false;
        public CostSource source;

        public CostKey(String key) {
            this(key, parseKey(key), getSource(key));
        }

        public CostKey(String key, ResourceLocation location, CostSource source) {
            this.key = key;
            this.location = location;
            this.keys = new HashSet<>();
            this.source = source;
        }

        public Set<ResourceLocation> getItems() {
            if (!initialized) {
                switch (source) {
                    case BLOCK_TAG -> {
                        ResourceLocation location = ResourceLocation.tryParse(key.substring(1));
                        TagKey<Block> tag = TagKey.create(Registries.BLOCK, location);
                        BuiltInRegistries.BLOCK.getTagOrEmpty(tag)
                                .forEach(block -> keys.add(BuiltInRegistries.BLOCK.getKey(block.value())));
                    }
                    case ITEM_TAG -> {
                        ResourceLocation location = ResourceLocation.tryParse(key.substring(1));
                        TagKey<Item> tag = TagKey.create(Registries.ITEM, location);
                        BuiltInRegistries.ITEM.getTagOrEmpty(tag)
                                .forEach(item -> keys.add(BuiltInRegistries.ITEM.getKey(item.value())));
                    }
                    case DIRECT, RANDOM, NONE -> {
                        ResourceLocation location = ResourceLocation.tryParse(key);
                        keys.add(location);
                    }
                }
                initialized = true;
            }
            return keys;
        }

        private static ResourceLocation parseKey(String key) {
            if (key.startsWith("#")) {
                return ResourceLocation.tryParse(key.substring(1));
            } else {
                return ResourceLocation.tryParse(key);
            }
        }

        private static CostSource getSource(String key) {
            ResourceLocation location = parseKey(key);
            if (BuiltInRegistries.BLOCK.containsKey(location) || BuiltInRegistries.ITEM.containsKey(location))
                return CostSource.DIRECT;
            TagKey<Block> blockTag = TagKey.create(Registries.BLOCK, location);
            if (BuiltInRegistries.BLOCK.getTag(blockTag).isPresent())
                return CostSource.BLOCK_TAG;
            TagKey<Item> itemTag = TagKey.create(Registries.ITEM, location);
            if (BuiltInRegistries.ITEM.getTag(itemTag).isPresent())
                return CostSource.ITEM_TAG;
            return CostSource.NONE;
        }
    }

    public enum CostSource {
        NONE,
        BLOCK_TAG,
        ITEM_TAG,
        DIRECT,
        RANDOM;

        public boolean isSingular() {
            return this == DIRECT || this == RANDOM;
        }
    }
}
