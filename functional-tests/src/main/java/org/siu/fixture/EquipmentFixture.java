package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;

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

    /** Stow the empty bucket. Using it again on the tank would drain it instead of opening the menu. */
    public static void stowBucket(ServerPlayer player) {
        var bucket = player.getMainHandItem();
        if (!bucket.is(Items.BUCKET) || bucket.getCount() != 1 || !player.getInventory().getItem(10).isEmpty())
            throw new IllegalStateException("Tank did not return a single bucket");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(10, bucket);
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean filled(AbstractContainerMenu menu, Player player) {
        if (!player.getInventory().getItem(10).is(Items.BUCKET)
                || player.getInventory().countItem(Items.WATER_BUCKET) != 0) return false;
        try {
            var owner = menu.getClass().getField("owner").get(menu);
            var state = owner.getClass().getField("liquidState").get(owner);
            // The server samples storage and syncs serverLiquid to the screen's clientLiquid.
            var stack = state.getClass().getField(player instanceof ServerPlayer ? "serverLiquid" : "clientLiquid").get(state);
            return stack.getClass().getMethod("getFluid").invoke(stack) == Fluids.WATER
                    && (int) stack.getClass().getMethod("getAmount").invoke(stack) == 1000;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read dimensional tank fluid", failure);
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
