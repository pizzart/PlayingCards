package com.ombremoon.playingcards.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ombremoon.playingcards.main.PlayingCards;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {

    @Inject(method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "TAIL"))
    private void renderCardCount(AbstractClientPlayer abstractClientPlayer, Component component, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, CallbackInfo ci) {
        if (!PlayingCards.showCardCounts)
            return;
        if (!PlayingCards.cardCounts.containsKey(abstractClientPlayer.getUUID()))
            return;
        int cards = PlayingCards.cardCounts.get(abstractClientPlayer.getUUID());
        if (cards <= 0)
            return;

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        Component text = Component.translatable("card.deck_size", cards);
        double d0 = dispatcher.distanceToSqr(abstractClientPlayer);
        if (d0 < 100d) {
            float f = abstractClientPlayer.getNameTagOffsetY() - 0.1f;
            poseStack.pushPose();
            poseStack.translate(0.0F, f, 0.0F);
            poseStack.mulPose(dispatcher.cameraOrientation());
            poseStack.scale(-0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = poseStack.last().pose();
            float f1 = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
            int j = (int) (f1 * 255.0F) << 24;
            Font font = ((PlayerRenderer) (Object) this).getFont();
            float f2 = (float) (-font.width(text) / 2);
            font.drawInBatch(text, f2, 0, 553648127, false, matrix4f, multiBufferSource, Font.DisplayMode.SEE_THROUGH, j, i);
            poseStack.popPose();
        }
    }
}
