package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Exercise the publisher's actual decoration inputs and compare both menu implementations. */
public final class DecorationFixture {
    public static final String BARREL = "sophisticatedstorage:barrel";
    public static final String PLACED = "sophisticated-placed";
    public static final String LIMITED = "sophisticated-limited";
    public static final String LIMITED_BLOCK = "sophisticatedstorage:limited_barrel_2";
    public static final int MATERIAL_COUNT = 16;
    private DecorationFixture() {}

    // The front of a limited barrel deposits items. Use its top to open the menu.
    public static BlockHitResult top(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
    }

    public static void seed(ServerPlayer player, Item barrel) {
        player.getInventory().setItem(9, new ItemStack(barrel));
        player.getInventory().setItem(10, new ItemStack(Items.COBBLESTONE, MATERIAL_COUNT));
        player.inventoryMenu.broadcastChanges();
    }

    public static void seedPlaced(ServerPlayer player, Item barrel) {
        var inventory = player.getInventory();
        var decorated = inventory.getItem(9);
        if (!decorated.is(barrel) || !inventory.getItem(8).isEmpty() || !inventory.getItem(10).isEmpty()) {
            throw new IllegalStateException("Missing decoration result or occupied transfer slots");
        }
        inventory.setItem(8, decorated);
        inventory.setItem(9, new ItemStack(Items.DIRT, 3));
        inventory.setItem(10, new ItemStack(Items.APPLE, 5));
        MovingStorageFixture.seedBarrel(player);
    }

    public enum BarrelControl {
        DEPOSIT("transferToStorage"), SORT("sort"), MODE("sortMode"), WITHDRAW("transferToInventory");

        public final String component;

        BarrelControl(String component) {
            this.component = component;
        }

        public String button() {
            return (this == MODE ? "sortBy" : component) + "Button";
        }

        public static BarrelControl[] available(boolean limited) {
            return limited ? new BarrelControl[]{DEPOSIT, WITHDRAW} : values();
        }

        public boolean capture(boolean limited) {
            return this == (limited ? DEPOSIT : MODE);
        }

        public boolean transfer() {
            return this == DEPOSIT || this == WITHDRAW;
        }

        // The ordinary arrows filter by destination contents. Seed one of each accepted
        // item there. The unrelated stack of cobblestone must stay in the inventory.
        public void seedDestination(AbstractContainerMenu menu, ServerPlayer player) {
            var dirt = this == DEPOSIT ? menu.getSlot(0) : player.inventoryMenu.getSlot(9);
            var apple = this == DEPOSIT ? menu.getSlot(1) : player.inventoryMenu.getSlot(10);
            if (dirt.hasItem() || apple.hasItem()) throw new IllegalStateException("Occupied transfer destination");
            dirt.set(new ItemStack(Items.DIRT));
            apple.set(new ItemStack(Items.APPLE));
            menu.broadcastChanges();
            if (menu != player.containerMenu) player.inventoryMenu.broadcastChanges();
        }

        public boolean seeded(AbstractContainerMenu menu, Player player) {
            var dirt = this == DEPOSIT ? menu.getSlot(0) : player.inventoryMenu.getSlot(9);
            var apple = this == DEPOSIT ? menu.getSlot(1) : player.inventoryMenu.getSlot(10);
            return stack(dirt.getItem(), Items.DIRT, 1) && stack(apple.getItem(), Items.APPLE, 1);
        }

        public boolean matches(AbstractContainerMenu menu, Player player, Item barrel, boolean limited) {
            var inventory = player.getInventory();
            if (!menu.getCarried().isEmpty() || !inventory.getItem(8).is(barrel)
                    || !MovingStorageFixture.sample(inventory.getItem(11))) return false;
            var first = menu.getSlot(0).getItem();
            var second = menu.getSlot(1).getItem();
            // The second barrel reuses the first one's returned items, including its two seeds.
            int dirt = limited ? 6 : 4;
            int apples = limited ? 8 : 6;
            if (this == WITHDRAW) {
                return first.isEmpty() && second.isEmpty() && stack(inventory.getItem(9), Items.DIRT, dirt + 1)
                        && stack(inventory.getItem(10), Items.APPLE, apples + 1);
            }
            if (!inventory.getItem(9).isEmpty() || !inventory.getItem(10).isEmpty()) return false;
            // Dirt goes into the first slot. Name sorting must move apples before it.
            boolean sorted = this != DEPOSIT;
            if (!stack(sorted ? second : first, Items.DIRT, dirt)
                    || !stack(sorted ? first : second, Items.APPLE, apples)) return false;
            if (limited) return true;
            try {
                var sort = (Enum<?>) menu.getClass().getMethod("getSortBy").invoke(menu);
                return sort.name().equals(this == MODE ? "MOD" : "NAME");
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot inspect storage sort mode", e);
            }
        }

        private static boolean stack(ItemStack stack, Item item, int count) {
            return stack.is(item) && stack.getCount() == count;
        }
    }

    private static Slot slot(AbstractContainerMenu menu, String name) {
        try {
            return (Slot) menu.getClass().getMethod(name).invoke(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Decoration menu missing " + name, e);
        }
    }

    public static Slot storage(AbstractContainerMenu menu) { return slot(menu, "getStorageSlot"); }
    public static Slot result(AbstractContainerMenu menu) { return slot(menu, "getResultSlot"); }

    public static boolean pickerOpen(Object screen) {
        try {
            var field = screen.getClass().getDeclaredField("colorPicker");
            field.setAccessible(true);
            return field.get(screen) != null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Decoration screen missing color picker", e);
        }
    }

    public static int color(AbstractContainerMenu menu) {
        try {
            return (int) menu.getClass().getMethod("getMainColor").invoke(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Decoration menu missing tint state", e);
        }
    }

    public static boolean inherited(AbstractContainerMenu menu) {
        try {
            return (boolean) menu.getClass().getMethod("isSlotMaterialInherited", int.class).invoke(menu, 1);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read first vertical inheritance control", e);
        }
    }

    public static boolean consumed(AbstractContainerMenu menu) {
        var material = menu.getSlot(0).getItem();
        return !storage(menu).hasItem() && !result(menu).hasItem() && material.is(Items.COBBLESTONE)
                && material.getCount() > 0 && material.getCount() < MATERIAL_COUNT;
    }
}
