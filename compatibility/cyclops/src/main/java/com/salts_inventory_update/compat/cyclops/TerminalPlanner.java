package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.compat.cyclops.mixin.TerminalRequest;
import java.util.function.Predicate;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.commoncapabilities.api.ingredient.IngredientComponent;
import org.cyclops.cyclopscore.inventory.ItemLocation;
import org.cyclops.integrateddynamics.api.part.PartPos;
import org.cyclops.integratedterminals.core.client.gui.CraftingOptionGuiData;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageBase;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageCraftingOptionAmountBase;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageCraftingPlanBase;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientItemOpenPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientPartOpenPacket;

/** A terminal can open a quantity page or shift directly to the plan. Preserve
 * the exact originating cable face or portable slot in both directions. */
final class TerminalPlanner {
    private TerminalPlanner() {}

    static boolean request(AbstractContainerMenu menu, TerminalRequest route,
                           IngredientComponent<?, ?> component, int amount, int channel, String tabName) {
        if (amount < 1 || !route.siu$plan().isEmpty() || route.siu$option().isEmpty()) return false;
        if (menu instanceof ContainerTerminalStorageBase<?> terminal) {
            return terminal.getLocation() == route.siu$location()
                    && terminal.getLocationInstance().equals(route.siu$origin())
                    && tabName.equals(terminal.getSelectedTab())
                    && channel == terminal.getSelectedChannel()
                    && terminal.getTabServer(tabName) instanceof TerminalControls.IngredientTab tab
                    && component != null && component.getName().toString().equals(tab.siu$ingredient())
                    && tab.siu$offers(channel, route.siu$option());
        }

        // Between pages only quantity is editable. Never accept a client plan.
        var source = source(menu);
        return source != null && source.getLocation() == route.siu$location()
                && source.getLocationInstance().equals(route.siu$origin())
                && source.getComponent() == component && source.getChannel() == channel
                && source.getTabName().equals(tabName) && source.getCraftingOption() != null
                && TerminalWire.option(menu, source.getCraftingOption())
                        .equals(route.siu$option());
    }

    private static CraftingOptionGuiData<?, ?, ?> source(AbstractContainerMenu menu) {
        if (menu instanceof ContainerTerminalStorageCraftingOptionAmountBase<?> amount)
            return amount.getCraftingOptionGuiData();
        if (menu instanceof ContainerTerminalStorageCraftingPlanBase<?> plan)
            return plan.getCraftingOptionGuiData();
        return null;
    }

    // The return packets have no public getters. Match the publisher's encoding
    // of the server's return route including tab, channel and exact owner.
    static boolean backToItem(AbstractContainerMenu menu, Predicate<TerminalStorageIngredientItemOpenPacket> matches) {
        var data = source(menu);
        return data != null && data.getLocationInstance() instanceof ItemLocation item
                && matches.test(new TerminalStorageIngredientItemOpenPacket(item, data.getTabName(), data.getChannel()));
    }

    static boolean backToPart(AbstractContainerMenu menu, Predicate<TerminalStorageIngredientPartOpenPacket> matches) {
        var data = source(menu);
        return data != null && data.getLocationInstance() instanceof PartPos part
                && matches.test(new TerminalStorageIngredientPartOpenPacket(
                        part.getPos().getBlockPos(), part.getSide(), data.getTabName(), data.getChannel()));
    }
}
