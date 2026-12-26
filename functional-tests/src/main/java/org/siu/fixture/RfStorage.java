package org.siu.fixture;

import java.awt.Point;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Exercise the actual module, lock button and virtual rows of Modular Storage. */
public enum RfStorage {
    TAKE(9), INSTALL("installed"), LOCK("locked"), PICKUP(10), DEPOSIT("stored"),
    FILTER("filtered"), WITHDRAW(-1), RETURN(10, "returned");

    public static final String MODULE = "rftoolsstorage:storage_module1";
    public static final String QUERY = "dia";
    public final int playerSlot;
    public final String label;
    public final boolean capture;

    RfStorage(int playerSlot) { this(playerSlot, null); }
    RfStorage(String frame) { this(-1, frame); }
    RfStorage(int playerSlot, String frame) {
        this.playerSlot = playerSlot;
        capture = frame != null;
        label = "rf-modular-" + (capture ? frame : name().toLowerCase(java.util.Locale.ROOT));
    }

    public static void seed(Player player, Item module) {
        player.getInventory().setItem(9, new ItemStack(module));
        player.getInventory().setItem(10, new ItemStack(Items.DIAMOND, 7));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean seeded(Player player, Item module) {
        return player.getInventory().getItem(9).is(module) && diamonds(player.getInventory().getItem(10));
    }

    public Slot source(AbstractContainerMenu menu) {
        return slot(menu, "player", playerSlot);
    }

    public static boolean ironPattern(AbstractContainerMenu menu) {
        for (int i = 0; i <= 9; i++) {
            var stack = slot(menu, "grid", i).getItem();
            if (stack.getCount() != 1 || !stack.is(i == 0 ? Items.IRON_BLOCK : Items.IRON_INGOT)) return false;
        }
        return true;
    }

    private static Slot slot(AbstractContainerMenu menu, String inventory, int index) {
        try {
            return (Slot) menu.getClass().getMethod("getSlotByInventoryAndIndex", String.class, int.class)
                    .invoke(menu, inventory, index);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing RFTools " + inventory + " cell", failure);
        }
    }

    public Point target(AbstractContainerMenu menu) {
        var card = menu.getSlot(0);
        // The height of the list varies with GUI scale. The lock and search
        // controls stay relative to the visible card. The list starts at 5,3.
        return switch (this) {
            case INSTALL -> new Point(card.x + 8, card.y + 8);
            case LOCK -> new Point(card.x + 8, card.y + 44);
            case FILTER -> new Point(50, card.y + 8);
            case DEPOSIT, WITHDRAW -> new Point(14, 12);
            default -> throw new IllegalStateException("Expected a player slot");
        };
    }

    public boolean matches(Player player, AbstractContainerMenu menu, Level level, BlockPos pos,
            Item module, int carried) {
        if (this == TAKE) return carried == 1 && player.getInventory().getItem(9).isEmpty();
        if (!menu.getSlot(0).getItem().is(module) || player.getInventory().countItem(module) != 0) return false;
        var tile = level.getBlockEntity(pos);
        try {
            if (tile == null || (boolean) tile.getClass().getMethod("isLocked").invoke(tile) != (this != INSTALL))
                return false;
            if (this == FILTER && !QUERY.equals(tile.getClass().getMethod("getFilter").invoke(tile))) return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Modular Storage state", failure);
        }
        var stack = menu.getSlot(3).getItem(); // first backing cell after the three card sockets
        int count = player.getInventory().countItem(Items.DIAMOND);
        return switch (this) {
            case INSTALL, LOCK, RETURN -> carried == 0 && stack.isEmpty() && count == 7;
            case PICKUP, WITHDRAW -> carried == 7 && stack.isEmpty() && count == 0;
            case DEPOSIT, FILTER -> carried == 0 && diamonds(stack) && count == 0;
            case TAKE -> false;
        };
    }

    private static boolean diamonds(ItemStack stack) {
        return stack.is(Items.DIAMOND) && stack.getCount() == 7;
    }
}
