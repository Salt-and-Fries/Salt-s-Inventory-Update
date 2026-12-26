package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Dark Mode Everywhere owns shader selection, persistence, exclusions and rendering. */
abstract class DarkModeButton implements DesktopBuiltinAttachment {
    static final class Bindings {
        private static final String ROOT = "com.buuz135.darkmodeeverywhere.";
        private static final List<String> CONTROLS = List.of("InventoryDesktopScreen:blitWindowControl",
                "InventoryDesktopScreen:renderJeiDefaultTabButton", "InventoryDesktopScreen:renderJeiIngredientTabs");
        private final Field client, x, y, show, config, values, selected, name;
        private final Method read, select, displayName;

        static Bindings bind(boolean modern) {
            try {
                return new Bindings(modern);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported Dark Mode Everywhere inventory button", failure);
            }
        }

        private Bindings(boolean modern) throws ReflectiveOperationException {
            var loader = getClass().getClassLoader();
            var proxy = Class.forName(ROOT + "ClientProxy", false, loader);
            config = proxy.getField("CONFIG");
            values = proxy.getField("SHADER_VALUES");
            selected = proxy.getField("SELECTED_SHADER_VALUE");
            select = config.getType().getMethod("setSelectedShaderIndex", int.class);
            name = modern ? null : selected.getType().getField("displayName");
            displayName = modern ? selected.getType().getMethod("getDisplayName") : null;

            client = Class.forName(ROOT + "DarkConfig", false, loader).getField("CLIENT");
            x = client.getType().getField("GUI_BUTTON_X_OFFSET");
            y = client.getType().getField("GUI_BUTTON_Y_OFFSET");
            // The 1.20.1 Forge and 1.21.1 NeoForge 1.3 builds always show the inventory button.
            show = Arrays.stream(client.getType().getFields())
                .filter(f -> f.getName().equals("SHOW_BUTTON_IN_INVENTORY")).findFirst().orElse(null);
            read = x.getType().getMethod("get");

            // The shader divides the entire grayscale atlas, including black-on-gray control
            // glyphs. Use the mod's per-method exclusion list without touching the user's file.
            Field exclusions = proxy.getField("MODDED_BLACKLIST");
            DesktopClientApi.onClientStarted(ignored -> protectControls(exclusions));
            var toggle = Component.translatable("gui.darkmodeeverywhere.dark_mode");
            DesktopNativeView.claimPlayerWidget((type, label) -> type.equals(Button.class.getName()) && toggle.equals(label));
        }

        @SuppressWarnings("unchecked")
        private static void protectControls(Field exclusions) {
            try {
                var entries = (List<String>) exclusions.get(null);
                for (String control : CONTROLS) {
                    if (entries.contains(control)) continue;
                    entries.add(control);
                    DesktopEnvironment.onRegistrationRollback(() -> entries.remove(control));
                }
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException("Cannot register Dark Mode Everywhere control exclusion", failure);
            }
        }

        void cycle(boolean reset) {
            try {
                // Use the live list even after a resource reload. Creating another ClientProxy
                // would start an executor and reinitialize the entire rendering pipeline.
                var shaders = (List<?>) values.get(null);
                if (shaders.isEmpty()) return;
                int next = reset ? 0 : (shaders.indexOf(selected.get(null)) + 1) % shaders.size();
                select.invoke(config.get(null), next);
                selected.set(null, shaders.get(next));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot select Dark Mode Everywhere shader", failure);
            }
        }

        Component label() {
            try {
                var shader = selected.get(null);
                if (shader == null) return Component.translatable("gui.darkmodeeverywhere.light_mode");
                return ((Component) (name != null ? name.get(shader) : displayName.invoke(shader))).plainCopy();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read Dark Mode Everywhere shader name", failure);
            }
        }
    }

    private static final int WIDTH = 60, HEIGHT = 20;
    private final Bindings bindings;
    private AbstractWidget widget;
    private int left, bottom;
    private boolean shift;
    private List<DesktopWindowRegion> area = List.of();

    DarkModeButton(Bindings bindings) { this.bindings = bindings; }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var player = c.minecraft().player;
        if (!c.visible() || c.companion() || player == null || player.isSpectator()) {
            clear();
            return;
        }
        try {
            var settings = bindings.client.get(null);
            if (bindings.show != null && !(boolean) bindings.read.invoke(bindings.show.get(settings))) {
                clear();
                return;
            }
            left = (int) bindings.read.invoke(bindings.x.get(settings));
            bottom = (int) bindings.read.invoke(bindings.y.get(settings));
            if (widget == null) widget = Button.builder(Component.translatable("gui.darkmodeeverywhere.dark_mode"),
                ignored -> bindings.cycle(shift)).bounds(0, 0, WIDTH, HEIGHT).build();
            position(c);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Dark Mode Everywhere settings", failure);
        }
    }

    // Rebase the native bottom-left offsets on the Inventory footer, outside slots.
    static List<DesktopWindowRegion> placement(int desired, int y, int width, DesktopWindowRegion trash,
                                                DesktopWindowRegion book, List<DesktopWindowRegion> previous) {
        return InventoryFooter.place(desired, y, WIDTH, HEIGHT, width, trash, book, previous);
    }

    private boolean position(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (widget == null) return false;
        int y = c.footerY() - c.windowY() + Math.max(2, Math.min(16, bottom));
        area = placement(left, y, c.windowWidth(), TrashSlotPanel.location(c.windowHandle()),
            AetherIIGuidebook.location(c.windowHandle()), area);
        widget.setX(c.windowX() + area.get(0).x());
        widget.setY(c.windowY() + area.get(0).y());
        return true;
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        return position(c) ? area : List.of();
    }

    protected abstract void draw(AbstractWidget button, DesktopRenderContext<AbstractContainerMenu, Void> c);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (position(c)) c.withClip(widget.getX(), widget.getY(), WIDTH, HEIGHT, () -> draw(widget, c));
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return position(c) && widget.isMouseOver(x, y);
    }

    protected final AbstractWidget hit(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y) {
        if (!occludes(c, x, y)) return null;
        shift = c.shiftDown();
        return widget;
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (!occludes(c, x, y)) return false;
        c.tooltip(List.of(bindings.label(),
            Component.translatable("gui.tooltip.darkmodeeverywhere.shader_switch_tooltip").withStyle(ChatFormatting.GRAY)),
            x, widget.getY() - 17);
        return true;
    }

    private void clear() {
        widget = null;
        area = List.of();
    }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
}
