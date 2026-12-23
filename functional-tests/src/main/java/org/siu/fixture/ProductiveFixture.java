package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
        boolean foundry = block.equals("productivemetalworks:black_foundry_controller");
        if (!foundry && !block.equals("productivefarming:farm_controller")) return;
        var wall = foundry ? lookup.apply("productivemetalworks:black_fire_bricks") : Blocks.BRICKS;
        var base = foundry ? lookup.apply("productivemetalworks:liquid_heating_coil") : Blocks.DIRT;
        var tank = foundry ? lookup.apply("productivemetalworks:black_foundry_tank") : wall;
        // The hosted player stands west of the work site. Build away from the player
        // and let each controller validate a three-by-three interior on normal use.
        level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        for (int x = 0; x <= 4; x++) for (int z = -2; z <= 2; z++) {
            if (x == 0 && z == 0) continue;
            var cell = pos.offset(x, 0, z);
            if (x == 0 || x == 4 || Math.abs(z) == 2) {
                level.setBlockAndUpdate(cell, (x == 4 && z == 0 ? tank : wall).defaultBlockState());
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
