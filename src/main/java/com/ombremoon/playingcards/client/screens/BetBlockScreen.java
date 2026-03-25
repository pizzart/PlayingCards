package com.ombremoon.playingcards.client.screens;

import com.ombremoon.playingcards.main.Costs;
import com.ombremoon.playingcards.menus.BetBlockMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class BetBlockScreen extends AbstractContainerScreen<BetBlockMenu> {
    private static final ResourceLocation CONTAINER_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
    private final int containerRows;

    public BetBlockScreen(BetBlockMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        int j = 114;
        this.containerRows = pMenu.getRowCount();
        this.imageHeight = j + this.containerRows * 18;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(pGuiGraphics);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
    }

    protected List<Component> getTooltipFromContainerItem(ItemStack pStack) {
        List<Component> tooltip = super.getTooltipFromContainerItem(pStack);
        if (tooltip.isEmpty()) return tooltip;
        int cost = Costs.COSTS.getItemCost(pStack);
        if (cost == -1) return tooltip;
//        MutableComponent value = Component.translatable("cost.value", cost).withStyle(ChatFormatting.GRAY);
//        if (cost.source().isPresent()) value.append(" (%s)".formatted(cost.source().get()));
        MutableComponent costTooltip = tooltip.getFirst().copy().append(Component.literal(" $%s".formatted(cost)).withStyle(ChatFormatting.GREEN));
        tooltip.removeFirst();
        tooltip.addFirst(costTooltip);
        tooltip.add(Component.translatable("cost.total").append(": ").withStyle(ChatFormatting.GRAY).append(Component.literal("$%s".formatted(cost * pStack.getCount())).withStyle(ChatFormatting.GREEN)));
        return tooltip;
    }

    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        pGuiGraphics.blit(CONTAINER_BACKGROUND, i, j, 0, 0, this.imageWidth, this.containerRows * 18 + 17);
        pGuiGraphics.blit(CONTAINER_BACKGROUND, i, j + this.containerRows * 18 + 17, 0, 126, this.imageWidth, 96);
    }
}
