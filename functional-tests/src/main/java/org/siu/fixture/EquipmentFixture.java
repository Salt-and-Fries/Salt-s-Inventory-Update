package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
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
    public static final String ROD = "aquaculture:iron_fishing_rod";
    public static final int ROD_SLOT = 15;

    public enum Accessory {
        BAIT(2, 12, "worm"), LINE(3, 13, "fishing_line"), BOBBER(4, 14, "bobber");

        public final int socket, source;
        public final String item;
        Accessory(int socket, int source, String name) {
            this.socket = socket;
            this.source = source;
            this.item = "aquaculture:" + name;
        }

        public boolean installed(AbstractContainerMenu menu, Player player, Item expected) {
            var slot = menu.getSlot(socket);
            return slot.isActive() && slot.getItem().is(expected) && slot.getItem().getCount() == 1
                    && player.getInventory().countItem(expected) == 0 && menu.getCarried().isEmpty();
        }
    }
    public static final String TANK = "dimstorage:dimensional_tank";
    public static final String CHEST = "dimstorage:dimensional_chest";
    public static final String TABLET = "dimstorage:dimensional_tablet";

    private EquipmentFixture() {}

    public static boolean attached(AbstractContainerMenu menu, Player player, Item item) {
        return attached(menu, player, item, 1);
    }

    private static boolean attached(AbstractContainerMenu menu, Player player, Item item, int count) {
        return menu.getSlot(0).hasItem() && menu.getSlot(1).isActive() && menu.getSlot(1).getItem().is(item)
                && menu.getSlot(1).getItem().getCount() == count && player.getInventory().getItem(10).isEmpty()
                && menu.getCarried().isEmpty();
    }

    public static boolean linked(Player player, Item tablet) {
        var hand = player.getMainHandItem();
        return hand.is(tablet) && !ItemStack.matches(hand, new ItemStack(tablet));
    }

    public static boolean stowed(AbstractContainerMenu menu, Player player, Item rod) {
        if (menu.getSlot(0).hasItem() || !player.getInventory().getItem(ROD_SLOT).is(rod)
                || player.getInventory().countItem(rod) != 1 || !menu.getCarried().isEmpty()) return false;
        for (int i = 1; i <= 4; i++) if (menu.getSlot(i).isActive()) return false;
        return true;
    }

    public static boolean restored(AbstractContainerMenu menu, Player player, Function<String, Item> items, int spareSlot) {
        var rod = items.apply(ROD);
        if (!menu.getSlot(0).getItem().is(rod) || player.getInventory().countItem(rod) != 0
                || !spare(menu, player, items.apply(HOOK), spareSlot)) return false;
        for (var part : Accessory.values()) if (!part.installed(menu, player, items.apply(part.item))) return false;
        return true;
    }

    /** Exact location of the spare. Stock Forge can merge it with the first hook on the rod. */
    public static boolean spare(AbstractContainerMenu menu, Player player, Item hook, int spareSlot) {
        if (!attached(menu, player, hook, spareSlot == 1 ? 2 : 1)) return false;
        for (int i = 5; i <= 20; i++) {
            var stack = menu.getSlot(i).getItem();
            if (i == spareSlot ? !stack.is(hook) || stack.getCount() != 1 : !stack.isEmpty()) return false;
        }
        return player.getInventory().countItem(hook) == (spareSlot < 0 ? 1 : 0);
    }

    /** Inspect physical chest storage independently of the tablet menu's mirrored slots. */
    static net.minecraft.world.Container contents(BlockEntity chest) {
        try {
            return (net.minecraft.world.Container) chest.getClass().getMethod("getStorage").invoke(chest);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect linked chest", failure);
        }
    }

    public static boolean stored(BlockEntity chest, MachineTransfer transfer) {
        var stack = contents(chest).getItem(transfer.slot());
        return stack.is(transfer.item()) && stack.getCount() == transfer.count();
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
        return liquid(menu, player, true);
    }

    public static void typeChannel(Screen input, Screen owner, String version, int channel) {
        var field = owner.children().stream().filter(widget -> widget instanceof EditBox box && box.visible
                && widget.getClass().getSimpleName().equals("FrequencyText")).map(EditBox.class::cast)
                .findFirst().orElseThrow(() -> new IllegalStateException("Tank frequency field unavailable"));
        try {
            CreativeInput.replace(input, field, Integer.toString(channel), CreativeInput.classic(version));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit tank channel", failure);
        }
    }

    /** The original channel retains the bucket. The alternate channel has never been filled. */
    public static boolean channel(AbstractContainerMenu menu, Player player, String version, int channel) {
        try {
            var owner = menu.getClass().getField("owner").get(menu);
            var frequency = owner.getClass().getMethod("getFrequency").invoke(owner);
            String getter = version.equals("1.20.1") ? "getChannel" : "channel";
            return (int) frequency.getClass().getMethod(getter).invoke(frequency) == channel
                    && configured(menu, true) && liquid(menu, player, channel == 1);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read dimensional tank frequency", failure);
        }
    }

    static boolean liquid(AbstractContainerMenu menu, Player player, boolean fullBucket) {
        if (!player.getInventory().getItem(10).is(Items.BUCKET)
                || player.getInventory().countItem(Items.WATER_BUCKET) != 0) return false;
        try {
            var owner = menu.getClass().getField("owner").get(menu);
            var state = owner.getClass().getField("liquidState").get(owner);
            // The server samples storage and syncs serverLiquid to the screen's clientLiquid.
            var stack = state.getClass().getField(player instanceof ServerPlayer ? "serverLiquid" : "clientLiquid").get(state);
            if (!fullBucket) return (boolean) stack.getClass().getMethod("isEmpty").invoke(stack);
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
