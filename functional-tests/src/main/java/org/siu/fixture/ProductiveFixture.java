package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Shared publisher setup and assertions for the two real clients. */
public final class ProductiveFixture {
    private ProductiveFixture() {}

    public static final String EXPANSION = "pb-expansion_box_oak";
    public static final String FOUNDRY = "pm-foundry";
    public static final String EXPANSION_BLOCK = "productivebees:expansion_box_oak";
    private static final String IRON = "productivemetalworks:molten_iron";
    private static final String FLUID = "net.neoforged.neoforge.fluids.FluidStack";

    /** Exercise the outermost interactive cells and a real inventory-changing mill cycle. */
    public enum Work {
        GENE("pb-gene_indexer", 103, 103, "productivebees:gene", 1),
        SLAB("pb-feeder-double", 5, 5, "minecraft:dandelion", 1),
        CAGE("pb-cryo_stasis", 1, 1, "productivebees:bee_cage", 1),
        MELT("pm-large", 24, 24, "minecraft:iron_ingot", 1),
        FARM("pf-farm_controller", 26, 26, "minecraft:wheat", 3),
        STRIP("pt-stripper", 0, 2, "minecraft:oak_log", 1);

        public final String label;
        public final int input, output, count;
        private final String item;

        Work(String label, int input, int output, String item, int count) {
            this.label = label;
            this.input = input;
            this.output = output;
            this.item = item;
            this.count = count;
        }

        public static Work at(String label) {
            for (var work : values()) if (work.label.equals(label)) return work;
            return null;
        }

        private ItemStack sample(Function<String, Item> items) {
            if (this == GENE) {
                try {
                    return (ItemStack) items.apply(item).getClass().getMethod("getStack", String.class, int.class)
                            .invoke(null, "productivebees:iron", 100);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Cannot make the pure iron bee gene", error);
                }
            }
            return new ItemStack(items.apply(item), count);
        }

        // These two releases inherit ProductiveLib's container-slot rule.
        // Neither a spare empty cage nor wheat can be placed in the tested output.
        public boolean outputOnly(String version) {
            return this == CAGE || this == FARM && version.equals("1.21.1");
        }

        public boolean rejected(AbstractContainerMenu menu, ItemStack held) {
            return is(held, item, count) && !menu.getSlot(input).mayPlace(held)
                    && menu.slots.stream().noneMatch(Slot::hasItem);
        }

        public void stockOutput(AbstractContainerMenu menu, ServerPlayer player, String version) {
            if (!outputOnly(version) || !matches(menu, player, 0, true, version)
                    || !is(player.getInventory().getItem(9), item, count) || !menu.getCarried().isEmpty()
                    || !player.inventoryMenu.getCarried().isEmpty()) {
                throw new IllegalStateException("Rejected sample lost or duplicated on " + label);
            }
            // Fixture stock for a separate withdrawal test. Preserve the exact returned stack.
            var sample = player.getInventory().getItem(9);
            player.getInventory().setItem(9, ItemStack.EMPTY);
            menu.getSlot(output).set(sample);
            menu.broadcastChanges();
            player.inventoryMenu.broadcastChanges();
        }

        public boolean prepared(AbstractContainerMenu menu, Player player, String version) {
            var stack = player.getInventory().getItem(9);
            return is(stack, item, count) && menu.getSlot(input).mayPlace(stack) != outputOnly(version)
                    && (this != SLAB || menu.slots.size() == 42 && menu.getSlot(input).x == 98 && menu.getSlot(input).y == 44)
                    && (this != STRIP || menu.getSlot(1).mayPlace(player.getInventory().getItem(10)));
        }

        public boolean axe(AbstractContainerMenu menu) {
            return is(menu.getSlot(1).getItem(), "minecraft:iron_axe", 1);
        }

        public boolean matches(AbstractContainerMenu menu, Player player, int carried, boolean collected, String version) {
            if (carried != 0) return false;
            var inv = player.getInventory();
            // Trees 1.3.1 applies wear only to a detached ItemResource copy.
            int damage = axeDamage(version);
            if (this == STRIP && (!axe(menu) || menu.getSlot(1).getItem().getDamageValue() != damage
                    || menu.getSlot(input).hasItem() || menu.getSlot(3).hasItem() || !inv.getItem(10).isEmpty())) return false;
            String result = this == STRIP ? "minecraft:stripped_oak_log" : item;
            var stack = menu.getSlot(output).getItem();
            if (collected ? !stack.isEmpty() : !resultMatches(stack, result)) return false;
            for (int i = 0; i < menu.slots.size() - 36; i++)
                if (i != output && !(this == STRIP && i == 1) && menu.getSlot(i).hasItem()) return false;
            int total = 0;
            for (int i = 0; i < 36; ++i) {
                var slot = inv.getItem(i);
                if (slot.isEmpty()) continue;
                if (!collected || !resultMatches(slot, result)) return false;
                total += slot.getCount();
            }
            return total == (collected ? count : 0);
        }

        private boolean resultMatches(ItemStack stack, String result) {
            return is(stack, result, count) && (this != GENE || ItemStack.matches(stack, sample(id -> stack.getItem())));
        }

        private static boolean is(ItemStack stack, String id, int count) {
            return stack.getCount() == count && id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
        }
    }

    private static int axeDamage(String version) {
        return version.equals("26.1.2") ? 0 : 1;
    }

    // Return every installed item before tearing the machine down. The large foundry
    // otherwise vacuums up drops from earlier fixtures at this same block position.
    public static boolean recovered(AbstractContainerMenu menu, Player player, int carried, String version, boolean axe) {
        if (carried != 0 || !menu.getCarried().isEmpty()) return false;
        for (int i = 0; i < menu.slots.size() - 36; i++)
            if (menu.getSlot(i).hasItem()) return false;
        int results = 0;
        for (int i = 0; i < 36; i++) {
            var slot = player.getInventory().getItem(i);
            if (i == (axe ? 10 : 9)) {
                if (!Work.is(slot, axe ? "minecraft:iron_axe" : simulator(version), 1)
                        || axe && slot.getDamageValue() != axeDamage(version)) return false;
            } else if (!slot.isEmpty()) {
                if (!axe || !Work.is(slot, "minecraft:stripped_oak_log", 1)) return false;
                ++results;
            }
        }
        return results == (axe ? 1 : 0);
    }

    /** Visible foundry cells move, disabled cells cannot keep stale hit targets. */
    public static boolean viewport(AbstractContainerMenu menu, boolean bottom) {
        int first = bottom ? 16 : 0;
        if (menu.slots.size() != 25 + 4 + 36) return false;
        for (int i = 0; i < 25; i++) {
            var cell = menu.getSlot(i);
            boolean visible = i >= first && i < first + 12;
            if (cell.isActive() != visible || visible && (cell.x != 80 + i % 4 * 18
                    || cell.y != 17 + (i - first) / 4 * 18)) return false;
        }
        return true;
    }

    public static boolean released(Object screen) {
        try {
            var scrolling = screen.getClass().getDeclaredField("isScrolling");
            scrolling.setAccessible(true);
            return !scrolling.getBoolean(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the foundry scrollbar", failure);
        }
    }

    /** Refill the one recovered cage through the publisher's helper with a real vanilla bee. */
    public static void cageBee(ServerPlayer player, ServerLevel level) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < 36; slot++) {
            var stack = inventory.getItem(slot);
            if (!Work.is(stack, Work.CAGE.item, 1)) continue;
            try {
                var type = Class.forName("net.minecraft.world.entity.animal.Bee");
                var types = BuiltInRegistries.ENTITY_TYPE;
                var beeType = types.stream().filter(t -> "minecraft:bee".equals(String.valueOf(types.getKey(t))))
                        .findFirst().orElseThrow();
                var bee = type.getConstructor(net.minecraft.world.entity.EntityType.class, Level.class)
                        .newInstance(beeType, level);
                var filled = stack.copy();
                filled.getItem().getClass().getMethod("captureEntity", type, ItemStack.class).invoke(null, bee, filled);
                inventory.setItem(slot, ItemStack.EMPTY);
                inventory.setItem(9, filled);
                player.containerMenu.broadcastChanges();
                player.inventoryMenu.broadcastChanges();
                return;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot prepare the captured bee", failure);
            }
        }
        throw new IllegalStateException("No recovered cage");
    }

    public static boolean frozen(AbstractContainerMenu menu) {
        if (!menu.getCarried().isEmpty() || menu.slots.stream().anyMatch(Slot::hasItem)) return false;
        try {
            var block = menu.getClass().getField("blockEntity").get(menu);
            var field = block.getClass().getDeclaredField("cryoBees");
            field.setAccessible(true);
            var entries = (java.util.List<?>) field.get(block);
            if (entries.size() != 1) return false;
            var id = entries.get(0).getClass().getDeclaredMethod("id");
            id.setAccessible(true);
            return "minecraft:bee".equals(id.invoke(entries.get(0)).toString());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the frozen bee", failure);
        }
    }

    public static boolean searching(Object screen, String query) {
        return screen instanceof net.minecraft.client.gui.screens.Screen page
                && page.getFocused() instanceof net.minecraft.client.gui.components.EditBox input
                && input.isFocused() && query.equals(input.getValue());
    }

    public static String simulator(String version) {
        return (version.equals("1.20.1") ? "productivebees:" : "productivelib:") + "upgrade_simulator";
    }

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, String block,
                               Function<String, Block> blocks, Function<String, Item> items, String version) {
        player.getInventory().clearContent();
        if (EXPANSION_BLOCK.equals(block)) {
            level.setBlockAndUpdate(pos.below(), blocks.apply("productivebees:advanced_oak_beehive").defaultBlockState());
            player.getInventory().setItem(9, new ItemStack(items.apply(simulator(version))));
        }
        var work = switch (block) {
            case "productivebees:gene_indexer" -> Work.GENE;
            case "productivebees:cryo_stasis" -> version.equals("1.20.1") ? Work.CAGE : null;
            case "productivefarming:farm_controller" -> Work.FARM;
            case "productivemetalworks:blue_foundry_controller" -> Work.MELT;
            case "productivetrees:stripper" -> Work.STRIP;
            default -> null;
        };
        if (work != null) {
            player.getInventory().setItem(9, work.sample(items));
            if (work == Work.STRIP) player.getInventory().setItem(10, new ItemStack(items.apply("minecraft:iron_axe")));
        }
        player.inventoryMenu.broadcastFullState();
    }

    public static void doubleSlab(ServerPlayer player, ServerLevel level, BlockPos pos, Block block,
                                  Function<String, Item> items) {
        // The publisher sizes the handler in the block entity constructor.
        var slab = block.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,
                net.minecraft.world.level.block.state.properties.SlabType.DOUBLE);
        level.setBlockAndUpdate(pos, slab);
        player.getInventory().clearContent();
        player.getInventory().setItem(9, Work.SLAB.sample(items));
        player.inventoryMenu.broadcastFullState();
    }

    public static Slot upgrade(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.y == 8 && (slot.x == 165 || slot.x == 178)).findFirst()
                .orElseThrow(() -> new IllegalStateException("The Expansion Box failed to expose its upgrade rail"));
    }

    public static boolean installed(AbstractContainerMenu menu, Item simulator) {
        return upgrade(menu).getItem().is(simulator) && upgrade(menu).getItem().getCount() == 1;
    }

    public static void fill(ServerLevel level, BlockPos pos, String version) {
        try {
            var controller = level.getBlockEntity(pos);
            var type = controller.getClass();
            var tank = type.getField("fluidHandler").get(controller);
            int amount = (int) tank.getClass().getMethod("getCapacity").invoke(tank) / 2;
            if (amount <= 0) throw new IllegalStateException("Empty foundry capacity");
            var stack = Class.forName(FLUID);
            var constructor = stack.getConstructor(Fluid.class, int.class);
            var mode = version.equals("1.21.1")
                    ? Class.forName("net.neoforged.neoforge.fluids.capability.IFluidHandler$FluidAction") : boolean.class;
            Object execute = mode == boolean.class ? Boolean.TRUE : mode.getField("EXECUTE").get(null);
            var fill = tank.getClass().getMethod("fill", stack, mode);
            // The foundry alloys water and lava into obsidian every tick. Use
            // unrelated fluids so the transfer check can assert exact amounts.
            var iron = BuiltInRegistries.FLUID.stream()
                    .filter(fluid -> IRON.equals(String.valueOf(BuiltInRegistries.FLUID.getKey(fluid))))
                    .findFirst().orElseThrow();
            for (var fluid : new Fluid[]{Fluids.WATER, iron}) {
                int accepted = (int) fill.invoke(tank, constructor.newInstance(fluid, amount), execute);
                if (accepted != amount) throw new IllegalStateException("Foundry stored " + accepted + " of " + amount);
            }
            type.getMethod("sync", Level.class).invoke(controller, level);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot fill metalworks test controller", failure);
        }
    }

    public static boolean fluids(Level level, BlockPos pos, boolean swapped) {
        var controller = level.getBlockEntity(pos);
        if (controller == null) return false;
        try {
            var tank = controller.getClass().getField("fluidHandler").get(controller);
            int amount = (int) tank.getClass().getMethod("getCapacity").invoke(tank) / 2;
            if (amount <= 0 || (int) tank.getClass().getMethod("getTanks").invoke(tank) < 2) return false;
            var fluid = Class.forName(FLUID);
            var read = tank.getClass().getMethod("getFluidInTank", int.class);
            for (int i = 0; i < 2; i++) {
                var stack = read.invoke(tank, i);
                var expected = (i == 0) != swapped ? "minecraft:water" : IRON;
                var content = (Fluid) fluid.getMethod("getFluid").invoke(stack);
                if (!expected.equals(String.valueOf(BuiltInRegistries.FLUID.getKey(content)))
                        || (int) fluid.getMethod("getAmount").invoke(stack) != amount) return false;
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect foundry fluid order", failure);
        }
    }

    public static void structure(ServerLevel level, BlockPos pos, String block, Function<String, Block> lookup) {
        boolean large = block.equals("productivemetalworks:blue_foundry_controller");
        boolean foundry = large || block.equals("productivemetalworks:black_foundry_controller");
        String metal = large ? "productivemetalworks:blue_" : "productivemetalworks:black_";
        if (!foundry && !block.equals("productivefarming:farm_controller")) return;
        var wall = foundry ? lookup.apply(metal + "fire_bricks") : Blocks.BRICKS;
        var base = foundry ? lookup.apply("productivemetalworks:liquid_heating_coil") : Blocks.DIRT;
        var tank = foundry ? lookup.apply(metal + "foundry_tank") : wall;
        // The hosted player stands west of the work site. Build away from the player
        // and let the controller form on normal use. Only the blue foundry
        // exceeds the twelve-slot viewport. Leave it without fuel for the transfer.
        int radius = large ? 3 : 2;
        int end = radius * 2;
        level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        for (int x = 0; x <= end; x++) for (int z = -radius; z <= radius; z++) {
            if (x == 0 && z == 0) continue;
            var cell = pos.offset(x, 0, z);
            if (x == 0 || x == end || Math.abs(z) == radius) {
                level.setBlockAndUpdate(cell, (x == end && z == 0 ? tank : wall).defaultBlockState());
            } else {
                level.setBlockAndUpdate(cell.below(), base.defaultBlockState());
                level.setBlockAndUpdate(cell, Blocks.AIR.defaultBlockState());
            }
        }
    }

    public static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(-0.5, 0, 0), Direction.WEST, pos, false);
    }

    public static boolean inactive(String label, String version) {
        return label.equals("pt-wood_worker") || label.equals("pb-cryo_stasis") && !version.equals("1.20.1");
    }

    public static boolean noMenu(ServerPlayer p, ServerLevel level, BlockPos pos, String label) {
        var block = level.getBlockEntity(pos);
        String owner = label.equals("pt-wood_worker")
                ? "cy.jdkdigital.productivetrees.common.block.entity.WoodWorkerBlockEntity"
                : "cy.jdkdigital.productivebees.common.block.entity.CryoStasisBlockEntity";
        return p.containerMenu == p.inventoryMenu && block != null && block.getClass().getName().equals(owner);
    }
}
