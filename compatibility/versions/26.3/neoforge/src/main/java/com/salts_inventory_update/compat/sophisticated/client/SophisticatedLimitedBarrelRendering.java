package com.salts_inventory_update.compat.sophisticated.client;

import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.LimitedBarrelScreen;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.StorageContainerMenu;

/** Isolates Sophisticated Storage linkage so Backpacks can run without Storage installed. */
final class SophisticatedLimitedBarrelRendering {
    private SophisticatedLimitedBarrelRendering() {
    }

    static void drawSlotBackground(
        AbstractContainerScreen<?> screen,
        GuiGraphicsExtractor graphics,
        int bodyX,
        int bodyY,
        int slotCount
    ) {
        LimitedBarrelScreen.drawSlotBg(screen, graphics, bodyX, bodyY, slotCount);
    }

    static void renderCapacityBars(
        AbstractContainerScreen<?> screen,
        AbstractContainerMenu menu,
        GuiGraphicsExtractor graphics,
        int bodyX,
        int bodyY
    ) {
        if (!(menu instanceof StorageContainerMenuBase<?> storageMenu)) {
            return;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(bodyX, bodyY);
        try {
            LimitedBarrelScreen.renderBars(
                screen.getMinecraft().font,
                screen.getImageWidth(),
                storageMenu,
                graphics,
                slot -> storageMenu instanceof StorageContainerMenu stationary
                    ? stationary.getSlotFillPercentage(slot) : SophisticatedMobileScreen.fill(storageMenu, slot)
            );
        } finally {
            graphics.pose().popMatrix();
        }
    }
}
