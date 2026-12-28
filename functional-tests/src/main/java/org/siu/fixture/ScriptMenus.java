package org.siu.fixture;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Use the same player methods available to a script. Only the publisher creates menus and sends packets. */
public abstract class ScriptMenus {
    private final Minecraft client = Minecraft.getInstance();
    private final String prefix;
    private final String version;
    private final String id;
    private final boolean direct;
    private SimpleContainer stock;
    private volatile int clicks;
    private volatile int closes;

    protected ScriptMenus(String version, String scenario) {
        boolean groovy = scenario.equals("groovymenus");
        direct = scenario.equals("scriptcells");
        this.version = version;
        id = groovy ? "kubegroovy" : "kubejs";
        prefix = groovy ? "kgy$" : "kjs$";
    }

    protected abstract AbstractContainerMenu storage();
    protected abstract void hover(int index);
    protected abstract void move(int index);
    protected abstract void closeStorage();
    protected abstract void capture(String label);

    private void open(ServerPlayer player, boolean selector) {
        try {
            String method = prefix + (selector ? "openChestGUI" : "openInventoryGUI");
            var action = Arrays.stream(player.getClass().getMethods())
                    .filter(m -> m.getName().equals(method) && m.getParameterCount() == (selector ? 3 : 2))
                    .findFirst().orElseThrow();
            if (selector) {
                player.getInventory().setItem(9, new ItemStack(Items.APPLE, 3));
                player.inventoryMenu.broadcastFullState();
                action.invoke(player, Component.literal("Select a sample"), 1, (Consumer<Object>) this::buttons);
            } else {
                action.invoke(player, stock, Component.literal("Sample storage"));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to open " + id + " menu", failure);
        }
    }

    private void buttons(Object data) {
        try {
            var type = data.getClass();
            type.getField("closed").set(data, (Runnable) () -> closes++);
            var button = Arrays.stream(type.getMethods()).filter(m -> m.getName().equals("button")
                    && m.getParameterCount() == 5).findFirst().orElseThrow();
            var callback = button.getParameterTypes()[4];
            // The lower button occupies what looks like a player cell. The real
            // apples should be inaccessible until the publisher restores them.
            for (int row : new int[]{0, 1}) {
                int x = row == 0 ? 4 : 0;
                var icon = new ItemStack(row == 0 ? Items.EMERALD : Items.GOLD_INGOT);
                var action = Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[]{callback},
                        (proxy, method, args) -> {
                            if (!method.getName().equals("onClick") || clicks != row)
                                throw new IllegalStateException("Unexpected script button " + method);
                            clicks++;
                            return null;
                        });
                if (direct) {
                    var slot = type.getMethod("getSlot", int.class, int.class).invoke(data, x, row);
                    slot.getClass().getMethod("setItem", ItemStack.class).invoke(slot, icon);
                    slot.getClass().getMethod("setLeftClicked", callback).invoke(slot, action);
                } else {
                    button.invoke(data, x, row, icon, Component.literal(row == 0 ? "First sample" : "Second sample"), action);
                }
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot populate scripted selector", failure);
        }
    }

    private boolean restored() {
        var player = client.player;
        var apples = player.getInventory().getItem(9);
        return player.containerMenu == player.inventoryMenu && apples.is(Items.APPLE)
                && apples.getCount() == 3 && player.inventoryMenu.getCarried().isEmpty();
    }

    public final void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done) {
        steps.add("script-buttons", () -> server.accept(p -> open(p, true)), () -> done.getAsBoolean()
                && closes == 0 && client.player.containerMenu != client.player.inventoryMenu && client.player.containerMenu.slots.size() == 45
                && client.player.containerMenu.getSlot(4).getItem().is(Items.EMERALD)
                && client.player.containerMenu.getSlot(9).getItem().is(Items.GOLD_INGOT)
                && (direct || ("First sample".equals(client.player.containerMenu.getSlot(4).getItem().getHoverName().getString())
                        && "Second sample".equals(client.player.containerMenu.getSlot(9).getItem().getHoverName().getString()))),
                () -> capture("script-buttons"), 10);
        for (int row : new int[]{0, 1}) {
            steps.add("script-choose-" + row, () -> {
                var view = (AbstractContainerScreen<?>) mcScreen();
                var slot = view.getMenu().getSlot(row == 0 ? 4 : 9);
                HostedInput.click(view, version, left(view) + slot.x + 8, top(view) + slot.y + 8);
            }, () -> clicks == row + 1 && client.player.containerMenu.getCarried().isEmpty(),
                    () -> capture("script-choose-" + row), 10);
        }
        steps.add("script-close", () -> mcScreen().onClose(), () -> mcScreen() == null && restored(), () -> {}, 8);
        steps.add("script-stock", () -> server.accept(p -> {
            var apples = p.getInventory().getItem(9);
            if (clicks != 2 || closes != 1 || !apples.is(Items.APPLE) || apples.getCount() != 3
                    || p.containerMenu != p.inventoryMenu || p.getInventory().countItem(Items.GOLD_INGOT) != 0)
                throw new IllegalStateException("Selector did not restore the server inventory, clicks=" + clicks
                        + " closes=" + closes + " slot9=" + apples + " gold=" + p.getInventory().countItem(Items.GOLD_INGOT));
            stock = new SimpleContainer(27);
            stock.setItem(26, new ItemStack(Items.DIAMOND, 7));
            open(p, false);
        }), () -> done.getAsBoolean() && available(26), () -> capture("script-stock"), 10);
        steps.add("script-tip", () -> hover(26), () -> available(26), () -> capture("script-tip"), 12);
        steps.add("script-transfer", () -> move(26), () -> storage() != null && !storage().getSlot(26).hasItem()
                && client.player.getInventory().countItem(Items.DIAMOND) == 7, () -> capture("script-transfer"), 8);
        steps.add("script-store", () -> server.accept(p -> {
            if (!stock.isEmpty() || p.getInventory().countItem(Items.DIAMOND) != 7)
                throw new IllegalStateException("Server did not transfer the stack");
        }), done, () -> {}, 4);
        steps.add("script-exit", this::closeStorage, () -> mcScreen() == null && restored(), () -> {}, 8);
        steps.add("script-reopen", () -> server.accept(p -> {
            if (p.containerMenu != p.inventoryMenu) throw new IllegalStateException("Stale script menu");
            stock.setItem(0, new ItemStack(Items.DIAMOND));
            open(p, false);
        }), () -> done.getAsBoolean() && available(0) && !storage().getSlot(26).hasItem(),
                () -> capture("script-reopen"), 9);
        steps.add("script-done", this::closeStorage, () -> mcScreen() == null && restored(), () -> {}, 7);
    }

    protected abstract net.minecraft.client.gui.screens.Screen mcScreen();

    private boolean available(int index) {
        var menu = storage();
        return menu != null && menu.slots.size() == 63
                && (id + ":menu").equals(String.valueOf(net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(menu.getType())))
                && menu.getSlot(index).getItem().is(Items.DIAMOND);
    }

    private static int left(AbstractContainerScreen<?> screen) { return position(screen, "leftPos"); }
    private static int top(AbstractContainerScreen<?> screen) { return position(screen, "topPos"); }
    private static int position(AbstractContainerScreen<?> screen, String name) {
        try {
            var field = AbstractContainerScreen.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.getInt(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing native inventory position", failure);
        }
    }
}
