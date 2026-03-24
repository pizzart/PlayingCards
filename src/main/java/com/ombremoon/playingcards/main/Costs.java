package com.ombremoon.playingcards.main;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.tags.IReverseTag;

import java.util.*;
import java.util.stream.Collectors;

public class Costs {
    public static final Codec<Costs> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(CostKey.CODEC, Codec.INT)
                    .fieldOf("costs")
                    .forGetter(Costs::serialize)
    ).apply(instance, Costs::deserialize));

    private final Map<ResourceLocation, CostItem> costs;
    private final Map<ResourceLocation, Integer> cachedItems;
    public static final Costs COSTS = Empty();

    private static Costs Empty() {
        return new Costs(new HashMap<>(), new HashMap<>());
    }

    private Costs(Map<ResourceLocation, CostItem> costs, Map<ResourceLocation, Integer> cachedItems) {
        this.costs = costs;
        this.cachedItems = cachedItems;
    }

    private static Costs deserialize(Map<CostKey, Integer> raw) {
        System.out.println("deserializing");
        Map<ResourceLocation, CostItem> costItems = raw.entrySet().stream().map(e -> new CostItem(e.getKey(), e.getValue())).collect(Collectors.toMap(
                c -> c.key.location,
                c -> c
        ));
//        Map<ResourceLocation, Integer> all = new HashMap<>();
//        costItems.forEach(i -> i.key.ITEMS.forEach(l -> all.put(l, i.value)));
//        addMissingRandom(parsed);
        System.out.println("deserialized");
        return new Costs(costItems, new HashMap<>());
    }

    private Map<CostKey, Integer> serialize() {
        return costs.entrySet().stream().collect(Collectors.toMap(
                i -> i.getValue().key,
                i -> i.getValue().value
        ));
    }

    private static void addMissingRandom(List<ResourceLocation> added, Set<CostItem> costItems) {
        RandomSource random = RandomSource.create();
//        ForgeRegistries.BLOCKS.getKeys().forEach(r -> map.putIfAbsent(r, new Cost(random.nextIntBetweenInclusive(1, 5), Optional.of(CostSource.RANDOM))));
//        ForgeRegistries.ITEMS.getKeys().forEach(r -> map.putIfAbsent(r, new Cost(random.nextIntBetweenInclusive(1, 10), Optional.of(CostSource.RANDOM))));
    }

    public int getItemCost(ItemStack itemStack) {
        ResourceLocation itemLocation = ForgeRegistries.ITEMS.getKey(itemStack.getItem());
        if (cachedItems.get(itemLocation) == null) {
            CostItem i = costs.get(itemLocation);
            if (i != null) {
                cachedItems.put(itemLocation, i.value);
                return i.value;
            }
            Set<ResourceLocation> tags = itemStack.getTags().map(TagKey::location).collect(Collectors.toSet());
            tags.retainAll(costs.keySet());
            if (!tags.isEmpty()) {
                CostItem costItem = costs.get(tags.stream().findFirst().get());
                costItem.key.getItems().forEach(r -> cachedItems.put(r, costItem.value));
                return costItem.value;
            }
        }
        return cachedItems.getOrDefault(itemLocation, -1);
    }

    public void addCostItems(Map<ResourceLocation, CostItem> items) {
        costs.putAll(items);
//        Map<ResourceLocation, Integer> all = new HashMap<>();
//        items.forEach(i -> i.key.keys.forEach(l -> all.put(l, i.value)));
//        allItems.putAll(all);
    }

    public void merge(Costs costs) {
        addCostItems(costs.costs);
    }

    public void clear() {
        costs.clear();
        cachedItems.clear();
    }

    public static Costs load(JsonElement json) {
        System.out.println("loading");
        return CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(msg -> System.err.println("Failed to parse Costs JSON: " + msg))
                .orElseThrow(() -> new IllegalArgumentException("Invalid Costs JSON"));
    }

//    public static Map<String, Integer> loadMap(JsonElement json) {
//        return CODEC.parse(JsonOps.INSTANCE, json)
//                .resultOrPartial(msg -> System.err.println("Failed to map JSON: " + msg))
//                .orElseThrow(() -> new IllegalArgumentException("Invalid JSON"));
//    }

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
                k -> k.key
        );

        public String key;
        public ResourceLocation location;
//        public List<ResourceLocation> ITEMS;
        private final Set<ResourceLocation> keys;
        private boolean initialized = false;
        public CostSource source;

        public CostKey(String key) {
//            List<ResourceLocation> keys = new ArrayList<>();
            CostSource source = CostSource.RANDOM;
            ResourceLocation location;
            if (key.startsWith("#")) {
                System.out.println("skipping # tag");
                location = ResourceLocation.tryParse(key.substring(1));
//                if (location != null) {
//                    TagKey<Block> blockTag = TagKey.create(ForgeRegistries.BLOCKS.getRegistryKey(), location);
//                    if (ForgeRegistries.BLOCKS.tags().isKnownTagName(blockTag)) {
//                        source = CostSource.BLOCK_TAG;
//                    } else {
//                        TagKey<Item> itemTag = TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(), location);
//                        if (ForgeRegistries.ITEMS.tags().isKnownTagName(itemTag)) {
//                            source = CostSource.ITEM_TAG;
//                        }
//                    }
//                }
            } else {
                location = ResourceLocation.tryParse(key);
                source = CostSource.DIRECT;
            }
            this.key = key;
            this.location = location;
            this.keys = new HashSet<>();
//            ITEMS = keys;
            this.source = source;
        }

        public Set<ResourceLocation> getItems() {
            if (!initialized) {
                switch (source) {
                    case BLOCK_TAG -> {
                        ResourceLocation location = ResourceLocation.tryParse(key.substring(1));
                        TagKey<Block> blockTag = TagKey.create(ForgeRegistries.BLOCKS.getRegistryKey(), location);
                        ForgeRegistries.BLOCKS.tags().getTag(blockTag).forEach(block -> keys.add(ForgeRegistries.BLOCKS.getKey(block)));
                    }
                    case ITEM_TAG -> {
                        ResourceLocation location = ResourceLocation.tryParse(key.substring(1));
                        TagKey<Item> itemTag = TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(), location);
                        ForgeRegistries.ITEMS.tags().getTag(itemTag).forEach(item -> keys.add(ForgeRegistries.ITEMS.getKey(item)));
                    }
                    case DIRECT, RANDOM -> {
                        ResourceLocation location = ResourceLocation.tryParse(key);
                        keys.add(location);
                    }
                }
                initialized = true;
            }
            return keys;
        }
    }

    public enum CostSource {
        BLOCK_TAG,
        ITEM_TAG,
        DIRECT,
        RANDOM;

        public boolean isSingular() {
            return this == DIRECT || this == RANDOM;
        }
    }
}