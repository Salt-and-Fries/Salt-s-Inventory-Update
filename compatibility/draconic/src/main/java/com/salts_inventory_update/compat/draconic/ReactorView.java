package com.salts_inventory_update.compat.draconic;

import codechicken.lib.gui.modular.ModularGui;
import codechicken.lib.gui.modular.elements.GuiButton;
import codechicken.lib.gui.modular.elements.GuiRectangle;
import codechicken.lib.gui.modular.elements.GuiSlots;
import codechicken.lib.gui.modular.lib.container.ContainerScreenAccess;
import codechicken.lib.gui.modular.lib.geometry.Constraint;
import codechicken.lib.gui.modular.lib.geometry.GeoParam;
import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorComponent;
import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorCore.ReactorState;
import com.brandon3055.draconicevolution.client.gui.ReactorGui;
import com.brandon3055.draconicevolution.inventory.ReactorMenu;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** The cold fuel cells and the active graph occupy the same lower panel.
 * Preserve the original gauges, animated core and controls in both states. */
final class ReactorView extends ReactorGui implements DraconicExpansion {
    private static final int MODES_HEIGHT = 3 + 13 * TileReactorComponent.RSMode.values().length;
    private boolean expanded;

    @Override public void buildGui(ModularGui gui, ContainerScreenAccess<ReactorMenu> screen) {
        var menu = screen.getMenu();
        ReactorControls.prepare(menu);
        super.buildGui(gui, screen);
        var root = gui.getRoot();
        DraconicWindow.playerAnchor(root);
        int left = 23;
        for (var child : DraconicWindow.builtChildren(root)) {
            if (child instanceof GuiSlots slots) {
                slots.constrain(GeoParam.LEFT, Constraint.relative(root.get(GeoParam.LEFT), left));
                slots.constrain(GeoParam.TOP, Constraint.relative(root.get(GeoParam.TOP), 151));
                left += 78;
            } else if (child instanceof GuiButton button && button.xSize() == 64 && button.ySize() == 24) {
                // The original uses a global flag. Two open reactors must
                // retain independent signal panels and component targets.
                button.onPress(() -> expanded = !expanded).setToggleMode(() -> expanded);
            } else if (child instanceof GuiRectangle modes && modes.xSize() == 80 && modes.ySize() == MODES_HEIGHT) {
                modes.setEnabled(() -> expanded);
            }
        }
        refresh(menu);
    }

    void refresh(ReactorMenu menu) {
        component = ((ReactorControls.Selection) menu).siu$component();
        if (component == null || component.isRemoved() || ReactorControls.cold(menu)
                || menu.tile.reactorState.get() == ReactorState.BEYOND_HOPE) expanded = false;
        ((DraconicExpansion.Layout) menu).siu$expanded(expanded);
    }

    @Override public boolean siu$expanded() { return expanded; }

    static DesktopNativeLayout layout(ReactorMenu menu) {
        var layout = DesktopNativeLayout.builder();
        if (ReactorControls.cold(menu)) {
            return layout.keep("machine", new DesktopWindowBounds(0, 0, 248, 140), 0, 0)
                    .keep("fuel", new DesktopWindowBounds(0, 140, 172, 33), 0, 140)
                    .keep("charge", new DesktopWindowBounds(172, 185, 76, 33), 172, 140)
                    .keep("rim", new DesktopWindowBounds(0, 218, 248, 4), 0, 173)
                    .build();
        }
        layout.keep("machine", new DesktopWindowBounds(0, 0, 248, 222), 0, 0);
        if (((DraconicExpansion) menu).siu$expanded()) {
            int top = 219 - MODES_HEIGHT;
            layout.exterior("reactor-signal", new DesktopWindowBounds(248, top, 80, MODES_HEIGHT), 264, top + 24);
        }
        return layout.build();
    }
}
