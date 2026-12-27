package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Exercise the real RS update queue while both the storage and menu are attached. */
public final class RefinedBurst {
    private static final String ROOT = "com.refinedmods.refinedstorage.";
    private static final int SIZE = 432;

    public enum Action {
        FILL, PAGE, WITHDRAW, RETURN, DRAIN;

        public String label() {
            return "rs-grid-load-" + name().toLowerCase(java.util.Locale.ROOT);
        }

        public boolean storage() {
            return this == FILL || this == DRAIN;
        }
    }

    private Item selected;

    /** Only seed and drain use the publisher's storage API. All browsing and transfers use the UI. */
    public void update(Action action, ServerPlayer player, ServerLevel level, BlockPos origin) {
        var items = new java.util.ArrayList<Item>(SIZE);
        for (Item item : BuiltInRegistries.ITEM) {
            if (!(item instanceof BlockItem) || item == Items.STONE
                    || !BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("minecraft")) continue;
            items.add(item);
            if (items.size() == SIZE) break;
        }
        if (items.size() != SIZE) throw new IllegalStateException("Only " + items.size() + " distinct block items available");
        transfer(player, level, origin, items, 2L, action == Action.FILL);
    }

    static void transfer(ServerPlayer player, ServerLevel level, BlockPos origin, List<Item> items, long amount, boolean insert) {
        try {
            var grid = level.getBlockEntity(origin);
            var storage = grid.getClass().getMethod("getItemStorage").invoke(grid);
            var api = Class.forName(ROOT + "api.storage." + (insert ? "InsertableStorage" : "ExtractableStorage"));
            var mode = Class.forName(ROOT + "api.core.Action");
            var method = api.getMethod(insert ? "insert" : "extract", Class.forName(ROOT + "api.resource.ResourceKey"),
                    long.class, mode, Class.forName(ROOT + "api.storage.Actor"));
            var execute = mode.getField("EXECUTE").get(null);
            var actor = Class.forName(ROOT + "common.api.storage.PlayerActor").getConstructor(Player.class).newInstance(player);
            var key = Class.forName(ROOT + "common.support.resource.ItemResource").getMethod("ofItemStack", ItemStack.class);
            for (Item item : items) {
                if ((long) method.invoke(storage, key.invoke(null, new ItemStack(item)), amount, execute, actor) != amount)
                    throw new IllegalStateException("Refused " + method.getName() + " on " + BuiltInRegistries.ITEM.getKey(item));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not access Refined Storage item storage", failure);
        }
    }

    public void input(Action action, Screen screen, String version, double x, double y) {
        try {
            switch (action) {
                case PAGE -> Screen.class.getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                        .invoke(screen, x, y, 0D, -1D);
                case WITHDRAW -> RefinedGrid.EXTRACT_ONE.perform(screen, version, x, y);
                case RETURN -> HostedInput.click(screen, version, x, y);
                default -> throw new IllegalArgumentException("Not a grid input " + action);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot page the native grid", failure);
        }
    }

    public boolean client(Action action, AbstractContainerScreen<?> grid, ItemStack cursor) {
        try {
            var menu = grid.getMenu();
            var repo = menu.getClass().getMethod("getRepository").invoke(menu);
            var view = (List<?>) repo.getClass().getMethod("getViewList").invoke(repo);
            if (action == Action.DRAIN) return view.isEmpty() && cursor.isEmpty();
            if (view.size() != SIZE) return false;
            var current = grid.getClass().getMethod("getCurrentGridResource").invoke(grid);
            var scrollbar = grid.children().stream()
                    .filter(widget -> widget.getClass().getSimpleName().equals("ScrollbarWidget"))
                    .findFirst().orElseThrow();
            boolean smooth = (boolean) scrollbar.getClass().getMethod("isSmoothScrolling").invoke(scrollbar);
            double offset = (double) scrollbar.getClass().getMethod("getOffset").invoke(scrollbar);
            // One smooth notch eases to 30 + 4 pixels on RS 2 and 3. At the center of the
            // first 18px row the pointer lands on row 3. Discrete scrolling advances one row.
            double expected = action == Action.FILL ? 0 : smooth ? 34 : 1;
            if (Math.abs(offset - expected) > .1) return false;
            int index = action == Action.FILL ? 0 : smooth ? 18 : 9;
            if (view.get(index) != current) return false;
            // The publisher sorts by ascending quantity, with name breaking ties. Releasing
            // Ctrl promotes the withdrawn stack to index 0. Reinserting it restores its row.
            if (action == Action.WITHDRAW
                    && (!menu.getClass().getMethod("getSortingType").invoke(menu).toString().equals("QUANTITY")
                    || !menu.getClass().getMethod("getSortingDirection").invoke(menu).toString().equals("ASCENDING")))
                throw new IllegalStateException("Expected the default Refined Storage quantity order");
            var sampled = action == Action.WITHDRAW ? view.get(0) : current;
            var item = ((ItemStack) sampled.getClass().getMethod("getItemStack").invoke(sampled)).getItem();
            if (action == Action.PAGE) selected = item;
            if (action != Action.FILL && item != selected) return false;
            var type = Class.forName(ROOT + "api.resource.repository.ResourceRepository");
            long amount = (long) sampled.getClass().getMethod("getAmount", type).invoke(sampled, repo);
            return action == Action.WITHDRAW ? amount == 1 && cursor.getCount() == 1 && cursor.is(selected)
                    : amount == 2 && cursor.isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not resolve the page under the pointer", failure);
        }
    }

    public boolean server(Action action, ServerPlayer player, ServerLevel level, BlockPos origin, ItemStack cursor) {
        try {
            var original = player.getInventory().getItem(9);
            if (!original.is(Items.STONE) || original.getCount() != 32) return false;
            var grid = level.getBlockEntity(origin);
            var actor = Class.forName(ROOT + "common.api.storage.PlayerActor");
            var entries = (List<?>) grid.getClass().getMethod("getResources", Class.class).invoke(grid, actor);
            if (action == Action.DRAIN) return entries.isEmpty() && cursor.isEmpty();
            if (entries.size() != SIZE) return false;
            boolean withdraw = action == Action.WITHDRAW;
            if (withdraw ? cursor.getCount() != 1 || !cursor.is(selected) : !cursor.isEmpty()) return false;
            boolean found = false;
            for (var entry : entries) {
                var stack = entry.getClass().getMethod("resourceAmount").invoke(entry);
                var key = stack.getClass().getMethod("resource").invoke(stack);
                var item = key.getClass().getMethod("item").invoke(key);
                if (item == selected) found = true;
                long amount = (long) stack.getClass().getMethod("amount").invoke(stack);
                if (amount != (withdraw && item == selected ? 1 : 2)) return false;
            }
            return action == Action.FILL || found;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not read the authoritative network contents", failure);
        }
    }
}
