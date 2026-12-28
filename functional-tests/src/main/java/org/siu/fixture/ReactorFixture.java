package org.siu.fixture;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Small working structures built with the registered blocks. Let ZeroCore
 * assemble them and open the real west face or top through ordinary use. */
public final class ReactorFixture {
    private final Map<BlockPos, BlockState> previous = new LinkedHashMap<>();
    private final String machine;
    private final String part;

    /** The top waste injector has six layers underneath it. The superflat
     * spawn is only four blocks above the bottom build limit. */
    public static void elevate(ServerPlayer player, ServerLevel level) {
        var stand = player.blockPosition().above(5);
        level.setBlockAndUpdate(stand.below(), Blocks.STONE.defaultBlockState());
        player.teleportTo(stand.getX() + .5, stand.getY(), stand.getZ() + .5);
    }

    public ReactorFixture(String label) {
        var keys = label.split("-");
        this.machine = keys[1];
        this.part = keys[2];
    }

    private boolean top() { return part.equals("controlrod") || part.equals("wasteinjector"); }

    public BlockHitResult hit(BlockPos origin) {
        var face = top() ? Direction.UP : Direction.WEST;
        var point = Vec3.atCenterOf(origin).add(top() ? 0 : -.5, top() ? .5 : 0, 0);
        return new BlockHitResult(point, face, origin, false);
    }

    public void build(ServerPlayer player, ServerLevel level, BlockPos origin, String id, Function<String, Block> blocks) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        int radius = machine.equals("turbine") ? 2 : 1;
        int halfHeight = machine.equals("reprocessor") ? 3 : radius;
        var center = top() ? origin.below(halfHeight) : origin.east(radius);
        boolean reinforced = machine.equals("reactor") || machine.equals("turbine");
        String prefix = "bigreactors:" + (reinforced ? "reinforced_" : "") + machine;
        var casing = blocks.apply(prefix + "casing");
        Map<BlockPos, Block> plan = new LinkedHashMap<>();
        for (int y = -halfHeight; y <= halfHeight; y++) {
            for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
                var pos = center.offset(x, y, z);
                boolean shell = Math.abs(y) == halfHeight || Math.abs(x) == radius || Math.abs(z) == radius;
                plan.put(pos, shell ? casing : Blocks.AIR);
                previous.put(pos, level.getBlockState(pos));
            }
        }
        if (!part.equals("controller")) plan.put(center.east(radius), blocks.apply(prefix + "controller"));
        switch (machine) {
            case "reactor" -> {
                plan.put(center, blocks.apply(prefix + "fuelrod"));
                plan.put(center.above(), blocks.apply(prefix + "controlrod"));
                if (part.equals("chargingport"))
                    plan.put(center.north(), blocks.apply(prefix + "solidaccessport"));
            }
            case "turbine" -> {
                plan.put(center.above(2), blocks.apply(prefix + "rotorbearing"));
                for (int y = -1; y <= 1; y++) plan.put(center.above(y), blocks.apply(prefix + "rotorshaft"));
                for (var face : java.util.List.of(Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH))
                    plan.put(center.above().relative(face), blocks.apply(prefix + "rotorblade"));
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
                    if (x != 0 || z != 0) plan.put(center.offset(x, -1, z), Blocks.IRON_BLOCK);
            }
            case "fluidizer" -> {
                plan.put(center.south(), blocks.apply(prefix + "solidinjector"));
                if (part.equals("controller")) plan.put(center.north(), blocks.apply(prefix + "solidinjector"));
                plan.put(center.above(), blocks.apply(prefix + "outputport"));
                plan.put(center.below(), blocks.apply(prefix + "powerport"));
            }
            case "reprocessor" -> {
                plan.put(center.below(3), blocks.apply(prefix + "collector"));
                plan.put(center.above(3), blocks.apply(prefix + "wasteinjector"));
                plan.put(center.north(), blocks.apply(prefix + "fluidinjector"));
                plan.put(center.south(), blocks.apply(prefix + "powerport"));
                if (!part.equals("outputport")) plan.put(center.west().above(), blocks.apply(prefix + "outputport"));
            }
            case "energizer" -> plan.put(center, blocks.apply(prefix + "cell"));
            default -> throw new IllegalStateException(machine);
        }
        plan.put(origin, blocks.apply(id));
        plan.forEach((pos, block) -> level.setBlockAndUpdate(pos, block.defaultBlockState()));
    }

    public static boolean formed(Level level, BlockPos pos) {
        var tile = level.getBlockEntity(pos);
        if (tile == null) return false;
        try {
            var controller = (Optional<?>) tile.getClass().getMethod("getMultiblockController").invoke(tile);
            if (controller.isEmpty()) return false;
            var value = controller.get();
            return (boolean) value.getClass().getMethod("isAssembled").invoke(value);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read ZeroCore controller at " + pos, failure);
        }
    }

    public static final String BATTERY = "powah:battery_starter";
    public static final String FUEL = "bigreactors:yellorium_ingot";

    private int portId;
    private Object decoder;

    /** Compare the actual published schema to a different handler for the same menu and ID. */
    public boolean owner(AbstractContainerMenu menu) {
        try {
            var routes = Class.forName("com.salts_inventory_update.compat.reactors.SyncOwner");
            var base = Class.forName("it.zerono.mods.zerocore.lib.item.inventory.container.ModContainer");
            var handler = base.getMethod("getContainerDataHandler").getReturnType();
            var current = routes.getDeclaredMethod("current", int.class, handler);
            current.setAccessible(true);
            if (menu == null) {
                var closed = decoder;
                decoder = null;
                return closed != null && routes.getMethod("schema", int.class).invoke(null, portId) == null
                        && current.invoke(null, portId, closed) == null;
            }
            portId = menu.containerId;
            decoder = base.getMethod("getContainerDataHandler").invoke(menu);
            var other = handler.getConstructor(base).newInstance(menu);
            var select = routes.getMethod("select", int.class, handler, int.class);
            return current.invoke(null, portId, decoder) == decoder && current.invoke(null, portId, other) == null
                    && select.invoke(null, portId, other, portId) == other
                    && select.invoke(null, portId, other, portId + 1) == decoder
                    && select.invoke(null, -1, other, portId) == other;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect ZeroCore decode ownership", failure);
        }
    }

    /** Subscribe beside the actual ZeroCore lamp. A charged stack does not prove its ACTIVE data arrived. */
    public static void watch(AbstractContainerMenu menu, java.util.function.Consumer<Boolean> indicator) {
        try {
            var data = menu.getClass().getField("ACTIVE").get(menu);
            data.getClass().getMethod("bind", java.util.function.Consumer.class).invoke(data, indicator);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot observe the charging indicator", failure);
        }
    }

    /** Run the ordinary refuelling cycle on a real side inlet. No energy is supplied by the fixture. */
    public static boolean start(ServerLevel level, BlockPos port, AbstractContainerMenu menu,
                                Item battery, Item fuel, String version) {
        if (!inSlot(menu, 36, battery) || energy(menu.getSlot(36).getItem()) != 0) return false;
        var inlet = level.getBlockEntity(port.east().north());
        try {
            if (version.equals("1.21.1")) {
                var sync = menu.getClass().getMethod("getContainerDataHandler").invoke(menu);
                if (!sync.getClass().getField("_canSendUpdates").getBoolean(sync))
                    throw new IllegalStateException("ZeroCore has not received the charging port acknowledgement");
            }
            var reactant = Class.forName("it.zerono.mods.extremereactors.api.reactor.ReactantType");
            var items = inlet.getClass().getMethod("getItemStackHandler", reactant)
                    .invoke(inlet, reactant.getField("Fuel").get(null));
            var rest = (ItemStack) items.getClass().getMethod("insertItem", int.class, ItemStack.class, boolean.class)
                    .invoke(items, 0, new ItemStack(fuel), false);
            if (!rest.isEmpty()) return false;
            var reactor = controller(level, port);
            var type = reactor.getClass();
            type.getMethod("performRefuelingCycle").invoke(reactor);
            if ((int) type.getMethod("getFuelAmount").invoke(reactor) <= 0) return false;
            type.getMethod("setMachineActive", boolean.class).invoke(reactor, true);
            return (boolean) type.getMethod("isMachineActive").invoke(reactor);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot fuel the charging-port reactor", failure);
        }
    }

    public static int fuel(ServerLevel level, BlockPos pos, boolean refuel) {
        try {
            var reactor = controller(level, pos);
            var type = reactor.getClass();
            if ((boolean) type.getMethod("isMachineActive").invoke(reactor))
                throw new IllegalStateException("The idle fuel return fixture must not consume fuel");
            if (refuel) type.getMethod("performRefuelingCycle").invoke(reactor);
            return (int) type.getMethod("getFuelAmount").invoke(reactor);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot check the access-port fuel balance", failure);
        }
    }

    /** Convert one known ingot in the isolated idle fixture. Leave the actual ejection to the port button. */
    public static boolean prepareWaste(ServerLevel level, BlockPos port, AbstractContainerMenu menu, int amount) {
        if (amount <= 0 || fuel(level, port, true) != amount || menu.getSlot(36).hasItem() || menu.getSlot(37).hasItem())
            return false;
        try {
            var reactor = controller(level, port);
            var type = reactor.getClass();
            var mode = type.getMethod("getWasteEjectionMode").getReturnType();
            type.getMethod("setWasteEjectionMode", mode).invoke(reactor, mode.getField("Manual").get(null));
            var contents = type.getMethod("getFuelContainer").invoke(reactor);
            contents.getClass().getMethod("onIrradiation", float.class).invoke(contents, (float) amount);
            return fuel(level, port, false) == 0 && waste(level, port) == amount
                    && !menu.getSlot(36).hasItem() && !menu.getSlot(37).hasItem();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare the manual waste test", failure);
        }
    }

    public static boolean input(AbstractContainerMenu menu) {
        try {
            var port = menu.getClass().getMethod("getTileEntity").invoke(menu);
            var direction = port.getClass().getMethod("getIoDirection").invoke(port);
            return (boolean) direction.getClass().getMethod("isInput").invoke(direction);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read solid access port direction", failure);
        }
    }

    public static int waste(ServerLevel level, BlockPos port) {
        try {
            var reactor = controller(level, port);
            return (int) reactor.getClass().getMethod("getWasteAmount").invoke(reactor);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read reactor waste", failure);
        }
    }

    /** Server observations of unaccelerated production with the battery still in the port. */
    public record Production(long tick, long charge) {
        public static Production sample(ServerLevel level, BlockPos port, AbstractContainerMenu menu, Item battery) {
            try {
                var reactor = controller(level, port);
                var stats = reactor.getClass().getMethod("getUiStats").invoke(reactor);
                var consumed = (float) stats.getClass().getMethod("getFuelConsumedLastTick").invoke(stats);
                var generated = (double) stats.getClass().getMethod("getAmountGeneratedLastTick").invoke(stats);
                var charge = energy(menu.getSlot(36).getItem());
                var tick = level.getGameTime();
                System.out.println("ATM_ER_PRODUCTION tick=" + tick + " fuel=" + consumed
                        + " generation=" + generated + " charge=" + charge);
                if (!(boolean) reactor.getClass().getMethod("isMachineActive").invoke(reactor)
                        || !(consumed > 0 && generated > 0) || !Double.isFinite(generated) || !Float.isFinite(consumed)
                        || !inSlot(menu, 36, battery) || charge <= 0)
                    throw new IllegalStateException("Expected an active generator charging the installed battery");
                return new Production(tick, charge);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot observe natural reactor generation", failure);
            }
        }

        public boolean ready(Level client) { return client.getGameTime() - tick >= 25; }

        public boolean advanced(Production latest) {
            return latest.tick - tick >= 20 && latest.charge > charge;
        }
    }

    private static Object controller(ServerLevel level, BlockPos pos) throws ReflectiveOperationException {
        var part = level.getBlockEntity(pos);
        return ((Optional<?>) part.getClass().getMethod("getMultiblockController").invoke(part)).orElseThrow();
    }

    public static boolean stop(ServerLevel level, BlockPos port, AbstractContainerMenu menu, Item battery) {
        if (!inSlot(menu, 36, battery) || energy(menu.getSlot(36).getItem()) <= 0) return false;
        try {
            var reactor = controller(level, port);
            var type = reactor.getClass();
            type.getMethod("setMachineActive", boolean.class).invoke(reactor, false);
            return !(boolean) type.getMethod("isMachineActive").invoke(reactor);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot stop the charging-port reactor", failure);
        }
    }

    public static boolean inSlot(AbstractContainerMenu menu, int index, Item battery) {
        var stack = menu.getSlot(index).getItem();
        return stack.is(battery) && stack.getCount() == 1 && !menu.getSlot(index == 36 ? 37 : 36).hasItem();
    }

    public static long energy(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        try {
            return (long) stack.getItem().getClass().getMethod("getExtendedEnergy", ItemStack.class)
                    .invoke(stack.getItem(), stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read starter battery charge", failure);
        }
    }

    public static boolean retrieved(Inventory inventory, AbstractContainerMenu menu, Item item) {
        return inventory.countItem(item) == 1 && !menu.getSlot(36).hasItem() && !menu.getSlot(37).hasItem();
    }

    public static boolean returned(Inventory inventory, AbstractContainerMenu menu, Item battery, long charge) {
        if (charge <= 0 || !retrieved(inventory, menu, battery)) return false;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var stack = inventory.getItem(i);
            if (stack.is(battery)) return energy(stack) == charge;
        }
        return false;
    }

    public void restore(ServerLevel level) {
        previous.forEach(level::setBlockAndUpdate);
        previous.clear();
    }
}
