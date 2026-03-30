package com.ombremoon.playingcards.event;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ombremoon.playingcards.gamerules.CardGameRules;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.main.PlayingCards;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class RenderPlayerHandler {

    @SubscribeEvent
    public static void onPlayerRender(RenderPlayerEvent event) {
        Player player = event.getEntity();
        if (!PlayingCards.showCardCounts)
            return;
        Player localPlayer = Minecraft.getInstance().player;
        // if (player == localPlayer)
        // return;
        if (!PlayingCards.cardCounts.containsKey(player.getUUID()))
            return;
        int cards = PlayingCards.cardCounts.get(player.getUUID());
        if (cards <= 0)
            return;

        PlayerRenderer renderer = event.getRenderer();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        PoseStack poseStack = event.getPoseStack();
        Component text = Component.translatable("card.deck_size", cards);
        double d0 = dispatcher.distanceToSqr(player);
        if (ForgeHooksClient.isNameplateInRenderDistance(player, d0)) {
            float f = player.getNameTagOffsetY() - 0.1f;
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
                    DisplayMode.SEE_THROUGH, j, event.getPackedLight());
            poseStack.popPose();
        }
    }
}
