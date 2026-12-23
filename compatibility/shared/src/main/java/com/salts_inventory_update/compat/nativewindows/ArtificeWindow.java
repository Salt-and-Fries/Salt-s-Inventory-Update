package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The original has a transparent working area above the player inventory. */
final class ArtificeWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        NativeWindowPolish.installTemplate("irons_artifice", "irons_artifice:gun", ArtificeWindow::new);
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return ((ArtificeSource) context.model()).siu$modifierSource().getHoverName();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // Each socket occupies a 24 pixel cell. Eight cells extend past the original 176 pixel image.
        int halfWidth = 60;
        int top = 12;
        for (var slot : context.nativeView().slots()) {
            if (!slot.active() || slot.player()) continue;
            halfWidth = Math.max(halfWidth, Math.abs(slot.bounds().x() + 9 - 88) + 12);
            top = Math.min(top, slot.bounds().y() - 3);
        }
        var work = new DesktopWindowBounds(88 - halfWidth, top, 2 * halfWidth, 84 - top);
        return DesktopNativeLayout.builder().keep("preview-and-modifiers", work, 0, 0).build();
    }
}
