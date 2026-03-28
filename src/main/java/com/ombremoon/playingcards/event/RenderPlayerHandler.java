package com.ombremoon.playingcards.event;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ombremoon.playingcards.gamerules.CardGameRules;
import com.ombremoon.playingcards.item.ItemCardCovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class RenderPlayerHandler {

    @SubscribeEvent
    public static void onPlayerRender(RenderPlayerEvent event) {
        Player player = event.getEntity();
        Level level = player.level();
        if (!level.getGameRules().getBoolean(CardGameRules.SHOW_PLAYER_CARD_COUNT))
            return;
        Player localPlayer = Minecraft.getInstance().player;
        if (player == localPlayer)
            return;
        int cards = player.getInventory().clearOrCountMatchingItems(i -> i.getItem() instanceof ItemCardCovered, 0,
                player.inventoryMenu.getCraftSlots());
        if (cards <= 0)
            return;

        PlayerRenderer renderer = event.getRenderer();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        PoseStack poseStack = event.getPoseStack();
        Component text = Component.literal("Cards: %s".formatted(cards));
        double d0 = dispatcher.distanceToSqr(player);
        if (ForgeHooksClient.isNameplateInRenderDistance(player, d0)) {
            boolean flag = !player.isDiscrete();
            float f = player.getNameTagOffsetY() - 1;
            poseStack.pushPose();
            poseStack.translate(0.0F, f, 0.0F);
            poseStack.mulPose(dispatcher.cameraOrientation());
            poseStack.scale(-0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = poseStack.last().pose();
            float f1 = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
            int j = (int) (f1 * 255.0F) << 24;
            Font font = renderer.getFont();
            float f2 = (float) (-font.width(text) / 2);
            font.drawInBatch(text, f2, 0, 553648127, false, matrix4f, event.getMultiBufferSource(),
                    flag ? DisplayMode.SEE_THROUGH : DisplayMode.NORMAL, j, event.getPackedLight());
            poseStack.popPose();
        }
    }
}
