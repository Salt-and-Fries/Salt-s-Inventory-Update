package org.siu.fixture;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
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
        player.inventoryMenu.broadcastFullState();
        try {
            var helper = Class.forName("me.almana.logisticsnetworks.logic.NodePlacementHelper");
            Object node = helper.getMethod("placeNode", Level.class, BlockPos.class, UUID.class)
                    .invoke(null, level, pos, player.getUUID());
            if (node == null) throw new IllegalStateException("Failed to place logistics node on barrel");
            var type = Class.forName("me.almana.logisticsnetworks.data.NetworkRegistry");
            Object registry = type.getMethod("get", ServerLevel.class).invoke(null, level);
            type.getMethod("createNetwork", String.class, UUID.class).invoke(registry, NETWORK, player.getUUID());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare Logistics Networks fixture", failure);
        }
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
