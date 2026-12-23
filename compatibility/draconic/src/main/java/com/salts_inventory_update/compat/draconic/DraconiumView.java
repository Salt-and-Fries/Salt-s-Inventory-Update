package com.salts_inventory_update.compat.draconic;

import codechicken.lib.gui.modular.ModularGui;
import codechicken.lib.gui.modular.elements.GuiColourPicker;
import codechicken.lib.gui.modular.elements.GuiElement;
import codechicken.lib.gui.modular.elements.GuiRectangle;
import com.salts_inventory_update.compat.draconic.mixin.DraconicSlots;
import codechicken.lib.gui.modular.lib.container.ContainerScreenAccess;
import codechicken.lib.gui.modular.lib.geometry.Constraint;
import codechicken.lib.gui.modular.lib.geometry.GeoParam;
import com.brandon3055.brandonscore.client.gui.modulargui.GuiListDialog;
import com.brandon3055.draconicevolution.client.gui.DraconiumChestGui;
import com.brandon3055.draconicevolution.inventory.DraconiumChestMenu;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.jspecify.annotations.Nullable;

/** Keep all 26 columns, the original furnace and the native crafting grid.
 * Both work areas use the player's container as their positioning anchor. */
final class DraconiumView extends DraconiumChestGui implements DraconicExpansion {
    private @Nullable GuiElement<?> root;
    private @Nullable GuiColourPicker confined;

    @Override public void buildGui(ModularGui gui, ContainerScreenAccess<DraconiumChestMenu> screen) {
        DraconiumChest.prepare(screen.getMenu());
        super.buildGui(gui, screen);
        root = gui.getRoot();
        // Both relative constraints now meet at a six-pixel center gap.
        DraconicWindow.playerAnchor(root).constrain(GeoParam.WIDTH, Constraint.literal(6));
        if (furnaceProgress.getParent() instanceof GuiRectangle furnace)
            furnace.constrain(GeoParam.LEFT, Constraint.relative(root.get(GeoParam.LEFT), 88));
    }

    /** CCL positions cells in the GuiSlots constructor, before the root
     * constraints are final. Its next update is inside renderBackground,
     * after the desktop has already measured the first frame. */
    static void positionCells(ModularGui gui, DraconiumChestMenu menu) {
        var placed = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<DraconicSlots, Boolean>());
        for (var slot : menu.slots) {
            if (gui.getSlotHandler(slot) instanceof DraconicSlots grid && placed.add(grid))
                grid.siu$positionCells(gui.getRoot());
        }
    }

    private @Nullable GuiElement<?> popup() {
        if (root == null) return null;
        for (var child : root.getChildren()) {
            if ((child == colourDialog || child instanceof GuiListDialog<?>) && child.isEnabled() && !child.isRemoved())
                return child;
        }
        return null;
    }

    @Override public boolean siu$expanded() { return popup() != null; }

    @Nullable DesktopWindowBounds overlay(int left, int top) {
        var dialog = popup();
        if (dialog instanceof GuiColourPicker picker && picker != confined) {
            EnergyCorePalette.confine(picker, left, top, new DesktopWindowBounds(0, 0, 478, 268));
            confined = picker;
        }
        return dialog == null ? null : new DesktopWindowBounds((int) dialog.xMin() - left,
                (int) dialog.yMin() - top, (int) dialog.xSize(), (int) dialog.ySize());
    }
}
