package org.siu.fixture;

import java.util.List;
import java.util.Map;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

/** Observe the publisher's four bucket slots and pump settings on both sides. */
public final class StorageTankFixture {
    private StorageTankFixture() {}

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
