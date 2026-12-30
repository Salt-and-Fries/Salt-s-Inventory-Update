package org.siu.fixture;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Both Curios releases expose the same two-slot handler. Use the second
 * slot to catch integrations that always claim the first matching group. */
public final class RefinedGear {
    public static final String GROUP = "refinedstorage_curios_integration";
    public static final String EMPTY_GRID = "rs-worn-empty-wireless_grid";
    public static final int INDEX = 1;
    public static final String QUARTZ = "rs-wireless_crafting_grid-powered";
    public static final int QUARTZ_SLOT = 12;
    private static final String COMMON = "com.refinedmods.refinedstorage.common.";
    private static final String ARSENAL = "com.refinedmods.refinedstorage.quartzarsenal.common.";
    private static final CurioGear GEAR = new CurioGear(GROUP, INDEX);

    private RefinedGear() {}

    public static ItemStack equipped(Player player) {
        return GEAR.equipped(player);
    }

    public static void exchange(ServerPlayer player) {
        GEAR.exchange(player);
    }

    public static boolean replaceWithCopy(ServerPlayer player) {
        return GEAR.replaceWithCopy(player);
    }

    public static String kind(String name) {
        if (name.equals(EMPTY_GRID)) return "wireless_grid";
        if (name.equals(QUARTZ)) return "wireless_crafting_grid";
        if (name.startsWith("rs-worn-powered-")) return name.substring("rs-worn-powered-".length());
        return name.substring(name.startsWith("rs-worn-") ? "rs-worn-".length() : "rs-".length());
    }

    public static Power power(String name, String version) {
        return name.startsWith("rs-worn-powered-") || name.equals(EMPTY_GRID) || name.equals(QUARTZ)
                ? new Power(name, version.equals("26.1.2")) : null;
    }

    /** Seed one ordinary device through the publisher's energy API before binding.
     * Opening must charge that same device exactly once, even when the hotbar is empty. */
    public static final class Power {
        private final String name;
        private final boolean modern;
        private BlockPos observer;
        private long expected;

        private Power(String name, boolean modern) {
            this.name = name;
            this.modern = modern;
        }

        private long read(ItemStack stack, String property) throws ReflectiveOperationException {
            var api = Class.forName(COMMON + "api.RefinedStorageApi");
            Object instance = api.getField("INSTANCE").get(null);
            Optional<?> storage;
            if (modern) {
                var context = Class.forName(COMMON + "api.support.energy.EnergyItemContext");
                storage = (Optional<?>) api.getMethod("getEnergyStorage", ItemStack.class, context)
                        .invoke(instance, stack, context.getField("READONLY").get(null));
            } else {
                storage = (Optional<?>) api.getMethod("getEnergyStorage", ItemStack.class).invoke(instance, stack);
            }
            return (long) Class.forName("com.refinedmods.refinedstorage.api.network.energy.EnergyStorage")
                    .getMethod(property).invoke(storage.orElseThrow(() -> new IllegalStateException("No energy storage for " + stack)));
        }

        private long cost(String action) throws ReflectiveOperationException {
            String entry = switch (kind(name)) {
                case "portable_grid_item" -> "PortableGrid";
                case "wireless_grid" -> "WirelessGrid";
                case "wireless_crafting_grid" -> "WirelessCraftingGrid";
                case "wireless_autocrafting_monitor" -> "WirelessAutocraftingMonitor";
                default -> throw new IllegalArgumentException(name);
            };
            String owner = name.equals(QUARTZ) ? ARSENAL : COMMON;
            var platform = Class.forName(owner + "Platform");
            Object config = platform.getMethod("getConfig").invoke(name.equals(QUARTZ)
                    ? null : platform.getField("INSTANCE").get(null));
            Object limits = Class.forName(owner + "Config").getMethod("get" + entry).invoke(config);
            return (long) Class.forName(owner + "Config$" + entry + "Entry")
                    .getMethod("get" + action + "EnergyUsage").invoke(limits);
        }

        public boolean grid() { return kind(name).equals("wireless_grid"); }
        public boolean empty() { return name.equals(EMPTY_GRID); }
        public String label() { return empty() ? "rs-worn-blocked" : "rs-worn-grid"; }

        public void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, Function<String, Block> lookup) {
            if (grid()) {
                // Query the controller through a separate wired grid, independent of the worn menu.
                observer = pos.south().east();
                RefinedFixture.place(player, level, observer, lookup.apply("refinedstorage:grid"));
                player.getInventory().setItem(9, new ItemStack(Items.STONE, 32));
                player.inventoryMenu.broadcastFullState();
            }
            try {
                var hand = player.getMainHandItem();
                if (player.isCreative() || read(hand, "getStored") != 0)
                    throw new IllegalStateException("Expected uncharged survival item for " + name);
                if (empty()) return;
                var api = Class.forName(COMMON + "api.RefinedStorageApi");
                var helper = api.getMethod("getEnergyItemHelper").invoke(api.getField("INSTANCE").get(null));
                var full = (ItemStack) Class.forName(COMMON + "api.support.energy.EnergyItemHelper")
                        .getMethod("createAtEnergyCapacity", Item.class).invoke(helper, hand.getItem());
                long cost = cost("Open");
                long charge = read(full, "getStored");
                if (charge != read(full, "getCapacity") || cost <= 0 || charge <= cost)
                    throw new IllegalStateException("Invalid " + name + " fixture, charged " + charge + ", cost " + cost);
                expected = charge - cost;
                player.setItemInHand(InteractionHand.MAIN_HAND, full);
                player.inventoryMenu.broadcastFullState();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot charge " + name, failure);
            }
        }

        public boolean transferred(ServerPlayer player, ServerLevel level, boolean deposit) {
            if (!empty()) debit(deposit ? "Insert" : "Extract");
            verify(equipped(player));
            return RefinedFixture.stored(level, observer, deposit && !empty() ? 32 : 0);
        }

        private void debit(String action) {
            try {
                long debit = cost(action);
                if (debit <= 0) throw new IllegalStateException("Unexpected wireless grid cost " + debit);
                expected -= debit;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing " + name + " energy costs", failure);
            }
        }

        public void crafted(ServerPlayer player) {
            debit("Crafting");
            verify(player.getInventory().getItem(QUARTZ_SLOT));
        }

        public void reopened(ServerPlayer player) {
            debit("Open");
            verify(name.equals(QUARTZ) ? player.getInventory().getItem(QUARTZ_SLOT) : equipped(player));
        }

        public boolean retained(ServerPlayer player, ServerLevel level) {
            if (name.equals(QUARTZ)) {
                verify(player.getInventory().getItem(QUARTZ_SLOT));
                return player.getMainHandItem().isEmpty() && player.getInventory().countItem(Items.OAK_LOG) == 0
                        && player.getInventory().countItem(Items.OAK_PLANKS) == 4;
            }
            verify(player.getMainHandItem());
            return !grid() || player.getInventory().getItem(9).is(Items.STONE)
                    && player.getInventory().getItem(9).getCount() == 32
                    && player.getInventory().countItem(Items.STONE) == 32
                    && RefinedFixture.stored(level, observer, 0);
        }

        public void verify(ItemStack stack) {
            try {
                long remaining = read(stack, "getStored");
                if (remaining != expected)
                    throw new IllegalStateException(name + " expected " + expected + " energy, got " + remaining);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect " + name, failure);
            }
        }
    }

    /** Remove the device from both hands. Only the published keybind may open it. */
    public static void stowQuartz(ServerPlayer player) {
        ItemStack source = player.getMainHandItem();
        if (source.isEmpty() || !RefinedFixture.bound(source) || !player.getInventory().getItem(QUARTZ_SLOT).isEmpty())
            throw new IllegalStateException("Expected bound Quartz Arsenal grid and empty destination");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(QUARTZ_SLOT, source);
        player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean quartzReady(Player player, Item device) {
        return player.getMainHandItem().isEmpty() && player.getInventory().getItem(9).is(Items.OAK_LOG)
                && player.getInventory().getItem(QUARTZ_SLOT).is(device);
    }

    public static Slot matrix(AbstractContainerMenu menu) {
        int top = result(menu).y - 18;
        return menu.slots.stream().filter(slot -> slot.x == 26 && slot.y == top)
                .findFirst().orElseThrow();
    }

    public static Slot result(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.getClass().getSimpleName().equals("CraftingGridResultSlot"))
                .findFirst().orElseThrow();
    }

    public static boolean planks(ItemStack stack) {
        return stack.is(Items.OAK_PLANKS) && stack.getCount() == 4;
    }

    /** Replay the publisher's shortcut request after the first window arrives. The actual
     * NeoForge binding is IN_GAME and cannot generate a second press on a GUI screen. */
    public static void repeatRequest(Player player, Item item) {
        try {
            var api = Class.forName(COMMON + "api.RefinedStorageApi");
            api.getMethod("useSlotReferencedItem", Player.class, Item[].class)
                    .invoke(api.getField("INSTANCE").get(null), player, new Item[]{item});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot repeat Refined Storage shortcut request", failure);
        }
    }

    public static void open(String name) {
        try {
            String owner = name.equals(QUARTZ) ? ARSENAL : COMMON;
            var mappings = Class.forName(owner + (name.equals(QUARTZ) ? "KeyMappings" : "content.KeyMappings"));
            var getter = switch (kind(name)) {
                case "portable_grid_item" -> "getOpenPortableGrid";
                case "wireless_grid" -> "getOpenWirelessGrid";
                case "wireless_crafting_grid" -> "getOpenWirelessCraftingGrid";
                case "wireless_autocrafting_monitor" -> "getOpenWirelessAutocraftingMonitor";
                default -> throw new IllegalArgumentException(name);
            };
            var mapping = (KeyMapping) mappings.getMethod(getter).invoke(mappings.getField("INSTANCE").get(null));
            // NeoForge consumes these bindings during InputEvent.Key, never on a tick.
            // Run that same handler before the fixture restores the original binding.
            var input = Class.forName(owner + "AbstractClientModInitializer")
                    .getDeclaredMethod("handleInputEvents");
            input.setAccessible(true);
            HostedInput.click(mapping, () -> input.invoke(null));
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Wireless control unavailable for " + name, ex);
        }
    }
}
