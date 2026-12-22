package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Better Advancements provides a 28px tab with 4px of backing normally tucked under the inventory. */
abstract class AdvancementTab implements DesktopBuiltinAttachment {
    private static final int SIZE = 28;
    record Bindings(Field enabled, Constructor<? extends AbstractWidget> constructor) {
        static Bindings bind() {
            try {
                var type = Class.forName("betteradvancements.common.gui.BetterAdvancementsScreenButton", false,
                    AdvancementTab.class.getClassLoader()).asSubclass(AbstractWidget.class);
                return new Bindings(type.getField("addToInventory"), type.getConstructor(int.class, int.class, Component.class));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported Better Advancements inventory tab", failure);
            }
        }

        AbstractWidget update(AbstractWidget current) {
            try {
                if (!enabled.getBoolean(null)) return null;
                return current != null ? current : constructor.newInstance(SIZE, SIZE, Component.literal("BA"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot initialize Better Advancements inventory tab", failure);
            }
        }
    }

    private final Bindings bindings;
    private AbstractWidget widget;
    private List<DesktopWindowRegion> area = List.of();

    AdvancementTab(Bindings bindings) { this.bindings = bindings; }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var player = c.minecraft().player;
        if (!c.visible() || player == null || player.isSpectator() || player.isCreative()) {
            clear();
            return;
        }
        widget = bindings.update(widget);
        position(c);
    }

    private boolean position(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (widget == null) return false;
        widget.setX(c.windowX() + c.windowWidth() - SIZE);
        widget.setY(c.windowY() - SIZE);
        return true;
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (!position(c)) return List.of();
        int x = c.windowWidth() - SIZE;
        if (area.isEmpty() || area.get(0).x() != x) {
            area = List.of(DesktopWindowRegion.visualAndInteractive(x, -SIZE, SIZE, SIZE).withRole(DesktopHitRole.CONTROL));
        }
        return area;
    }

    protected abstract void draw(AbstractWidget button, DesktopRenderContext<AbstractContainerMenu, Void> c);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (position(c)) c.withClip(widget.getX(), widget.getY(), SIZE, SIZE, () -> draw(widget, c));
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return position(c) && widget.isMouseOver(x, y);
    }

    protected final AbstractWidget hit(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y) {
        return c.carriedStack().isEmpty() && occludes(c, x, y) ? widget : null;
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (!occludes(c, x, y)) return false;
        c.tooltip(Component.translatable("gui.advancements"), x, y);
        return true;
    }

    private void clear() {
        widget = null;
        area = List.of();
    }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
}
