package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Read the query owned by the publisher's widget on both the original and detached screens. */
public final class RechiseledFixture {
    public static final String QUERY = "stone bricks";
    public static final String CHIPPED_QUERY = "stone mini tiles";
    public static final String CHIPPED_ITEM = "chipped:stone_mini_tiles";

    private static final String ROOT = "com.supermartijn642.rechiseled.";
    public static final CurioGear BELT = new CurioGear("belt", 0);

    private RechiseledFixture() {}

    // Recipe extensions reorder the grid. Smooth Stone Mini Tiles also
    // matches the query, so select by identity and use the normal wheel.
    public static int gridIndex(Object screen, Item target, java.util.function.DoubleConsumer wheel) {
        try {
            var widget = screen.getClass().getMethod("getWidget").invoke(screen);
            var base = Class.forName(ROOT + "screen.BaseChiselingContainerScreen");
            var field = base.getDeclaredField("visibleEntries");
            field.setAccessible(true);
            var entries = (java.util.List<?>) field.get(widget);
            var type = Class.forName(ROOT + "screen.DisplayEntry");
            var has = type.getMethod("hasItem", boolean.class);
            var value = type.getMethod("getItem", boolean.class);
            var item = value.getReturnType().getMethod("item");
            for (int index = 0; index < entries.size(); index++) {
                var entry = entries.get(index);
                if (!(boolean) has.invoke(entry, false) || item.invoke(value.invoke(entry, false)) != target) continue;
                var offset = base.getDeclaredField("scrollOffset");
                offset.setAccessible(true);
                double current = offset.getFloat(widget);
                // The publisher displays six columns and five rows at three wheel steps per row.
                int row = index / 6;
                if (row < current || row >= current + 5 || current != Math.floor(current))
                    wheel.accept(3 * (current - Math.max(0, row - 2)));
                float top = offset.getFloat(widget);
                int button = index - 6 * (int) top;
                System.out.println("SIU_CHISEL target=" + target + " index=" + index + " scroll=" + current + " -> " + top);
                if (button < 0 || button >= 30 || top != Math.floor(top))
                    throw new IllegalStateException("Could not reveal " + target + " at " + index + " in " + entries.size());
                return button;
            }
            throw new IllegalStateException("No visible " + target + " in " + entries.size() + " matches");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the Rechiseled results", failure);
        }
    }

    public static boolean converted(AbstractContainerMenu menu, Player player, Item item) {
        var selected = menu.getSlot(0).getItem();
        var reserve = player.getInventory().getItem(10);
        return selected.is(item) && selected.getCount() == 13 && reserve.is(item) && reserve.getCount() == 5
                && menu.getCarried().isEmpty();
    }

    public enum Selection {
        STAIRS(216, 119, "minecraft:stone_brick_stairs", 13),
        SLAB(216, 133, "minecraft:stone_brick_slab", 26),
        BLOCK(216, 105, "minecraft:stone_bricks", 13),
        TILES(100, 46, "rechiseled:stone_big_tiles", 13),
        CONNECT(236, 120, "rechiseled:stone_big_tiles_connecting", 13),
        NORMAL(236, 120, "rechiseled:stone_big_tiles", 13),
        RETURN(40, 46, "minecraft:stone_bricks", 13);

        public final int x, y, count;
        public final String item, label;

        Selection(int x, int y, String item, int count) {
            this.x = x;
            this.y = y;
            this.item = item;
            this.count = count;
            label = "chisel-" + name().toLowerCase(java.util.Locale.ROOT) + "-scale-3";
        }

        public boolean matches(AbstractContainerMenu menu, Player player, Item expected, Item bricks) {
            var selected = menu.getSlot(0).getItem();
            var reserve = player.getInventory().getItem(10);
            return selected.is(expected) && selected.getCount() == count && menu.getCarried().isEmpty()
                    && reserve.is(bricks) && reserve.getCount() == 5;
        }

        public boolean saved(Player player, Item expected) {
            var stored = contents(player.getMainHandItem());
            return stored.is(expected) && stored.getCount() == count;
        }

        public boolean gridChoice() {
            return this == TILES || this == RETURN;
        }
    }

    private static ItemStack contents(ItemStack stack) {
        try {
            return (ItemStack) Class.forName(ROOT + "ChiselItem").getMethod("getStoredStack", ItemStack.class)
                    .invoke(null, stack);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect stored chisel input", error);
        }
    }

    public static Slot trinket(Player player) {
        for (var slot : player.inventoryMenu.slots) {
            if (!slot.getClass().getName().endsWith(".SurvivalTrinketSlot") || slot.getContainerSlot() != 0) continue;
            try {
                var getType = slot.getClass().getMethod("getType");
                var type = getType.invoke(slot);
                if ("legs/belt".equals(getType.getReturnType().getMethod("getId").invoke(type))) return slot;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot locate the Trinkets belt", error);
            }
        }
        return null;
    }

    public static ItemStack equipped(Player player) {
        var slot = trinket(player);
        return slot != null ? slot.getItem() : BELT.equipped(player);
    }

    private static void exchange(ServerPlayer player) {
        var slot = trinket(player);
        if (slot == null) {
            BELT.exchange(player);
            return;
        }
        var held = player.getMainHandItem();
        var existing = slot.getItem();
        if (!held.isEmpty() && !slot.mayPlace(held) || !existing.isEmpty() && !slot.mayPickup(player))
            throw new IllegalStateException("Trinkets refused the chisel exchange");
        slot.set(held);
        player.setItemInHand(InteractionHand.MAIN_HAND, existing);
    }

    public static void move(ServerPlayer player, boolean belt) {
        if (!player.getInventory().getItem(12).isEmpty()) throw new IllegalStateException("Occupied chisel destination");
        var held = player.getMainHandItem();
        if (belt) {
            if (!equipped(player).isEmpty()) throw new IllegalStateException("Occupied chisel belt");
            exchange(player);
            // A second empty chisel must not steal the equipped chisel's key press or its source lock.
            player.getInventory().setItem(12, new ItemStack(held.getItem()));
        } else {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.getInventory().setItem(12, held);
        }
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean ready(Player player, boolean belt, Item tool, Item bricks) {
        var inventory = player.getInventory().getItem(12);
        if (!player.getMainHandItem().isEmpty() || !inventory.is(tool)) return false;
        var source = belt ? equipped(player) : inventory;
        if (!source.is(tool) || (belt && !contents(inventory).isEmpty())) return false;
        var saved = contents(source);
        return saved.is(bricks) && saved.getCount() == 13;
    }

    public static void restore(ServerPlayer player, boolean belt, Item tool, Item bricks) {
        if (!ready(player, belt, tool, bricks)) throw new IllegalStateException("Chisel input changed on close");
        if (belt) exchange(player);
        else player.setItemInHand(InteractionHand.MAIN_HAND, player.getInventory().getItem(12));
        player.getInventory().setItem(12, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
    }

    public static void open() {
        try {
            var key = (KeyMapping) Class.forName(ROOT + "RechiseledClient").getField("OPEN_CHISEL_KEY").get(null);
            KeyMapping.click(HostedInput.key(key));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot activate the Rechiseled open key", error);
        }
    }

    public static boolean source(AbstractContainerMenu menu, boolean belt) {
        try {
            var location = menu.getClass().getField("location").get(menu);
            var type = location.getClass();
            var kind = (Enum<?>) type.getMethod("type").invoke(location);
            int index = (int) type.getMethod("index").invoke(location);
            if (!belt) return kind.name().equals("INVENTORY") && index == 12;
            var group = type.getMethod("slot").invoke(location);
            return index == BELT.index() && (kind.name().equals("CURIOS") && BELT.group().equals(group)
                    || kind.name().equals("TRINKETS") && "legs/belt".equals(group));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Rechiseled source", error);
        }
    }

    public static String search() {
        try {
            var field = Class.forName(ROOT + "screen.BaseChiselingContainerScreen")
                    .getDeclaredField("searchText");
            field.setAccessible(true);
            return (String) field.get(null);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Rechiseled search", error);
        }
    }

    public static void clear(Screen screen, String query, boolean classic) {
        CreativeInput.tap(screen, InputConstants.KEY_END, classic);
        for (int i = 0; i < query.length(); i++) CreativeInput.tap(screen, InputConstants.KEY_BACKSPACE, classic);
    }
}
