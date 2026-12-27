package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Attach BBL endpoints to the west face of a barrel, keeping that face visible to the player. */
public final class FieldNetworkFixture {
    private FieldNetworkFixture() {}

    public static final String UPGRADE = "routers:item_upgrade_1";
    public static final String BATTERY = "mffs:battery";
    public static final String DERIVER = "mffs-coercion_deriver";
    public static final String MATRIX = "mffs-interdiction_matrix";
    public record Page(String label, int x, int y, String target) {}

    public static Slot battery(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(s -> s.x == 9 && s.y == 83).findFirst().orElseThrow();
    }

    public static Slot sample(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(s -> s.isActive()
                && s.getClass().getSimpleName().equals("SlotInventoryInterdictionFilter")).findFirst().orElseThrow();
    }

    public static boolean copied(AbstractContainerMenu menu, ItemStack carried) {
        var ghost = sample(menu).getItem();
        return ghost.is(Items.DIAMOND) && ghost.getCount() == 1 && carried.is(Items.DIAMOND) && carried.getCount() == 5;
    }

    public static boolean integrate(AbstractContainerMenu menu, boolean active) {
        try {
            var block = menu.getClass().getField("blockEntity").get(menu);
            return ((Enum<?>) block.getClass().getMethod("getEnergyMode").invoke(block)).name().equals("INTEGRATE")
                    && block.getClass().getMethod("isActive").invoke(block).equals(active);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Deriver mode", failure);
        }
    }

    /** Query the publisher's own item bar calculation across the FE capability change. */
    private static boolean charged(ItemStack stack, Item battery) {
        return stack.is(battery) && stack.getCount() == 1 && chargeLevel(stack) > 0;
    }

    public static float chargeLevel(ItemStack stack) {
        try {
            var method = stack.getItem().getClass().getDeclaredMethod("getChargeLevel", ItemStack.class);
            method.setAccessible(true);
            return (Float) method.invoke(null, stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read MFFS battery charge", failure);
        }
    }

    public static boolean powered(AbstractContainerMenu menu, Item battery) {
        return integrate(menu, true) && charged(battery(menu).getItem(), battery);
    }

    public static boolean returned(AbstractContainerMenu menu, Player player, Item battery) {
        if (!integrate(menu, false) || battery(menu).hasItem() || player.getInventory().countItem(battery) != 1) return false;
        return charged(returnedCell(player, battery), battery);
    }

    public static ItemStack returnedCell(Player player, Item battery) {
        for (int i = 0; i < 36; i++)
            if (player.getInventory().getItem(i).is(battery)) return player.getInventory().getItem(i);
        return ItemStack.EMPTY;
    }

    static String query(String label) {
        return switch (label) {
            case "bbl-mod" -> "minecraft";
            case "bbl-tag" -> "minecraft:logs";
            case "bbl-stock" -> "minecraft:clay_ball";
            default -> throw new IllegalArgumentException(label);
        };
    }

    static Object member(Object editor, String name) {
        try {
            var member = editor.getClass().getDeclaredField(name);
            member.setAccessible(true);
            return member.get(editor);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing " + name + " in " + editor, failure);
        }
    }

    public static void type(net.minecraft.client.gui.screens.Screen target, Object editor, String label, String version) {
        try {
            var field = (net.minecraft.client.gui.components.EditBox) member(editor, "searchBox");
            CreativeInput.replace(target, field, query(label), CreativeInput.classic(version));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing router filter", failure);
        }
    }

    public static boolean preview(Object editor) {
        return ((List<?>) member(editor, "previewStacks")).stream().anyMatch(sample -> !((ItemStack) sample).isEmpty());
    }

    public static boolean visibleQuery(java.nio.file.Path path, double[] origin, int width, boolean valid) {
        try {
            var image = javax.imageio.ImageIO.read(path.toFile());
            double scale = image.getWidth() / (double) width;
            int ink = 0;
            // Sample glyphs inside the publisher's 120 x 18 EditBox. Exclude its border and the stack preview.
            for (int y = 2; y < 16; y++) for (int x = 2; x < 118; x++) {
                int rgb = image.getRGB((int) ((origin[0] + x) * scale), (int) ((origin[1] + y) * scale));
                int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                // The font atlas modulates brightness over black. Require the publisher's
                // green or 3:1:1 red foreground hue at full glyph coverage, excluding shadows.
                if (valid ? g >= 192 && r == 0 && b == 0 : r >= 192 && g == b && Math.abs(r - 3 * g) <= 2) ink++;
            }
            return ink >= 32;
        } catch (java.io.IOException failure) {
            throw new IllegalStateException("Cannot inspect filter query", failure);
        }
    }

    public static boolean serverValue(ItemStack stack, String label, boolean previewOnly) {
        var value = component(stack, label);
        return previewOnly ? value == null : query(label).equals(String.valueOf(value));
    }

    static Object component(ItemStack stack, String label) {
        try {
            var components = Class.forName("com.benbenlaw.routers.item.RoutersDataComponents");
            var entry = (java.util.function.Supplier<?>) components.getField(
                    label.substring(4).toUpperCase(java.util.Locale.ROOT) + "_FILTER").get(null);
            var type = Class.forName("net.minecraft.core.component.DataComponentType");
            return ItemStack.class.getMethod("get", type).invoke(stack, entry.get());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing router data component", failure);
        }
    }

    public static List<Page> pages(String label) {
        return switch (label) {
            case "bbl-router_block" -> List.of(
                    new Page("bbl-import-page", 39, -14, "routers:importer_menu"),
                    new Page("bbl-export-page", 12, -14, "routers:exporter_menu"));
            case "bbl-exporter" -> List.of(
                    new Page("bbl-item-filter", 88, 39, "routers:item_filter_menu"),
                    new Page("bbl-back", 160, 14, "routers:exporter_menu"));
            default -> List.of();
        };
    }

    public static Slot upgrade(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.x == 8 && slot.y == 54).findFirst().orElseThrow();
    }

    /** These 1.2.0 block entities declare methods with optional Mekanism types.
     * Resolve just the requested descriptor on a client with Mekanism absent. */
    private static Object read(Object owner, String name, Class<?> result) {
        try {
            return java.lang.invoke.MethodHandles.publicLookup()
                    .findVirtual(owner.getClass(), name, java.lang.invoke.MethodType.methodType(result)).invoke(owner);
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot read router " + name, failure);
        }
    }

    @SuppressWarnings("unchecked")
    private static void seed(Object block, boolean input) throws ReflectiveOperationException {
        var fluids = (List<Object>) read(block, "getFluidFilters", net.minecraft.core.NonNullList.class);
        var stack = Class.forName("net.neoforged.neoforge.fluids.FluidStack")
                .getConstructor(net.minecraft.world.level.material.Fluid.class, int.class);
        fluids.set(0, stack.newInstance(input ? net.minecraft.world.level.material.Fluids.WATER
                : net.minecraft.world.level.material.Fluids.LAVA, 1000));
    }

    public static boolean filterFluid(AbstractContainerMenu menu, String label) {
        try {
            var type = Class.forName("net.neoforged.neoforge.fluids.FluidStack");
            var stack = read(menu.getSlot(0), "getGhostFluid", type);
            var expected = label.startsWith("bbl-import") ? net.minecraft.world.level.material.Fluids.WATER
                    : net.minecraft.world.level.material.Fluids.LAVA;
            return stack != null && type.getMethod("getFluid").invoke(stack) == expected
                    && Integer.valueOf(1000).equals(type.getMethod("getAmount").invoke(stack));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect ghost fluid", failure);
        }
    }

    private static Object gas(boolean input) throws ReflectiveOperationException {
        var chemical = Class.forName("mekanism.common.registries.MekanismChemicals")
                .getField(input ? "HYDROGEN" : "OXYGEN").get(null);
        return chemical.getClass().getMethod("asStack", long.class).invoke(chemical, 500L);
    }

    @SuppressWarnings("unchecked")
    private static void chemical(Object block, boolean input) throws ReflectiveOperationException {
        var filters = (List<Object>) read(block, "getChemicalFilters", net.minecraft.core.NonNullList.class);
        filters.set(1, gas(input));
    }

    public static boolean filterChemical(AbstractContainerMenu menu, String label) {
        try {
            return gas(label.startsWith("bbl-import")).equals(read(menu.getSlot(1), "getGhostChemical", Object.class));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect ghost chemical", failure);
        }
    }

    public static boolean importing(AbstractContainerMenu menu) {
        try {
            var block = menu.getClass().getMethod("getBlockEntity").invoke(menu);
            return (boolean) block.getClass().getMethod("isViewingImporterSide").invoke(block);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect combined router state", e);
        }
    }

    public static boolean chart(Object screen) {
        try {
            var field = screen.getClass().getDeclaredField("snapshot");
            field.setAccessible(true);
            Object snapshot = field.get(screen);
            return snapshot != null && !((List<?>) snapshot.getClass().getMethod("nodes").invoke(snapshot)).isEmpty();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect the manager's live chart", e);
        }
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String label, boolean chemicals,
                             Block block, Function<String, Block> blocks, Function<String, Item> items) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.removeBlock(pos, false);
        level.removeBlock(pos.east(), false);
        var state = block.defaultBlockState();
        if (label.equals("bbl-router_manager")) {
            place(player, level, pos.north(2), "bbl-importer", false, blocks.apply("routers:importer"), blocks, items);
        } else if (label.startsWith("bbl-")) {
            level.setBlockAndUpdate(pos.east(), Blocks.BARREL.defaultBlockState());
            if (label.equals("bbl-exporter")) player.getInventory().setItem(9, new ItemStack(items.apply(UPGRADE)));
            if (state.hasProperty(BlockStateProperties.FACING)) {
                state = state.setValue(BlockStateProperties.FACING, Direction.EAST);
            }
        }
        level.setBlockAndUpdate(pos, state);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
        if (label.equals(DERIVER)) {
            var battery = items.apply(BATTERY);
            var empty = new ItemStack(battery);
            if (charged(empty, battery)) throw new IllegalStateException("Expected a fresh MFFS battery");
            player.getInventory().setItem(9, empty);
            // Only supply the source fluid. The UI must switch modes, install the
            // cell, start production and transfer the resulting energy itself.
            try {
                var blockEntity = level.getBlockEntity(pos);
                var tank = blockEntity.getClass().getField("fortronStorage").get(blockEntity);
                tank.getClass().getMethod("setStoredFortron", int.class).invoke(tank, 500);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot supply Deriver Fortron", failure);
            }
        } else if (label.equals(MATRIX)) {
            player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 5));
        }
        if (label.startsWith("bbl-") && label.endsWith("_block")) {
            try {
                var entity = level.getBlockEntity(pos);
                boolean input = !label.equals("bbl-exporter_block");
                seed(entity, input);
                if (chemicals) chemical(entity, input);
                if (label.equals("bbl-router_block")) {
                    var output = read(entity, "getExporter", Class.forName("com.benbenlaw.routers.block.entity.ExporterBlockEntity"));
                    seed(output, false);
                    if (chemicals) chemical(output, false);
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot seed ghost fluid", failure);
            }
        }
        player.inventoryMenu.broadcastFullState();
    }
}
