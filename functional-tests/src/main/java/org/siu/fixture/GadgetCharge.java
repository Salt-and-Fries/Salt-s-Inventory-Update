package org.siu.fixture;

import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Follow the Mining Gadget itself. A burning station can have power without charging its occupant. */
public final class GadgetCharge {
    public static final String STATION = "charginggadgets:charging_station";
    public static final int SOCKET = 1;

    private GadgetCharge() {}

    public static boolean empty(Player player, Item laser, String version) {
        var tool = player.getInventory().getItem(10);
        return tool.is(laser) && tool.getCount() == 1 && stored(tool, version) == 0;
    }

    public static boolean charging(AbstractContainerMenu menu, Player player, Item laser, String version) {
        var tool = menu.getSlot(SOCKET).getItem();
        return tool.is(laser) && tool.getCount() == 1 && stored(tool, version) > 0
                && player.getInventory().countItem(laser) == 0 && menu.getCarried().isEmpty();
    }

    /** Empty socket, one charged tool, no fuel or cursor left over. Compare charge only after retrieval. */
    public static int returned(AbstractContainerMenu menu, Player player, Item laser, String version) {
        var inventory = player.getInventory();
        if (menu.getSlot(0).hasItem() || menu.getSlot(SOCKET).hasItem() || !menu.getCarried().isEmpty()
                || !player.inventoryMenu.getCarried().isEmpty() || inventory.countItem(Items.COAL) != 0
                || inventory.countItem(laser) != 1) return 0;
        for (int i = 0; i < 36; i++) {
            var stack = inventory.getItem(i);
            if (stack.is(laser)) return stored(stack, version);
        }
        return 0;
    }

    // Read the same capability as the item's charge indicator, including its null read-only context.
    private static int stored(ItemStack tool, String version) {
        try {
            if (version.equals("1.20.1")) {
                var energy = Class.forName("net.minecraftforge.common.capabilities.ForgeCapabilities").getField("ENERGY");
                var optional = ItemStack.class.getMethod("getCapability", energy.getType(), Direction.class)
                        .invoke(tool, energy.get(null), null);
                var storage = ((Optional<?>) optional.getClass().getMethod("resolve").invoke(optional)).orElseThrow();
                return (int) Class.forName("net.minecraftforge.energy.IEnergyStorage").getMethod("getEnergyStored").invoke(storage);
            }
            boolean modern = version.equals("26.1.2");
            String root = "net.neoforged.neoforge.";
            var energy = Class.forName(root + "capabilities.Capabilities$" + (modern ? "Energy" : "EnergyStorage")).getField("ITEM");
            var storage = modern
                    ? ItemStack.class.getMethod("getCapability", energy.getType(), Object.class).invoke(tool, energy.get(null), null)
                    : ItemStack.class.getMethod("getCapability", energy.getType()).invoke(tool, energy.get(null));
            return modern ? (int) Class.forName(root + "transfer.energy.EnergyHandler").getMethod("getAmountAsInt").invoke(storage)
                    : (int) Class.forName(root + "energy.IEnergyStorage").getMethod("getEnergyStored").invoke(storage);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Mining Gadget charge on " + version, failure);
        }
    }
}
