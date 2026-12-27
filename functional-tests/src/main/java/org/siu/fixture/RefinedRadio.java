package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Keep the bound short-range transmitter in place while the long-range antenna comes and goes. */
public final class RefinedRadio {
    public static final String SOURCE = "rs-wireless_universal_grid";
    public static final String CLASSIC_SOURCE = "rs-classic-wireless_universal_grid";

    /** Open the second of two equally valid grids. A hotkey search would choose the first. */
    public static final class ClassicPair {
        private ItemStack first;
        private ItemStack snapshot;

        public void prepare(ServerPlayer player) {
            var inventory = player.getInventory();
            first = inventory.getItem(0);
            if (first != player.getMainHandItem() || !RefinedFixture.bound(first) || !inventory.getItem(1).isEmpty())
                throw new IllegalStateException("Expected one bound Universal Grid in hotbar slot 1");
            snapshot = first.copy();
            inventory.setItem(1, first.copy());
            player.inventoryMenu.broadcastFullState();
        }

        public boolean unchanged(ServerPlayer player) {
            return first == player.getInventory().getItem(0) && ItemStack.matches(snapshot, first)
                    && player.getMainHandItem() == player.getInventory().getItem(1)
                    && first != player.getMainHandItem() && RefinedFixture.bound(player.getMainHandItem());
        }

        public static void select(int number) {
            net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.getKey("key.keyboard." + number));
        }
    }

    public enum ClassicMode {
        CRAFTING, FLUID, NORMAL;

        public final String label = "rs-classic-universal-" + name().toLowerCase(java.util.Locale.ROOT);

        public static net.minecraft.client.gui.components.AbstractWidget button(
                net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen) {
            return screen.children().stream()
                    .filter(widget -> widget.getClass().getSimpleName().equals("UniversalGridSwitchGridTypeSideButton"))
                    .map(net.minecraft.client.gui.components.AbstractWidget.class::cast).findFirst().orElseThrow();
        }

        public boolean active(net.minecraft.world.inventory.AbstractContainerMenu menu,
                              net.minecraft.world.entity.player.Player player) {
            // All three modes use the same menu ID. A crafting matrix adds ten slots.
            if (!menu.getClass().getName().equals("com.refinedmods.refinedstorage.container.GridContainerMenu")
                    || menu.slots.size() != (this == CRAFTING ? 52 : 42) || !menu.getCarried().isEmpty()) return false;
            try {
                var grid = menu.getClass().getMethod("getGrid").invoke(menu);
                int slot = (int) menu.getClass().getMethod("getDisabledSlotNumber").invoke(menu);
                return slot >= 0 && player.getInventory().getItem(slot) == player.getMainHandItem()
                        && grid.getClass().getName().equals("com.ultramega.universalgrid.item.WirelessUniversalGrid")
                        && ((Enum<?>) grid.getClass().getMethod("getGridType").invoke(grid)).name().equals(name())
                        && RefinedFixture.bound(player.getMainHandItem());
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing classic Universal Grid type or slot", failure);
            }
        }
    }

    public enum Action {
        DEPOSIT("deposit"), OFFLINE("offline"), RECONNECT("reconnect");
        public final String label;
        Action(String name) { label = "rs-radio-" + name; }
        public int cursor() { return this == RECONNECT ? 32 : 0; }

        public String frame(boolean classic) { return classic ? label.replace("rs-radio-", "rs-classic-radio-") : label; }
    }

    public enum Tab {
        CRAFTING(1, "refinedstorage_quartz_arsenal:wireless_crafting_grid"),
        MONITOR(2, "refinedstorage:wireless_autocrafting_monitor"),
        GRID(0, "refinedstorage:wireless_grid");

        public final String menu;
        public final String label;
        public final int y;

        Tab(int index, String menu) {
            this.menu = menu;
            label = "rs-universal-" + name().toLowerCase(java.util.Locale.ROOT);
            y = index * 26 + 13;
        }

        public boolean owns(net.minecraft.world.inventory.AbstractContainerMenu menu,
                            net.minecraft.world.entity.player.Player player) {
            try {
                var getter = menu.getClass().getMethod("universalgrid$getDisabledSlot");
                var slot = getter.invoke(menu);
                if (slot == null) return false;
                var reference = getter.getReturnType();
                var resolve = reference.getMethod(reference.getSimpleName().equals("SlotReference") ? "resolve" : "get",
                        net.minecraft.world.entity.player.Player.class);
                var source = resolve.invoke(slot, player);
                if (source instanceof java.util.Optional<?> value) source = value.orElse(null);
                return source == player.getMainHandItem() && !player.getMainHandItem().isEmpty();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot resolve the active Universal Grid slot", failure);
            }
        }

        public int[] original(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen) {
            try {
                var areas = (java.util.List<?>) screen.getClass()
                        .getMethod("universalgrid$getGridTabExclusionAreas").invoke(screen);
                if (areas.size() != 1) throw new IllegalStateException("Missing Universal Grid attachment");
                var strip = (net.minecraft.client.renderer.Rect2i) areas.get(0);
                return new int[]{strip.getX() + strip.getWidth() - 15, strip.getY() + y};
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read the Universal Grid tabs", failure);
            }
        }
    }

    private final boolean classic;
    private BlockState antenna;

    public RefinedRadio(boolean classic) { this.classic = classic; }

    public void travel(MinecraftServer server, ServerPlayer player, BlockPos origin, Function<String, Block> lookup) {
        var level = server.overworld();
        var controller = origin.south();
        RefinedFixture.place(player, level, controller.west(), lookup.apply("refinedstorage:grid"));
        if (classic) {
            RefinedFixture.place(player, level, controller.above(), lookup.apply(RefinedFixture.menu("rs-classic-transmitter")));
            antenna = level.getBlockState(controller.above());
            classicPower(server, origin, false);
        } else {
            RefinedFixture.attachTransmitter(player, level, controller.east(),
                    lookup.apply(RefinedFixture.menu("rs-interdimensional")), Direction.EAST);
            antenna = level.getBlockState(controller.east());
        }
        player.getInventory().setItem(9, new ItemStack(Items.STONE, 32));
        player.inventoryMenu.broadcastFullState();
        // The transmitter extends range but does not keep its network loaded.
        command(server, "forceload add " + bounds(origin));
        command(server, "execute in minecraft:the_nether run tp @a 8.5 128 8.5");
    }

    // The Forge transmitter guards NetworkItemManager.open. Switch it before
    // the next attempt, while the player is in the other dimension.
    private static void classicPower(MinecraftServer server, BlockPos origin, boolean active) {
        var block = server.overworld().getBlockEntity(origin.south().above());
        try {
            var node = block.getClass().getMethod("getNode").invoke(block);
            var type = Class.forName("com.refinedmods.refinedstorage.blockentity.config.RedstoneMode");
            node.getClass().getMethod("setRedstoneMode", type).invoke(node, type.getField(active ? "LOW" : "HIGH").get(null));
            if ((boolean) node.getClass().getMethod("isActive").invoke(node) != active)
                throw new IllegalStateException("Wrong Forge transmitter signal");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot switch the Forge transmitter", failure);
        }
    }

    public static boolean classicReconnect(MinecraftServer server, ServerPlayer player, BlockPos origin) {
        var stock = player.getInventory().getItem(9);
        if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                || !RefinedFixture.bound(player.getMainHandItem()) || !stock.is(Items.STONE) || stock.getCount() != 32)
            return false;
        if (!RefinedFixture.stored(server.overworld(), origin.south().west(), 0))
            throw new IllegalStateException("Expected empty storage before the wireless deposit");
        classicPower(server, origin, true);
        return true;
    }

    public void switchAntenna(MinecraftServer server, BlockPos origin, Action action) {
        var level = server.overworld();
        var pos = origin.south().east();
        if (action == Action.OFFLINE) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        if (action == Action.RECONNECT) {
            level.setBlock(pos, antenna, 3);
            antenna.getBlock().setPlacedBy(level, pos, antenna, null, new ItemStack(antenna.getBlock().asItem()));
        }
    }

    public boolean valid(MinecraftServer server, ServerPlayer player, BlockPos origin, Action action) {
        var level = server.overworld();
        var cursor = player.containerMenu.getCarried();
        return (classic ? level.getBlockState(origin.south().above()).is(antenna.getBlock())
                : level.getBlockState(origin.south().east()).isAir() == (action == Action.OFFLINE))
                && RefinedFixture.bound(player.getMainHandItem()) && player.getInventory().getItem(9).isEmpty()
                && (action.cursor() == 0 ? cursor.isEmpty() : cursor.is(Items.STONE) && cursor.getCount() == 32)
                && RefinedFixture.stored(level, origin.south().west(), 32 - action.cursor());
    }

    public static boolean returnHome(MinecraftServer server, ServerPlayer player, BlockPos origin) {
        var slot = player.getInventory().getItem(9);
        if (!RefinedFixture.bound(player.getMainHandItem()) || !slot.is(Items.STONE) || slot.getCount() != 32
                || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                || !RefinedFixture.stored(server.overworld(), origin.south().west(), 0)) return false;
        command(server, "execute in minecraft:overworld run tp @a " + (origin.getX() + .5) + " "
                + origin.getY() + " " + (origin.getZ() - .5));
        command(server, "forceload remove " + bounds(origin));
        return true;
    }

    private static String bounds(BlockPos pos) {
        return (pos.getX() - 1) + " " + pos.getZ() + " " + (pos.getX() + 1) + " " + (pos.getZ() + 2);
    }

    private static void command(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }
}
