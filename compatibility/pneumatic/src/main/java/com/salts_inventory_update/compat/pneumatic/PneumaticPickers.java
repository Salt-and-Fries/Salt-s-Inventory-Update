package com.salts_inventory_update.compat.pneumatic;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import me.desht.pneumaticcraft.client.gui.ItemSearcherScreen;
import me.desht.pneumaticcraft.client.gui.semiblock.AbstractLogisticsScreen;
import me.desht.pneumaticcraft.client.gui.semiblock.LogisticsLiquidFilterScreen;
import me.desht.pneumaticcraft.common.inventory.ItemSearcherMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;

/** The stock picker temporarily installs a client menu on the player. Keep
 * those display slots local and return the choice to the exact frame instead. */
public final class PneumaticPickers {
    private PneumaticPickers() {}

    public static boolean hosted(AbstractLogisticsScreen<?> owner) {
        var menu = owner.getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
    }

    public static void items(AbstractLogisticsScreen<?> owner, int slot) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        // The 6.x searcher permanently caches an empty result on a new survival
        // world unless the player has already populated the creative catalog.
        if (CreativeModeTabs.searchTab().getDisplayItems().isEmpty())
            CreativeModeTabs.tryRebuildTabContents(mc.level.enabledFeatures(),
                    mc.player.canUseGameMasterBlocks(), mc.level.registryAccess());
        mc.setScreen(new Items(owner, slot, mc.player.getInventory()));
    }

    public static void fluids(AbstractLogisticsScreen<?> owner, int slot) {
        Minecraft.getInstance().setScreen(new Fluids(owner, slot));
    }

    private static final class DisplayMenu extends ItemSearcherMenu {
        DisplayMenu(Inventory inventory) { super(0, inventory, null); }

        @Override public MenuType<?> getType() {
            throw new UnsupportedOperationException("Local item search has no server menu");
        }
    }

    private static final class Items extends ItemSearcherScreen implements DesktopNativeDialog {
        private final AbstractLogisticsScreen<?> frame;
        private final int slot;

        Items(AbstractLogisticsScreen<?> frame, int slot, Inventory inventory) {
            super(new DisplayMenu(inventory), inventory, Component.literal("Searcher"));
            this.frame = frame;
            this.slot = slot;
        }

        @Override public Screen desktopNativeParent(Screen owner) {
            return owner == frame && hosted(frame) ? frame : null;
        }

        @Override public void onClose() {
            if (minecraft.screen != this) return;
            if (!hosted(frame)) { minecraft.setScreen(null); return; }
            frame.updateItemFilter(slot, getSearchStack());
            minecraft.setScreen(frame);
        }
    }

    private static final class Fluids extends LogisticsLiquidFilterScreen implements DesktopNativeDialog {
        private final AbstractLogisticsScreen<?> frame;
        private final int slot;

        Fluids(AbstractLogisticsScreen<?> frame, int slot) {
            super(frame);
            this.frame = frame;
            this.slot = slot;
        }

        @Override public Screen desktopNativeParent(Screen owner) {
            return owner == frame && hosted(frame) ? frame : null;
        }

        @Override public void onClose() {
            if (minecraft.screen != this) return;
            if (!hosted(frame)) { minecraft.setScreen(null); return; }
            if (getFilter() != null) frame.updateFluidFilter(slot, PneumaticWire.filter(getFilter()));
            minecraft.setScreen(frame);
        }
    }
}
