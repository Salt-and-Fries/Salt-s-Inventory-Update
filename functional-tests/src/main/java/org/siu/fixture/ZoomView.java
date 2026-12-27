package org.siu.fixture;

import static org.siu.fixture.KeyBindings.hold;
import static org.siu.fixture.KeyBindings.press;

import java.util.Arrays;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Observe the publisher's rendered FOV against the same visible marker on both clients. */
public final class ZoomView {
    private final KeyBindings ui;
    private final Minecraft mc = Minecraft.getInstance();
    private BlockPos marker;
    private float pitch, yaw;
    private double magnified;
    private int selected;

    public ZoomView(KeyBindings ui) {
        this.ui = ui;
    }

    public void run(Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done, BooleanSupplier inventory) {
        var steps = ui.steps();
        var zoom = mapping("zoom");
        var settings = mapping("open_options");
        steps.add("zoom-marker", () -> {
            pitch = mc.player.getXRot();
            yaw = mc.player.getYRot();
            selected = selectedSlot();
            marker = mc.player.blockPosition().offset(0, 1, 12);
            server.accept(player -> {
                if (!player.level().getBlockState(marker).is(Blocks.AIR))
                    throw new IllegalStateException("No clear zoom marker location");
                player.level().setBlockAndUpdate(marker, Blocks.GOLD_BLOCK.defaultBlockState());
            });
        }, () -> done.getAsBoolean() && mc.level.getBlockState(marker).is(Blocks.GOLD_BLOCK),
                () -> HostedInput.aim(mc, Vec3.atCenterOf(marker)), 6);
        ui.frame("zoom-normal", () -> {}, this::normal);
        steps.add("zoom-in", () -> hold(zoom, true), () -> inWorld() && zoom.isDown() && factor() > 1.1,
                () -> {
                    magnified = factor();
                    ui.capture().accept("zoom-in");
                }, 18);
        ui.frame("zoom-wheel", () -> HostedInput.wheel(mc, ui.version()),
                () -> inWorld() && zoom.isDown() && factor() < magnified - 0.01 && factor() > 1.01);
        ui.frame("zoom-release", () -> hold(zoom, false), this::normal);
        steps.add("zoom-again", () -> hold(zoom, true), () -> inWorld() && zoom.isDown() && factor() > 1.1,
                () -> {}, 8);
        ui.frame("zoom-inventory", () -> press(mc.options.keyInventory),
                () -> inventory.getAsBoolean() && normalFactor());
        steps.add("zoom-interrupt", () -> hold(zoom, false),
                () -> !zoom.isDown() && inventory.getAsBoolean() && normalFactor(), () -> ui.screen().onClose(), 5);
        steps.add("zoom-restore", () -> {
            mc.player.setXRot(pitch);
            mc.player.setYRot(yaw);
            server.accept(player -> player.level().setBlockAndUpdate(marker, Blocks.AIR.defaultBlockState()));
        }, () -> done.getAsBoolean() && mc.level.getBlockState(marker).isAir() && normal(), () -> {}, 6);
        ui.frame("zoom-general", () -> press(settings), () -> selected("general"));
        ui.frame("zoom-advanced", () -> ui.click(ui.button(tab("advanced"))), () -> selected("advanced"));
        ui.frame("zoom-controls", () -> ui.click(ui.button(tab("controls"))), () -> selected("controls"));
        steps.add("zoom-close", () -> ui.screen().onClose(), this::normal, () -> {}, 6);
    }

    private KeyMapping mapping(String action) {
        return Arrays.stream(mc.options.keyMappings)
                .filter(k -> k.getName().equals("justzoom.keybinds.keybind." + action))
                .findFirst().orElseThrow();
    }

    private boolean inWorld() {
        return ui.screen() == null && selectedSlot() == selected;
    }

    private boolean normal() { return inWorld() && normalFactor(); }
    private boolean normalFactor() { return Math.abs(factor() - 1.0) < 0.001; }

    private int selectedSlot() {
        try {
            var inv = mc.player.getInventory();
            return CreativeInput.classic(ui.version()) ? inv.getClass().getField("selected").getInt(inv)
                    : (int) inv.getClass().getMethod("getSelectedSlot").invoke(inv);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot inspect hotbar", e); }
    }

    private static double factor() {
        try {
            // ZoomHandler.updateRenderedFov caches the ratio reported by the actual renderer.
            var field = Class.forName("de.keksuccino.justzoom.ZoomHandler").getDeclaredField("cachedEffectiveMagnification");
            field.setAccessible(true);
            return field.getDouble(null);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot inspect magnification", e); }
    }

    private boolean selected(String tab) {
        var screen = ui.screen();
        return screen != null && screen.getClass().getName().equals("de.keksuccino.justzoom.OptionsScreen")
                && ui.button(tab(tab)) instanceof TabButton button && button.isSelected();
    }

    private static String tab(String key) {
        return Component.translatable("justzoom.options.tab." + key).getString();
    }
}
