package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Read the query owned by the publisher's widget on both the original and detached screens. */
public final class RechiseledFixture {
    public static final String QUERY = "stone bricks";

    private static final String ROOT = "com.supermartijn642.rechiseled.";
    public static final CurioGear BELT = new CurioGear("belt", 0);

    private RechiseledFixture() {}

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
    }

    private static ItemStack contents(ItemStack stack) {
        try {
            return (ItemStack) Class.forName(ROOT + "ChiselItem").getMethod("getStoredStack", ItemStack.class)
                    .invoke(null, stack);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect stored chisel input", error);
        }
    }

    public static void move(ServerPlayer player, boolean belt) {
        if (!player.getInventory().getItem(12).isEmpty()) throw new IllegalStateException("Occupied chisel destination");
        var held = player.getMainHandItem();
        if (belt) {
            if (!BELT.equipped(player).isEmpty()) throw new IllegalStateException("Occupied chisel belt");
            BELT.exchange(player);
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
        var source = belt ? BELT.equipped(player) : inventory;
        if (!source.is(tool) || (belt && !contents(inventory).isEmpty())) return false;
        var saved = contents(source);
        return saved.is(bricks) && saved.getCount() == 13;
    }

    public static void restore(ServerPlayer player, boolean belt, Item tool, Item bricks) {
        if (!ready(player, belt, tool, bricks)) throw new IllegalStateException("Chisel input changed on close");
        if (belt) BELT.exchange(player);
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
            return belt ? kind.name().equals("CURIOS") && index == BELT.index()
                    && BELT.group().equals(type.getMethod("slot").invoke(location))
                    : kind.name().equals("INVENTORY") && index == 12;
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
