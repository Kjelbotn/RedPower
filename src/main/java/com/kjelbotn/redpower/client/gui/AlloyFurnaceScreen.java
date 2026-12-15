package com.kjelbotn.redpower.client.gui;

import com.kjelbotn.redpower.content.menu.AlloyFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class AlloyFurnaceScreen extends AbstractContainerScreen<AlloyFurnaceMenu> {
    public AlloyFurnaceScreen(AlloyFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = leftPos;
        int top = topPos;

        // Temporary hand-drawn panel. The final screen art will be original RedPower-inspired artwork.
        graphics.fill(left, top, left + imageWidth, top + imageHeight, 0xFF4B443A);
        graphics.fill(left + 4, top + 4, left + imageWidth - 4, top + imageHeight - 4, 0xFFB8AA91);
        graphics.fill(left + 5, top + 5, left + imageWidth - 5, top + 22, 0xFF796C58);

        // Machine slots: fuel, 3x3 input grid, and output.
        drawSlot(graphics, left + 8, top + 35);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                drawSlot(graphics, left + 50 + column * 18, top + 17 + row * 18);
            }
        }
        drawSlot(graphics, left + 134, top + 35);

        // Fuel meter.
        graphics.fill(left + 29, top + 36, left + 34, top + 62, 0xFF51483B);
        int burn = menu.getBurnProgress(24);
        if (burn > 0) {
            graphics.fill(left + 30, top + 61 - burn, left + 33, top + 61, 0xFFFFB33F);
        }

        // Processing arrow.
        graphics.fill(left + 111, top + 39, left + 126, top + 53, 0xFF665B4B);
        int progress = menu.getCookProgress(13);
        if (progress > 0) {
            graphics.fill(left + 112, top + 40, left + 112 + progress, top + 52, 0xFFD9CBAF);
        }

        // Player inventory slot wells.
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                drawSlot(graphics, left + 8 + column * 18, top + 84 + row * 18);
            }
        }
        for (int column = 0; column < 9; column++) {
            drawSlot(graphics, left + 8 + column * 18, top + 142);
        }
    }

    private static void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF51483B);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8E826E);
        graphics.fill(x + 2, y + 2, x + 16, y + 16, 0xFF594F43);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 7, 0xFFF2E7CF, false);
        graphics.drawString(font, playerInventoryTitle, 8, 74, 0xFF40382F, false);
    }
}
