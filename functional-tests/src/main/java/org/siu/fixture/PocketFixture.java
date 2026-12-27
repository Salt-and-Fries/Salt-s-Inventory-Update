package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared held-item sequence for the real screen and the hosted one.
 * Index 11 is the last visible cell after a one-row scroll, not a physical Slot. */
public final class PocketFixture {
    private PocketFixture() {}

    public static void seed(Player player) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 12));
    }

    public record Action(String name, int x, int y, int button, int carried, int index, int stored, boolean capture) {
        public boolean inventory() { return x == 0; }

        public boolean matches(AbstractContainerMenu menu, ItemStack cursor) {
            return iron(cursor, carried) && iron(stack(menu, index), stored);
        }
    }

    public static List<Action> actions(String label) {
        boolean scroll = label.equals("pocket-4");
        if (!scroll && !label.equals("pocket-1")) return List.of();
        int index = scroll ? 11 : 0;
        int x = scroll ? 133 : 25, y = scroll ? 75 : 37;
        var result = new ArrayList<Action>();
        if (scroll) result.add(new Action(label + "-down", 160, 74, 0, 0, index, 0, true));
        result.add(new Action(label + "-take", 0, 0, 0, 12, index, 0, false));
        result.add(new Action(label + "-load", x, y, 0, 0, index, 12, true));
        result.add(new Action(label + "-split", x, y, 1, 6, index, 6, false));
        result.add(new Action(label + "-one", x, y, 1, 5, index, 7, false));
        result.add(new Action(label + "-return", 0, 0, 0, 0, index, 7, true));
        if (scroll) result.add(new Action(label + "-up", 160, 36, 0, 0, index, 7, true));
        return result;
    }

    public static boolean delivered(Player player, AbstractContainerMenu menu, String label) {
        return iron(player.getInventory().getItem(9), 5) && menu.getCarried().isEmpty()
                && iron(stack(menu, label.equals("pocket-4") ? 11 : 0), 7);
    }

    public static boolean iron(ItemStack stack, int count) {
        return count == 0 ? stack.isEmpty() : stack.getItem() == Items.IRON_INGOT && stack.getCount() == count;
    }

    /** Reuse the very same tier four UUID after the normal paging and split sequence. */
    public static final class Inspection {
        private UUID id;
        private ItemStack unit;
        private ServerPlayer peer;
        private AbstractContainerMenu second;

        public void toOffhand(ServerPlayer player) {
            unit = player.getMainHandItem();
            if (unit.getCount() != 1 || !player.getOffhandItem().isEmpty() || !iron(player.getInventory().getItem(9), 5))
                throw new IllegalStateException("Unexpected Pocket Storage payment or held item");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.setItemInHand(InteractionHand.OFF_HAND, unit);
            player.inventoryMenu.broadcastFullState();
        }

        public boolean equipped(Player player) {
            return player.getMainHandItem().isEmpty() && ItemStack.matches(player.getOffhandItem(), unit)
                    && iron(player.getInventory().getItem(9), 5);
        }

        public boolean same(AbstractContainerMenu menu, int copper, int gold) {
            if (menu == null || !menu.getClass().getName().endsWith(".gui.PSUContainer")) return false;
            var row = stack(menu, 1);
            var other = stack(menu, 2);
            return (id == null || id.equals(identity(menu))) && iron(stack(menu, 11), 7)
                    && (copper == 0 ? row.isEmpty() : row.is(Items.COPPER_INGOT) && row.getCount() == copper)
                    && (gold == 0 ? other.isEmpty() : other.is(Items.GOLD_INGOT) && other.getCount() == gold);
        }

        private static UUID identity(AbstractContainerMenu menu) {
            try {
                var uuid = menu.getClass().getDeclaredField("uuid");
                uuid.setAccessible(true);
                return (UUID) uuid.get(menu);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Missing Pocket Storage UUID", error);
            }
        }

        // A distinct, non-networked viewer bound to the same authoritative handler.
        public void join(ServerLevel level, ServerPlayer player, AbstractContainerMenu first) {
            if (!equipped(player) || !same(first, 0, 0)) throw new IllegalStateException("Lost tier four data");
            id = identity(first);
            try {
                peer = ServerPeer.at(level, player, new UUID(0, 367734), "PocketGuest");
                var handler = first.getClass().getField("handler");
                second = first.getClass().getConstructor(int.class, Inventory.class, UUID.class, handler.getType())
                        .newInstance(73, peer.getInventory(), id, handler.get(first));
                for (int i = 0; i < 3; i++) deposit(1, new ItemStack(Items.COPPER_INGOT, 64));
                if (!same(first, 192, 0) || !same(second, 192, 0)) throw new IllegalStateException("Missing guest payment");
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot open second storage view", error);
            }
        }

        private void deposit(int slot, ItemStack stack) throws ReflectiveOperationException {
            second.setCarried(stack);
            second.getClass().getMethod("networkSlotClick", int.class, boolean.class, boolean.class, boolean.class)
                    .invoke(second, slot, false, false, false);
            if (!second.getCarried().isEmpty()) throw new IllegalStateException("Guest item rejected");
        }

        public void remove(ServerPlayer player) {
            if (!equipped(player)) throw new IllegalStateException("Offhand item replaced prematurely");
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            player.inventoryMenu.broadcastFullState();
        }

        public void inspect(ServerLevel level, ServerPlayer player) {
            if (!same(second, 192, 0)) throw new IllegalStateException("Unexpected guest storage");
            inspectById(level, player);
        }

        public void inspectById(ServerLevel level, ServerPlayer player) {
            if (id == null || !player.getOffhandItem().isEmpty() || !player.getMainHandItem().isEmpty())
                throw new IllegalStateException("Unexpected inspection source");
            var server = level.getServer();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack()
                    .withLevel(level).withEntity(player).withSuppressedOutput(), "pocketstorage open " + id);
        }

        public boolean taken(Player player, AbstractContainerMenu menu) {
            return same(menu, 128, 0) && player.getInventory().getItem(10).is(Items.COPPER_INGOT)
                    && player.getInventory().countItem(Items.COPPER_INGOT) == 64
                    && player.getInventory().countItem(Items.IRON_INGOT) == 5 && menu.getCarried().isEmpty();
        }

        public void leave(ServerPlayer player, AbstractContainerMenu first) {
            if (!taken(player, first) || !same(second, 128, 0)) throw new IllegalStateException("Missing shared withdrawal");
            try {
                deposit(2, new ItemStack(Items.GOLD_INGOT, 8));
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot change guest cell", error);
            }
            second.removed(peer);
            second = null;
            peer = null;
            if (!same(first, 128, 8)) throw new IllegalStateException("Lost changes on guest exit");
        }

        public void restore(ServerPlayer player) {
            if (player.containerMenu != player.inventoryMenu || !player.getOffhandItem().isEmpty()
                    || !player.inventoryMenu.getCarried().isEmpty()) throw new IllegalStateException("Inspector retained cursor or item");
            player.setItemInHand(InteractionHand.OFF_HAND, unit);
            player.inventoryMenu.broadcastFullState();
        }

        public boolean balance(ServerLevel level, ServerPlayer player, AbstractContainerMenu menu, int dropped) {
            int loose = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(12)).stream()
                    .map(ItemEntity::getItem).filter(s -> s.is(Items.COPPER_INGOT)).mapToInt(ItemStack::getCount).sum();
            var inventory = player.getInventory();
            return same(menu, 128 - dropped, 8) && equipped(player) && menu.getCarried().isEmpty()
                    && player.inventoryMenu.getCarried().isEmpty() && inventory.countItem(Items.IRON_INGOT) == 5
                    && inventory.countItem(Items.GOLD_INGOT) == 0
                    && inventory.countItem(Items.COPPER_INGOT) + loose == 64 + dropped;
        }
    }

    public static ItemStack stack(AbstractContainerMenu menu, int index) {
        try {
            Object handler = menu.getClass().getField("handler").get(menu);
            return (ItemStack) handler.getClass().getMethod("getStackInSlot", int.class).invoke(handler, index);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to read Pocket Storage cell " + index, failure);
        }
    }
}
