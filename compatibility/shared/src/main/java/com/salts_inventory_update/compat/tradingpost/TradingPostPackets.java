package com.salts_inventory_update.compat.tradingpost;

import com.salts_inventory_update.compat.client.MenuUpdates;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Routes publisher-decoded merchant updates to their detached Trading Post screens. */
public final class TradingPostPackets {
    private static final MenuUpdates<AbstractContainerScreen<?>, Delivery> UPDATES =
        new MenuUpdates<>(MenuUpdates.Mode.ORDERED, TradingPostPackets::apply);
    private static boolean applying;

    @FunctionalInterface
    private interface Delivery {
        void invoke(Minecraft client, Player player) throws ReflectiveOperationException;
    }

    private TradingPostPackets() { }

    static void tick(Minecraft client) {
        UPDATES.tick(client.player, System.nanoTime());
    }

    static void open(AbstractContainerScreen<?> screen) {
        UPDATES.open(Minecraft.getInstance().player, screen.getMenu().containerId, screen, System.nanoTime());
    }

    static void close(AbstractContainerMenu menu) {
        UPDATES.close(menu.containerId, screen -> screen.getMenu() == menu);
    }

    public static boolean applying() { return applying; }

    /** Puzzles Lib 2 and 3 pass the decoded packet as a handler argument. */
    public static boolean receive(Object handler, Object packet) {
        if (applying) return false;
        return route(packet, (client, player) -> {
            var method = handler.getClass().getDeclaredMethod("handle", packet.getClass(), Player.class, Object.class);
            method.setAccessible(true);
            method.invoke(handler, packet, player, client);
        });
    }

    /** Puzzles Lib 4 captures its packet in the listener and passes a connection-specific context. */
    public static boolean receiveV4(Object handler, Object context) {
        if (applying) return false;
        try {
            var outer = handler.getClass().getDeclaredField("this$0");
            outer.setAccessible(true);
            return route(outer.get(handler), (client, player) -> {
                var method = handler.getClass().getDeclaredMethod("accept", Object.class);
                method.setAccessible(true);
                method.invoke(handler, context);
            });
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Trading Post listener owner", failure);
        }
    }

    private static boolean route(Object packet, Delivery delivery) {
        var client = Minecraft.getInstance();
        if (client.player == null) return false;
        try {
            var field = packet.getClass().getDeclaredField("containerId");
            field.setAccessible(true);
            int id = field.getInt(packet);
            if (TradingPostWindows.currentScreen(client) instanceof AbstractContainerScreen<?> screen
                    && screen.getMenu().containerId == id
                    && screen.getClass().getName().endsWith(".TradingPostScreen")) return false;
            return UPDATES.receive(client.player, id, delivery, System.nanoTime());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Trading Post native update", failure);
        }
    }

    private static void apply(AbstractContainerScreen<?> screen, Delivery delivery) {
        var client = Minecraft.getInstance();
        var player = client.player;
        var previousScreen = TradingPostWindows.currentScreen(client);
        var previousMenu = player.containerMenu;
        applying = true;
        try {
            TradingPostWindows.temporaryScreen(client, screen);
            player.containerMenu = screen.getMenu();
            delivery.invoke(client, player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Trading Post update handler", failure);
        } finally {
            applying = false;
            if (player.containerMenu == screen.getMenu()) player.containerMenu = previousMenu;
            if (TradingPostWindows.currentScreen(client) == screen) {
                TradingPostWindows.temporaryScreen(client, previousScreen);
            }
        }
    }
}
