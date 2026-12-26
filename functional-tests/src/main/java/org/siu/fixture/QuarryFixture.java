package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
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
    public static final String MOVER = "quarry-mover";
    public static final String BASE = "quarryplus:quarry";
    public static final String SETTER = "quarryplus:y_setter";
    public static List<String> routes(String version, boolean fabric) {
        if (version.equals("1.20.1")) {
            var routes = new java.util.ArrayList<>(List.of("placer_plus", "remote_placer", "filler", "adv_quarry",
                    "flex_marker", "marker16", "y_setter"));
            if (fabric) routes.add("quarry");
            else routes.addAll(List.of("mover", "book_mover", "solid_fuel_quarry", "workbench", "adv_pump",
                    "quarry_module", "creative_generator", "mini_quarry"));
            return routes;
        }
        return List.of("mover", "placer_plus", "remote_placer", "solid_fuel_quarry",
                fabric ? "quarry" : "quarry_module", "adv_pump", "adv_quarry", "chunk_marker", "flexible_marker",
                "debug_storage", "y_setter");
    }

    public static void seedFilter(Level level, BlockPos pos, ServerPlayer player, ItemStack stack, String label, String version) {
        player.getInventory().setItem(9, new ItemStack(Items.COAL));
        level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
        int rows = rows(label);
        if (rows == 2) return; // Preserve the absent tag on a fresh legacy filter.
        try {
            // Each expansion recipe adds two rows, up to six.
            if (version.equals("1.20.1")) {
                var tag = ItemStack.class.getMethod("getOrCreateTag").invoke(stack);
                tag.getClass().getMethod("putInt", String.class, int.class).invoke(tag, "filter_items_rows", rows);
            } else {
                var component = Class.forName("net.minecraft.core.component.DataComponentType");
                var key = Class.forName("com.yogpc.qp.QuarryDataComponents").getField("FILTER_MODULE_ROWS_COMPONENT").get(null);
                ItemStack.class.getMethod("set", component, Object.class).invoke(stack, key, rows);
            }
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot seed expanded QuarryPlus filter", ex);
        }
    }

    public static int rows(String label) {
        return switch (label) {
            case "filter-module" -> 2;
            case "expanded-module" -> 4;
            case "maximum-module" -> 6;
            default -> throw new IllegalArgumentException(label);
        };
    }

    // Fill all but the last cell. The probe clicks there and checks every
    // entry in order after the filter compacts its contents and reopens.
    public static int target(String label) { return rows(label) == 6 ? 53 : 0; }

    private static final class Samples {
        static final List<Item> ITEMS = BuiltInRegistries.ITEM.stream()
            .filter(item -> item instanceof BlockItem && item != Items.STONE
                && BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("minecraft"))
            .limit(53).toList();
    }

    public static void stockFilter(AbstractContainerMenu menu) {
        if (menu.slots.size() != 90 || Samples.ITEMS.size() != 53)
            throw new IllegalStateException("Expected 54 distinct filter slots and a player inventory");
        for (int id = 0; id < Samples.ITEMS.size(); id++) {
            var slot = menu.getSlot(id);
            var stack = new ItemStack(Samples.ITEMS.get(id));
            if (slot.hasItem() || !slot.mayPlace(stack)) throw new IllegalStateException("Unavailable filter slot " + id);
            slot.set(stack);
        }
        menu.broadcastFullState();
    }

    public static boolean filterMatches(AbstractContainerMenu menu, String label, boolean filled) {
        int target = target(label);
        if (menu.slots.size() != rows(label) * 9 + 36) return false;
        for (int id = 0; id < target; id++) {
            var stack = menu.getSlot(id).getItem();
            if (stack.getCount() != 1 || !stack.is(Samples.ITEMS.get(id))) return false;
        }
        var last = menu.getSlot(target).getItem();
        return filled ? last.is(Items.COAL) && last.getCount() == 1 : last.isEmpty();
    }

    public static void openFilter(net.minecraft.client.Minecraft mc, BlockPos pos, String version) {
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        if (version.equals("1.20.1")) {
            // The Forge release opens in onItemUseFirst only on non-module blocks.
            mc.gameMode.useItemOn(mc.player, hand, new net.minecraft.world.phys.BlockHitResult(
                    net.minecraft.world.phys.Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
        } else {
            mc.gameMode.useItem(mc.player, hand);
        }
    }

    public record Control(String name, int x, int y, int resetX, int resetY, int delta) {
        public int current(net.minecraft.world.inventory.AbstractContainerMenu menu) {
            return switch (name) {
                case "quarry-quarry" -> {
                    var quarry = field(menu, "quarry");
                    boolean remove = menu.getClass().getSimpleName().equals("QuarryMenu")
                            ? (boolean) field(field(quarry, "quarryConfig"), "removeFluid")
                            : (boolean) field(quarry, "shouldRemoveFluid");
                    yield remove ? 1 : 0;
                }
                case "quarry-remote_placer" -> ((BlockPos) field(field(menu, "tile"), "targetPos")).getX();
                case "quarry-chunk_marker" -> (int) field(field(menu, "entity"), "size");
                case "quarry-marker16" -> (int) field(classicMarker(menu), "size");
                case "quarry-flex_marker" -> ((BlockPos) field(classicMarker(menu), "min")).getY();
                case "quarry-range" -> (int) field(field(field(menu, "quarry"), "area"), "minZ");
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

    private static Object classicMarker(net.minecraft.world.inventory.AbstractContainerMenu menu) {
        var player = (net.minecraft.world.entity.player.Player) field(menu, "player");
        return player.level().getBlockEntity((BlockPos) field(menu, "pos"));
    }

    public static Control control(String name, String version, boolean fabric) {
        if (version.equals("1.20.1")) {
            if (name.equals("quarry-remote_placer")) return new Control(name, 160, 25, 105, 25, 1);
            if (name.equals("quarry-marker16")) return new Control(name, 108, 25, 108, 58, 16);
            // Click low in the Down row, including the seven pixels that used to be clipped on Fabric.
            if (name.equals("quarry-flex_marker")) return fabric ? new Control(name, 114, 123, 102, 123, -1)
                    : new Control(name, 118, 104, 98, 104, -1);
            if (name.equals("quarry-adv_quarry") && fabric) return new Control("quarry-range", 103, 20, 73, 20, -16);
        }
        return switch (name) {
            case "quarry-quarry" -> new Control(name, 13, 25, 13, 25, 0);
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
            var method = accessor.getClass().getDeclaredMethod("getDigMinY");
            method.setAccessible(true);
            return (int) method.invoke(accessor);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Quarry depth", error);
        }
    }

    public static void stockList(net.minecraft.world.inventory.AbstractContainerMenu menu) {
        var storage = field(field(menu, "storage"), "storage");
        try {
            var add = storage.getClass().getMethod("addItem", ItemStack.class);
            int quantity = 0;
            for (var item : List.of(Items.STONE, Items.COBBLESTONE, Items.IRON_INGOT, Items.GOLD_INGOT,
                    Items.COAL, Items.DIAMOND, Items.EMERALD, Items.APPLE))
                add.invoke(storage, new ItemStack(item, ++quantity));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot supply Debug Storage", error);
        }
    }

    public static boolean stocked(Object screen) {
        var list = (net.minecraft.client.gui.components.events.ContainerEventHandler) field(screen, "itemCountList");
        return list.children().size() == 8 && list.children().stream()
                .mapToLong(row -> ((Number) field(row, "count")).longValue()).sum() == 36;
    }

    public static boolean scrolled(Object screen) {
        return ((Number) field(field(screen, "itemCountList"), "scrollAmount")).doubleValue() > 0;
    }

    public static void scrollList(Object screen) {
        try {
            var scroll = screen.getClass().getMethod("mouseScrolled", double.class, double.class, double.class, double.class);
            scroll.invoke(screen, 100.0 + (int) field(screen, "leftPos"), 40.0 + (int) field(screen, "topPos"), 0d, -6d);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot scroll Debug Storage", error);
        }
    }

    public static void prepareMover(ServerPlayer player, Item quarry, String version) {
        var pick = EnchantedPick.create(player, version);
        player.getInventory().setItem(9, pick);
        player.getInventory().setItem(10, new ItemStack(quarry));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean moverState(net.minecraft.world.inventory.AbstractContainerMenu menu,
                                     boolean classic, boolean transferred) {
        ItemStack source = menu.getSlot(0).getItem();
        ItemStack target = menu.getSlot(1).getItem();
        if (!source.is(Items.DIAMOND_PICKAXE) || source.getCount() != 1 || target.getCount() != 1
                || source.isEnchanted() == transferred || target.isEnchanted() != transferred) return false;
        var available = (List<?>) (classic ? field(menu, "movable") : field(field(menu, "entity"), "movableEnchantments"));
        return available.size() == (transferred ? 0 : 1);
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
