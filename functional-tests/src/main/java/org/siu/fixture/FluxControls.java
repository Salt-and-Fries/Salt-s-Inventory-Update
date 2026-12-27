package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Name and network edits on the publisher's one live FluxMenu, with and without SIU. */
public abstract class FluxControls {
    private static final String DEVICE = "SIU Vault";
    private static final String NETWORK = "SIU Grid";
    private static final int PULSE = 4096;
    private AbstractContainerMenu owner;
    private int network;

    protected abstract AbstractContainerScreen<?> screen();
    protected abstract void step(String name, Runnable input, BooleanSupplier ready, Runnable finish);
    protected abstract void click(int x, int y);
    protected abstract void takeFrame(String frame);
    protected abstract void verify(String name, Predicate<ServerPlayer> valid);

    public final void visit(String label, String version, Function<String, Block> blocks) {
        if (label.equals("fn-gargantuan_flux_storage")) {
            frame("fn-edited", () -> {
                owner = screen().getMenu();
                edit("mCustomName", DEVICE, version);
                edit("mPriority", "7", version);
                edit("mLimit", "640", version);
            }, () -> device(owner));
            verify("fn-edited-server", p -> device(p.containerMenu));
            step("fn-edit-leave", () -> click(38, -8), () -> on("GuiTabSelection"), () -> {});
            frame("fn-edited-reopen", () -> click(20, -8), () -> on("GuiFluxDeviceHome")
                    && DEVICE.equals(box("mCustomName").getValue()) && "7".equals(box("mPriority").getValue())
                    && "640".equals(box("mLimit").getValue()));
        } else if (label.equals("fn-flux_controller")) {
            step("fn-create-open", () -> {
                owner = screen().getMenu();
                click(156, -8);
            }, () -> on("GuiTabCreate"), () -> {});
            frame("fn-network-private", () -> edit("mNetworkName", NETWORK, version),
                    () -> NETWORK.equals(box("mNetworkName").getValue()));
            frame("fn-network-select", () -> click(88, 156), () -> {
                if (!on("GuiTabSelection")) return false;
                var networks = (List<?>) field(screen(), "mElements");
                if (networks.size() != 1 || !NETWORK.equals(read(networks.get(0), "getNetworkName"))) return false;
                network = (int) read(networks.get(0), "getNetworkID");
                return true;
            });
            step("fn-network-join", () -> click(45, 42), () -> on("GuiTabSelection") && joined(owner), () -> {});
            frame("fn-network-home", () -> click(20, -8), () -> on("GuiFluxDeviceHome") && joined(owner));
            verify("fn-network-server", p -> active(p.containerMenu) && attach(p, blocks));
            verify("fn-network-energy", p -> pulse(p.containerMenu, version));
            var tabs = List.of("Wireless", "Connections", "Statistics", "Members", "Settings", "Home");
            for (int i = 0; i < tabs.size(); i++) {
                String tab = tabs.get(i);
                int x = tab.equals("Home") ? 20 : 56 + 18 * i;
                frame("fn-joined-" + tab.toLowerCase(java.util.Locale.ROOT), () -> click(x, -8),
                        () -> on(tab.equals("Home") ? "GuiFluxDeviceHome" : "GuiTab" + tab) && joined(owner)
                                && (!tab.equals("Connections") || ((List<?>) field(screen(), "mElements")).size() == 3));
            }
            verify("fn-joined-server", p -> active(p.containerMenu) && stored(p.containerMenu));
        }
    }

    private boolean on(String type) {
        var current = screen();
        return current != null && current.getClass().getSimpleName().equals(type) && current.getMenu() == owner;
    }

    private void frame(String name, Runnable input, BooleanSupplier ready) {
        step(name, input, ready, () -> {
            if (screen().getMenu() != owner) throw new IllegalStateException("Replaced Flux menu at " + name);
            takeFrame(name);
        });
    }

    private EditBox box(String name) {
        return (EditBox) field(screen(), name);
    }

    private void edit(String name, String value, String version) {
        var input = box(name);
        HostedInput.click(screen(), version, input.getX() + 5, input.getY() + 5);
        try {
            CreativeInput.replace(screen(), input, value, CreativeInput.classic(version));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot edit Flux field " + name, e);
        }
    }

    private static boolean device(AbstractContainerMenu menu) {
        var provider = field(menu, "mProvider");
        return DEVICE.equals(read(provider, "getCustomName"))
                && (int) read(provider, "getRawPriority") == 7 && (long) read(provider, "getRawLimit") == 640;
    }

    private boolean joined(AbstractContainerMenu menu) {
        return (int) read(field(menu, "mProvider"), "getNetworkID") == network;
    }

    private boolean active(AbstractContainerMenu menu) {
        return joined(menu) && NETWORK.equals(read(read(field(menu, "mProvider"), "getNetwork"), "getNetworkName"));
    }

    private static boolean attach(ServerPlayer player, Function<String, Block> blocks) {
        var controller = (BlockEntity) field(player.containerMenu, "mProvider");
        var level = (ServerLevel) controller.getLevel();
        var plug = controller.getBlockPos().east(2);
        var cell = controller.getBlockPos().south(2);
        if (!level.isEmptyBlock(plug) || !level.isEmptyBlock(cell))
            throw new IllegalStateException("Occupied Flux connection");
        return connect(player, level, controller, plug, blocks.apply("fluxnetworks:flux_plug"))
                && connect(player, level, controller, cell, blocks.apply("fluxnetworks:basic_flux_storage"));
    }

    private static boolean connect(ServerPlayer player, ServerLevel level, BlockEntity controller, BlockPos pos, Block block) {
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
        var device = level.getBlockEntity(pos);
        try {
            var getNetwork = controller.getClass().getMethod("getNetwork");
            return (boolean) device.getClass().getMethod("connect", getNetwork.getReturnType())
                    .invoke(device, getNetwork.invoke(controller));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot attach " + block, failure);
        }
    }

    private static long buffer(BlockEntity tile) {
        return (long) read(read(tile, "getTransferHandler"), "getBuffer");
    }

    private static boolean pulse(AbstractContainerMenu menu, String version) {
        var controller = (BlockEntity) field(menu, "mProvider");
        var plug = controller.getLevel().getBlockEntity(controller.getBlockPos().east(2));
        try {
            Object input;
            if (version.equals("1.20.1")) {
                input = EnergyInput.forgePort(plug, Direction.EAST);
            } else {
                var energy = Class.forName("net.neoforged.neoforge.capabilities.Capabilities$EnergyStorage").getField("BLOCK");
                input = plug.getClass().getMethod("getEnergyCapability", energy.getType(), Direction.class)
                        .invoke(plug, energy.get(null), Direction.EAST);
            }
            return EnergyInput.insert(input, version, PULSE, true) == PULSE && buffer(plug) == 0
                    && EnergyInput.insert(input, version, PULSE, false) == PULSE && buffer(plug) == PULSE;
        } catch (Exception failure) {
            throw new IllegalStateException("Cannot supply the Flux Plug", failure);
        }
    }

    private static boolean stored(AbstractContainerMenu menu) {
        var controller = (BlockEntity) field(menu, "mProvider");
        var level = controller.getLevel();
        var plug = controller.getBlockPos().east(2);
        var cell = controller.getBlockPos().south(2);
        boolean delivered = buffer(level.getBlockEntity(plug)) == 0 && buffer(level.getBlockEntity(cell)) == PULSE;
        level.removeBlock(plug, false);
        level.removeBlock(cell, false);
        return delivered;
    }

    private static Object field(Object target, String name) {
        try {
            return target.getClass().getField(name).get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Flux field " + name, e);
        }
    }

    private static Object read(Object target, String name) {
        try {
            return target.getClass().getMethod(name).invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Flux property " + name, e);
        }
    }
}
