package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Follow the publisher's own canvas and popup controls with the same input on both clients. */
public final class PneumaticWork {
    public static final String ARMOR = "pnc-helmet-options";
    public static final String HELMET = "pneumaticcraft:pneumatic_helmet";
    public static final String ARMOR_SCREEN = "me.desht.pneumaticcraft.client.gui.pneumatic_armor.ArmorMainScreen";
    public static final String PROGRAMMER = "pnc-native-programmer";
    public static final String EDIT = "pnc-native-edit";
    public static final String MARKET = "pnc-native-amadron";
    public static final String PUZZLE = "pnc-puzzle";
    public static final String BOARD = PUZZLE + "-board";
    public static final String RETURN = PUZZLE + "-return";
    public static final String PROGRAM = "pneumaticcraft:network_api";

    private PneumaticWork() {}

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, String label, String version,
                               Function<String, Item> item) {
        if (PROGRAMMER.equals(label)) {
            player.getInventory().setItem(9, new ItemStack(item.apply(PROGRAM)));
            player.inventoryMenu.broadcastFullState();
        }
        if (!PUZZLE.equals(label)) return;
        try {
            Object station = level.getBlockEntity(pos);
            boolean forge = version.equals("1.20.1");
            var type = Class.forName(forge ? "net.minecraftforge.items.IItemHandler" : "net.neoforged.neoforge.items.IItemHandler");
            var handler = station.getClass().getMethod(forge ? "getPrimaryInventory" : "getItemHandler").invoke(station);
            String[] cells = {"pneumaticcraft:diagnostic_subroutine", "pneumaticcraft:network_io_port",
                    "pneumaticcraft:network_registry"};
            for (int i = 0; i < cells.length; i++) {
                var remainder = type.getMethod("insertItem", int.class, ItemStack.class, boolean.class)
                        .invoke(handler, i, new ItemStack(item.apply(cells[i])), false);
                if (!((ItemStack) remainder).isEmpty()) throw new IllegalStateException("Rejected puzzle piece " + cells[i]);
            }
            var issue = station.getClass().getMethod("checkForNetworkValidity").invoke(station);
            if (!issue.toString().equals("NONE")) throw new IllegalStateException("Unplayable station " + issue);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare practice board", failure);
        }
    }

    public static void charge(ItemStack tablet) {
        try {
            var type = Class.forName("me.desht.pneumaticcraft.common.capabilities.AirHandlerItemStack");
            var handler = type.getConstructor(ItemStack.class).newInstance(tablet);
            type.getMethod("addAir", int.class).invoke(handler, 1000);
            if ((float) type.getMethod("getPressure").invoke(handler) <= 0)
                throw new IllegalStateException("Amadron Tablet has no pressure");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot charge Amadron Tablet", failure);
        }
    }

    public static void equip(ServerPlayer player, Item helmet) {
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(helmet));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean wearing(net.minecraft.world.entity.player.Player player, Item helmet) {
        return player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(helmet);
    }

    public static void openHelmet() {
        try {
            var handler = Class.forName("me.desht.pneumaticcraft.client.KeyHandler");
            var key = handler.getField("keybindOpenOptions").get(handler.getMethod("getInstance").invoke(null));
            HostedInput.press((net.minecraft.client.KeyMapping) key);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot press pneumatic armor options key", failure);
        }
    }

    public static boolean playing(Object station, boolean expected) {
        try {
            Object game = station.getClass().getMethod("getSimulationController").invoke(station);
            if (!expected) return game == null;
            return game != null && Boolean.TRUE.equals(game.getClass().getMethod("isJustTesting").invoke(game))
                    && Boolean.FALSE.equals(game.getClass().getMethod("isSimulationDone").invoke(game));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect practice board", failure);
        }
    }

    public interface Sequence {
        void add(String name, Runnable start, BooleanSupplier ready, int ticks, Runnable finish);
    }

    public interface Pointer {
        void move(int x, int y, boolean click);
    }

    /** Both menus calculate their top left from the GUI scale. The tab button
     * moves again while opening. Read the publisher's final pointer bounds. */
    private static int[] position(Object screen, boolean offers, int dx, int dy) {
        try {
            Object origin = offers ? tab(screen).getClass().getMethod("getBounds").invoke(tab(screen)) : screen;
            int left = (Integer) ObserverNames.method(origin.getClass(), offers ? "getX" : "getGuiLeft").invoke(origin);
            int top = (Integer) ObserverNames.method(origin.getClass(), offers ? "getY" : "getGuiTop").invoke(origin);
            return new int[]{left + dx, top + dy};
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect native control", failure);
        }
    }

    private static Object tab(Object screen) throws ReflectiveOperationException {
        var field = screen.getClass().getDeclaredField("customTradesTab");
        field.setAccessible(true);
        return field.get(screen);
    }

    private static boolean expanded(Object screen) {
        try {
            var tab = tab(screen);
            return (boolean) tab.getClass().getMethod("isStatOpen").invoke(tab)
                    && (boolean) tab.getClass().getMethod("isDoneExpanding").invoke(tab);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect offers tab", failure);
        }
    }

    private static void slot(AbstractContainerScreen<?> screen, int index, String version) {
        var slot = screen.getMenu().getSlot(index);
        var p = position(screen, false, slot.x + 8, slot.y + 8);
        HostedInput.shiftClick(screen, version, p[0], p[1]);
    }

    public static void controls(String name, String version, Sequence steps,
            Supplier<AbstractContainerScreen<?>> current, Pointer pointer, Consumer<String> capture) {
        if (PROGRAMMER.equals(name)) {
            steps.add(name + "-loaded", () -> slot(current.get(), 1, version),
                    () -> current.get().getMenu().getSlot(0).hasItem(), 8, () -> capture.accept(name + "-loaded"));
            steps.add(name + "-unload", () -> slot(current.get(), 0, version),
                    () -> !current.get().getMenu().getSlot(0).hasItem(), 8, () -> {});
        } else if (EDIT.equals(name)) {
            var owner = new AbstractContainerScreen<?>[1];
            steps.add(name + "-import", () -> {
                owner[0] = current.get();
                var p = position(owner[0], false, -14, 10);
                pointer.move(p[0], p[1], true);
            }, () -> current.get().getClass().getSimpleName().equals("InventorySearcherScreen"),
                    7, () -> capture.accept(name + "-import"));
            steps.add(name + "-return", () -> current.get().onClose(), () -> current.get() == owner[0],
                    7, () -> capture.accept(name + "-return"));
        } else if (MARKET.equals(name)) {
            steps.add(name + "-hover", () -> {
                var p = position(current.get(), true, 8, 8);
                pointer.move(p[0], p[1], false);
            }, () -> true, 6, () -> {});
            steps.add(name + "-offers", () -> {
                var p = position(current.get(), true, 8, 8);
                pointer.move(p[0], p[1], true);
            }, () -> expanded(current.get()), 9, () -> capture.accept(name + "-offers"));
            steps.add(name + "-button", () -> {
                var p = position(current.get(), true, 26, 36);
                pointer.move(p[0], p[1], false);
            }, () -> true, 6, () -> {});
            steps.add(name + "-trade", () -> {
                var p = position(current.get(), true, 26, 36);
                pointer.move(p[0], p[1], true);
            }, () -> current.get().getClass().getSimpleName().equals("AmadronAddTradeScreen"),
                    12, () -> capture.accept(name + "-trade"));
            // The trade screen handles Escape itself and reopens the tablet via its server button.
            steps.add(name + "-return", () -> {
                try {
                    current.get().getClass().getMethod("keyPressed", int.class, int.class, int.class)
                            .invoke(current.get(), 256, 0, 0);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot leave the trade editor", failure);
                }
            }, () -> current.get().getClass().getSimpleName().equals("AmadronScreen"),
                    9, () -> capture.accept(name + "-return"));
        }
    }
}
