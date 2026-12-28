package com.salts_inventory_update.compat.corgi;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspace;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspace.BackgroundHit;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

/** Keep CorgiLib's original child in its screen coordinates, behind every desktop window. */
final class DesktopNotice {
    static final Predicate<AbstractWidget> LEGACY = widget -> widget.getClass().getName()
            .equals("corgitaco.corgilib.client.screen.widget.AnnouncementWidget");

    private final Predicate<AbstractWidget> matches;

    DesktopNotice(Predicate<AbstractWidget> matches) {
        this.matches = matches;
    }

    // The publisher can install a replacement during resize. Never retain a screen or child.
    private AbstractWidget find(Screen screen) {
        if (Minecraft.getInstance().screen != screen) return null;
        var children = screen.children();
        for (int i = 0; i < children.size(); i++)
            if (children.get(i) instanceof AbstractWidget child && child.visible && matches.test(child)) return child;
        return null;
    }

    private static DesktopWorkspace active() {
        var workspace = DesktopClientApi.currentWorkspace().orElse(null);
        return workspace != null && workspace.isNativeScreenActive() ? workspace : null;
    }

    void render(Screen screen, GuiGraphics graphics, int x, int y, float delta) {
        var widget = find(screen);
        if (widget == null) return;
        var workspace = active();
        if (workspace == null) return;
        boolean hover = widget.isMouseOver(x, y) && workspace.backgroundHit(x, y) == BackgroundHit.AVAILABLE;
        widget.render(graphics, hover ? x : -1, hover ? y : -1, delta);
    }

    boolean consume(Screen screen, double x, double y, int button) {
        var widget = find(screen);
        if (widget == null || !widget.isMouseOver(x, y)) return false;
        var workspace = active();
        if (workspace == null) return false;
        var hit = workspace.backgroundHit(x, y);
        if (hit == BackgroundHit.DESKTOP) return false;
        if (hit == BackgroundHit.AVAILABLE && button == InputConstants.MOUSE_BUTTON_LEFT)
            widget.mouseClicked(x, y, button);
        // The widget owns even a non-activating press or wheel here. Do not pass it to the world.
        return true;
    }
}
