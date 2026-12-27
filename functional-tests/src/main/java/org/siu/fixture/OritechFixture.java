package org.siu.fixture;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Construct the publisher's machine around an accessible controller. Main
 * hand use opens the actual block, including on machines requiring cores. */
public final class OritechFixture {
    private static final Map<BlockPos, BlockState> CORES = new LinkedHashMap<>();

    private OritechFixture() {}

    public static boolean furnace(String label) {
        return label.equals("ori-powered_furnace") || label.equals("ori-powered_furnace_block");
    }

    public enum Smelt {
        REJECTED("ori-output-protected"), STALLED("ori-unpowered"), FINISHED("ori-smelted"), COLLECTED("ori-withdrawn");

        public final String label;
        Smelt(String label) { this.label = label; }

        public boolean matches(AbstractContainerMenu menu, ItemStack cursor, Inventory player,
                               int before) {
            if (menu.getSlot(1).mayPlace(new ItemStack(Items.RAW_IRON))) return false;
            return (this == REJECTED ? one(cursor, Items.RAW_IRON) : cursor.isEmpty())
                    && (this == STALLED ? one(menu.getSlot(0).getItem(), Items.RAW_IRON) : !menu.getSlot(0).hasItem())
                    && (this == FINISHED ? one(menu.getSlot(1).getItem(), Items.IRON_INGOT) : !menu.getSlot(1).hasItem())
                    && player.countItem(Items.RAW_IRON) == 0
                    && player.countItem(Items.IRON_INGOT) == before + (this == COLLECTED ? 1 : 0);
        }

        private static boolean one(ItemStack stack, Item expected) {
            return stack.is(expected) && stack.getCount() == 1;
        }

        public void verify(ServerPlayer player, AbstractContainerMenu menu, ItemStack cursor, int before, String version) {
            if (!matches(menu, cursor, player.getInventory(), before))
                throw new IllegalStateException(label + " server disagrees on ore, result or carried item");
            try {
                var machine = menu.getClass().getMethod("getBlockEntity").invoke(menu);
                var energy = machine.getClass().getField("energyStorage").get(machine);
                boolean modern = version.equals("26.1.2");
                long amount = (long) energy.getClass().getMethod(modern ? "getAmountAsLong" : "getAmount").invoke(energy);
                long capacity = (long) energy.getClass().getMethod(modern ? "getCapacityAsLong" : "getCapacity").invoke(energy);
                if (this == FINISHED || this == COLLECTED) {
                    if (amount <= 0 || amount >= capacity)
                        throw new IllegalStateException(label + " expected energy consumption, got " + amount + "/" + capacity);
                } else {
                    var progress = machine.getClass().getField("progress").get(machine);
                    int ticks = modern ? (int) progress.getClass().getMethod("get").invoke(progress) : (int) progress;
                    if (amount != 0 || ticks != 0)
                        throw new IllegalStateException(label + " furnace already powered or progressing");
                }
                // Only supply power once the server proves a valid input stalled.
                // Oritech performs the recipe lookup, energy use and output creation.
                if (this == STALLED)
                    energy.getClass().getMethod(modern ? "set" : "setAmount", long.class).invoke(energy, capacity);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect powered furnace", error);
            }
        }
    }

    public static Slot helmet(AbstractContainerMenu menu) {
        // Version 1.2 draws armor feet first. Version 2 reverses only
        // those four wells. Both expose the actual head inventory index.
        var cell = menu.slots.stream().filter(s -> s.x < 0 && s.getContainerSlot() == 39).findFirst().orElseThrow();
        if (!cell.mayPlace(new ItemStack(Items.IRON_HELMET)) ||
                menu.slots.stream().filter(s -> s.x < 0).count() != 5)
            throw new IllegalStateException("Lost Oritech equipment rail");
        return cell;
    }

    public static boolean history(Object screen) {
        try {
            var field = Class.forName("rearth.oritech.client.ui.EnergyStorageScreen").getDeclaredField("historyPopup");
            field.setAccessible(true);
            return field.get(screen) != null;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Oritech energy history", error);
        }
    }

    public static boolean controlOnly(String name) {
        return switch (name) {
            case "ori-control", "ori-proxy", "ori-reactor", "ori-modifier" -> true;
            default -> false;
        };
    }

    public static void enter(ServerPlayer player, BlockPos pos) {
        player.teleportTo(pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5);
    }

    public static void openControl(Minecraft mc, String label, BlockPos pos) {
        // Landing with enough velocity on the assembled pad auto-opens
        // the tree. Stationary players can also click the pad normally.
        if (label.equals("ori-modifier") && mc.player.containerMenu != mc.player.inventoryMenu) return;
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.outlineHit(mc, pos));
    }

    public static boolean sample(AbstractContainerMenu menu, Item expected) {
        try {
            var field = menu.getClass().getDeclaredField("blockEntity");
            field.setAccessible(true);
            var owner = field.get(menu);
            var settings = owner.getClass().getMethod("getFilterSettings").invoke(owner);
            var items = (Map<?, ?>) settings.getClass().getMethod("items").invoke(settings);
            if (expected == Items.AIR) return items.isEmpty();
            return items.size() == 1 && items.get(0) instanceof ItemStack stack
                    && stack.is(expected) && stack.getCount() == 1;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Oritech filter", error);
        }
    }

    public static boolean tank(AbstractContainerMenu menu, ItemStack cursor, boolean filled) {
        if (cursor.getCount() != 1 || !cursor.is(filled ? Items.BUCKET : Items.WATER_BUCKET)) return false;
        try {
            var owner = menu.getClass().getField("blockEntity").get(menu);
            var storage = owner.getClass().getField("fluidStorage").get(owner);
            long amount = ((Number) storage.getClass().getMethod("getAmount").invoke(storage)).longValue();
            // Architectury reports platform units on 1.21.1. The 2.x
            // NeoForge transfer API uses millibuckets.
            long bucket = storage.getClass().getPackageName().endsWith(".containers")
                    ? (long) Class.forName("dev.architectury.hooks.fluid.FluidStackHooks")
                            .getMethod("bucketAmount").invoke(null) : 1000L;
            return amount == (filled ? bucket : 0L);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Oritech portable tank", error);
        }
    }

    public static boolean addons(Object screen) {
        try {
            return screen.getClass().getField("addonOverlay").get(screen) != null;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Oritech addon view", error);
        }
    }

    public static void place(ServerPlayer player, Level level, BlockPos pos, String label, String id, String version,
                             Function<String, Block> blocks) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (id.equals("oritech:portable_tank") || id.equals("oritech:small_tank_block"))
            player.getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
        if (furnace(label)) player.getInventory().setItem(9, new ItemStack(Items.RAW_IRON));
        if (label.equals("ori-filter")) player.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 3));
        if (label.equals("ori-charger_block") || label.equals("ori-equipment_charger"))
            player.getInventory().setItem(10, new ItemStack(Items.IRON_HELMET));
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        CORES.forEach(level::setBlockAndUpdate);
        CORES.clear();
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        var state = blocks.apply(id).defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        try {
            if (label.equals("ori-reactor")) {
                reactor(player, level, pos, id, blocks);
                return;
            }
            var controller = Class.forName("rearth.oritech.util.MultiblockMachineController");
            var owner = level.getBlockEntity(pos);
            var rotation = Class.forName("rearth.oritech.util.Geometry")
                    .getMethod("rotatePosition", Vec3i.class, Direction.class);
            if (label.equals("ori-proxy")) {
                // A pulverizer exposes a single addon socket at local +X.
                var pulverizer = blocks.apply(version.equals("1.21.1") ? "oritech:pulverizer_block" : "oritech:pulverizer")
                        .defaultBlockState();
                var facing = pulverizer.getValue(BlockStateProperties.HORIZONTAL_FACING);
                var socket = (Vec3i) rotation.invoke(null, new Vec3i(1, 0, 0), facing);
                var base = pos.offset(-socket.getX(), -socket.getY(), -socket.getZ());
                CORES.put(base, level.getBlockState(base));
                level.setBlockAndUpdate(base, pulverizer);
                var machine = level.getBlockEntity(base);
                var addons = Class.forName("rearth.oritech.util.MachineAddonController");
                addons.getMethod("initAddons").invoke(machine);
                if (!((List<?>) addons.getMethod("getConnectedAddons").invoke(machine)).contains(pos))
                    throw new IllegalStateException("Pulverizer did not claim the inventory proxy");
                return;
            }
            var gantry = Class.forName("rearth.oritech.block.base.entity.FrameInteractionBlockEntity");
            if (gantry.isInstance(owner)) {
                var frame = blocks.apply(id.endsWith("_block") ? "oritech:machine_frame_block"
                        : "oritech:machine_frame").defaultBlockState();
                int start = (int) gantry.getMethod("getFrameOffset").invoke(owner);
                var direction = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                for (int row = 0; row < 5; row++) for (int col = -2; col <= 2; col++) {
                    if (row != 0 && row != 4 && Math.abs(col) != 2) continue;
                    var local = new Vec3i(start + row, 0, col);
                    var target = pos.offset((Vec3i) rotation.invoke(null, local, direction));
                    CORES.put(target, level.getBlockState(target));
                    level.setBlockAndUpdate(target, frame);
                }
            }
            if (!controller.isInstance(owner)) return;
            var core = blocks.apply("oritech:machine_core_3").defaultBlockState();
            // getNextMissingCore only returns replaceable cells. The safe
            // extends two blocks underground into the fixture's stone floor.
            var facing = controller.getMethod("getFacingForMultiblock").invoke(owner);
            var offsets = (List<?>) controller.getMethod("getCorePositions").invoke(owner);
            for (var offset : offsets) {
                var target = pos.offset((Vec3i) rotation.invoke(null, offset, facing));
                CORES.put(target, level.getBlockState(target));
                if (!level.setBlockAndUpdate(target, core))
                    throw new IllegalStateException("Cannot place machine core at " + target);
            }
            if (!(boolean) controller.getMethod("initMultiblock", BlockState.class).invoke(owner, state))
                throw new IllegalStateException("Incomplete machine " + id + " with " + CORES.size() + "/" + offsets.size() + " cores");
            // The same station presents the inventory at range and the
            // modifier console when standing inside the assembled machine.
            if (label.equals("ori-augmenter"))
                player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() - 2.5);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot assemble " + id, error);
        }
    }

    private static void reactor(ServerPlayer player, Level level, BlockPos pos, String id, Function<String, Block> blocks) {
        // A 5x3x5 single-layer shell, central rod with matching fuel port
        // above it, and no fuel. The normal use action validates the shell.
        var wall = blocks.apply("oritech:reactor_wall").defaultBlockState();
        var rod = blocks.apply("oritech:reactor_rod").defaultBlockState();
        var port = blocks.apply("oritech:reactor_fuel_port").defaultBlockState();
        var vent = blocks.apply(id.equals("oritech:reactor_controller") ? "oritech:reactor_vent" : "oritech:reactor_heat_vent")
                .defaultBlockState();
        int dz = player.getZ() <= pos.getZ() ? 1 : -1;
        for (int x = -2; x <= 2; x++) for (int y = -1; y <= 1; y++) for (int z = 0; z <= 4; z++) {
            var target = pos.offset(x, y, dz * z);
            if (target.equals(pos)) continue;
            var state = x == 0 && z == 2 && y >= 0 ? (y == 0 ? rod : port)
                    : y == 0 && Math.abs(x) < 2 && z > 0 && z < 4 ? vent : wall;
            CORES.put(target, level.getBlockState(target));
            level.setBlockAndUpdate(target, state);
        }
    }
}
