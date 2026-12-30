package com.salts_inventory_update.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

/** One screen-edge action shared by the desktop and its full native view. */
public final class DesktopTopTab {
    private static final ResourceLocation TEXTURE = WindowedInventoryClient.id("textures/gui/desktop_top_tab.png");
    private static final DesktopTabState STATE = new DesktopTabState();
    private record Press(Screen screen, boolean returning, List<?> closeTargets) {}
    private static @Nullable Press pressed;
    private static final java.util.Set<Integer> capturedButtons = new java.util.HashSet<>();

    private DesktopTopTab() { }

    public static boolean available(Minecraft mc) {
        boolean nativeView = NativeContainerView.isActive(mc);
        if (!nativeView && !(mc.screen instanceof InventoryDesktopScreen desktop
                && desktop.hasTopTabWindows())) return false;
        return DesktopTabState.shouldShow(SaltsInventoryConfig.get().showTopDropdown,
            InventoryKeyHoldController.isHolding(), nativeView);
    }

    // Even if the tab disappears mid-gesture, consume the matching release.
    public static void reset() { STATE.reset(); pressed = null; }

    private static boolean returning(Minecraft mc) {
        return NativeContainerView.isActive(mc) && !InventoryKeyHoldController.isHolding();
    }

    public static boolean covers(Minecraft mc, double x, double y) {
        return available(mc) && STATE.contains(mc.getWindow().getGuiScaledWidth(), x, y);
    }

    public static boolean mouseButton(Minecraft mc, int button, int action) {
        double x = (mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth());
        double y = (mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight());
        boolean hovered = covers(mc, x, y);
        if (action == InputConstants.PRESS) {
            capturedButtons.remove(button);
            if (button == InputConstants.MOUSE_BUTTON_LEFT) pressed = null;
            if (!hovered) return false;
            capturedButtons.add(button);
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                var desktop = InventoryDesktopScreen.current(mc);
                boolean returning = returning(mc);
                if (desktop != null) pressed = new Press(mc.screen, returning, returning ? List.of() : desktop.topTabTargets());
            }
            return true;
        }
        if (action == InputConstants.RELEASE && capturedButtons.remove(button)) {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return true;
            Press press = pressed;
            pressed = null;
            if (!hovered || press == null || press.screen() != mc.screen) return true;
            if (press.returning()) {
                if (NativeContainerView.isActive(mc)) NativeContainerView.restore(mc);
            } else if (!returning(mc)) {
                var desktop = InventoryDesktopScreen.current(mc);
                if (desktop != null && press.closeTargets().containsAll(desktop.topTabTargets())) {
                    InventoryKeyHoldController.tabClosed();
                    closeAll(mc);
                }
            }
            return true;
        }
        return false;
    }

    public static void closeAll(Minecraft mc) {
        NativeContainerView.restore(mc);
        InventoryDesktopScreen.permanentlyCloseAllOpenWindows(mc);
    }

    public static void extract(Minecraft mc, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!available(mc)) { reset(); return; }
        STATE.update(System.currentTimeMillis(), graphics.guiWidth(), mouseX, mouseY, InventoryKeyHoldController.isHolding());
        int x = STATE.x(graphics.guiWidth()), y = STATE.y();
        boolean hovered = STATE.contains(graphics.guiWidth(), mouseX, mouseY);
        if (pressed != null && pressed.screen() != mc.screen) pressed = null;
        int row = pressed != null && hovered ? 2 : hovered ? 1 : 0;
        graphics.nextStratum();
        InventoryDesktopScreen.blitRegion(graphics, TEXTURE, x, y, 0, row * DesktopTabState.HEIGHT,
            DesktopTabState.WIDTH, DesktopTabState.HEIGHT, DesktopTabState.WIDTH, DesktopTabState.HEIGHT,
            DesktopTabState.WIDTH, DesktopTabState.HEIGHT * 3);
        boolean returning = pressed != null ? pressed.returning() : returning(mc);
        Component label = Component.translatable(returning
            ? "gui.salts_inventory_update.desktop_tab.return" : "gui.salts_inventory_update.desktop_tab.close_all");
        graphics.text(mc.font, label, x + (DesktopTabState.WIDTH - mc.font.width(label)) / 2, y + 12,
            0xFF202020, false);
        if (InventoryKeyHoldController.isHolding()) InventoryKeyHoldController.drawWrappingProgress(
            graphics, x, y, DesktopTabState.WIDTH, DesktopTabState.HEIGHT, InventoryKeyHoldController.holdProgress());
    }
}
