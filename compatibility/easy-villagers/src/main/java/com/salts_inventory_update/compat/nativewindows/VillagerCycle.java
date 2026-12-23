package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import de.maxhenkel.easyvillagers.ClientConfig.CycleTradesButtonLocation;
import de.maxhenkel.easyvillagers.gui.CycleTradesButton;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;

/** Use the free header above the merchant details. Never cover payment or offer rows. */
abstract class VillagerCycle implements DesktopBuiltinAttachment {
    private static final Component TOOLTIP = Component.translatable("tooltip.easy_villagers.cycle_trades");

    static DesktopWindowRegion location(int windowWidth, boolean right) {
        return DesktopWindowRegion.visualAndInteractive(right ? windowWidth - 24 : 112, 17, 18, 14);
    }

    private static boolean enabled(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        return c.visible() && c.inventoryAvailable() && c.model() instanceof MerchantMenu menu
                && VillagerClient.enabled() && CycleTradesButton.canCycle(menu);
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var config = VillagerClient.location();
        if (config == CycleTradesButtonLocation.NONE || !enabled(c)) return List.of();
        return List.of(location(c.windowWidth(), config == CycleTradesButtonLocation.TOP_RIGHT));
    }

    private static boolean hit(DesktopWindowContext<AbstractContainerMenu, Void> c, DesktopWindowRegion area,
                               double x, double y) {
        double dx = x - c.windowX() - area.x(), dy = y - c.windowY() - area.y();
        return dx >= 0 && dx < area.width() && dy >= 0 && dy < area.height();
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        var regions = regions(c);
        return !regions.isEmpty() && hit(c, regions.get(0), x, y);
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        var regions = regions(c);
        if (regions.isEmpty()) return;
        var rect = regions.get(0);
        boolean hover = hit(c, rect, c.mouseX(), c.mouseY());
        c.texture(VillagerClient.ARROW, c.windowX() + rect.x(), c.windowY() + rect.y(),
                0, hover ? 14 : 0, rect.width(), rect.height(), 18, 14, 32, 32);
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (!occludes(c, x, y)) return false;
        c.tooltip(TOOLTIP, x, y);
        return true;
    }

    private int armed = -1;

    final boolean press(DesktopInputContext<AbstractContainerMenu, Void> c, int key, int mapping) {
        if (key < 0 || key != mapping || !enabled(c)) return false;
        armed = key;
        return true;
    }

    final boolean release(DesktopInputContext<AbstractContainerMenu, Void> c, int key, int mapping) {
        if (key < 0 || key != armed) return false;
        armed = -1;
        return key == mapping && cycle(c);
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { armed = -1; }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { armed = -1; }

    final boolean cycle(DesktopInputContext<AbstractContainerMenu, Void> c) {
        if (!enabled(c)) return false;
        if (c.sendPayload(VillagerVersion.CYCLE, new byte[0])) VillagerWindows.click(c);
        return true;
    }
}
