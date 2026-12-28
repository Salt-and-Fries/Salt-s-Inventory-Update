package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;

/** Pick up both items in Creative, then tune the brush and paint in survival. */
public record GlassBrush(String version, Supplier<Screen> current) {
    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Consumer<String> capture, Consumer<String> world) {
        var mc = Minecraft.getInstance();
        var panel = new CatalogItems.Placement("panel", "glassential:colorable_glass");
        panel.place(steps, () -> current.get() == null);
        steps.add("brush-held", () -> KeyBindings.press(mc.options.keyHotbarSlots[1]),
                () -> BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString()
                        .equals("glassential:glass_painter"), () -> {}, 7);
        Runnable open = () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        steps.add("brush-tuning", open, this::shown, () -> capture.accept("brush-tuning"), 9);
        steps.add("brush-changed", () -> {
            // Picker starts at (10,25) and spans 180 units. Hue halfway down the track is cyan.
            int x = origin("leftPos"), y = origin("topPos");
            HostedInput.drag(current.get(), version, x + 210, y + 34, x + 210, y + 115);
            HostedInput.drag(current.get(), version, x + 50, y + 64, x + 190, y + 25);
        }, this::cyan, () -> capture.accept("brush-changed"), 8);
        steps.add("brush-save", () -> {
            var label = Component.translatable("gui.glassential.apply").getString();
            var apply = BuildingSettings.widgets(current.get()).stream()
                    .filter(w -> w.active && w.visible && w.getMessage().getString().equals(label))
                    .findFirst().orElseThrow(() -> new IllegalStateException("Missing " + label));
            HostedInput.click(current.get(), version, apply.getX() + 4, apply.getY() + 4);
        }, () -> current.get() == null, () -> {}, 14);
        steps.add("brush-restored", open, this::cyan, () -> capture.accept("brush-restored"), 9);
        steps.add("brush-escape", () -> {
            HostedInput.click(current.get(), version, origin("leftPos") + 210, origin("topPos") + 85);
            if (cyan()) throw new IllegalStateException("Second hue did not change");
            escape();
        }, () -> current.get() == null, () -> {}, 9);
        steps.add("brush-cancelled", open, this::cyan, () -> capture.accept("brush-cancelled"), 8);
        steps.add("brush-close", this::escape, () -> current.get() == null, () -> {}, 6);
        steps.add("brush-painted", panel::use, () -> current.get() == null && painted(mc.level, panel),
                () -> world.accept("brush-painted"), 12);
        steps.add("brush-server", () -> server.accept(player -> {
            if (!painted(player.level(), panel) || player.containerMenu != player.inventoryMenu
                    || !player.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("Server did not retain cyan glass with a free cursor");
        }), done, () -> {}, 6);
    }

    private boolean shown() {
        return current.get() != null && current.get().getClass().getSimpleName().equals("GlassPainterScreen");
    }

    private void escape() {
        CreativeInput.tap(current.get(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    private int origin(String field) {
        return (int) WorkshopFixture.member(current.get(), field);
    }

    private boolean cyan() {
        return shown() && (float) WorkshopFixture.member(current.get(), "hue") == 0.5f
                && (float) WorkshopFixture.member(current.get(), "saturation") == 1f
                && (float) WorkshopFixture.member(current.get(), "brightness") == 1f;
    }

    private static boolean painted(Level level, CatalogItems.Placement panel) {
        var glass = level.getBlockEntity(panel.pos);
        return glass != null && ((int) WorkshopFixture.read(glass, "getColor") & 0xffffff) == 0x00ffff;
    }
}
