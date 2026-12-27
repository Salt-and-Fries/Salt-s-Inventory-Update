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

/** Build the add-on's own selected structure and exercise its live machine panel. */
public final class IndustrialStructure {
    private final Map<BlockPos, BlockState> previous = new LinkedHashMap<>();
    private final boolean beacon;
    private BlockPos origin, casing, energy, hopper;
    private BlockState replacement;
    private Object controller;

    private IndustrialStructure(boolean beacon) { this.beacon = beacon; }

    public static boolean supports(String label) {
        return label.equals("mi-beacon") || label.equals("mi-array") || label.equals("mi-multi");
    }

    public static void visit(IndustrialRoute route, String label, Supplier<BlockPos> origin, Function<String, Block> blocks,
                             Function<String, Item> items) {
        var structure = new IndustrialStructure(label.equals("mi-beacon"));
        route.playerInventory(label);
        route.step(label + "-form", () -> route.server(p -> structure.build(p, origin.get(), blocks)),
                () -> route.done() && structure.valid(route.active()), () -> route.capture(label + "-formed"));
        route.step(label + "-interrupt", () -> route.server(p -> {
            structure.assertShape(true);
            p.level().setBlockAndUpdate(structure.casing, Blocks.AIR.defaultBlockState());
        }), () -> route.done() && !structure.valid(route.active()), () -> route.capture(label + "-broken"));
        route.step(label + "-repair", () -> route.server(p -> {
            structure.assertShape(false);
            p.level().setBlockAndUpdate(structure.casing, structure.replacement);
        }), () -> route.done() && structure.valid(route.active()), () -> route.capture(label + "-repaired"));
        if (!structure.beacon) structure.process(route, label, items);
        route.step(label + "-restore", () -> route.server(p -> {
            structure.assertShape(true);
            structure.previous.forEach(p.level()::setBlockAndUpdate);
        }), () -> route.done() && !structure.valid(route.active()), () -> {});
    }

    private void build(ServerPlayer player, BlockPos origin, Function<String, Block> blocks) {
        this.origin = origin;
        var level = player.level();
        controller = level.getBlockEntity(origin);
        assertShape(false);
        try {
            var matcher = read(controller, "createShapeMatcher");
            var positions = ((Set<?>) read(matcher, "getPositions")).stream().map(BlockPos.class::cast)
                    .sorted(Comparator.<BlockPos>comparingInt(BlockPos::getY).reversed().thenComparingInt(BlockPos::getX)
                            .thenComparingInt(BlockPos::getZ)).toList();
            Map<BlockPos, Set<?>> flags = new LinkedHashMap<>();
            for (var at : positions) {
                if (at.equals(origin) || at.equals(player.blockPosition()) || at.equals(player.blockPosition().above())
                        || level.getBlockEntity(at) != null)
                    throw new IllegalStateException("Occupied MI test footprint at " + at);
                previous.put(at, level.getBlockState(at));
                var entry = matcher.getClass().getMethod("getHatchFlags", BlockPos.class).invoke(matcher, at);
                if (entry != null) flags.put(at, (Set<?>) read(entry, "values"));
            }
            matcher.getClass().getMethod("buildMultiblock", Level.class).invoke(matcher, level);
            if (!beacon) {
                var input = hatch(level, flags, blocks, "ITEM_INPUT", "steel_item_input_hatch");
                hopper = input.above();
                if (previous.containsKey(hopper) || !level.isEmptyBlock(hopper))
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

    private static BlockPos hatch(Level level, Map<BlockPos, Set<?>> flags, Function<String, Block> blocks,
                                  String type, String id) throws ReflectiveOperationException {
        var key = Class.forName("aztech.modern_industrialization.machines.multiblocks.HatchTypes").getField(type).get(null);
        var pos = flags.entrySet().stream().filter(entry -> entry.getValue().contains(key))
                .map(Map.Entry::getKey).findFirst().orElseThrow(() -> new IllegalStateException("Missing " + type));
        flags.remove(pos);
        level.setBlockAndUpdate(pos, blocks.apply("modern_industrialization:" + id).defaultBlockState());
        return pos;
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
            level.setBlockAndUpdate(hopper, Blocks.HOPPER.defaultBlockState());
            var ore = new ItemEntity(level, hopper.getX() + 0.5, hopper.getY() + 1.25, hopper.getZ() + 0.5,
                    new ItemStack(input));
            ore.setDeltaMovement(Vec3.ZERO);
            ore.setPickUpDelay(2000);
            if (!level.addFreshEntity(ore)) throw new IllegalStateException("Missing hopper input");
            IndustrialRoute.charge(level, energy, origin, true);
        }), () -> route.done() && running(route.active()), () -> route.capture(label + "-running"));
        route.step(label + "-resume", () -> route.server(p -> IndustrialRoute.charge(p.level(), energy, origin, false)),
                () -> route.done() && valid(route.active()) && progress(route.active()) == null,
                () -> route.capture(label + "-complete"));
        route.step(label + "-extract", () -> route.press(tray(route.active()), true),
                () -> !tray(route.active()).hasItem() && game.player.getInventory().countItem(furnace) == 1, () -> {});
        route.step(label + "-paid", () -> route.server(p -> {
            var inventory = read(controller, "getMultiblockInventoryComponent");
            var outputs = (List<?>) read(inventory, "getItemOutputs");
            var stacks = outputs.stream().map(s -> (ItemStack) read(s, "toStack")).filter(s -> !s.isEmpty()).toList();
            if (stacks.size() != 1 || !stacks.get(0).is(result) || stacks.get(0).getCount() != 1
                    || ((List<?>) read(inventory, "getItemInputs")).stream().anyMatch(s -> !((ItemStack) read(s, "toStack")).isEmpty())
                    || (int) read(controller, "getMaxMultiplier") != 0 || p.getInventory().countItem(furnace) != 1
                    || !route.authoritative(p).getCarried().isEmpty())
                throw new IllegalStateException("Unexpected array balance " + stacks);
        }), route::done, () -> {});
    }

    private static Slot tray(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(s -> s.getClass().getName().endsWith("ProcessingArrayMachineSlotClient$1ClientSlot"))
                .findFirst().orElseThrow();
    }

    private Object data(AbstractContainerMenu menu) {
        return field(IndustrialRoute.component(menu, beacon ? "BeaconEffectsViewClient" : "ModularMultiblockGuiClient"), "data");
    }

    private boolean valid(AbstractContainerMenu menu) {
        var data = data(menu);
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

    private static Object read(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing " + method + " on " + target, e);
        }
    }
}
