package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Cosmetic Armor Reworked 1.20.1 Forge and 1.21.1 NeoForge share the same two native widgets. */
abstract class CosmeticArmorButton implements DesktopBuiltinAttachment {
    private static final String ROOT = "lain.mods.cos.impl.";
    private static final int OPEN = 10, TOGGLE = 5;

    private record Option(Supplier<?> hidden, Supplier<?> x, Supplier<?> y) {
        static Option read(Class<?> config, String prefix) throws ReflectiveOperationException {
            return new Option((Supplier<?>) config.getField(prefix + "_Hidden").get(null),
                (Supplier<?>) config.getField(prefix + "_Left").get(null),
                (Supplier<?>) config.getField(prefix + "_Top").get(null));
        }
        boolean visible() { return !(boolean) hidden.get(); }
        int left() { return (int) x.get(); }
        int top() { return (int) y.get(); }
    }

    record Bindings(Option survival, Option creative, Option toggle, Constructor<? extends Button> openButton,
                    Constructor<? extends Button> toggleButton, Method open, Field disabled, Field state) {
        static Bindings bind() {
            try {
                Class<?> config = Class.forName(ROOT + "ModConfigs");
                var button = Class.forName(ROOT + "client.gui.GuiCosArmorButton").asSubclass(Button.class);
                var toggle = Class.forName(ROOT + "client.gui.GuiCosArmorToggleButton").asSubclass(Button.class);
                return new Bindings(Option.read(config, "CosArmorGuiButton"), Option.read(config, "CosArmorCreativeGuiButton"),
                    Option.read(config, "CosArmorToggleButton"),
                    button.getConstructor(int.class, int.class, int.class, int.class, Component.class, Button.OnPress.class, BiConsumer.class),
                    toggle.getConstructor(int.class, int.class, int.class, int.class, Component.class, int.class, Button.OnPress.class),
                    CharacterLaunchers.callback(Class.forName(ROOT + "client.GuiHandler"), AbstractContainerScreen.class, Button.class),
                    Class.forName(ROOT + "client.PlayerRenderHandler").getField("Disabled"), toggle.getField("state"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported Cosmetic Armor Reworked inventory buttons", failure);
            }
        }

        void open(LocalPlayer player, Button source) {
            try {
                // Use the original cross-loader action. The mod sends its own authenticated
                // open request and chooses the player's cosmetic inventory on the server.
                open.invoke(null, new InventoryScreen(player), source);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot request cosmetic armor", failure);
            }
        }

        void syncToggle(Button source, boolean flip) {
            try {
                boolean value = disabled.getBoolean(null) ^ flip;
                if (flip) disabled.setBoolean(null, value);
                state.setInt(source, value ? 1 : 0);
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException("Cannot update cosmetic armor rendering", failure);
            }
        }
    }

    private final Bindings bindings;
    private final WaystoneBindings waystones;
    private LocalPlayer player;
    private Button open, toggle;
    private Layout layout;

    CosmeticArmorButton(Bindings bindings, WaystoneBindings waystones) {
        this.bindings = bindings;
        this.waystones = waystones;
    }

    private void initialize(LocalPlayer current) {
        try {
            player = current;
            open = bindings.openButton.newInstance(0, 0, OPEN, OPEN, Component.translatable(CosmeticArmorPanel.TITLE),
                (Button.OnPress) button -> { if (!toggleExisting()) bindings.open(current, button); }, null);
            toggle = bindings.toggleButton.newInstance(0, 0, TOGGLE, TOGGLE, Component.empty(), 0,
                (Button.OnPress) button -> bindings.syncToggle(button, true));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create cosmetic armor controls", failure);
        }
    }

    protected boolean toggleExisting() { return false; }

    record Layout(int x, int y, int toggleX, int toggleY) { }

    static Layout placement(int x, int y, int tx, int ty, boolean creative, boolean aether,
                            boolean launcherVisible, boolean toggleVisible, DesktopWindowBounds waystone) {
        // Preserve the original lower-right cluster. Allow either button to move
        // independently if a customized Waystones shortcut divides the remaining strip.
        int shift = aether ? 18 : 0;
        int left = (int) Math.max(39, Math.min(65, (long) x - (creative ? 30 : 0)));
        int top = (int) Math.max(61, Math.min(68, (long) y + (creative ? 29 : 0)));
        int toggleLeft = Math.max(39, Math.min(70, tx));
        int toggleTop = Math.max(61, Math.min(73, ty));
        int bestX = left, bestToggle = toggleLeft, score = Integer.MAX_VALUE;
        for (int i = 39; i <= 65; i++) {
            int distance = Math.abs(i - left);
            if (distance >= score || launcherVisible && overlaps(waystone, i - shift, top, OPEN)) continue;
            for (int j = 39; j <= 70; j++) {
                int cost = distance + Math.abs(j - toggleLeft);
                if (cost >= score || toggleVisible && (overlaps(waystone, j - shift, toggleTop, TOGGLE)
                        || launcherVisible && i < j + TOGGLE && j < i + OPEN)) continue;
                bestX = i;
                bestToggle = j;
                score = cost;
            }
        }
        return new Layout(bestX - shift, top, bestToggle - shift, toggleTop);
    }

    private static boolean overlaps(DesktopWindowBounds r, int x, int y, int size) {
        return r != null && x < r.x() + r.width() && x + size > r.x() && y < r.y() + r.height() && y + size > r.y();
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var current = c.minecraft().player;
        if (current == null || current.isSpectator() || !c.visible()) {
            clear();
            return;
        }
        if (player != current) initialize(current);
        boolean creative = current.isCreative();
        boolean aether = c.builtinSlotBounds(5).map(r -> r.x() - c.contentX() == 59).orElse(false);
        Option launcher = creative ? bindings.creative : bindings.survival;
        open.visible = launcher.visible();
        toggle.visible = !creative && bindings.toggle.visible();
        if (toggle.visible) bindings.syncToggle(toggle, false);
        DesktopWindowBounds warp = null;
        if (waystones != null && waystones.enabledMode() != null) {
            var options = waystones.options(creative);
            warp = WaystoneButton.placement(options.x(), options.y(), creative, aether);
        }
        layout = placement(launcher.left(), launcher.top(), bindings.toggle.left(), bindings.toggle.top(),
            creative, aether, open.visible, toggle.visible, warp);
        position(c);
    }

    private boolean position(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (player == null || player != c.minecraft().player) return false;
        open.setX(c.contentX() + layout.x());
        open.setY(c.contentY() + layout.y());
        toggle.setX(c.contentX() + layout.toggleX());
        toggle.setY(c.contentY() + layout.toggleY());
        return true;
    }

    protected abstract void draw(Button button, DesktopRenderContext<AbstractContainerMenu, Void> c);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (player == null) tick(c);
        if (!position(c)) return;
        // The native inline label extends below Character. Draw the translated
        // label through SIU's foreground tooltip pass instead.
        if (open.visible) c.withClip(open.getX(), open.getY(), OPEN, OPEN, () -> draw(open, c));
        if (toggle.visible) draw(toggle, c);
    }

    protected final Button hit(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        if (!position(c)) return null;
        if (open.visible && open.isMouseOver(x, y)) return open;
        return toggle.visible && toggle.isMouseOver(x, y) ? toggle : null;
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return hit(c, x, y) != null;
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        Button button = hit(c, x, y);
        if (button == null) return false;
        c.tooltip(button == open ? open.getMessage() : open.getMessage().copy().append(" ")
            .append(Component.translatable(toggleState() ? "options.off" : "options.on")), x, y);
        return true;
    }

    private boolean toggleState() {
        try {
            return bindings.disabled.getBoolean(null);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot read the cosmetic armor render setting", failure);
        }
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (!position(c)) return List.of();
        return java.util.stream.Stream.of(open, toggle).filter(button -> button.visible)
            .map(button -> DesktopWindowRegion.interactive(button.getX() - c.windowX(), button.getY() - c.windowY(),
                button.getWidth(), button.getHeight()).withRole(DesktopHitRole.CONTROL)).toList();
    }

    private void clear() {
        open = null;
        toggle = null;
        player = null;
        layout = null;
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
}
