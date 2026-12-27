package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** A drawer's front mutates its contents. Aim at the body to open its controls. */
public final class DrawerFixture {
    public static final String ADDON = "titanium:addon_container";
    public static final String ARMORY = "functionalstorage:armory_cabinet";
    public static final String OAK = "functionalstorage:oak_1";
    public static final String COPPER = "functionalstorage:copper_upgrade";

    private DrawerFixture() {}

    public static List<String> blocks(String version) {
        var names = new ArrayList<>(List.of("oak_1", "oak_2", "oak_4", "framed_4", "fluid_1", "fluid_2", "fluid_4",
                "ender_drawer", "compacting_drawer", "simple_compacting_drawer", "compacting_framed_drawer",
                "framed_simple_compacting_drawer", "storage_controller", "framed_storage_controller"));
        if (!version.equals("1.20.1")) {
            names.add("framed_fluid_4");
            names.add("armory_cabinet");
        }
        return names;
    }

    public static boolean controller(String name) {
        return name.startsWith("drawer-") && name.endsWith("storage_controller");
    }

    public static void seed(Level level, BlockPos pos, ServerPlayer player, String id, Item copper) {
        if (id.equals(OAK)) {
            player.getInventory().setItem(9, new ItemStack(copper));
            player.inventoryMenu.broadcastFullState();
        }
        if (!id.equals(ARMORY)) return;
        // One non-match before 40 swords. Filtering and moving to the second
        // row puts the lone diamond sword in visible slot 0 (backing index 9).
        var tile = level.getBlockEntity(pos);
        try {
            var field = tile.getClass().getField("handler");
            var storage = field.get(tile);
            var set = field.getType().getMethod("setStackInSlot", int.class, ItemStack.class);
            for (int slot = 0; slot <= 40; slot++) {
                Item item = slot == 0 ? Items.IRON_AXE : slot == 9 ? Items.DIAMOND_SWORD : Items.IRON_SWORD;
                set.invoke(storage, slot, new ItemStack(item));
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare Armory Cabinet", error);
        }
    }

    public static Slot upgrade(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.x == 10 && slot.y == 70).findFirst().orElseThrow();
    }

    public static boolean priority(Level level, BlockPos pos) {
        return integer(level.getBlockEntity(pos), "getPriority") == 47;
    }

    public static boolean filtered(AbstractContainerMenu menu, int row) {
        return integer(menu, "getFilteredSlotCount") == 40 && integer(menu, "getScrollRow") == row
                && menu.getSlot(0).getItem().is(row == 0 ? Items.IRON_SWORD : Items.DIAMOND_SWORD);
    }

    public static boolean unfiltered(AbstractContainerMenu menu, boolean stored) {
        return integer(menu, "getScrollRow") == 0
                && integer(menu, "getFilteredSlotCount") == integer(menu, "getTotalArmorySlots")
                && menu.getSlot(0).getItem().is(Items.IRON_AXE)
                && (stored ? menu.getSlot(9).getItem().is(Items.DIAMOND_SWORD) : !menu.getSlot(9).hasItem());
    }

    public static void clear(net.minecraft.client.gui.screens.Screen screen, String version) {
        boolean classic = CreativeInput.classic(version);
        CreativeInput.tap(screen, 269, classic); // End
        for (int i = 0; i < "sword".length(); i++) CreativeInput.tap(screen, 259, classic); // Backspace
    }

    public static int sword(Player player) {
        for (int i = 0; i < 36; i++)
            if (player.getInventory().getItem(i).is(Items.DIAMOND_SWORD)) return i;
        return -1;
    }

    /** Read every backing cell, including the rows outside the 32-slot viewport. */
    public static boolean conserved(Level level, BlockPos pos, AbstractContainerMenu menu, Player player, boolean stored) {
        try {
            var tile = level.getBlockEntity(pos);
            var field = tile.getClass().getField("handler");
            var storage = field.get(tile);
            var getter = field.getType().getMethod("getStackInSlot", int.class);
            int count = integer(menu, "getTotalArmorySlots");
            for (int slot = 0; slot < count; slot++) {
                var stack = (ItemStack) getter.invoke(storage, slot);
                if (slot > 40 || slot == 9 && !stored) {
                    if (!stack.isEmpty()) return false;
                } else {
                    var expected = slot == 0 ? Items.IRON_AXE : slot == 9 ? Items.DIAMOND_SWORD : Items.IRON_SWORD;
                    if (!stack.is(expected) || stack.getCount() != 1) return false;
                }
            }
            return count >= 41 && player.getInventory().countItem(Items.DIAMOND_SWORD) == (stored ? 0 : 1)
                    && player.getInventory().countItem(Items.IRON_SWORD) == 0 && menu.getCarried().isEmpty();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Armory Cabinet", error);
        }
    }

    private static int integer(Object owner, String getter) {
        try {
            return (int) owner.getClass().getMethod(getter).invoke(owner);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect drawer " + getter, error);
        }
    }

}
