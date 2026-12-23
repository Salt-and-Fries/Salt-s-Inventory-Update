package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class QuarryFixture {
    private QuarryFixture() {}

    public static final String FILTER = "quarryplus:filter_module";
    public static final String FILTER_MENU = "quarryplus:gui_filter_module";
    public static final String SETTER = "quarryplus:y_setter";
    public static final List<String> ROUTES = List.of("mover", "placer_plus", "remote_placer", "solid_fuel_quarry",
            "quarry_module", "adv_pump", "adv_quarry", "chunk_marker", "flexible_marker", "debug_storage", "y_setter");

    public record Control(String name, int x, int y, int resetX, int resetY, int delta) {
        public int current(net.minecraft.world.inventory.AbstractContainerMenu menu) {
            return switch (name) {
                case "quarry-remote_placer" -> ((BlockPos) field(field(menu, "tile"), "targetPos")).getX();
                case "quarry-chunk_marker" -> (int) field(field(menu, "entity"), "size");
                case "quarry-flexible_marker" -> ((BlockPos) field(field(menu, "entity"), "max")).getY();
                case "quarry-adv_pump" -> (boolean) field(field(menu, "pump"), "placeFrame") ? 1 : 0;
                case "quarry-adv_quarry" -> (boolean) field(field(field(menu, "quarry"), "workConfig"), "placeAreaFrame") ? 1 : 0;
                case "quarry-y_setter" -> digY(field(menu, "yAccessor"));
                default -> throw new IllegalArgumentException(name);
            };
        }

        public int expected(int initial, boolean changed) {
            return changed ? (delta == 0 ? 1 - initial : initial + delta) : initial;
        }
    }

    public static Control control(String name) {
        return switch (name) {
            case "quarry-remote_placer" -> new Control(name, 160, 25, 89, 25, 1);
            case "quarry-chunk_marker" -> new Control(name, 108, 25, 108, 58, 16);
            case "quarry-flexible_marker" -> new Control(name, 118, 22, 98, 22, 1);
            case "quarry-adv_pump" -> new Control(name, 13, 25, 13, 25, 0);
            case "quarry-adv_quarry" -> new Control(name, 13, 77, 13, 77, 0);
            case "quarry-y_setter" -> new Control(name, 88, 25, 88, 58, 1);
            default -> null;
        };
    }

    private static Object field(Object owner, String name) {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException inherited) {
                // Some block entities share their fields across both loaders.
            } catch (IllegalAccessException error) {
                throw new IllegalStateException(name, error);
            }
        }
        throw new IllegalArgumentException(owner.getClass() + "." + name);
    }

    private static int digY(Object accessor) {
        try {
            return (int) accessor.getClass().getMethod("getDigMinY").invoke(accessor);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Quarry depth", error);
        }
    }

    public static String block(String name) {
        return "quarryplus:" + switch (name) {
            case "quarry_module", "y_setter" -> "quarry";
            default -> name;
        };
    }

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, String name, Item setter) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block));
        if (name.equals("quarry-y_setter")) player.getInventory().setItem(0, new ItemStack(setter));
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        player.getInventory().setItem(10, new ItemStack(Items.STONE, 4));
        player.inventoryMenu.broadcastFullState();
    }
}
