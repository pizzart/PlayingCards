package com.ombremoon.playingcards.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ombremoon.playingcards.block.entity.BettingLineBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

public class BettingLineBlockRenderer implements BlockEntityRenderer<BettingLineBlockEntity> {
    private final ItemRenderer itemRenderer;
    private final Map<Item, BetItem> betItems = new HashMap<>();

    public BettingLineBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(BettingLineBlockEntity betBlockEntity, float f, PoseStack poseStack,
            MultiBufferSource bufferSource, int light, int overlay) {
        float scale = 0.25f;
        int containerSize = betBlockEntity.getContainerSize();
        float contSizeF = (float) containerSize;

        Level level = betBlockEntity.getLevel();
        BlockPos pos = betBlockEntity.getBlockPos();
        int packedLight = LightTexture.pack(
                level.getBrightness(LightLayer.BLOCK, pos.above()),
                level.getBrightness(LightLayer.SKY, pos.above()));

        poseStack.pushPose();
        poseStack.translate(0.05f, 1f, 0.05f);
        poseStack.scale(scale, scale, scale);
        for (int i = 0; i < containerSize; i++) {
            ItemStack stack = betBlockEntity.getItem(i);
            if (!stack.isEmpty()) {
                float angle = ((float) i / contSizeF * 360f);
                BetItem betItem;
                Item item = stack.getItem();
                if (betItems.containsKey(item))
                    betItem = betItems.get(item);
                else {
                    if (item instanceof BlockItem b && itemRenderer.getModel(stack, level, null, 0).isGui3d()) {
                        AABB aabb = b.getBlock().defaultBlockState().getShape(level, pos).bounds();
                        double x = aabb.getXsize();
                        double y = aabb.getYsize();
                        double z = aabb.getZsize();
                        double size = Math.min(Math.min(x, y), z);
                        Quaternionf rotation = size == x ? Axis.XP.rotationDegrees(90)
                                : size == z ? Axis.ZP.rotationDegrees(90) : new Quaternionf();
                        betItem = new BetItem(true, rotation, (float) size);
                    } else {
                        betItem = new BetItem(false, Axis.XP.rotationDegrees(90), 0.125f);
                    }
                    betItems.put(item, betItem);
                }
                for (int j = 0; j < Math.min(stack.getCount(), Math.floor(6f / betItem.y)); j++) {
                    poseStack.pushPose();
                    poseStack.translate((i % 9) / 8f * 3.5f, betItem.y * 0.5f * j + (betItem.isBlock ? 0.25f : 0f),
                            Math.floor((float) i / 9) / 5f * 3.5f);
                    poseStack.mulPose(Axis.YP.rotationDegrees(angle + j * 4f));
                    poseStack.mulPose(betItem.rotation);
                    itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                            poseStack, bufferSource, level, 0);
                    poseStack.popPose();
                }
            }
        }
        poseStack.popPose();
    }

    record BetItem(boolean isBlock, Quaternionf rotation, float y) {
    }
}
