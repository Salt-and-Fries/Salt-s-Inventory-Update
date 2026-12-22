package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Host AttributesLib's own live list, filter, scrollbar and modifier tooltips beside Character. */
abstract class AttributePanel implements DesktopBuiltinAttachment {
    static final int WIDTH = 131, HEIGHT = 166, GAP = 2, SIZE = 10;

    record Bindings(Constructor<? extends Renderable> constructor, Field enabled, Field offset, Field toggle,
                    Field filter, Field left, Field top, Field scrolling, Field wasOpen, Field swapped,
                    Method toggleVisibility, Method hovered, Method entry, Method tooltip,
                    Component label, MufflerBindings muffler, WaystoneBindings waystones,
                    boolean accessories) {
        static Bindings bind(String mod, Class<?> graphics, MufflerBindings muffler, WaystoneBindings waystones) {
            try {
                String root = "dev.shadowsoffire." + mod + ".";
                var config = Class.forName(root + "ALConfig", false, AttributePanel.class.getClassLoader());
                var gui = Class.forName(root + "client.AttributesGui", false, AttributePanel.class.getClassLoader())
                    .asSubclass(Renderable.class);
                gui.asSubclass(GuiEventListener.class);
                Method entry = gui.getDeclaredMethod("renderEntry", graphics, AttributeInstance.class,
                    int.class, int.class, int.class, int.class);
                Method tooltip = gui.getDeclaredMethod("renderTooltip", graphics, int.class, int.class);
                entry.setAccessible(true);
                tooltip.setAccessible(true);
                return new Bindings(gui.getConstructor(InventoryScreen.class), config.getField("enableAttributesGui"),
                    mod.equals("attributeslib") ? null : config.getField("attributesGuiButtonOffset"),
                    access(gui, "toggleBtn"), access(gui, "hideUnchangedBtn"), access(gui, "leftPos"),
                    access(gui, "topPos"), access(gui, "scrolling"), gui.getField("wasOpen"),
                    access(gui, "swappedFromCurios"), gui.getMethod("toggleVisibility"),
                    gui.getMethod("getHoveredSlot", int.class, int.class), entry, tooltip,
                    Component.translatable(mod + ".gui.show_attributes"), muffler, waystones,
                    DesktopEnvironment.isModLoaded("accessories"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported Apothic Attributes panel", failure);
            }
        }

        private static Field access(Class<?> type, String name) throws NoSuchFieldException {
            Field field = type.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }
    }

    private final Bindings bindings;
    private LocalPlayer player;
    private Renderable panel;
    private AbstractWidget toggle, filter;
    private Object offset;
    private int preferredX, preferredY;
    private MufflerBindings.Settings sounds;
    private DesktopWindowBounds button;
    private List<DesktopWindowRegion> regions = List.of();

    AttributePanel(Bindings bindings) { this.bindings = bindings; }

    private void initialize(LocalPlayer current, Object setting) throws ReflectiveOperationException {
        // The native constructor expects an InventoryScreen. Leave it uninitialized so it never
        // registers other mods' buttons or takes ownership of the player's active menu.
        panel = bindings.constructor.newInstance(new InventoryScreen(current));
        toggle = (AbstractWidget) bindings.toggle.get(panel);
        filter = (AbstractWidget) bindings.filter.get(panel);
        player = current;
        offset = setting;
        preferredX = toggle.getX();
        preferredY = toggle.getY();
        sounds = bindings.muffler == null ? null : bindings.muffler.settings(false);
        if (bindings.wasOpen.getBoolean(null) || bindings.swapped.getBoolean(null)) {
            bindings.toggleVisibility.invoke(panel);
        }
        bindings.swapped.setBoolean(null, false);
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        try {
            var current = c.minecraft().player;
            if (!c.visible() || current == null || current.isCreative() || current.isSpectator()
                    || !bindings.enabled.getBoolean(null)) {
                clear();
                return;
            }
            Object setting = bindings.offset == null ? null : bindings.offset.get(null);
            if (player != current || setting != offset) initialize(current, setting);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create Apothic Attributes panel", failure);
        }
        boolean aether = c.builtinSlotBounds(5).map(slot -> slot.x() - c.contentX() == 59).orElse(false);
        DesktopWindowBounds waystone = null;
        if (bindings.waystones != null && bindings.waystones.enabledMode() != null) {
            var options = bindings.waystones.options(false);
            waystone = WaystoneButton.placement(options.x(), options.y(), false, aether);
        }
        var sound = sounds != null && sounds.enabled()
            ? MufflerButton.placement(sounds.left(), sounds.top(), false, aether, waystone) : null;
        button = placement(preferredX, preferredY, aether, bindings.accessories, sound, waystone);
        position(c);
    }

    // Honor the configured portrait offset, including Aether's shifted model. Reserve the Curios
    // and Accessories corners and the lower cosmetic strip. The four fallback corners are
    // separated by more than the width of either movable shortcut, even on Aether's page.
    static DesktopWindowBounds placement(int x, int y, boolean aether, boolean accessories,
                                         DesktopWindowBounds sound, DesktopWindowBounds waystone) {
        int shift = aether ? 18 : 0;
        int px = Math.max(26, Math.min(65, x));
        int py = Math.max(7, Math.min(50, y));
        if (py < 20) px = Math.max(38, Math.min(accessories ? 52 : 65, px));
        if (!overlaps(px - shift, py, sound) && !overlaps(px - shift, py, waystone)) {
            return new DesktopWindowBounds(px - shift, py, SIZE, SIZE);
        }
        for (int row = 20; row <= 50; row += 30) {
            for (int col = 65 - shift; col >= 26 - shift; col -= 39) {
                if (!overlaps(col, row, sound) && !overlaps(col, row, waystone)) {
                    return new DesktopWindowBounds(col, row, SIZE, SIZE);
                }
            }
        }
        throw new IllegalStateException("No free Attributes button position");
    }

    private static boolean overlaps(int x, int y, DesktopWindowBounds r) {
        return r != null && x < r.x() + r.width() && x + SIZE > r.x()
            && y < r.y() + r.height() && y + SIZE > r.y();
    }

    private boolean position(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (panel == null || player != c.minecraft().player) return false;
        toggle.setX(c.contentX() + button.x());
        toggle.setY(c.contentY() + button.y());
        if (filter.visible) {
            int x = c.windowX() - WIDTH - GAP;
            int y = c.windowY();
            try {
                bindings.left.setInt(panel, x);
                bindings.top.setInt(panel, y);
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException("Cannot position Apothic Attributes panel", failure);
            }
            filter.setX(x + 7);
            filter.setY(y + 151);
        }
        return true;
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (!position(c)) return List.of();
        int x = toggle.getX() - c.windowX(), y = toggle.getY() - c.windowY();
        if (regions.size() != (filter.visible ? 2 : 1) || regions.get(0).x() != x || regions.get(0).y() != y) {
            var icon = DesktopWindowRegion.interactive(x, y, SIZE, SIZE).withRole(DesktopHitRole.CONTROL);
            regions = filter.visible ? List.of(icon, DesktopWindowRegion.visualAndInteractive(
                -WIDTH - GAP, 0, WIDTH, HEIGHT).withRole(DesktopHitRole.CONTROL)) : List.of(icon);
        }
        return regions;
    }

    protected abstract void draw(Renderable part, DesktopRenderContext<AbstractContainerMenu, Void> c);

    // Upstream wraps every modifier line to leftPos - 16 and places the tooltip left of the
    // panel. At the desktop edge this becomes zero or negative. Defer only those tooltips.
    private boolean tooltipOnRight(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        return c.windowX() - WIDTH - GAP < WIDTH;
    }

    protected final int pointerX(Renderable part, DesktopRenderContext<AbstractContainerMenu, Void> c) {
        return part == panel && tooltipOnRight(c) ? Integer.MIN_VALUE : c.mouseX();
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (!position(c)) return;
        draw(panel, c);
        if (tooltipOnRight(c) && onPanel(c, c.mouseX(), c.mouseY())) {
            try {
                Object row = bindings.hovered.invoke(panel, c.mouseX(), c.mouseY());
                if (row != null) {
                    int index = (c.mouseY() - c.windowY() - 14) / 22;
                    bindings.entry.invoke(panel, c.nativeGraphics(), row, c.windowX() - WIDTH - GAP + 8,
                        c.windowY() + 16 + index * 22, c.mouseX(), c.mouseY());
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot highlight attribute", failure);
            }
        }
        // Native render repositions the toggle relative to its vanilla parent on every frame.
        position(c);
        if (filter.visible) draw(filter, c);
        draw(toggle, c);
    }

    private boolean onPanel(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return filter.visible && x >= c.windowX() - WIDTH - GAP && x < c.windowX() - GAP
            && y >= c.windowY() && y < c.windowY() + HEIGHT;
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return position(c) && (toggle.isMouseOver(x, y) || onPanel(c, x, y));
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (!occludes(c, x, y)) return false;
        if (toggle.isMouseOver(x, y)) c.tooltip(bindings.label, x, y);
        else if (filter.isMouseOver(x, y)) c.tooltip(filter.getMessage(), x, y);
        else if (tooltipOnRight(c)) {
            int left = c.windowX() - WIDTH - GAP;
            int right = Math.min(c.environment().viewportWidth() - 4, c.windowX() + 230);
            try {
                bindings.left.setInt(panel, right);
                bindings.tooltip.invoke(panel, c.nativeGraphics(), x - left + right, y);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot display attribute tooltip", failure);
            } finally {
                position(c);
            }
        }
        return true;
    }

    protected final GuiEventListener hit(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y) {
        if (!c.carriedStack().isEmpty() || !occludes(c, x, y)) return null;
        if (toggle.isMouseOver(x, y)) return toggle;
        return filter.isMouseOver(x, y) ? filter : (GuiEventListener) panel;
    }

    protected final GuiEventListener scroll(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return position(c) && onPanel(c, x, y) ? (GuiEventListener) panel : null;
    }

    protected final GuiEventListener drag(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        return position(c) && filter.visible ? (GuiEventListener) panel : null;
    }

    @Override public void cancelPointer(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (panel == null) return;
        try {
            bindings.scrolling.setBoolean(panel, false);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot release Apothic Attributes scrollbar", failure);
        }
    }

    private void clear() {
        panel = null;
        toggle = filter = null;
        player = null;
        sounds = null;
        button = null;
        offset = null;
        regions = List.of();
    }
    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
}
