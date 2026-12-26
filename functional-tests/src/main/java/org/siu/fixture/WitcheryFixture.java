package org.siu.fixture;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Use Witchery's server methods, including its own status synchronization. */
public final class WitcheryFixture {
    public static final int TARGET = 9, SOURCE = 10, HELMET = 39;
    public static final String QUERY = "mandrake root";
    private static final String LOCKS = "dev.sterner.witchery.feature.inventory_lock.InventoryLockManager";
    private WitcheryFixture() {}

    // Fabric places the jar before fuel in menu order. The block's own slot
    // numbers stay the same on both loaders. Never index these by screen order.
    public static Slot oven(AbstractContainerMenu menu, int index) {
        for (int i = 0; i < 5; i++) {
            Slot slot = menu.getSlot(i);
            if (slot.getContainerSlot() == index) return slot;
        }
        throw new IllegalStateException("Missing Witchery oven slot " + index);
    }

    public static boolean collected(AbstractContainerMenu menu, Player player, Item ash) {
        return !oven(menu, 0).hasItem() && !oven(menu, 1).hasItem() && !oven(menu, 2).hasItem()
                && player.getInventory().countItem(ash) == 1 && menu.getCarried().isEmpty();
    }

    public static void lock(ServerPlayer player, boolean lock) {
        try {
            if (lock) {
                for (int index : new int[]{TARGET, SOURCE, HELMET})
                    if (!player.getInventory().getItem(index).isEmpty())
                        throw new IllegalStateException("Expected empty Witchery test slot " + index);
                player.getInventory().setItem(SOURCE, new ItemStack(Items.STONE, 5));
            }
            var type = Class.forName(LOCKS);
            var instance = type.getField("INSTANCE").get(null);
            var action = type.getMethod(lock ? "lockSlot" : "unlockSlot", Player.class, int.class);
            action.invoke(instance, player, TARGET);
            action.invoke(instance, player, HELMET);
            type.getMethod("sync", ServerPlayer.class).invoke(instance, player);
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean synced(Player player, boolean locked) {
        try {
            var type = Class.forName(LOCKS);
            var instance = type.getField("INSTANCE").get(null);
            var isLocked = type.getMethod("isSlotLocked", Player.class, int.class);
            return (boolean) isLocked.invoke(instance, player, TARGET) == locked
                && (boolean) isLocked.invoke(instance, player, HELMET) == locked;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean moved(Player player) {
        var stack = player.getInventory().getItem(TARGET);
        return stack.is(Items.STONE) && stack.getCount() == 5 && player.getInventory().getItem(SOURCE).isEmpty()
            && player.inventoryMenu.getCarried().isEmpty() && synced(player, false);
    }

    public static CreativeModeTab tab() {
        try {
            var type = Class.forName("dev.sterner.witchery.client.creative_tab.WitcheryCreativeTab");
            return (CreativeModeTab) type.getMethod("getCreativeTab").invoke(type.getField("INSTANCE").get(null));
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static String tabId() { return String.valueOf(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab())); }
    public static boolean result(ItemStack stack) {
        return "witchery:mandrake_root".equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }
}
