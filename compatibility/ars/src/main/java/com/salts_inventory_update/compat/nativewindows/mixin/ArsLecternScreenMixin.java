package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.nativewindows.ArsLecternWindow;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.client.container.CraftingTerminalScreen", remap = false)
abstract class ArsLecternScreenMixin implements DesktopNativeTextInput, DesktopNativeWidgetInput {
    @Unique private EditBox siu$search;

    @Inject(method = {"init", "m_7856_"}, at = @At("RETURN"), require = 1)
    private void siu$searchField(CallbackInfo callback) {
        siu$search = ArsLecternWindow.search(this);
    }

    @Override public boolean desktopNativeTextInputFocused() {
        return siu$search != null && siu$search.isFocused();
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        // Render-time hover can be from a different region, e.g. a detached sort tab.
        // Re-evaluate the clicked virtual slot against the current committed layout.
        int slot = -1;
        var point = context.nativeSourceAt(x, y).orElse(null);
        boolean collapsed = context.nativeView().slots().stream().anyMatch(s -> s.menuSlotId() == 0 && s.active());
        if (point != null && point.regionId().equals("ledger")) {
            // The native lectern registers an inactive search field and wakes it
            // on the first typed character. Desktop shortcuts have priority until
            // an editable control takes focus, so wake it on the actual field hit.
            if (siu$search != null && (button == 0 || button == 1) &&
                    context.nativeView().widgets().stream().anyMatch(widget -> widget.visible()
                            && widget.type().endsWith("NoShadowTextField")
                            && DesktopNativeRegion.contains(widget.bounds(), point.x(), point.y()))) {
                siu$search.active = true;
                ((Screen) (Object) this).setFocused(siu$search);
            }
            int col = (int) Math.floor((point.x() - 12) / 18);
            int row = (int) Math.floor((point.y() - 20) / 18);
            if (col >= 0 && col < 9 && row >= 0 && row < (collapsed ? 3 : 7)) slot = row * 9 + col;
        }
        ArsLecternWindow.pointAt(this, slot);
        if (point != null && button == 0 && collapsed && context instanceof DesktopInputContext<?, ?> input
                && context.nativeView().widgets().stream().anyMatch(w -> w.visible() && w.active()
                    && w.bounds().x() == 98 && w.bounds().y() >= 85 && w.bounds().y() < 100
                    && point.x() >= w.bounds().x() && point.x() < w.bounds().x() + w.bounds().width()
                    && point.y() >= w.bounds().y() && point.y() < w.bounds().y() + w.bounds().height())) {
            return input.toggleRecipeBook();
        }
        return false;
    }
}
