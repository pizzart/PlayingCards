package com.ombremoon.playingcards.client.renderer;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ombremoon.playingcards.data.Decks;
import com.ombremoon.playingcards.entity.EntityCardDeck;
import com.ombremoon.playingcards.registry.Items;
import com.ombremoon.playingcards.util.CardHelper;
import com.ombremoon.playingcards.util.ItemHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class EntityCardDeckRenderer extends EntityRenderer<EntityCardDeck> {

    public EntityCardDeckRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    @Override
    public void render(EntityCardDeck pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack,
            MultiBufferSource pBuffer, int pPackedLight) {
        super.render(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);

        Player player = Minecraft.getInstance().player;
        boolean highlight = player != null ? player.getMainHandItem().is(EntityCardDeck.LOCK_ITEM)
                : false;
        ItemStack cardStack = new ItemStack(Items.CARD_COVERED.get());
        ItemHelper.getNBT(cardStack).putByte("SkinID", pEntity.getSkinID());

        pPoseStack.pushPose();
        pPoseStack.mulPose(Axis.YP.rotationDegrees(-pEntity.getRotation() + 180));
        pPoseStack.scale(1.5F, 1.5F, 1.5F);

        for (byte i = 0; i < pEntity.getStackAmount() + 2; i++) {
            CardHelper.renderItem(cardStack, pEntity.level(), 0, i * 0.003D, 0, pPoseStack, pBuffer, pPackedLight,
                    highlight);
        }

        pPoseStack.popPose();
    }

    @Override
    protected boolean shouldShowName(EntityCardDeck pEntity) {
        return pEntity.getStackAmount() < Decks.getDeck(pEntity.getSkinID()).getSize();
    }

    @Override
    protected void renderNameTag(EntityCardDeck pEntity, Component pDisplayName, PoseStack pMatrixStack,
            MultiBufferSource pBuffer, int pPackedLight) {
        double d0 = this.entityRenderDispatcher.distanceToSqr(pEntity);
        if (d0 <= 16d) {
            float f = pEntity.getNameTagOffsetY() - 0.3f;
            pMatrixStack.pushPose();
            pMatrixStack.translate(0f, f, 0f);
            pMatrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            float scale = 0.01f;
            pMatrixStack.scale(-scale, -scale, scale);
            Matrix4f matrix4f = pMatrixStack.last().pose();
            float opacity = Minecraft.getInstance().options.getBackgroundOpacity(0.2F);
            int bgColor = (int) (opacity * 255f) << 24;
            Font font = this.getFont();
            Component cardName = Component.translatable("card.deck_size", pEntity.getStackAmount());
            float nameX = (float) -font.width(cardName) / 2f;
            font.drawInBatch(cardName, nameX, 0, -1426063361, false,
                    matrix4f, pBuffer, Font.DisplayMode.SEE_THROUGH, bgColor, pPackedLight);

            pMatrixStack.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(EntityCardDeck pEntity) {
        return null;
    }
}
