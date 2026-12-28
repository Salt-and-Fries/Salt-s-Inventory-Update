package org.siu.fixture;

import static org.siu.fixture.WorkshopFixture.read;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Use a real device. Forge saves on close, PolyLib sends the change with each button. */
public final class ShrinkDevice {
    public static final String ITEM = "shrink:shrinking_device";
    private final String version;
    private final Supplier<Screen> current;
    private final boolean legacy;
    private final boolean localOnly;
    private double initial;
    private int x, y;

    public ShrinkDevice(String version, Supplier<Screen> current, boolean desktop) {
        this.version = version;
        this.current = current;
        legacy = version.equals("1.20.1");
        // Assert the stock 1.21.11 loss explicitly. The desktop always requires the saved value.
        localOnly = !desktop && version.equals("1.21.11");
    }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Supplier<Item> device, Consumer<String> capture, BiConsumer<Integer, Integer> pointer) {
        var mc = Minecraft.getInstance();
        steps.add("scale-equip", () -> server.accept(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(device.get()));
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(device.get()), () -> {}, 8);
        Runnable use = () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        steps.add("scale-device", use, this::shown, () -> {
            initial = displayed();
            capture.accept("scale-device");
        }, 12);
        arrow(steps, true, pointer, capture);
        steps.add("scale-close", this::escape, this::free, () -> {}, 8);
        steps.add("scale-server", () -> server.accept(p -> verify(p, localOnly ? initial : initial + .1)), done, () -> {}, 6);
        steps.add("scale-reopen", use, () -> changed(localOnly ? 0 : .1), () -> capture.accept("scale-reopen"), 12);
        arrow(steps, false, pointer, capture);
        steps.add("scale-done", this::escape, this::free, () -> {}, 8);
        steps.add("scale-restored", () -> server.accept(p -> verify(p, initial)), done, () -> {}, 6);
    }

    private boolean shown() {
        var player = Minecraft.getInstance().player;
        if (!(current.get() instanceof AbstractContainerScreen<?> screen) || player.containerMenu != screen.getMenu())
            return false;
        var menu = screen.getMenu();
        return menu.getClass().getName().equals("net.gigabit101.shrink." + (legacy ? "ShrinkContainer" : "ShrinkingDeviceContainer"))
                && menu.slots.size() == 36 && menu.slots.stream().allMatch(slot -> slot.container == player.getInventory());
    }

    private double displayed() {
        Object owner = legacy ? current.get() : read(read(current.get(), "getModularGui"), "getProvider");
        return ((Number) WorkshopFixture.member(owner, legacy ? "scale" : "SCALE")).doubleValue();
    }

    private boolean changed(double delta) {
        return shown() && Math.abs(displayed() - initial - delta) < 1e-5;
    }

    private void arrow(HostedSteps steps, boolean increase, BiConsumer<Integer, Integer> pointer, Consumer<String> capture) {
        String label = increase ? "scale-increase" : "scale-reset";
        // PolyLib routes clicks through the element under the pointer on the previous frame.
        steps.add(label + "-hover", () -> {
            locate(increase);
            pointer.accept(x, y);
        }, this::shown, () -> {}, 6);
        steps.add(label, () -> HostedInput.click(current.get(), version, x, y),
                () -> changed(increase ? .1 : localOnly ? -.1 : 0), () -> capture.accept(label), 10);
    }

    private void locate(boolean increase) {
        var screen = current.get();
        if (legacy) {
            var control = BuildingSettings.widgets(screen).stream()
                    .filter(w -> w.getMessage().getString().equals(increase ? "^" : "v")).findFirst().orElseThrow();
            x = control.getX() + 8;
            y = control.getY() + 8;
        } else {
            var root = read(read(screen, "getModularGui"), "getRoot");
            var buttons = ((List<?>) read(root, "getChildren")).stream()
                    .filter(w -> w.getClass().getSimpleName().equals("GuiButton"))
                    .sorted(Comparator.comparingInt(w -> center(w, "yCenter"))).toList();
            if (buttons.size() != 2) throw new IllegalStateException("Scale arrows found " + buttons.size());
            Object control = buttons.get(increase ? 0 : 1);
            x = center(control, "xCenter");
            y = center(control, "yCenter");
        }
    }

    private static int center(Object control, String method) {
        return ((Number) read(control, method)).intValue();
    }

    private void escape() {
        CreativeInput.tap(current.get(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    private boolean free() {
        var p = Minecraft.getInstance().player;
        return current.get() == null && p.containerMenu == p.inventoryMenu && p.inventoryMenu.getCarried().isEmpty();
    }

    private void verify(ServerPlayer player, double expected) {
        if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty())
            throw new IllegalStateException("Device retained the server menu");
        try {
            var hand = player.getMainHandItem();
            double actual;
            if (legacy) {
                var capability = Class.forName("net.gigabit101.shrink.api.ShrinkAPI").getField("SHRINK_CAPABILITY").get(null);
                var optional = player.getClass().getMethod("getCapability", capability.getClass()).invoke(player, capability);
                var value = (java.util.Optional<?>) read(optional, "resolve");
                actual = ((Number) Class.forName("net.gigabit101.shrink.api.IShrinkProvider")
                        .getMethod("scale").invoke(value.orElseThrow())).doubleValue();
            } else {
                actual = (double) hand.getItem().getClass().getMethod("getScale", ItemStack.class).invoke(hand.getItem(), hand);
            }
            if (!(Math.abs(actual - expected) < 1e-5))
                throw new IllegalStateException("Server scale " + actual + ", expected " + expected);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read server scale", failure);
        }
    }
}
