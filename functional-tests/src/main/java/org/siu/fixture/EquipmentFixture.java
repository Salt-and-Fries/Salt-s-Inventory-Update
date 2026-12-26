package org.siu.fixture;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Check published block state and the rod's real accessory inventory. */
public final class EquipmentFixture {
    public static final String TACKLE = "aquaculture:tackle_box";
    public static final String HOOK = "aquaculture:iron_hook";
    public static final String TANK = "dimstorage:dimensional_tank";
    public static final String CHEST = "dimstorage:dimensional_chest";
    public static final String TABLET = "dimstorage:dimensional_tablet";

    private EquipmentFixture() {}

    public static boolean attached(AbstractContainerMenu menu, Player player, Item item) {
        return menu.getSlot(0).hasItem() && menu.getSlot(1).isActive() && menu.getSlot(1).getItem().is(item)
                && menu.getSlot(1).getItem().getCount() == 1 && player.getInventory().getItem(10).isEmpty()
                && menu.getCarried().isEmpty();
    }

    public static boolean linked(Player player, Item tablet) {
        var hand = player.getMainHandItem();
        return hand.is(tablet) && !ItemStack.matches(hand, new ItemStack(tablet));
    }

    /** One hook remains on the rod. Track the other in the grid or on the player. */
    public static boolean spare(AbstractContainerMenu menu, Player player, Item hook, int gridSlot) {
        if (!attached(menu, player, hook)) return false;
        for (int i = 5; i <= 20; i++) {
            var stack = menu.getSlot(i).getItem();
            if (i == gridSlot ? !stack.is(hook) || stack.getCount() != 1 : !stack.isEmpty()) return false;
        }
        return player.getInventory().countItem(hook) == (gridSlot < 0 ? 1 : 0);
    }

    /** Compare against the physical chest, not the tablet menu's mirrored slots. */
    public static boolean stored(BlockEntity chest, MachineTransfer transfer) {
        try {
            var storage = (net.minecraft.world.Container) chest.getClass().getMethod("getStorage").invoke(chest);
            var stack = storage.getItem(transfer.slot());
            return stack.is(transfer.item()) && stack.getCount() == transfer.count();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect linked chest", failure);
        }
    }

    public static boolean configured(AbstractContainerMenu menu, boolean tank) {
        try {
            var owner = menu.getClass().getField("owner").get(menu);
            if (tank) return owner.getClass().getField("autoEject").getBoolean(owner);
            var frequency = owner.getClass().getMethod("getFrequency").invoke(owner);
            return (boolean) frequency.getClass().getMethod("hasOwner").invoke(frequency);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read dimensional device settings", failure);
        }
    }

    public static boolean removeTank(AbstractContainerMenu menu, Player player) {
        try {
            var owner = (BlockEntity) menu.getClass().getField("owner").get(menu);
            var level = player.level();
            var pos = owner.getBlockPos();
            if (level.getBlockEntity(pos) != owner || !menu.stillValid(player)) return false;
            return level.removeBlock(pos, false) && level.getBlockEntity(pos) == null && !menu.stillValid(player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot remove the active dimensional tank", failure);
        }
    }
}
