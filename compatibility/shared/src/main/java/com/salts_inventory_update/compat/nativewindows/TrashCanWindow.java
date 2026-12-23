package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The Core Lib widget positions its heading, inventory label and retractable
 * history panel relative to the original 202-wide container. */
record TrashCanWindow(TrashCanMenus panel) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        for (var panel : TrashCanMenus.values()) {
            NativeWindowPolish.installTemplate(TrashCanMenus.MOD, panel.id(), () -> new TrashCanWindow(panel));
        }
    }

    @Override public boolean supportsGhostIngredients() { return panel != TrashCanMenus.ENERGY; }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return Component.translatable("trashcans.gui." + panel.path + ".title");
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var body = new DesktopWindowBounds(4, 18, 194, context.nativeView().imageBounds().height() - 112);
        var layout = NativeBatchLayouts.center(DesktopNativeLayout.builder().keep("machine", body, 0, 0).build(),
                context.fontWidth(title(context)) + 72);
        if (panel.recovery < 0) return layout;
        var first = context.model().getSlot(panel.recovery);
        var player = context.minecraft().player;
        if (player == null || !first.mayPickup(player) || !first.hasItem()) return layout;
        int edge = layout.width() + DesktopInsets.SALT.left() + DesktopInsets.SALT.right();
        return layout.toBuilder().exterior("history", new DesktopWindowBounds(202, 0, 34, 116), edge, 0).build();
    }
}
