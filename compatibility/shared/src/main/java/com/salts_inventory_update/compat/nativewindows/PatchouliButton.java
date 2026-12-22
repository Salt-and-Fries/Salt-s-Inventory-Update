package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Patchouli's optional replacement for the survival inventory recipe button. */
abstract class PatchouliButton implements DesktopBuiltinAttachment {
    record Bindings(Method config, Method setting, Map<?, ?> books, Function<String, ?> parse,
                    Constructor<? extends Button> create, Method item) {
        static Bindings bind(Function<String, ?> parse) {
            try {
                var config = Class.forName("vazkii.patchouli.common.base.PatchouliConfig").getMethod("get");
                var registry = Class.forName("vazkii.patchouli.common.book.BookRegistry");
                var books = (Map<?, ?>) registry.getField("books").get(registry.getField("INSTANCE").get(null));
                var type = Class.forName("vazkii.patchouli.common.book.Book");
                var button = Class.forName("vazkii.patchouli.client.gui.GuiButtonInventoryBook").asSubclass(Button.class);
                return new Bindings(config, config.getReturnType().getMethod("inventoryButtonBook"), books, parse,
                    button.getConstructor(type, int.class, int.class), type.getMethod("getBookItem"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported Patchouli inventory button", failure);
            }
        }

        Object configuredBook() {
            try {
                String value = (String) setting.invoke(config.invoke(null));
                if (value == null || value.isEmpty()) return null;
                var key = parse.apply(value);
                return key == null ? null : books.get(key);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read Patchouli inventory book configuration", failure);
            }
        }
    }

    private final Bindings bindings;
    private Object book;
    private Button widget;
    private List<DesktopWindowRegion> area = List.of();

    PatchouliButton(Bindings bindings) { this.bindings = bindings; }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var player = c.minecraft().player;
        if (!c.visible() || player == null || player.isSpectator() || player.isCreative()) {
            clear();
            return;
        }
        var next = bindings.configuredBook();
        if (next == book) return;
        clear();
        if (next == null) return;
        try {
            widget = bindings.create().newInstance(next, 0, 0);
            book = next;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create Patchouli inventory button", failure);
        }
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (widget == null) return List.of();
        // The separate crafting window keeps its own recipe book. Keep clear of the title row
        // and guidebook, theme and sorting controls, even when the trash tab has been moved.
        area = InventoryFooter.place(0, -widget.getHeight() - 2, widget.getWidth(), widget.getHeight(),
            c.windowWidth(), TrashSlotPanel.location(c.windowHandle()), null, area);
        widget.setX(c.windowX() + area.get(0).x());
        widget.setY(c.windowY() + area.get(0).y());
        return area;
    }

    protected abstract void draw(Button button, DesktopRenderContext<AbstractContainerMenu, Void> c);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (!regions(c).isEmpty()) draw(widget, c);
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return !regions(c).isEmpty() && widget.isMouseOver(x, y);
    }

    protected final Button hit(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y) {
        return c.carriedStack().isEmpty() && occludes(c, x, y) ? widget : null;
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (!occludes(c, x, y)) return false;
        try {
            c.tooltip((ItemStack) bindings.item().invoke(book), x, y);
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot show Patchouli book tooltip", failure);
        }
    }

    private void clear() {
        book = null;
        widget = null;
        area = List.of();
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
}
