package org.siu.fixture;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A normal right-click opens either workbench according to the wrench's stored mode. */
public final class LogisticsFixture {
    public static final String PREFIX = "logisticsnetworks:";
    public static final List<String> HELD = List.of("small_filter", "medium_filter", "big_filter",
            "mod_filter", "name_filter", "pattern_setter", "recipe_card", "clipboard", "mass_placement");

    private LogisticsFixture() {}

    public static String menu(String name) {
        return PREFIX + (name.endsWith("_filter") ? "filter" : name) + "_menu";
    }

    public static String item(String name) {
        return PREFIX + (name.equals("clipboard") || name.equals("mass_placement") ? "wrench" : name);
    }

    public static final String PATTERN = "ln-pattern_setter";
    public static boolean feedback(Object screen) { return (Integer) field(screen, "feedbackTimer") > 0; }

    public static final String NODE = "ln-node";
    public static final String WRENCH = PREFIX + "wrench";
    private static final String NETWORK = "SIU barrel";

    // Seed an unassigned node and one visible network. The ordinary wrench
    // interaction must discover that node, supply the list and join the network.
    public static void placeNode(ServerPlayer player, ServerLevel level, BlockPos pos, Item wrench) {
        level.setBlock(pos, Blocks.BARREL.defaultBlockState(), 3);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(wrench));
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        player.inventoryMenu.broadcastFullState();
        try {
            var helper = Class.forName("me.almana.logisticsnetworks.logic.NodePlacementHelper");
            Object node = helper.getMethod("placeNode", Level.class, BlockPos.class, UUID.class)
                    .invoke(null, level, pos, player.getUUID());
            if (node == null) throw new IllegalStateException("Failed to place logistics node on barrel");
            var type = Class.forName("me.almana.logisticsnetworks.data.NetworkRegistry");
            Object registry = type.getMethod("get", ServerLevel.class).invoke(null, level);
            var network = type.getMethod("createNetwork", String.class, UUID.class).invoke(registry, NETWORK, player.getUUID());
            // The receiver uses the publisher's join operation. The player configures
            // the other end with the wrench, including assignment, mode and filter.
            var receiver = pos.east(2);
            level.setBlock(receiver, Blocks.BARREL.defaultBlockState(), 3);
            var target = helper.getMethod("placeNode", Level.class, BlockPos.class, UUID.class)
                    .invoke(null, level, receiver, player.getUUID());
            if (target == null) throw new IllegalStateException("Failed to place receiving node");
            var input = target.getClass().getMethod("getChannel", int.class).invoke(target, 1);
            input.getClass().getMethod("setEnabled", boolean.class).invoke(input, true);
            Class.forName("me.almana.logisticsnetworks.data.NodeClipboardConfig")
                    .getMethod("joinNetwork", target.getClass(), type, network.getClass()).invoke(null, target, registry, network);
            var source = (Container) level.getBlockEntity(pos);
            source.setItem(0, new ItemStack(Items.REDSTONE, 5));
            source.setItem(1, new ItemStack(Items.COAL, 3));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare Logistics Networks fixture", failure);
        }
    }

    public static boolean exporting(AbstractContainerMenu menu, boolean enabled, boolean filtered) {
        if (!assigned(menu) || !channel(menu)) return false;
        try {
            var node = read(menu, "getNode");
            var lane = node.getClass().getMethod("getChannel", int.class).invoke(node, 1);
            if (!((Enum<?>) read(lane, "getMode")).name().equals("EXPORT")
                    || !read(lane, "isEnabled").equals(enabled)) return false;
            var filter = (ItemStack) lane.getClass().getMethod("getFilterItem", int.class).invoke(lane, 0);
            if (!filtered) return filter.isEmpty();
            var rules = Class.forName("me.almana.logisticsnetworks.filter.FilterItemData");
            return !filter.isEmpty() && (boolean) rules.getMethod("hasAnyEntries", ItemStack.class).invoke(null, filter)
                    && !(boolean) rules.getMethod("isBlacklist", ItemStack.class).invoke(null, filter);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Logistics Networks route", error);
        }
    }

    public enum Route {
        HELD(false, 3, 0), SENT(true, 0, 3), PAUSED(false, 3, 3),
        BLOCKED(true, 3, 64), PARTIAL(true, 1, 64), RESUMED(true, 0, 6);

        public final boolean enabled;
        private final int pending;
        private final int received;

        Route(boolean enabled, int pending, int received) {
            this.enabled = enabled;
            this.pending = pending;
            this.received = received;
        }

        public String stage() { return NODE + "-" + name().toLowerCase(java.util.Locale.ROOT); }

        public int ticks() { return enabled ? 120 : 65; }

        public boolean toggle() { return this == SENT || this == PAUSED || this == BLOCKED; }

        public boolean capture() { return this != BLOCKED && this != PARTIAL; }

        public void verifyAndAdvance(ServerPlayer player, ServerLevel level, BlockPos pos, AbstractContainerMenu menu) {
            var source = (Container) level.getBlockEntity(pos);
            var target = (Container) level.getBlockEntity(pos.east(2));
            int filler = (this == BLOCKED || this == PARTIAL || this == RESUMED)
                    ? 64 * (target.getContainerSize() - 1) : 0;
            if (target.countItem(Items.STONE) != filler || source.countItem(Items.STONE) != 0)
                throw new IllegalStateException(stage() + " unexpected routing of barrel filler");
            if (!exporting(menu, enabled, true) || !menu.getCarried().isEmpty()
                    || !player.getInventory().getItem(9).is(Items.COAL) || player.getInventory().countItem(Items.COAL) != 3
                    || source.countItem(Items.COAL) != pending || target.countItem(Items.COAL) != received
                    || source.countItem(Items.REDSTONE) != 5 || target.countItem(Items.REDSTONE) != 0)
                throw new IllegalStateException(stage() + " expected " + pending + "/" + received
                        + " coal and 5/0 redstone in barrels, found " + source.countItem(Items.COAL) + "/"
                        + target.countItem(Items.COAL) + " and " + source.countItem(Items.REDSTONE) + "/"
                        + target.countItem(Items.REDSTONE));
            // Saturate the receiver while paused. Re-enable through the UI and
            // keep it running as capacity returns, first two spaces, then the rest.
            if (this == PAUSED) {
                for (int i = 0; i < target.getContainerSize(); i++) {
                    var stack = target.getItem(i);
                    if (stack.isEmpty()) target.setItem(i, new ItemStack(Items.STONE, 64));
                    else if (stack.is(Items.COAL) && stack.getCount() == 3) target.setItem(i, new ItemStack(Items.COAL, 64));
                    else throw new IllegalStateException("Unexpected receiver contents " + stack);
                }
            } else if (this == BLOCKED || this == PARTIAL) {
                int coal = java.util.stream.IntStream.range(0, target.getContainerSize())
                        .filter(i -> target.getItem(i).is(Items.COAL)).findFirst().orElseThrow();
                int remove = this == BLOCKED ? 2 : 59; // Remove the 61 extra coal over both intervals.
                if (target.removeItem(coal, remove).getCount() != remove)
                    throw new IllegalStateException("Could not release receiver capacity " + remove);
            }
        }
    }

    public static void refill(ServerLevel level, BlockPos pos, AbstractContainerMenu menu) {
        var source = (Container) level.getBlockEntity(pos);
        if (!exporting(menu, false, true) || source.countItem(Items.COAL) != 0 || !source.getItem(1).isEmpty())
            throw new IllegalStateException("Refill requires a paused, drained exporter");
        source.setItem(1, new ItemStack(Items.COAL, 3));
    }

    private static Object field(Object screen, String name) {
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(screen);
            } catch (NoSuchFieldException parent) {
                continue;
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException("Cannot access " + name, failure);
            }
        }
        throw new IllegalStateException("Missing Logistics Networks screen field " + name);
    }

    public static boolean listed(Object screen) {
        var list = (List<?>) field(screen, "networkList");
        return list.size() == 1 && NETWORK.equals(read(list.get(0), "name"));
    }

    public static int networkRow(String version) { return version.equals("1.21.1") ? 71 : 103; }

    public static boolean assigned(AbstractContainerMenu menu) {
        Object node = read(menu, "getNode");
        return node != null && read(node, "getNetworkId") != null && NETWORK.equals(read(node, "getNetworkName"));
    }

    public static boolean settings(Object screen) { return Boolean.TRUE.equals(field(screen, "tweaksOpen")); }

    public static final String FILTER = "ln-medium_filter";
    public static final String RECIPE = "ln-recipe_card";
    public static final String CLIPBOARD = "ln-clipboard";

    public static boolean edits(String name) {
        return FILTER.equals(name) || RECIPE.equals(name) || CLIPBOARD.equals(name);
    }

    public static void seed(ServerPlayer player, String name, ItemStack stack) {
        if (edits(name)) player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        configure(name, stack);
    }

    private static Object read(Object owner, String getter) {
        try {
            return owner.getClass().getMethod(getter).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Logistics Networks " + getter, failure);
        }
    }

    public static boolean toggled(AbstractContainerMenu menu, String name) {
        if (name.equals(FILTER)) return Boolean.TRUE.equals(read(menu, "isBlacklistMode"));
        if (name.equals(CLIPBOARD)) return Boolean.FALSE.equals(read(read(menu, "getClipboard"), "isRenderVisible"));
        return Boolean.TRUE.equals(read(read(menu, "data"), "blocking"));
    }

    public static boolean channel(AbstractContainerMenu menu) {
        return Integer.valueOf(1).equals(read(menu, "getSelectedChannel"));
    }

    public static boolean sample(AbstractContainerMenu menu, String name) {
        if (name.equals(FILTER)) return menu.getSlot(0).getItem().is(Items.COAL);
        var items = (List<?>) read(read(menu, "data"), "ingredients");
        if (items.size() != 1 || !Integer.valueOf(3).equals(read(items.get(0), "count"))) return false;
        Object item = ((java.util.Optional<?>) read(items.get(0), "item")).orElse(null);
        return item == Items.COAL || item != null && read(item, "toStack") instanceof ItemStack stack && stack.is(Items.COAL);
    }

    public static boolean saved(ServerPlayer player, AbstractContainerMenu menu, String name) {
        var original = player.getInventory().getItem(9);
        if (!toggled(menu, name) || !original.is(Items.COAL) || original.getCount() != 3 || !menu.getCarried().isEmpty())
            return false;
        if (name.equals(CLIPBOARD)) return channel(menu);
        if (!sample(menu, name)) return false;
        if (name.equals(FILTER)) return true;
        var data = read(menu, "data");
        try {
            return data.equals(data.getClass().getMethod("of", ItemStack.class).invoke(null, player.getMainHandItem()));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read back recipe card data", failure);
        }
    }

    public static void configure(String label, ItemStack tool) {
        if (!label.equals("ln-clipboard") && !label.equals("ln-mass_placement")) return;
        try {
            var wrench = tool.getItem().getClass();
            var mode = Class.forName(wrench.getName() + "$Mode");
            var choice = mode.getField(label.equals("ln-clipboard") ? "COPY_PASTE" : "MASS_PLACEMENT").get(null);
            wrench.getMethod("setMode", ItemStack.class, mode).invoke(null, tool, choice);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot configure the Logistics Networks wrench", failure);
        }
    }
}
