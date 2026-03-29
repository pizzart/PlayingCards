package com.ombremoon.playingcards.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.registry.Items;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CardHelper {
    public static final String[] SUITES = { "card.spades", "card.clubs", "card.diamonds", "card.hearts" };
    public static final String[] BASIC_COLORS = { "card.black", "card.red" };
    public static final String[] CARD_SKIN_NAMES = { "card.skin.blue", "card.skin.red", "card.skin.black",
            "card.skin.pig" };

    public static void renderItem(ItemStack stack, Level level, double offsetX, double offsetY, double offsetZ,
            PoseStack matrixStack, MultiBufferSource buffer, int combinedLight) {
        renderItem(stack, level, offsetX, offsetY, offsetZ, matrixStack, buffer, combinedLight, false);
    }

    public static void renderItem(ItemStack stack, Level level, double offsetX, double offsetY, double offsetZ,
            PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, boolean highlight) {
        matrixStack.pushPose();
        matrixStack.translate(offsetX, offsetY, offsetZ);
        var renderer = Minecraft.getInstance().getItemRenderer();
        BakedModel model = renderer.getModel(stack, level, null, 0);
        renderer.render(stack, ItemDisplayContext.GROUND, false, matrixStack, buffer, combinedLight,
                highlight
                        ? OverlayTexture
                                .pack(OverlayTexture.u((float) Math.sin(level.getGameTime() / 2) * 0.5f + 0.5f), 10)
                        : OverlayTexture.NO_OVERLAY,
                model);
        matrixStack.popPose();
    }

    public static void flipCard(int slotId, LivingEntity entity) {
        if (entity instanceof Player player) {
            ItemStack heldItem = player.getInventory().getItem(slotId);
            if (heldItem.getItem() instanceof ItemCardCovered) {
                CompoundTag heldNBT = ItemHelper.getNBT(heldItem);

                Item nextCard = heldNBT.getBoolean("Covered") ? Items.CARD.get() : Items.CARD_COVERED.get();
                ItemStack newCard = new ItemStack(nextCard);
                newCard.setDamageValue(heldItem.getDamageValue());

                ItemHelper.getNBT(newCard).putUUID("UUID", heldNBT.getUUID("UUID"));
                ItemHelper.getNBT(newCard).putByte("SkinID", heldNBT.getByte("SkinID"));
                ItemHelper.getNBT(newCard).putBoolean("Covered", !heldNBT.getBoolean("Covered"));

                player.getInventory().setItem(slotId, newCard);
            }
        }
    }

    public static void flipCardInMainHand(Player player) {
        flipCard(player.getInventory().selected, player);
    }

    public static int getDeckSize(int skinId) {
        return switch (skinId) {
            case 0 -> 36;
            case 1 -> 54;
            case 2 -> 52;
            case 3 -> 108;
            default -> 52;
        };
    }

    public static MutableComponent getSkinName(int skinId) {
        return Component.translatable(CARD_SKIN_NAMES[skinId]);
    }

    public static int getSkinColor(int skinId) {
        return switch (skinId) {
            case 0 -> -13461821;
            case 1 -> -3006916;
            case 2 -> -6710887;
            case 3 -> -4299656;
            default -> 0;
        };
    }

    public static MutableComponent getSkinNameColored(int skinId) {
        return getSkinName(skinId)
                .withStyle(style -> style.withColor(TextColor.fromRgb(getSkinColor(skinId))));
    }

    public static boolean isCardTwoSuits(int id) {
        return id / 4 + 1 == 14;
    }

    public static MutableComponent getCardName(int id) {
        int typeID = id / 4 + 1;
        String type = switch (typeID) {
            case 1 -> "card.ace";
            case 11 -> "card.jack";
            case 12 -> "card.queen";
            case 13 -> "card.king";
            case 14 -> "card.joker";
            default -> String.valueOf(typeID); // yes, 99 is possible
        };
        if (isCardTwoSuits(id)) {
            int c = id % 2;
            String color = BASIC_COLORS[c];
            return Component.translatable(color).append(" ").append(Component.translatable(type));
        } else {
            String suite = SUITES[id % 4];
            return Component.translatable("card.name",
                    Component.translatable(type),
                    Component.translatable("card.of"),
                    Component.translatable(suite));
        }
    }

    // alternates between 4 (spades, clubs, diamonds, hearts, spades, ...)
    public static int getFourSuitColor(int id) {
        return switch (id % 4) {
            case 0 -> -13479741;
            case 1 -> -11079763;
            case 2 -> -1726935;
            case 3 -> -906910;
            default -> -1;
        };
    }

    // alternates between 2 (black, red, black, ...)
    public static int getTwoSuitColor(int id) {
        return switch (id % 2) {
            case 0 -> -6710887;
            case 1 -> -65536;
            default -> -1;
        };
    }

    public static int getCardColor(int id) {
        return isCardTwoSuits(id) ? getTwoSuitColor(id) : getFourSuitColor(id);
    }

    public static MutableComponent getCardNameColored(int id) {
        return getCardName(id).withStyle(style -> style.withColor(TextColor.fromRgb(getCardColor(id))));
    }
}
