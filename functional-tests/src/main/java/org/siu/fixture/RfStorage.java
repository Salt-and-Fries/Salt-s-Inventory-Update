package org.siu.fixture;

import java.awt.Point;
import java.util.EnumSet;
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
    TAKE(9), INSTALL("installed"), LOCK("locked"), REMOVE_LOCKED(-1), PICK_APPLES(11), STORE_APPLES(-1),
    PICKUP(10), DEPOSIT("stored"),
    FILTER("filtered"), WITHDRAW(-1), RETURN(10, "returned"),
    PICK_SAMPLE(10), STAMP(-1), RESTORE_SAMPLE(10, "sampled"), CLEAR("cleared");

    public static EnumSet<RfStorage> steps(boolean withJei) {
        // The JEI route fills the complete drawer and clears it after transfer.
        return EnumSet.range(TAKE, withJei ? RETURN : CLEAR);
    }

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

    public boolean verifyServer() { return capture || this == REMOVE_LOCKED; }

    public static void seed(Player player, Item module) {
        player.getInventory().setItem(9, new ItemStack(module));
        player.getInventory().setItem(10, new ItemStack(Items.DIAMOND, 7));
        player.getInventory().setItem(11, new ItemStack(Items.APPLE, 3));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean seeded(Player player, Item module) {
        return player.getInventory().getItem(9).is(module) && diamonds(player.getInventory().getItem(10))
                && apples(player.getInventory().getItem(11));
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

    public static Slot output(AbstractContainerMenu menu) {
        return slot(menu, "grid", 0);
    }

    public Slot ghost(AbstractContainerMenu menu) {
        return switch (this) {
            case CLEAR -> output(menu);
            case STAMP -> slot(menu, "grid", 1);
            default -> throw new IllegalStateException("Expected a recipe cell");
        };
    }

    private static boolean sampled(AbstractContainerMenu menu) {
        var sample = slot(menu, "grid", 1).getItem();
        if (!sample.is(Items.DIAMOND) || sample.getCount() != 1) return false;
        for (int i = 2; i <= 9; i++) if (slot(menu, "grid", i).hasItem()) return false;
        return true;
    }

    public static boolean cleared(Player player, AbstractContainerMenu menu) {
        for (int i = 0; i <= 9; i++) {
            if (slot(menu, "grid", i).hasItem()) return false;
        }
        return menu.getCarried().isEmpty() && player.getInventory().countItem(Items.IRON_INGOT) == 0
                && player.getInventory().countItem(Items.IRON_BLOCK) == 0;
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
            case INSTALL, REMOVE_LOCKED -> new Point(card.x + 8, card.y + 8);
            case LOCK -> new Point(card.x + 8, card.y + 44);
            case FILTER -> new Point(50, card.y + 8);
            case STORE_APPLES, WITHDRAW -> new Point(14, 12);
            case DEPOSIT -> new Point(14, 28);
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
            if (compareTo(FILTER) >= 0
                    && !QUERY.equals(tile.getClass().getMethod("getFilter").invoke(tile))) return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Modular Storage state", failure);
        }
        // The search hides cell 3. A click on the first visible row must now
        // withdraw cell 4 and leave all three apples untouched.
        var first = menu.getSlot(3).getItem();
        var second = menu.getSlot(4).getItem();
        int fruit = player.getInventory().countItem(Items.APPLE);
        int count = player.getInventory().countItem(Items.DIAMOND);
        return switch (this) {
            case INSTALL, LOCK, REMOVE_LOCKED -> carried == 0 && first.isEmpty() && second.isEmpty() && fruit == 3 && count == 7;
            case PICK_APPLES -> carried == 3 && first.isEmpty() && second.isEmpty() && fruit == 0 && count == 7;
            case STORE_APPLES, RETURN -> carried == 0 && apples(first) && second.isEmpty() && fruit == 0 && count == 7;
            case PICKUP, WITHDRAW, PICK_SAMPLE -> carried == 7 && apples(first) && second.isEmpty() && fruit == 0 && count == 0;
            case STAMP -> carried == 7 && apples(first) && second.isEmpty() && fruit == 0 && count == 0 && sampled(menu);
            case RESTORE_SAMPLE, CLEAR -> carried == 0 && apples(first) && second.isEmpty() && fruit == 0 && count == 7
                    && (this == CLEAR ? cleared(player, menu) : sampled(menu));
            case DEPOSIT, FILTER -> carried == 0 && apples(first) && diamonds(second) && fruit == 0 && count == 0;
            case TAKE -> false;
        };
    }

    private static boolean apples(ItemStack stack) {
        return stack.is(Items.APPLE) && stack.getCount() == 3;
    }

    private static boolean diamonds(ItemStack stack) {
        return stack.is(Items.DIAMOND) && stack.getCount() == 7;
    }
}
