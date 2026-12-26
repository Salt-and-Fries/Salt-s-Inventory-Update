package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Exercise actual pipe placement and provider discovery in the two observers. */
public final class ClassicPipeFixture {
    public static final List<String> PATHS = List.of("diamond", "diamond_fluid", "advanced_copper",
            "advanced_copper_fluid", "routing", "provider", "stocking", "matching", "storage", "recipe", "request");
    public static final String REQUEST = "classic-request";
    public static final String PROVIDER = "classic-provider";
    public static final String AMOUNT = "RequestAmountScreen";

    private ClassicPipeFixture() {}

    public static String menu(String path) {
        return "classicpipes:" + path + (path.equals("request") ? "" : "_pipe");
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String id, Function<String, Block> block) {
        player.getInventory().clearContent();
        if (id.equals("classicpipes:provider_pipe")) player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        player.inventoryMenu.broadcastFullState();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.east(), Blocks.AIR.defaultBlockState(), 3);
        if (id.equals("classicpipes:request_pipe")) {
            level.setBlock(pos.east(2), Blocks.BARREL.defaultBlockState(), 3);
            ((Container) level.getBlockEntity(pos.east(2))).setItem(0, new ItemStack(Items.IRON_INGOT, 24));
            var provider = block.apply("classicpipes:provider_pipe");
            attach(player, level, pos.east(2), Direction.WEST, provider);
            for (var side : List.of(Direction.NORTH, Direction.SOUTH)) {
                var anchor = pos.relative(side, 2);
                level.setBlock(anchor, Blocks.BARREL.defaultBlockState(), 3);
                attach(player, level, anchor, side.getOpposite(), provider);
            }
            attach(player, level, pos.east(), Direction.WEST, block.apply(id));
        } else {
            var pipe = block.apply(id);
            level.setBlock(pos, pipe.defaultBlockState(), 3);
            pipe.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(pipe.asItem()));
        }
    }

    private static void attach(ServerPlayer player, ServerLevel level, BlockPos anchor, Direction face, Block pipe) {
        var hit = new BlockHitResult(Vec3.atCenterOf(anchor), face, anchor, false);
        var click = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
        var state = pipe.getStateForPlacement(new BlockPlaceContext(click));
        if (state == null) throw new IllegalStateException("Cannot attach " + pipe);
        level.setBlock(anchor.relative(face), state, 3);
        pipe.setPlacedBy(level, anchor.relative(face), state, player, new ItemStack(pipe.asItem()));
    }

    private static Object inspect(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read " + method + " on " + target.getClass().getName(), failure);
        }
    }

    public static boolean sampled(AbstractContainerMenu menu) {
        var stack = menu.getSlot(0).getItem();
        return stack.is(Items.COAL) && stack.getCount() == 1;
    }

    public static boolean ironPattern(AbstractContainerMenu menu) {
        for (int i = 0; i < 10; i++) {
            var stack = menu.getSlot(i).getItem();
            if (!stack.is(i == 9 ? Items.IRON_BLOCK : Items.IRON_INGOT) || stack.getCount() != 1) return false;
        }
        return menu.getCarried().isEmpty();
    }

    public static boolean provider(ServerPlayer player, ServerLevel level, BlockPos pos, AbstractContainerMenu menu) {
        var original = player.getInventory().getItem(9);
        return Boolean.TRUE.equals(inspect(level.getBlockEntity(pos), "shouldLeaveOne")) && sampled(menu)
                && original.is(Items.COAL) && original.getCount() == 3 && menu.getCarried().isEmpty();
    }

    public static boolean amount(Object dialog, int count) {
        if (dialog == null || !dialog.getClass().getSimpleName().equals(AMOUNT)) return false;
        try {
            var field = dialog.getClass().getDeclaredField("count");
            field.setAccessible(true);
            return field.getInt(dialog) == count;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the request quantity", failure);
        }
    }

    public static boolean ascending(Object terminal) {
        return ((Enum<?>) inspect(terminal, "getSortingMode")).name().equals("AMOUNT_ASCENDING");
    }

    /** An external change that cannot be inferred from any menu click. */
    public static void restock(ServerLevel level, BlockPos pos) {
        var barrel = (Container) level.getBlockEntity(pos.east(2));
        if (!ascending(inspect(level.getBlockEntity(pos), "getNetwork")) || !stock(level, pos, 24))
            throw new IllegalStateException("Unexpected initial pipe contents or uncommitted sorting preference");
        barrel.setItem(0, new ItemStack(Items.IRON_INGOT, 17));
        barrel.setChanged();
    }

    public static boolean stock(ServerLevel level, BlockPos pos, int count) {
        var stack = ((Container) level.getBlockEntity(pos.east(2))).getItem(0);
        return stack.is(Items.IRON_INGOT) && stack.getCount() == count;
    }

    public static boolean listed(AbstractContainerMenu menu, int count) {
        var first = cells(menu).get(0).getItem();
        return first.is(Items.IRON_INGOT) && first.getCount() == count;
    }

    // All 72 colour variants match "e" in the English client. The ingots
    // are the 73rd entry and sort onto page two with Amount ascending.
    public static void colours(ServerLevel level, BlockPos pos, Function<String, Item> items) {
        var barrels = List.of((Container) level.getBlockEntity(pos.east(2)),
                (Container) level.getBlockEntity(pos.north(2)), (Container) level.getBlockEntity(pos.south(2)));
        int index = 1;
        for (var suffix : List.of("carpet", "concrete", "terracotta", "concrete_powder", "stained_glass")) {
            for (var dye : DyeColor.values()) {
                if (index > 72) break;
                var item = items.apply("minecraft:" + dye.getSerializedName() + "_" + suffix);
                barrels.get(index / 27).setItem(index % 27, new ItemStack(item, redCarpet(item) ? 4 : 1));
                index++;
            }
        }
        barrels.forEach(Container::setChanged);
    }

    public static boolean page(AbstractContainerMenu menu, String search, int index, int last, int shown) {
        return search.equals(inspect(menu, "getSearch")) && ascending(menu)
                && Integer.valueOf(index).equals(inspect(menu, "getPage"))
                && Integer.valueOf(last).equals(inspect(menu, "getMaxPage"))
                && cells(menu).stream().filter(Slot::hasItem).count() == shown;
    }

    public static boolean carpet(AbstractContainerMenu menu, int count) {
        var first = cells(menu).get(0).getItem();
        return page(menu, "red carpet", 0, 0, 1) && redCarpet(first.getItem()) && first.getCount() == count;
    }

    private static boolean redCarpet(Item item) {
        return "minecraft:red_carpet".equals(String.valueOf(BuiltInRegistries.ITEM.getKey(item)));
    }

    public static void findCarpet(net.minecraft.client.gui.screens.Screen screen, boolean classic) {
        CreativeInput.tap(screen, com.mojang.blaze3d.platform.InputConstants.KEY_BACKSPACE, classic);
        CreativeInput.type(screen, "red carpet", classic);
    }

    public static boolean withdrawn(ServerLevel level, BlockPos pos) {
        return carpetStock(level, pos, 3);
    }

    public static boolean carpetStock(ServerLevel level, BlockPos pos, int remaining) {
        var barrel = (Container) level.getBlockEntity(pos.east(2));
        int count = 0;
        for (int i = 0; i < barrel.getContainerSize(); i++) {
            var stack = barrel.getItem(i);
            if (redCarpet(stack.getItem())) count += stack.getCount();
        }
        return stock(level, pos, 16) && count == remaining;
    }

    @SuppressWarnings("unchecked")
    private static List<Slot> cells(AbstractContainerMenu menu) {
        try {
            var slots = (List<Slot>) menu.getClass().getField("displaySlots").get(menu);
            if (slots.size() != 72) throw new IllegalStateException("Unexpected pipe cell count " + slots.size());
            return slots;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect request network", failure);
        }
    }
}
