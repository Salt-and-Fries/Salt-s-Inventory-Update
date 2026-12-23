package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Chisel Reborn paints a double-size stack only in its expanded 50-pixel well. */
@Pseudo
@Mixin(targets = "com.periut.chisel.gui.ChiselScreen", remap = false)
public abstract class RebornChiselScreenMixin implements DesktopNativeSlotDecorations {
    @Override public boolean desktopDecorateEmptySlot(int id) { return false; }

    @Override public boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int id, int x, int y) {
        if (!(context.model() instanceof AbstractContainerMenu menu)) return false;
        if (id > 0 && id <= 60) {
            // All 60 choices represent the same input quantity. The original
            // labels only the input, never each preview.
            var preview = menu.getSlot(id).getItem();
            context.item(preview.getCount() == 1 ? preview : preview.copyWithCount(1), x, y);
            return true;
        }
        if (id != 0) return false;
        var input = menu.getSlot(0);
        if (input.x != 24 || input.y != 24) return false;
        context.withTransform(x - 8, y - 8, 2, () -> context.item(input.getItem(), 0, 0));
        return true;
    }
}
