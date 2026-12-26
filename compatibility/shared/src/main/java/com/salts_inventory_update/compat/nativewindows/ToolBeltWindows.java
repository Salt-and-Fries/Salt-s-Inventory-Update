package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The publisher's V slot is independent of the Curios belt slot. Tool Belt
 * enables both by default and controls whether the V slot can be opened. */
final class ToolBeltWindows implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private final boolean equipment;

    private ToolBeltWindows(boolean equipment) { this.equipment = equipment; }

    static void install() {
        if (!DesktopEnvironment.isModLoaded(ToolBeltSources.MOD)) return;
        DesktopClientApi.onClientStarted(client ->
            DesktopEnvironment.registerIntegration(ToolBeltSources.MOD, ToolBeltSources::install));
        NativeWindowPolish.installTemplate(ToolBeltSources.MOD, ToolBeltSources.STORAGE, () -> new ToolBeltWindows(false));
        NativeWindowPolish.installTemplate(ToolBeltSources.MOD, "toolbelt:belt_slot_container", () -> new ToolBeltWindows(true));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        // The native equipment screen uses the crafting label as its title. SIU's
        // Character already supplies crafting, offhand, mannequin and armor.
        return equipment ? Component.translatable("item.toolbelt.belt") : c.originalTitle();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> c) {
        return NativeBatchLayouts.center(layout(c.nativeView(), equipment), c.fontWidth(title(c)) + 30);
    }

    static DesktopNativeLayout layout(DesktopNativeView view, boolean equipment) {
        if (!equipment) return NativeWindowPolish.slots(view);
        for (var slot : view.slots()) {
            if (!slot.player() && slot.active() && slot.bounds().equals(new DesktopWindowBounds(76, 43, 18, 18))) {
                return DesktopNativeLayout.builder().keep("belt-slot", slot.bounds(), 0, 0).build();
            }
        }
        return DesktopNativeLayout.automatic(view.automaticBounds());
    }
}
