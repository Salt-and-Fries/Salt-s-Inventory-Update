package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Function;

/** Place the actual forge pattern and combustion chamber. The subsequent
 * player clicks go through the mod's own pattern and POI checks. */
public final class ForbiddenFixture {
    public static final String ROOT = "forbidden_arcanus:";
    public static final String SMELTER = ROOT + "clibano_center";
    public static final String RESEARCH = ROOT + "research_desk";
    public static final String WAND = ROOT + "wand_desk";
    private static final String[] BASE = {
            "***PPP***", "*PPPAPPP*", "*PAPPPAP*", "PPPPCPPPP", "PAPCACPAP",
            "PPPPCPPPP", "*PAPPPAP*", "*PPPAPPP*", "***PPP***"
    };

    private ForbiddenFixture() {}

    public static String forge(String mc) {
        return ROOT + "hephaestus_forge" + (mc.equals("1.21.1") ? "_tier_1" : "");
    }

    public static void place(ServerPlayer player, ServerLevel world, BlockPos origin, String id, String mc,
                             Function<String, Block> registry) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        player.inventoryMenu.broadcastFullState();
        if (id.equals(SMELTER)) {
            clibano(world, origin.north(), registry, mc.equals("26.3"));
            return;
        }
        if (id.equals(forge(mc))) {
            Block a = part(registry, (mc.equals("1.20.1") ? "arcane" : "gilded") + "_chiseled_polished_darkstone");
            Block c = part(registry, "chiseled_arcane_polished_darkstone");
            Block p = part(registry, "polished_darkstone");
            for (int row = 0; row < BASE.length; row++) {
                for (int col = 0; col < BASE[row].length(); col++) {
                    char value = BASE[row].charAt(col);
                    if (value == '*') continue;
                    Block stone = value == 'P' ? p : value == 'A' ? a : c;
                    world.setBlock(origin.offset(col - 4, -1, row - 4), stone.defaultBlockState(), 2);
                }
            }
        }
        Block block = registry.apply(id);
        world.setBlock(origin, block.defaultBlockState(), 3);
        block.setPlacedBy(world, origin, world.getBlockState(origin), player, new ItemStack(block.asItem()));
    }

    public static void click(Minecraft mc, BlockPos origin) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(origin), Direction.UP, origin, false));
    }

    /** The 1.21.1 desk is disabled outright. The modern desks require
     * forbidden_arcanus:preview, absent from ordinary pack worlds. */
    public static boolean gated(String label, boolean preview) {
        return !preview && (label.equals("fa-research") || label.equals("fa-wand"));
    }

    /** Equivalent to the publisher's feature-only preview pack. This applies to
     * the disposable fapreview world exclusively, never the ordinary fixtures. */
    public static WorldDataConfiguration preview(Block desk) {
        var baseline = WorldDataConfiguration.DEFAULT;
        if (desk == Blocks.AIR || desk.isEnabled(baseline.enabledFeatures()))
            throw new IllegalStateException("Missing or unexpectedly enabled Wand Desk");
        return new WorldDataConfiguration(baseline.dataPacks(), baseline.enabledFeatures().join(desk.requiredFeatures()));
    }

    public static boolean denied(ServerPlayer player, ServerLevel level, BlockPos origin, Block block) {
        return player.containerMenu == player.inventoryMenu && level.getBlockState(origin).is(block)
                && !block.isEnabled(level.enabledFeatures());
    }

    public static boolean activated(Minecraft mc, BlockPos origin) {
        var state = mc.level.getBlockState(origin);
        var property = state.getBlock().getStateDefinition().getProperty("activated");
        return property instanceof net.minecraft.world.level.block.state.properties.BooleanProperty flag
                && state.getValue(flag);
    }

    /** Seed the actual publisher storage, not its client mirror. */
    public static void insert(ServerLevel world, BlockPos origin, String mc, int amount) {
        boolean legacy = mc.equals("1.21.1");
        String base = "com.stal111.forbidden_arcanus.";
        try {
            var key = net.minecraft.resources.ResourceKey.class;
            var type = Class.forName(base + "core.registry.FARegistries")
                    .getField(legacy ? "RESIDUE_TYPE" : "MOLTEN_MATERIAL_TYPE").get(null);
            var iron = Class.forName(base + (legacy ? "data.residue.ModResidueTypes"
                    : "common.block.entity.clibano.material.BuiltinMoltenMaterialTypes")).getField("IRON").get(null);
            var registry = net.minecraft.core.RegistryAccess.class.getMethod(legacy ? "registryOrThrow" : "lookupOrThrow", key)
                    .invoke(world.registryAccess(), type);
            var material = net.minecraft.core.Registry.class.getMethod(legacy ? "getHolderOrThrow" : "getOrThrow", key)
                    .invoke(registry, iron);
            var tile = world.getBlockEntity(origin.north());
            var data = tile.getClass().getMethod(legacy ? "getResiduesStorage" : "getStoredMaterials").invoke(tile);
            data.getClass().getMethod(legacy ? "increaseType" : "insert", net.minecraft.core.Holder.class, int.class)
                    .invoke(data, material, amount);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot insert into the real Clibano storage", failure);
        }
    }

    public static void wand(ServerLevel world, BlockPos pos, ServerPlayer player, Function<String, Item> item) {
        try {
            var tile = world.getBlockEntity(pos);
            tile.getClass().getMethod("setItem", ItemStack.class)
                    .invoke(tile, new ItemStack(item.apply(ROOT + "oak_wand")));
            player.getInventory().setItem(9, new ItemStack(item.apply(ROOT + "spruce_wand")));
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot place wand on original desk", failure);
        }
    }

    public static boolean conserved(ServerPlayer player, AbstractContainerMenu menu, int slot, int deposited) {
        var stack = menu.getSlot(slot).getItem();
        var inventory = player.getInventory().getItem(9);
        return stack.getCount() == deposited && (deposited == 0 || stack.is(Items.COAL))
                && inventory.is(Items.COAL) && inventory.getCount() == 3 - deposited
                && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    private static Block part(Function<String, Block> registry, String id) {
        Block block = registry.apply(ROOT + id);
        if (block == null || block == Blocks.AIR) throw new IllegalStateException("Missing part " + id);
        return block;
    }

    // 26.3 records the replaced block and center on each frame during formation.
    // Native clicks now resolve the main part through this link.
    private static void linkFrame(ServerLevel level, BlockPos pos, BlockPos center,
                                  net.minecraft.world.level.block.state.BlockState previous) {
        var frame = level.getBlockEntity(pos);
        if (frame == null) throw new IllegalStateException("Missing Clibano frame at " + pos);
        try {
            var type = Class.forName("com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoFrameBlockEntity$FrameData");
            var link = type.getConstructor(net.minecraft.world.level.block.state.BlockState.class, BlockPos.class)
                    .newInstance(previous, center);
            frame.getClass().getMethod("setFrameData", type).invoke(frame, link);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot link Clibano frame at " + pos, failure);
        }
    }

    private static void clibano(ServerLevel level, BlockPos center, Function<String, Block> registry, boolean linkFrames) {
        for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            String kind = switch (Math.abs(x) + Math.abs(y) + Math.abs(z)) {
                case 3 -> "corner";
                case 2 -> y == 0 ? "side_horizontal" : "side_vertical";
                case 1 -> "center";
                default -> "main_part";
            };
            Block block = part(registry, "clibano_" + kind);
            BlockPos pos = center.offset(x, y, z);
            var previous = level.getBlockState(pos);
            level.setBlock(pos, block.defaultBlockState(), 2);
            if (linkFrames && !pos.equals(center)) linkFrame(level, pos, center, previous);
        }
        var tile = level.getBlockEntity(center);
        if (tile == null) throw new IllegalStateException("Missing Clibano main part");
        try {
            tile.getClass().getMethod("setFrontDirection", Direction.class).invoke(tile, Direction.SOUTH);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot set Clibano front", failure);
        }
    }
}
