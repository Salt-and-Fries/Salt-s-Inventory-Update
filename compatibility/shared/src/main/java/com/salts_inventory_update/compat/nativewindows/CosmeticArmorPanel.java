package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Character already supplies the mannequin, actual armor, crafting and offhand slots.
 * This native row owns the four independent cosmetic slots and their skin toggles. */
final class CosmeticArmorPanel implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static final String MOD = "cosmeticarmorreworked";
    static final String MENU = MOD + ":inventorycosarmor";
    static final String TITLE = "cos.gui.buttoncos";

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        return Component.translatable(TITLE);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> c) {
        // Center the native row under the full translated title and compact controls.
        return NativeBatchLayouts.center(layout(c.nativeView()), c.fontWidth(Component.translatable(TITLE)) + 30);
    }

    static DesktopNativeLayout layout(DesktopNativeView view) {
        var cells = view.slots().stream().filter(slot -> slot.menuSlotId() >= 46 && slot.menuSlotId() <= 49).toList();
        if (cells.size() != 4 || cells.stream().anyMatch(slot -> slot.player() || !slot.active()
                || !slot.bounds().equals(new DesktopWindowBounds(97 + 18 * (slot.menuSlotId() - 46), 61, 18, 18)))) {
            return DesktopNativeLayout.automatic(view.automaticBounds());
        }
        return DesktopNativeLayout.builder()
            .keep("cosmetic-armor", new DesktopWindowBounds(97, 61, 72, 18), 0, 0).build();
    }
}
