package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The Aether II guidebook owns its tabs, equipment menu and server transition. */
abstract class AetherIIGuidebook implements DesktopBuiltinAttachment {
    static Method factory() {
        try {
            return Class.forName("com.aetherteam.aetherii.client.event.hooks.RenderHooks")
                    .getMethod("setupAccessoryButton", Screen.class);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Aether II guidebook button factory unavailable", failure);
        }
    }

    private final Method factory;
    private LocalPlayer owner;
    private Button button;
    private List<DesktopWindowRegion> area = List.of();

    AetherIIGuidebook(Method factory) {
        this.factory = factory;
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var current = c.minecraft().player;
        if (current == null || current.isSpectator() || !c.visible()) {
            clear();
        } else if (current != owner) {
            try {
                // The publisher only supplies the button for an inventory or a book.
                // The unopened screen is the callback parent, never a second visible UI.
                button = (Button) factory.invoke(null, new InventoryScreen(current));
                owner = current;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot create the Aether II guidebook button", failure);
            }
        }
    }

    private void clear() {
        owner = null;
        button = null;
        area = List.of();
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { clear(); }

    static DesktopWindowRegion bounds(int width, int height, int buttonWidth, int buttonHeight) {
        return DesktopWindowRegion.visualAndInteractive((width - buttonWidth) / 2, height + 2,
                buttonWidth, buttonHeight).withRole(DesktopHitRole.CONTROL);
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (button == null || !button.visible) return List.of();
        int width = button.getWidth(), height = button.getHeight();
        if (area.isEmpty() || area.get(0).x() != (c.windowWidth() - width) / 2
                || area.get(0).y() != c.windowHeight() + 2
                || area.get(0).width() != width || area.get(0).height() != height)
            area = List.of(bounds(c.windowWidth(), c.windowHeight(), width, height));
        return area;
    }

    private Button position(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (regions(c).isEmpty()) return null;
        var region = area.get(0);
        button.setPosition(c.windowX() + region.x(), c.windowY() + region.y());
        // The native transition transfers the carried stack of player.containerMenu.
        // The desktop's shared cursor must finish its own transaction first.
        button.active = c.carriedStack().isEmpty() && owner.containerMenu == owner.inventoryMenu
                && owner.inventoryMenu.getCarried().isEmpty();
        return button;
    }

    protected abstract void draw(Button button, DesktopRenderContext<AbstractContainerMenu, Void> c);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        var widget = position(c);
        if (widget != null) draw(widget, c);
    }

    protected final Button hit(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y) {
        var widget = position(c);
        return widget != null && widget.active && widget.isMouseOver(x, y) ? widget : null;
    }
}
