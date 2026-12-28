package org.siu.fixture;

import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

/** Switch bodies using the native in-world overlay. The occupied forge comes
 * from the regular DNA creation sequence, which resumes after the return trip. */
public final class ShellTrip {
    private Minecraft mc;
    private final String version;
    private final HostedSteps steps;
    private final Consumer<Consumer<ServerPlayer>> server;
    private final BooleanSupplier done;
    private final Consumer<String> frame;
    private final BooleanSupplier clear;
    private BlockPos home;
    private BlockPos away;
    private Direction front;

    public ShellTrip(String version, HostedSteps steps,
                     Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                     Consumer<String> frame, BooleanSupplier clear) {
        this.version = version;
        this.steps = steps;
        this.server = server;
        this.done = done;
        this.frame = frame;
        this.clear = clear;
    }

    public void add(Supplier<AbstractContainerMenu> menu, Runnable close, BooleanSupplier reopened) {
        steps.add("shell-leave-menu", () -> {
            // The desktop harness plans its steps before the first client tick.
            mc = Minecraft.getInstance();
            var forge = ShellFixture.host(menu.get());
            away = forge.getBlockPos().immutable();
            front = forge.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
            home = away.relative(front.getClockWise(), 3);
            close.run();
        }, this::world, () -> {}, 8);
        steps.add("shell-pair", () -> server.accept(this::pair), () -> done.getAsBoolean()
                && mc.level.getBlockEntity(home) != null && hasMarker(mc.player), () -> {}, 7);
        enter("cancel", true);
        steps.add("shell-cancel", () -> HostedInput.middleClick(mc, version),
                () -> world() && !open() && !moving() && hasMarker(mc.player), () -> {}, 6);
        verify("cancel", true);
        for (boolean outbound : new boolean[]{true, false}) {
            String leg = outbound ? "depart" : "return";
            enter(leg, outbound);
            steps.add("shell-" + leg + "-select", () -> HostedInput.clickWindow(mc, version, x(), y()),
                    () -> !open() && moving(), () -> {}, 4);
            steps.add("shell-" + leg + "-arrived", () -> {}, () -> world() && !moving() && !open()
                    && nearby(mc.player, outbound ? away : home) && markerMatches(mc.player, !outbound),
                    () -> frame.accept("shell-" + leg + "-arrived"), 8);
            verify(leg, !outbound);
        }
        stand("manage", false);
        steps.add("shell-reopen", () -> use(away), reopened, () -> {
            if (!ShellFixture.host(menu.get()).getBlockPos().equals(away) || !hasMarker(mc.player))
                throw new IllegalStateException("Wrong occupied forge or wrong inventory after transfer");
        }, 8);
    }

    private boolean world() {
        return clear.getAsBoolean() && mc.player.containerMenu == mc.player.inventoryMenu
                && mc.player.inventoryMenu.getCarried().isEmpty();
    }

    private void pair(ServerPlayer player) {
        var level = player.level();
        if (player.containerMenu != player.inventoryMenu || !player.getInventory().getItem(9).isEmpty())
            throw new IllegalStateException("Expected the closed forge and an empty sample slot");
        var block = level.getBlockState(away);
        // The 1.21.1 port's raw default is the upper half. Match getStateForPlacement.
        var empty = block.getBlock().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front)
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        // Both halves are needed for real ray hits and chamber animation.
        for (var pos : List.of(home, away)) {
            for (int d = 0; d <= 2; d++) {
                var tile = pos.relative(front, d);
                level.setBlockAndUpdate(tile.below(), Blocks.STONE.defaultBlockState());
                if (d > 0) {
                    level.removeBlock(tile, false);
                    level.removeBlock(tile.above(), false);
                }
            }
            if (pos.equals(home)) level.setBlock(pos, empty, 2);
            level.setBlockAndUpdate(pos.above(), level.getBlockState(pos)
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        }
        ShellFixture.charge(level.getBlockEntity(home), true, version.equals("1.21.1"), false);
        player.getInventory().setItem(9, new ItemStack(Items.PRISMARINE_CRYSTALS, 7));
        player.inventoryMenu.broadcastFullState();
    }

    // Set up each approach in front of the door. No position is changed while
    // the transfer is running. Both arrivals are checked before moving again.
    private void stand(String label, boolean fromHome) {
        steps.add("shell-" + label + "-approach", () -> server.accept(player -> {
            var pos = (fromHome ? home : away).relative(front);
            player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        }), () -> done.getAsBoolean() && world() && !mc.player.isShiftKeyDown()
                && mc.player.blockPosition().equals((fromHome ? home : away).relative(front)), () -> {}, 8);
    }

    private void use(BlockPos pos) {
        var upper = pos.above();
        HostedInput.aim(mc, Vec3.atCenterOf(upper));
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, upper));
    }

    private double x() { return mc.getWindow().getGuiScaledWidth() / 2. + 76; }
    private double y() { return mc.getWindow().getGuiScaledHeight() / 2. + 8; }

    private void enter(String leg, boolean fromHome) {
        stand(leg, fromHome);
        String label = "shell-" + leg + "-wheel";
        steps.add(label + "-enter", () -> use(fromHome ? home : away), () -> world() && open(),
                () -> {}, 8);
        steps.add(label, () -> HostedInput.moveWindow(mc, version, x(), y()),
                () -> open() && selected(fromHome ? away : home), () -> frame.accept(label), 10);
    }

    private void verify(String leg, boolean original) {
        steps.add("shell-" + leg + "-authority", () -> server.accept(player -> {
            BlockPos occupied = original ? away : home;
            BlockPos empty = original ? home : away;
            var level = player.level();
            if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                    || !markerMatches(player, original) || !nearby(player, empty)
                    || !state(level.getBlockEntity(occupied), "EXTERMINATE")
                    || !state(level.getBlockEntity(empty), "CREATE"))
                throw new IllegalStateException("Forge ownership or inventory changed incorrectly on " + leg);
        }), done, () -> {}, 5);
    }

    private static boolean nearby(Player player, BlockPos pos) {
        return player.blockPosition().distSqr(pos) <= 2;
    }

    private static boolean hasMarker(Player player) { return markerMatches(player, true); }

    static boolean marker(ItemStack stack) {
        return stack.is(Items.PRISMARINE_CRYSTALS) && stack.getCount() == 7;
    }

    private static boolean markerMatches(Player player, boolean original) {
        var inventory = player.getInventory();
        return inventory.countItem(Items.PRISMARINE_CRYSTALS) == (original ? 7 : 0)
                && (!original || marker(inventory.getItem(9)));
    }

    private static boolean state(BlockEntity forge, String expected) {
        try {
            return ((Enum<?>) forge.getClass().getMethod("getShellState").invoke(forge)).name().equals(expected);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static Object overlay() throws ReflectiveOperationException {
        return Class.forName("com.ultramega.playershells.gui.ShellSelectionOverlay").getField("INSTANCE").get(null);
    }

    private static boolean open() {
        try {
            var overlay = overlay();
            return (boolean) overlay.getClass().getMethod("isOpened").invoke(overlay);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static boolean moving() {
        try {
            return (boolean) Class.forName("com.ultramega.playershells.utils.CameraHandler")
                    .getMethod("isCameraOutsideOfPlayer").invoke(null);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static boolean selected(BlockPos expected) {
        try {
            var overlay = overlay();
            var type = overlay.getClass();
            var entries = (List<?>) type.getMethod("getEntries").invoke(overlay);
            if (entries.size() != 1 || (int) type.getMethod("getElementUnderMouse").invoke(overlay) != 0) return false;
            var entry = entries.get(0);
            var position = (Optional<?>) entry.getClass().getMethod("shellForgePos").invoke(entry);
            if (position.isEmpty()) return false;
            var location = position.get();
            return expected.equals(location.getClass().getMethod("pos").invoke(location))
                    && (int) type.getMethod("getPlayerShellCreationProgress", entry.getClass()).invoke(overlay, entry) == 100;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot inspect shell selection", e); }
    }
}
