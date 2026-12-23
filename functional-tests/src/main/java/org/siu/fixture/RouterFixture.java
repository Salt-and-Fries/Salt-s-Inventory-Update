package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared physical inputs for the stock and hosted Modular Routers probes. */
public final class RouterFixture {
    public static final String ROUTER = "modularrouters:modular_router";
    public static final String PULLER = "modularrouters:puller_module_1";
    public static final String MOD_FILTER = "modularrouters:mod_filter";
    public static final String BASIC = "modularrouters:module_basic";
    public static final int MODULE = 37;

    private RouterFixture() {}

    public static void prepare(ServerPlayer owner, Item module, Item filter) {
        owner.getInventory().clearContent();
        owner.getInventory().setItem(9, new ItemStack(module));
        owner.getInventory().setItem(10, new ItemStack(filter));
        owner.inventoryMenu.broadcastFullState();
    }

    public static boolean installed(AbstractContainerMenu menu, Item item) {
        return menu.slots.size() > MODULE && menu.getSlot(MODULE).getItem().is(item);
    }

    public static boolean nested(AbstractContainerMenu menu, Item filter) {
        var ghost = menu.getSlot(0).getItem();
        return ghost.is(filter) && ghost.getCount() == 1;
    }

    public static boolean eco(AbstractContainerMenu menu) {
        try {
            var router = menu.getClass().getMethod("getRouter").invoke(menu);
            return (boolean) router.getClass().getMethod("getEcoMode").invoke(router);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the active router", failure);
        }
    }

    public static boolean copied(AbstractContainerMenu menu, ItemStack carried) {
        var filter = menu.getSlot(0).getItem();
        return filter.is(Items.DIAMOND) && filter.getCount() == 1
                && carried.is(Items.DIAMOND) && carried.getCount() == 5;
    }

    public static boolean saved(ItemStack stack, boolean added) {
        try {
            return expected(added).equals(stack.getItem().getClass().getMethod("getModList", ItemStack.class)
                    .invoke(null, stack));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the held Mod Filter", failure);
        }
    }

    public static boolean displayed(Object screen, boolean added) {
        try {
            var mods = screen.getClass().getDeclaredField("mods");
            mods.setAccessible(true);
            return expected(added).equals(mods.get(screen));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the active Mod Filter list", failure);
        }
    }

    private static java.util.List<String> expected(boolean added) {
        return added ? java.util.List.of("minecraft") : java.util.List.of();
    }
}
