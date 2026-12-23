package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import mekanism.client.gui.GuiMekanism;
import mekanism.common.inventory.container.slot.IVirtualSlot;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "mekanism.client.gui.GuiMekanism", remap = false)
abstract class MachineScreenMixin implements DesktopNativeSlotGeometry {
    @Shadow protected abstract @Nullable Slot findSlot(double mouseX, double mouseY);

    @Override public @Nullable DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds original) {
        var screen = (GuiMekanism<?>) (Object) this;
        if (!(screen.getMenu().getSlot(id) instanceof IVirtualSlot slot)) return original;
        var window = slot.getLinkedWindow();
        // A closed child still owns its old suppliers. A never-opened child
        // reports the (0, 0) placeholder in the menu's constructor.
        if (window != null && !screen.getWindows().contains(window)) return null;
        if (window == null && slot.getActualX() == 0 && slot.getActualY() == 0) return null;
        return new DesktopWindowBounds(slot.getActualX() - 1, slot.getActualY() - 1, 18, 18);
    }

    @Override public int desktopSlotAt(double x, double y) {
        var screen = (GuiMekanism<?>) (Object) this;
        var slot = findSlot(x + screen.getGuiLeft(), y + screen.getGuiTop());
        return slot == null ? -1 : slot.index;
    }
}
