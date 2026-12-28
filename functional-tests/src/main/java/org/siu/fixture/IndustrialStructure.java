package org.siu.fixture;

import static org.siu.fixture.IndustrialRoute.field;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Build the publisher's selected structure and exercise its live machine panel. */
public final class IndustrialStructure {
    private final Map<BlockPos, BlockState> previous = new LinkedHashMap<>();
    private static final String TYPES = "aztech.modern_industrialization.machines.multiblocks.";
    private final boolean beacon, reactor, legacy, tank;
    private BlockPos origin, casing, energy, hopper, coolant;
    private BlockState replacement;
    private Object controller;

    private IndustrialStructure(String label, String version) {
        tank = label.equals("mi-tank");
        beacon = label.equals("mi-beacon");
        reactor = label.equals("mi-reactor");
        legacy = version.equals("1.20.1");
    }

    public static boolean supports(String label) {
        return label.equals("mi-tesla") || label.equals("mi-reactor") || label.equals("mi-beacon") || label.equals("mi-array")
                || label.equals("mi-multi") || label.equals("mi-tank") || label.equals("mi-bronze");
    }

    public static void visit(IndustrialRoute route, String label, Supplier<BlockPos> origin, Function<String, Block> blocks,
                             Function<String, Item> items, String version, boolean liveCoolant) {
        if (label.equals("mi-tesla")) {
            coil(route, origin);
            return;
        }
        if (label.equals("mi-bronze")) {
            IndustrialWater.hatch(route, version.equals("1.20.1"));
            return;
        }
        var structure = new IndustrialStructure(label, version);
        route.playerInventory(label);
        if (structure.tank) IndustrialWater.dimensions(route, origin, structure.legacy);
        route.step(label + "-form", () -> route.server(p -> structure.build(p, origin.get(), blocks)),
                () -> route.done() && structure.valid(route.active()), () -> route.capture(label + "-formed"));
        // Large Tank retains its capacity even when the structure is interrupted.
        // It has no client-side shape-valid property to assert on the broken frame.
        if (structure.tank) {
            structure.fillTank(route);
        } else {
            route.step(label + "-interrupt", () -> route.server(p -> {
                structure.assertShape(true);
                p.level().setBlockAndUpdate(structure.casing, Blocks.AIR.defaultBlockState());
            }), () -> route.done() && !structure.valid(route.active()), () -> route.capture(label + "-broken"));
            route.step(label + "-repair", () -> route.server(p -> {
                structure.assertShape(false);
                // The 2.5.14 reference needs a new grid to receive the amount. The separate
                // milive reproduction and every desktop run fill an already published grid.
                if (structure.reactor && !liveCoolant) ReactorControls.fill(p, structure.coolant, structure.legacy);
                p.level().setBlockAndUpdate(structure.casing, structure.replacement);
            }), () -> route.done() && structure.valid(route.active()), () -> route.capture(label + "-repaired"));
            if (structure.reactor) ReactorControls.visit(route, () -> structure.coolant, structure.legacy, liveCoolant);
            else if (structure.beacon) structure.light(route, items);
            else structure.process(route, label, items);
        }
        route.step(label + "-restore", () -> route.server(p -> {
            structure.assertShape(true);
            structure.previous.forEach(p.level()::setBlockAndUpdate);
        }), () -> route.done() && (structure.tank || !structure.valid(route.active())), () -> {});
    }

    private static void coil(IndustrialRoute route, Supplier<BlockPos> origin) {
        route.playerInventory("mi-tesla");
        Supplier<Object> panel = () -> IndustrialRoute.component(route.active(), "ConfigurationPanelClient");
        Supplier<Object> renderer = () -> field(panel.get(), "renderer");
        Supplier<List<?>> indexes = () -> (List<?>) field(field(panel.get(), "data"), "selectedIndexes");
        route.step("mi-tesla-expanded", () -> route.click(-14, 27, false),
                () -> (boolean) field(renderer.get(), "isPanelOpen") && indexes.get().size() >= 3,
                () -> route.capture("mi-tesla-expanded"));
        for (boolean reset : new boolean[]{false, true}) {
            String action = reset ? "mi-tesla-restored" : "mi-tesla-color";
            int expected = reset ? 17 : 16;
            for (int channel = 0; channel < 3; channel++) {
                int index = channel;
                route.step(action + "-" + index, () -> {
                    int row = indexes.get().size() - 3 + index;
                    int x = reset ? -11 : 14 - (int) field(renderer.get(), "panelWidth");
                    route.click(x, 52 + row * 16, false);
                }, () -> {
                    var values = indexes.get();
                    return values.get(values.size() - 3 + index).equals(expected);
                }, () -> {});
            }
            route.step(action, () -> route.server(player -> {
                var model = field(player.level().getBlockEntity(origin.get()), "aesthetic");
                for (String key : List.of("red", "green", "blue"))
                    if (Math.round((float) field(model, key) * 255) != expected * 15)
                        throw new IllegalStateException("Tesla Coil " + key + " was not synchronized");
            }), route::done, () -> route.capture(action));
        }
        route.step("mi-tesla-folded", () -> route.click(-14, 27, false),
                () -> !(boolean) field(renderer.get(), "isPanelOpen"), () -> route.capture("mi-tesla-folded"));
    }

    private void build(ServerPlayer player, BlockPos origin, Function<String, Block> blocks) {
        this.origin = origin;
        var level = player.level();
        controller = level.getBlockEntity(origin);
        assertShape(false);
        try {
            var matcher = legacy ? field(controller, "shapeMatcher") : read(controller, "createShapeMatcher");
            var positions = ((Set<?>) read(matcher, "getPositions")).stream().map(BlockPos.class::cast)
                    .sorted(Comparator.<BlockPos>comparingInt(BlockPos::getY).reversed().thenComparingInt(BlockPos::getX)
                            .thenComparingInt(BlockPos::getZ)).toList();
            Map<BlockPos, Object> flags = new LinkedHashMap<>();
            for (var at : positions) {
                if (at.equals(origin) || at.equals(player.blockPosition()) || at.equals(player.blockPosition().above())
                        || level.getBlockEntity(at) != null)
                    throw new IllegalStateException("Occupied MI test footprint at " + at);
                previous.put(at, level.getBlockState(at));
                var entry = matcher.getClass().getMethod("getHatchFlags", BlockPos.class).invoke(matcher, at);
                if (entry != null) flags.put(at, entry);
            }
            if (legacy) {
                // MI 1.8.6 exposes a preview state per world position and has no buildMultiblock.
                var member = matcher.getClass().getMethod("getSimpleMember", BlockPos.class);
                var preview = Class.forName(TYPES + "SimpleMember").getMethod("getPreviewState");
                for (var at : positions)
                    level.setBlockAndUpdate(at, (BlockState) preview.invoke(member.invoke(matcher, at)));
            } else matcher.getClass().getMethod("buildMultiblock", Level.class).invoke(matcher, level);
            if (reactor) {
                hatch(level, flags, blocks, "NUCLEAR_ITEM", "nuclear_item_hatch");
                coolant = hatch(level, flags, blocks, "NUCLEAR_FLUID", "nuclear_fluid_hatch");
            } else if (tank) {
                hatch(level, flags, blocks, "LARGE_TANK", "large_tank_hatch");
                return;
            } else {
                var input = hatch(level, flags, blocks, "ITEM_INPUT", "steel_item_input_hatch");
                hopper = input.above();
                // Beacon hatches sit one level below the grass surface in the flat fixture.
                if (previous.containsKey(hopper) || level.getBlockEntity(hopper) != null
                        || !level.isEmptyBlock(hopper.above()) || hopper.equals(player.blockPosition()))
                    throw new IllegalStateException("No space for MI input hopper");
                previous.put(hopper, level.getBlockState(hopper));
                hatch(level, flags, blocks, "ITEM_OUTPUT", "steel_item_output_hatch");
                energy = hatch(level, flags, blocks, "ENERGY_INPUT", "mv_energy_input_hatch");
            }
            casing = positions.stream().filter(p -> !level.isEmptyBlock(p) && level.getBlockEntity(p) == null)
                    .findFirst().orElseThrow();
            replacement = level.getBlockState(casing);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot construct the selected MI shape", e);
        }
    }

    private BlockPos hatch(Level level, Map<BlockPos, Object> flags, Function<String, Block> blocks,
                           String type, String id) throws ReflectiveOperationException {
        var hatchType = Class.forName(TYPES + "HatchType");
        var key = (legacy ? hatchType : Class.forName(TYPES + "HatchTypes")).getField(type).get(null);
        var allows = Class.forName(TYPES + "HatchFlags").getMethod("allows", hatchType);
        var entries = flags.entrySet().iterator();
        while (entries.hasNext()) {
            var entry = entries.next();
            if (!(boolean) allows.invoke(entry.getValue(), key)) continue;
            var pos = entry.getKey();
            entries.remove();
            level.setBlockAndUpdate(pos, blocks.apply("modern_industrialization:" + id).defaultBlockState());
            return pos;
        }
        throw new IllegalStateException("Missing " + type);
    }

    private void pick(IndustrialRoute route, String label, Item machine) {
        route.step(label + "-seed", () -> route.server(p -> {
            assertShape(true);
            p.getInventory().setItem(9, new ItemStack(machine));
            p.inventoryMenu.broadcastFullState();
        }), () -> route.done() && Minecraft.getInstance().player.getInventory().getItem(9).is(machine), () -> {});
        route.step(label + "-pick", route::sample, () -> route.active().getCarried().is(machine), () -> {});
    }

    private void process(IndustrialRoute route, String label, Function<String, Item> items) {
        var game = Minecraft.getInstance();
        boolean multi = label.equals("mi-multi");
        var single = items.apply("modern_industrialization:electric_furnace");
        if (multi) {
            // Overdrive only accepts electric crafting multiblocks. An ordinary
            // furnace must stay on the cursor and return to its original slot.
            pick(route, label + "-single", single);
            route.step(label + "-reject", () -> route.press(tray(route.active()), false),
                    () -> !tray(route.active()).hasItem() && route.active().getCarried().is(single), () -> {});
            route.step(label + "-return", route::sample, () -> route.active().getCarried().isEmpty()
                    && game.player.getInventory().getItem(9).is(single), () -> {});
            route.step(label + "-rejected", () -> route.server(p -> {
                var back = p.getInventory().getItem(9);
                if ((int) read(controller, "getMaxMultiplier") != 0 || !back.is(single)
                        || back.getCount() != 1 || !route.authoritative(p).getCarried().isEmpty())
                    throw new IllegalStateException("Unexpected single machine transfer to the multi array");
            }), route::done, () -> {});
        }
        var furnace = multi ? items.apply("modern_industrialization:electric_blast_furnace") : single;
        var input = multi ? items.apply("modern_industrialization:aluminum_tiny_dust") : Items.IRON_ORE;
        var result = multi ? items.apply("modern_industrialization:aluminum_nugget") : Items.IRON_INGOT;
        pick(route, label, furnace);
        route.step(label + "-insert", () -> route.press(tray(route.active()), false),
                () -> tray(route.active()).getItem().is(furnace) && route.active().getCarried().isEmpty(),
                () -> route.capture(label + "-installed"));
        route.step(label + "-start", () -> route.server(p -> {
            if ((int) read(controller, "getMaxMultiplier") != 1 || p.getInventory().countItem(furnace) != 0)
                throw new IllegalStateException("Expected one installed furnace");
            var level = p.level();
            feed(level, new ItemStack(input));
            IndustrialRoute.charge(level, energy, origin, true);
        }), () -> route.done() && running(route.active()), () -> route.capture(label + "-running"));
        route.step(label + "-resume", () -> route.server(p -> IndustrialRoute.charge(p.level(), energy, origin, false)),
                () -> route.done() && valid(route.active()) && progress(route.active()) == null,
                () -> route.capture(label + "-complete"));
        route.step(label + "-extract", () -> route.press(tray(route.active()), true),
                () -> !tray(route.active()).hasItem() && game.player.getInventory().countItem(furnace) == 1, () -> {});
        route.step(label + "-paid", () -> route.server(p -> {
            assertOutput(result);
            if ((int) read(controller, "getMaxMultiplier") != 0 || p.getInventory().countItem(furnace) != 1
                    || !route.authoritative(p).getCarried().isEmpty())
                throw new IllegalStateException("Unexpected array balance");
        }), route::done, () -> {});
    }

    private void feed(Level level, ItemStack stack) {
        level.setBlockAndUpdate(hopper, Blocks.HOPPER.defaultBlockState());
        var dropped = new ItemEntity(level, hopper.getX() + 0.5, hopper.getY() + 1.25, hopper.getZ() + 0.5, stack);
        dropped.setDeltaMovement(Vec3.ZERO);
        dropped.setPickUpDelay(2000);
        if (!level.addFreshEntity(dropped)) throw new IllegalStateException("Missing hopper input");
    }

    private void assertOutput(Item expected) {
        var inventory = read(controller, "getMultiblockInventoryComponent");
        var outputs = (List<?>) read(inventory, "getItemOutputs");
        var stacks = outputs.stream().map(s -> (ItemStack) read(s, "toStack")).filter(s -> !s.isEmpty()).toList();
        if (stacks.size() != 1 || !stacks.get(0).is(expected) || stacks.get(0).getCount() != 1
                || ((List<?>) read(inventory, "getItemInputs")).stream().anyMatch(s -> !((ItemStack) read(s, "toStack")).isEmpty()))
            throw new IllegalStateException("Unexpected MI output " + stacks);
    }

    private void fillTank(IndustrialRoute route) {
        route.step("mi-tank-fill", () -> route.server(player -> {
            assertShape(true);
            var fluid = read(controller, "getFluidStorageComponent");
            long capacity = (long) read(fluid, "getCapacity");
            IndustrialWater.insert(read(fluid, "getFluidStorage"), capacity / 2, legacy);
            if ((long) read(fluid, "getAmount") != capacity / 2) throw new IllegalStateException("Unexpected tank level");
        }), () -> route.done() && IndustrialWater.tank(route.active(), legacy, "amount") > 0
                && IndustrialWater.tank(route.active(), legacy, "amount") * 2
                        == IndustrialWater.tank(route.active(), legacy, "capacity"),
                () -> route.capture("mi-tank-filled"));
    }

    private void light(IndustrialRoute route, Function<String, Item> items) {
        route.step("mi-beacon-charge", () -> route.server(player -> {
            assertShape(true);
            var hatch = read(player.level().getBlockEntity(energy), "getEnergyComponent");
            try {
                IndustrialRoute.supply(hatch, (long) read(hatch, "getCapacity"));
                // The beacon add-on is only present on the 1.21.1 target.
                var speed = Class.forName("net.minecraft.world.item.alchemy.Potions").getField("SWIFTNESS").get(null);
                var potion = Class.forName("net.minecraft.world.item.alchemy.PotionContents")
                        .getMethod("createItemStack", Item.class, net.minecraft.core.Holder.class);
                feed(player.level(), (ItemStack) potion.invoke(null, items.apply("minecraft:potion"), speed));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot supply the electric beacon", failure);
            }
        }), () -> {
            if (!route.done()) return false;
            var state = data(route.active());
            int left = (int) field(state, "remainingTicks");
            return ((List<?>) field(state, "effects")).size() == 1 && left > 0 && left < (int) field(state, "totalTicks");
        }, () -> route.capture("mi-beacon-powered"));
        route.step("mi-beacon-paid", () -> route.server(player -> {
            assertOutput(items.apply("minecraft:glass_bottle"));
            var effect = field(controller, "effect");
            int ticks = (int) read(effect, "getRemainingTicks");
            if (ticks <= 0 || ticks >= (int) read(effect, "getTotalTicks")
                    || ((List<?>) read(effect, "getActiveEffects")).size() != 1)
                throw new IllegalStateException("Missing active beacon effect");
        }), route::done, () -> {});
    }

    private static Slot tray(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(s -> s.getClass().getName().endsWith("ProcessingArrayMachineSlotClient$1ClientSlot"))
                .findFirst().orElseThrow();
    }

    private Object data(AbstractContainerMenu menu) {
        var type = reactor ? "NuclearReactorGuiClient" : beacon ? "BeaconEffectsViewClient" : "ModularMultiblockGuiClient";
        return field(IndustrialRoute.component(menu, type), "data");
    }

    private boolean valid(AbstractContainerMenu menu) {
        if (tank) return IndustrialWater.tank(menu, legacy, "capacity") > 0;
        var data = data(menu);
        if (reactor) return (boolean) field(data, "valid");
        if (beacon) return (boolean) field(data, "shapeValid") && (boolean) field(data, "beamActive");
        var shape = line(data, "MultiblockShapeValid");
        if (shape == null && line(data, "MultiblockShapeInvalid") == null)
            throw new IllegalStateException("Missing Tesseract shape status");
        return shape != null;
    }

    private boolean running(AbstractContainerMenu menu) {
        var text = progress(menu);
        if (text == null) return false;
        var value = ((Object[]) read(text, "getArgs"))[0].toString();
        if (!value.endsWith("%")) throw new IllegalStateException("Unexpected progress " + value);
        double percent = Double.parseDouble(value.substring(0, value.length() - 1).replace(',', '.'));
        return percent > 0 && percent < 100;
    }

    // Both add-ons use Tesseract's CommonMultiblockGuiBuilder. It sends translated
    // lines and only includes Progress while the processing array has a recipe.
    private Object progress(AbstractContainerMenu menu) {
        return line(data(menu), "Progress");
    }

    private static Object line(Object data, String key) {
        for (var entry : (List<?>) read(field(data, "content"), "lines")) {
            var text = ((Component) read(entry, "text")).getContents();
            if (text.getClass().getSimpleName().equals("TranslatableContents")
                    && ("text.modern_industrialization." + key).equals(read(text, "getKey"))) return text;
        }
        return null;
    }

    private void assertShape(boolean expected) {
        if ((boolean) read(controller, "isShapeValid") != expected)
            throw new IllegalStateException("Unexpected shape state at " + origin);
    }

    static Object read(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing " + method + " on " + target, e);
        }
    }
}
