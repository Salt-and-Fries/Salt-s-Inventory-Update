package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Attach BBL endpoints to the west face of a barrel, keeping that face visible to the player. */
public final class FieldNetworkFixture {
    private FieldNetworkFixture() {}

    public static final String UPGRADE = "routers:item_upgrade_1";
    public record Page(String label, int x, int y, String target) {}

    private static String query(String label) {
        return label.equals("bbl-mod") ? "minecraft" : "minecraft:logs";
    }

    public static void type(net.minecraft.client.gui.screens.Screen target, Object editor, String label) {
        try {
            var member = editor.getClass().getDeclaredField("searchBox");
            member.setAccessible(true);
            var field = (net.minecraft.client.gui.components.EditBox) member.get(editor);
            CreativeInput.replace(target, field, query(label), true);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing router filter", failure);
        }
    }

    public static boolean saved(ItemStack stack, String label) {
        try {
            var components = Class.forName("com.benbenlaw.routers.item.RoutersDataComponents");
            var entry = (java.util.function.Supplier<?>) components.getField(
                    label.equals("bbl-mod") ? "MOD_FILTER" : "TAG_FILTER").get(null);
            var type = Class.forName("net.minecraft.core.component.DataComponentType");
            var value = ItemStack.class.getMethod("get", type).invoke(stack, entry.get());
            return query(label).equals(String.valueOf(value));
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

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String label,
                             Block block, Function<String, Block> blocks, Function<String, Item> items) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.removeBlock(pos, false);
        level.removeBlock(pos.east(), false);
        var state = block.defaultBlockState();
        if (label.equals("bbl-router_manager")) {
            place(player, level, pos.north(2), "bbl-importer", blocks.apply("routers:importer"), blocks, items);
        } else if (label.startsWith("bbl-")) {
            level.setBlockAndUpdate(pos.east(), Blocks.BARREL.defaultBlockState());
            if (label.equals("bbl-exporter")) player.getInventory().setItem(9, new ItemStack(items.apply(UPGRADE)));
            if (state.hasProperty(BlockStateProperties.FACING)) {
                state = state.setValue(BlockStateProperties.FACING, Direction.EAST);
            }
        }
        level.setBlockAndUpdate(pos, state);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
        player.inventoryMenu.broadcastFullState();
    }
}
