package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Use a powered grid and original booster slot on both the standalone and desktop clients. */
public final class AeNetworkFixture {
    private AeNetworkFixture() {}

    public static final String RADIO = "ae2:wireless_access_point";
    public static final String ANALYSER = "ae2netanalyser:network_analyser";
    public static final String PROFILER = "ae2netanalyser:tick_analyser";
    private static final String GUI = "com.glodblock.github.ae2netanalyser.client.gui.";

    public static final Card DIMENSION = new Card("dimension_card", 10);
    public static final List<Card> CARDS = List.of(new Card("infinity_card", 9), DIMENSION);

    public static void travel(MinecraftServer server, ServerPlayer player, BlockPos access, Item item) {
        // Both sides travel with the same ordinary AE2 terminal, without WTLib or import cards.
        var terminal = new ItemStack(item);
        try {
            WirelessTerminalFixture.link(server, access, terminal);
            WirelessTerminalFixture.charge(terminal);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot link the access point", failure);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, terminal);
        player.inventoryMenu.broadcastFullState();
        var commands = server.getCommands();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        // A dimension card extends range. It does not load the network chunks.
        commands.performPrefixedCommand(source, "forceload add " + access.getX() + " " + access.getZ()
                + " " + access.getX() + " " + (access.getZ() + 2));
        commands.performPrefixedCommand(source, "execute in minecraft:the_nether run tp @a 8.5 128 8.5");
    }

    public static boolean offline(AbstractContainerMenu menu) {
        try {
            var status = menu.getClass().getMethod("getLinkStatus").invoke(menu);
            var link = Class.forName("appeng.api.storage.ILinkStatus");
            if ((boolean) link.getMethod("connected").invoke(status)) return false;
            var reason = (net.minecraft.network.chat.Component) link.getMethod("statusDescription").invoke(status);
            return reason != null && !reason.getString().isBlank();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect wireless link status", failure);
        }
    }

    public static void breakRadio(MinecraftServer server, BlockPos pos) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " minecraft:air destroy");
        if (!server.overworld().isEmptyBlock(pos)) throw new IllegalStateException("Access point stayed in the world");
    }

    // Removing the access point can unmount the drive before the new grid
    // boots. Inspect the physical cell even when no DriveWatcher is mounted.
    public static boolean retainedStock(MinecraftServer server, BlockPos pos) {
        try {
            var drive = server.overworld().getBlockEntity(pos.south());
            var slots = drive.getClass().getMethod("getInternalInventory").invoke(drive);
            var cell = (ItemStack) Class.forName("appeng.api.inventories.InternalInventory")
                    .getMethod("getStackInSlot", int.class).invoke(slots, 0);
            return WirelessTerminalFixture.portableStock(cell, WirelessTerminalFixture.STOCK);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the disconnected drive", failure);
        }
    }

    public static boolean returnHome(MinecraftServer server, ServerPlayer player, BlockPos pos, Item item) {
        if (!player.getMainHandItem().is(item) || player.containerMenu != player.inventoryMenu
                || !player.inventoryMenu.getCarried().isEmpty()
                || !retainedStock(server, pos)) return false;
        var commands = server.getCommands();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        commands.performPrefixedCommand(source, "execute in minecraft:overworld run tp @a "
                + (pos.getX() + 0.5) + " " + pos.getY() + " " + (pos.getZ() + 0.5));
        commands.performPrefixedCommand(source, "forceload remove " + pos.getX() + " " + pos.getZ()
                + " " + pos.getX() + " " + (pos.getZ() + 2));
        return true;
    }

    public static void prepare(MinecraftServer server, ServerPlayer player, BlockPos access, Function<String, Item> lookup,
                               String version) {
        WirelessTerminalFixture.createGrid(server, access, lookup);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        for (var card : CARDS) player.getInventory().setItem(card.index, new ItemStack(lookup.apply(card.id())));
        if (StickFixture.available(version))
            player.getInventory().setItem(StickFixture.SOURCE, new ItemStack(lookup.apply(StickFixture.ITEM)));
        player.inventoryMenu.broadcastFullState();
    }

    public static void aim(net.minecraft.client.Minecraft client, BlockPos pos) {
        HostedInput.aim(client, net.minecraft.world.phys.Vec3.atCenterOf(pos));
        client.options.keyShift.setDown(true);
    }

    public static void bind(net.minecraft.client.Minecraft client, BlockPos pos) {
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, HostedInput.hit(client, pos));
    }

    public static boolean scanned(BlockPos access) {
        try {
            var owner = Class.forName("com.glodblock.github.ae2netanalyser.client.render.NetworkDataHandler");
            var data = owner.getMethod("pullData").invoke(null);
            if (data == null) return false;
            var nodes = (Object[]) data.getClass().getField("nodes").get(data);
            var links = (Object[]) data.getClass().getField("links").get(data);
            if (nodes == null || links == null || links.length < 2) return false;
            var positions = new java.util.HashSet<BlockPos>();
            for (var node : nodes) {
                positions.add((BlockPos) node.getClass().getMethod("pos").invoke(node));
            }
            return positions.contains(access) && positions.contains(access.south()) && positions.contains(access.south(2));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the analyser's network overlay", failure);
        }
    }

    // Inspect the publisher's queue on the integrated server after each ordinary button press.
    public static boolean profiling() {
        try {
            var queue = Class.forName("com.glodblock.github.ae2netanalyser.common.me.ticker.RequestBox");
            return (boolean) queue.getMethod("hasJob").invoke(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect profiler queue", failure);
        }
    }

    public static void duration(Object screen, String version) {
        try {
            var field = screen.getClass().getDeclaredField("durationInput");
            field.setAccessible(true);
            CreativeInput.replace((net.minecraft.client.gui.screens.Screen) screen,
                    (net.minecraft.client.gui.components.EditBox) field.get(screen), "2", CreativeInput.classic(version));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit profiler duration", failure);
        }
    }

    public static boolean receivedProfile() {
        try {
            var handler = Class.forName("com.glodblock.github.ae2netanalyser.client.render.ProfileDataHandler");
            var data = handler.getMethod("pullData").invoke(null);
            return data != null && !(boolean) data.getClass().getMethod("isCorrupt").invoke(data)
                    && data.getClass().getField("ticks").get(data) != null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect completed profile", failure);
        }
    }

    public static boolean nativeScreen(Object screen, String name) {
        String expected = switch (name) {
            case "ae2-analyser", "ae2-color-return" -> "GuiAnalyser";
            case "ae2-profiler" -> "GuiProfiler";
            case "ae2-color" -> "sub.GuiColorConfig";
            default -> throw new IllegalArgumentException(name);
        };
        return screen != null && screen.getClass().getName().equals(GUI + expected);
    }

    public static Slot booster(AbstractContainerMenu menu) {
        try {
            var field = menu.getClass().getDeclaredField("boosterSlot");
            field.setAccessible(true);
            return (Slot) field.get(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing radio booster slot", failure);
        }
    }

    public record Card(String item, int index) {
        public String id() { return "aeinfinitybooster:" + item; }
        public String label(boolean install) { return "ae2-radio-" + item + (install ? "-install" : "-remove"); }

        public boolean matches(AbstractContainerMenu menu, Item expected, boolean installed) {
            var stack = booster(menu).getItem();
            try {
                long range = (long) menu.getClass().getMethod("getRange").invoke(menu);
                long drain = (long) menu.getClass().getMethod("getDrain").invoke(menu);
                return drain > 0 && (installed
                        ? stack.is(expected) && stack.getCount() == 1 && range == Long.MAX_VALUE
                        : stack.isEmpty() && range > 0 && range < Long.MAX_VALUE);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read wireless range and drain", failure);
            }
        }
    }
}
