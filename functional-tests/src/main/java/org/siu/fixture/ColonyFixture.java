package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Exercise publisher controls without loading BlockUI classes in other profiles. */
public final class ColonyFixture {
    public static final String PISTON = "multipiston:multipistonblock";
    public static final String TOOL = "structurize:shapetool";
    public static final String BUILDER = "structurize:sceptergold";
    public static final java.util.List<String> STYLES = java.util.List.of("nile", "hive");
    public static final int FIRST_ICON = 66, SECOND_ICON = 82, FAMILY_Y = 25, VARIANT_Y = 48;

    private ColonyFixture() {}

    public static void seedStock(ServerPlayer player, AbstractContainerMenu menu) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.WHEAT, 7));
        player.inventoryMenu.broadcastFullState();
        menu.broadcastChanges();
    }

    public static boolean stock(Player player, AbstractContainerMenu menu, boolean stored) {
        if (menu == player.inventoryMenu || !menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty())
            return false;
        int inside = 0;
        for (int i = 0; i < menu.slots.size() - 36; i++) {
            var stack = menu.getSlot(i).getItem();
            if (stack.is(Items.WHEAT)) inside += stack.getCount();
        }
        var first = menu.getSlot(0).getItem();
        return inside == (stored ? 7 : 0) && (stored ? first.is(Items.WHEAT) && first.getCount() == 7 : first.isEmpty())
                && player.getInventory().countItem(Items.WHEAT) == 7 - inside;
    }

    /** The second icon in the first group is a one-material fence gate. Use
     * bricks rather than its default wood so lost texture data is visible. */
    public static final class Cutter {
        public static final String MATERIAL = "minecraft:bricks";
        private ItemStack output = ItemStack.EMPTY;

        public void seed(ServerPlayer player, AbstractContainerMenu menu, Item material) {
            player.getInventory().clearContent();
            player.getInventory().setItem(9, new ItemStack(material, 2));
            player.inventoryMenu.broadcastFullState();
            menu.broadcastChanges();
        }

        public boolean preview(AbstractContainerMenu menu) {
            return selected(menu, true) && menu.getSlot(0).getItem().getCount() == 2
                    && !menu.getSlot(1).hasItem() && menu.getSlot(2).getItem().getCount() == 1
                    && menu.getSlot(2).getItem().is(((ItemStack) read(menu, "getCurrentVariant")).getItem());
        }

        public boolean remember(AbstractContainerMenu menu, Item material) {
            if (!preview(menu) || !menu.getSlot(0).getItem().is(material)) return false;
            output = menu.getSlot(2).getItem().copy();
            return true;
        }

        public boolean oneTaken(AbstractContainerMenu menu, ItemStack cursor) {
            return !output.isEmpty() && ItemStack.matches(output, cursor)
                    && menu.getSlot(0).getItem().getCount() == 1 && ItemStack.matches(menu.getSlot(2).getItem(), output);
        }

        public boolean finished(Player player, AbstractContainerMenu menu) {
            if (output.isEmpty() || !menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()
                    || menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem() || menu.getSlot(2).hasItem()) return false;
            int count = 0;
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                var stack = player.getInventory().getItem(slot);
                if (stack.isEmpty()) continue;
                var one = stack.copy();
                one.setCount(1);
                if (!ItemStack.matches(one, output)) return false;
                count += stack.getCount();
            }
            return count == 2;
        }
    }

    public static boolean selected(AbstractContainerMenu cutter, boolean variant) {
        try {
            var blocks = Class.forName("com.ldtteam.domumornamentum.block.ModBlocks").getMethod("getInstance").invoke(null);
            var groups = (java.util.Map<?, ?>) read(blocks, "getOrComputeItemGroups");
            var group = groups.keySet().iterator().next();
            if (!group.equals(read(cutter, "getCurrentGroup"))) return false;
            // The original preselects variant zero. Picking the second icon
            // proves the click actually changed the server's selection.
            var second = (ItemStack) ((java.util.List<?>) groups.get(group)).get(1);
            return !variant || read(cutter, "getCurrentVariant") instanceof ItemStack stack && stack.is(second.getItem());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the cutter's published groups", failure);
        }
    }

    public static void usePiston(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    public static boolean open(Screen screen, boolean piston) {
        if (screen == null || !screen.getClass().getName().equals("com.ldtteam.blockui.BOScreen")) return false;
        var window = read(screen, "getWindow");
        return window.getClass().getName().equals(piston ? "com.ldtteam.multipiston.WindowMultiPiston"
                : "com.ldtteam.structurize.client.gui.WindowShapeTool");
    }

    public static boolean builder(Screen screen) {
        if (screen == null || !screen.getClass().getName().equals("com.ldtteam.blockui.BOScreen")) return false;
        var window = read(screen, "getWindow");
        return window.getClass().getName().equals("com.ldtteam.structurize.client.gui.WindowExtendedBuildTool")
                && Boolean.TRUE.equals(read(pane(window, "switch"), "isVisible"));
    }

    public static boolean picker(Screen screen) {
        if (screen == null || !screen.getClass().getName().equals("com.ldtteam.blockui.BOScreen")) return false;
        var window = read(screen, "getWindow");
        return window.getClass().getName().equals("com.ldtteam.structurize.client.gui.WindowSwitchPack")
                && Boolean.TRUE.equals(read(pane(window, "packs"), "isVisible"));
    }

    public static void searchStyle(Screen screen, String style) {
        click(screen, "filter");
        String previous = (String) read(pane(read(screen, "getWindow"), "filter"), "getText");
        try {
            CreativeInput.key(screen, 269, true); // End
            for (int i = 0; i < previous.length(); i++) CreativeInput.key(screen, 259, true);
            CreativeInput.type(screen, style, true);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot search the Build Tool styles", failure);
        }
    }

    public static boolean styleShown(Screen screen, String style) {
        if (!picker(screen)) return false;
        var window = read(screen, "getWindow");
        if (!style.equals(read(pane(window, "filter"), "getText"))) return false;
        try {
            // The scrolling list reuses panes. Inspect its filtered drawable
            // rows, not the global registry of installed style packs.
            var rows = window.getClass().getDeclaredField("drawableComponents");
            rows.setAccessible(true);
            for (var row : (java.util.List<?>) rows.get(window)) {
                if (!row.getClass().getSimpleName().equals("PacksDrawableComponent")) continue;
                var first = row.getClass().getDeclaredMethod("first");
                first.setAccessible(true);
                if (style.equalsIgnoreCase((String) read(first.invoke(row), "getName"))) return true;
            }
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the Build Tool style rows", failure);
        }
    }

    public static boolean voices(Minecraft mc) {
        var packs = (java.util.Collection<?>) read(read(mc, "getResourcePackRepository"), "getAvailablePacks");
        return packs.stream().anyMatch(pack -> "Town Talk".equals(
                ((net.minecraft.network.chat.Component) read(pack, "getTitle")).getString()));
    }

    public static void editRange(Screen screen) {
        try {
            click(screen, "range");
            CreativeInput.key(screen, 269, true); // End
            CreativeInput.key(screen, 259, true);
            CreativeInput.key(screen, 259, true);
            CreativeInput.type(screen, "5", true);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit the piston range", failure);
        }
    }

    public static boolean edited(Screen screen) {
        return open(screen, true) && "5".equals(read(pane(read(screen, "getWindow"), "range"), "getText"));
    }

    public static boolean saved(Level level, BlockPos pos) {
        return Integer.valueOf(5).equals(read(level.getBlockEntity(pos), "getRange"));
    }

    public static void click(Screen screen, String id) {
        var window = read(screen, "getWindow");
        var pane = pane(window, id);
        // BlockUI scales the XML window independently from the game's GUI scale.
        double scale = value(screen, "getRenderScale") / value(screen, "getVanillaGuiScale");
        var display = Minecraft.getInstance().getWindow();
        double x = display.getGuiScaledWidth() * .5 + scale * (value(pane, "getX")
                + (value(pane, "getWidth") - value(window, "getWidth")) * .5);
        double y = display.getGuiScaledHeight() * .5 + scale * (value(pane, "getY")
                + (value(pane, "getHeight") - value(window, "getHeight")) * .5);
        screen.mouseMoved(x, y);
        try {
            for (String method : new String[]{"mouseClicked", "mouseReleased"})
                Screen.class.getMethod(method, double.class, double.class, int.class).invoke(screen, x, y, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot click BlockUI " + id, failure);
        }
    }

    private static Object pane(Object window, String id) {
        try {
            return window.getClass().getMethod("findPaneByID", String.class).invoke(window, id);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing BlockUI control " + id, failure);
        }
    }

    private static double value(Object target, String name) {
        return ((Number) read(target, name)).doubleValue();
    }

    private static Object read(Object target, String name) {
        try {
            return target.getClass().getMethod(name).invoke(target);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing colony property " + name, failure);
        }
    }
}
