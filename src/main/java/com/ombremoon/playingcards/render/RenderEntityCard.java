package com.ombremoon.playingcards.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ombremoon.playingcards.entity.EntityCard;
import com.ombremoon.playingcards.init.Items;
import com.ombremoon.playingcards.util.CardHelper;
import com.ombremoon.playingcards.util.ItemHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class RenderEntityCard extends EntityRenderer<EntityCard> {
    public RenderEntityCard(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    @Override
    public void render(EntityCard pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        super.render(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);

        ItemStack card = new ItemStack(Items.CARD.get());
        card.setDamageValue(pEntity.getTopStackID());

        if (pEntity.isCover()) {
            card = new ItemStack(Items.CARD_COVERED.get());
            ItemHelper.getNBT(card).putByte("SkinID", pEntity.getSkinID());
        }

        pPoseStack.pushPose();
        pPoseStack.mulPose(Axis.YP.rotationDegrees(-pEntity.getRotation() + 180));
        pPoseStack.scale(1.5F, 1.5F, 1.5F);

        for (byte i = 0; i < pEntity.getStackAmount(); i++) {
            CardHelper.renderItem(card, pEntity.level(), 0, i * 0.003D, 0, pPoseStack, pBuffer, pPackedLight);
        }

        pPoseStack.popPose();
    }

    @Override
    protected boolean shouldShowName(EntityCard pEntity) {
        return !pEntity.isCover();
    }

    protected void renderNameTag(EntityCard pEntity, Component pDisplayName, PoseStack pMatrixStack, MultiBufferSource pBuffer, int pPackedLight) {
        double d0 = this.entityRenderDispatcher.distanceToSqr(pEntity);
        if (d0 <= 16d) {
            float f = pEntity.getNameTagOffsetY();
            pMatrixStack.pushPose();
            pMatrixStack.translate(0f, f, 0f);
            pMatrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            float scale = 0.015f;
            pMatrixStack.scale(-scale, -scale, scale);
            Matrix4f matrix4f = pMatrixStack.last().pose();
            float opacity = Minecraft.getInstance().options.getBackgroundOpacity(0.2F);
            int bgColor = (int) (opacity * 255f) << 24;
            Font font = this.getFont();
//            font.drawInBatch(pDisplayName, x, 0, 553648127, false, matrix4f, pBuffer, Font.DisplayMode.NORMAL, bgColor, pPackedLight);
            int stackAmount = pEntity.getStackAmount();
            for (int i = 0; i < stackAmount; i++) {
                int id = pEntity.getIDAt(i);
                Component cardName = CardHelper.getCardNameColored(id);
                float nameX = (float) -font.width(cardName) / 2f;
                font.drawInBatch(cardName, nameX, (-stackAmount + i) * font.lineHeight, -1426063361, false, matrix4f, pBuffer, Font.DisplayMode.NORMAL, bgColor, pPackedLight);
            }

            pMatrixStack.popPose();
        }

    }

    @Override
    public ResourceLocation getTextureLocation(EntityCard pEntity) {
        return null;
    }
}
