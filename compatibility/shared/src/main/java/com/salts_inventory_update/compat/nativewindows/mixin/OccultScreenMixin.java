package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.nativewindows.OccultStorageWindow;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The original screen anchors its search and listing *above* topPos, by the configured row count. */
@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.client.gui.storage.StorageControllerGuiBase", remap = false)
abstract class OccultScreenMixin extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeTextInput, DesktopNativeWidgetInput {
    protected OccultScreenMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Unique private EditBox siu$search;
    @Shadow(remap = false) protected int rows;
    @Shadow(remap = false) protected ItemStack stackUnderMouse;
    @Shadow(remap = false) protected abstract boolean isPointInItemArea(double x, double y);

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        // The native click handler trusts the last rendered hover even for
        // unrelated controls. A quick move to Clear or a tab could withdraw
        // the previous stack. Resolve the actual clicked cell before dispatch.
        stackUnderMouse = ItemStack.EMPTY;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point != null && point.regionId().equals("terminal")) {
            double localX = leftPos + point.x(), localY = topPos + point.y();
            if (isPointInItemArea(localX, localY))
                stackUnderMouse = OccultStorageWindow.cellAt(this, context.nativeView().slotBounds(10).orElseThrow().x() < 0,
                    (int) localX, (int) localY);
        }
        return false;
    }

    // Not a child of the screen's focus path. Both releases forward keys and
    // characters to this field themselves, including inventory-bound letters.
    @Override public boolean desktopNativeTextInputFocused() {
        if (siu$search == null) siu$search = OccultStorageWindow.search(this);
        return siu$search.isFocused();
    }

    @Inject(method = {"init", "m_7856_"}, at = @At("RETURN"), remap = false)
    private void siu$measure(CallbackInfo ci) {
        siu$search = null;
        ((OccultStorageWindow.Target) getMenu()).siu$rows(rows);
    }
}
