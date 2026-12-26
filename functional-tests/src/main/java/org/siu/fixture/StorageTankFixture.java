package org.siu.fixture;

import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

/** Observe the publisher's four bucket slots and pump settings on both sides. */
public final class StorageTankFixture {
    private StorageTankFixture() {}

    /** The pack test follows other machines. Preserve their stacks and verify every inventory slot. */
    public static final class PackSample {
        private ItemStack previous;
        private List<ItemStack> expected;

        public void seed(ServerPlayer player) {
            previous = player.getInventory().getItem(9).copy();
            player.getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
            expected = player.inventoryMenu.slots.stream().map(slot -> slot.getItem().copy()).toList();
            player.inventoryMenu.broadcastChanges();
        }

        public void restore(ServerPlayer player) {
            for (int i = 0; i < expected.size(); i++) {
                if (!ItemStack.matches(expected.get(i), player.inventoryMenu.getSlot(i).getItem())) {
                    throw new IllegalStateException("Tank altered pack inventory slot " + i);
                }
            }
            player.getInventory().setItem(9, previous);
            player.inventoryMenu.broadcastChanges();
        }
    }

    public static boolean conserved(ServerPlayer player, boolean pack) {
        ItemStack water = player.getInventory().getItem(9);
        return water.is(Items.WATER_BUCKET) && water.getCount() == 1 && player.inventoryMenu.slots.stream()
                .map(Slot::getItem).filter(stack -> !pack || stack.is(Items.BUCKET) || stack.is(Items.WATER_BUCKET))
                .mapToInt(ItemStack::getCount).sum() == 1;
    }

    public static boolean processed(AbstractContainerMenu menu, boolean filled) {
        List<?> slots = (List<?>) read(menu, "getExtraSlots");
        if (slots.size() != 4 || !menu.getCarried().isEmpty()) return false;
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = (Slot) slots.get(i);
            if (i >= 2 && slot.mayPlace(new ItemStack(Items.WATER_BUCKET))) return false;
            ItemStack stack = slot.getItem();
            if (i == (filled ? 2 : 3)) {
                if (!stack.is(filled ? Items.BUCKET : Items.WATER_BUCKET) || stack.getCount() != 1) return false;
            } else if (!stack.isEmpty()) {
                return false;
            }
        }
        Object fluid = read(menu, "getFluid");
        return (int) read(fluid, "getAmount") == (filled ? 1000 : 0)
            && (!filled || read(fluid, "getFluid") == Fluids.WATER);
    }

    /** Same order as the advanced tab, starting at its left arrow. */
    public enum PumpSetting {
        DIRECTION("isInput"), HANDLERS("shouldInteractWithFluidHandlers"),
        WORLD("shouldInteractWithWorld"), HAND("shouldInteractWithHand");

        private final String getter;

        PumpSetting(String getter) {
            this.getter = getter;
        }

        public boolean enabled(AbstractContainerMenu menu) {
            return (boolean) read(pump(menu), getter);
        }

        public int centerX() {
            return 12 + 18 * ordinal();
        }
    }

    public static boolean waterFilter(AbstractContainerMenu menu, boolean set) {
        Object filter = read(pump(menu), "getFluidFilterContainer");
        try {
            Object fluid = filter.getClass().getMethod("getFluid", int.class).invoke(filter, 0);
            return set ? read(fluid, "getFluid") == Fluids.WATER : (boolean) read(fluid, "isEmpty");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect pump filter", e);
        }
    }

    private static Object pump(AbstractContainerMenu menu) {
        Object upgrade = ((Map<?, ?>) read(menu, "getUpgradeContainers")).get(4);
        if (upgrade == null) throw new IllegalStateException("The fifth slot has no pump");
        return upgrade;
    }

    private static Object read(Object owner, String getter) {
        try {
            return owner.getClass().getMethod(getter).invoke(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect " + getter, e);
        }
    }
}
