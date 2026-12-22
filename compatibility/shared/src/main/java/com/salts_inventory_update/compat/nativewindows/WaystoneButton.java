package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopHitRole;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The Character window is SIU's equivalent of the player tab in both inventory modes. */
abstract class WaystoneButton implements DesktopBuiltinAttachment {
    private static final int SIZE = 16;
    private final WaystoneBindings bindings;
    private LocalPlayer player;
    private InventoryScreen parent;
    private Button button;
    private WaystoneBindings.Options options;
    private boolean creative;
    private int x, y;

    WaystoneButton(WaystoneBindings bindings) {
        this.bindings = bindings;
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        tick(context);
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        var current = context.minecraft().player;
        if (current == null || current.isSpectator()) {
            clear();
            return;
        }
        creative = current.isCreative();
        var next = bindings.options(creative);
        boolean rebuild = player != current || options == null || !next.target().equals(options.target());
        options = next;
        if (!rebuild) return;
        player = current;
        var mode = bindings.enabledMode();
        if (mode == null) {
            button = null;
            parent = null;
            return;
        }
        // The native widget reads its parent's left/top. A never-opened inventory has a
        // zero origin, so its suppliers can track the moving Character in absolute GUI units.
        parent = new InventoryScreen(player);
        button = bindings.create(parent, context.minecraft(), mode, () -> x, () -> y);
    }

    private void clear() {
        button = null;
        parent = null;
        player = null;
        options = null;
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> context) { clear(); }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) { clear(); }

    static DesktopWindowBounds placement(int configuredX, int configuredY, boolean creative, boolean aether) {
        // The native default is (58,60) in survival and (88,33) in creative. Preserve
        // relative offsets inside the portrait, clear of gear buttons and the armor slots.
        int px = (int) Math.max(26, Math.min(59, (long) configuredX - (creative ? 30 : 0)));
        int py = (int) Math.max(20, Math.min(px < 39 ? 52 : 62, (long) configuredY + (creative ? 27 : 0)));
        return new DesktopWindowBounds(px - (aether ? 18 : 0), py, SIZE, SIZE);
    }

    private boolean position(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (button == null || player != context.minecraft().player) return false;
        // On Aether's equipment page the armor column moves to the right of the portrait.
        var helmet = context.builtinSlotBounds(5);
        boolean aether = helmet.isPresent() && helmet.get().x() - context.contentX() == 59;
        var bounds = placement(options.x(), options.y(), creative, aether);
        x = context.contentX() + bounds.x();
        y = context.contentY() + bounds.y();
        button.setX(x);
        button.setY(y);
        return true;
    }

    protected abstract void draw(Button widget, DesktopRenderContext<AbstractContainerMenu, Void> context);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> context) {
        if (player == null) tick(context);
        if (position(context)) draw(button, context);
    }

    protected final Button hit(DesktopWindowContext<AbstractContainerMenu, Void> context, double mx, double my) {
        return position(context) && mx >= x && mx < x + SIZE && my >= y && my < y + SIZE ? button : null;
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> context, int mx, int my) {
        if (hit(context, mx, my) == null || !button.isHoveredOrFocused()) return false;
        bindings.tooltip(button, parent, context.nativeGraphics(), mx, my);
        return true;
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (!position(context)) return List.of();
        return List.of(DesktopWindowRegion.interactive(x - context.windowX(), y - context.windowY(), SIZE, SIZE)
            .withRole(DesktopHitRole.CONTROL));
    }
}
