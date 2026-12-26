package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopSlotContext;
import com.salts_inventory_update.api.client.desktop.DesktopSlotHit;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.lang.reflect.Method;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/** McJtyLib windows use a private widget tree. Retain its painted regions
 * and original hit tests, including controls outside the menu's image. */
public record McJtyWindows(String name, int tabletSize) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {

    /** Legacy McJtyLib paints its own item-aware hints directly into the label
     * pass. A clipped machine must replay them in the owner's overlay pass. */
    public interface Hint {
        void siu$drawHint(DesktopRenderContext<?, ?> context, int x, int y);
    }

    public interface HintOwner {
        void siu$hint(@Nullable Hint hint);
        @Nullable Hint siu$hint();
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> context, int x, int y) {
        if (!(context.model() instanceof HintOwner owner)) return false;
        var hint = owner.siu$hint();
        if (hint == null) return false;
        owner.siu$hint(null);
        hint.siu$drawHint(context, x, y);
        return true;
    }

    /** Match the publisher's pre-input listener. A popup can own focus
     * even when the root window's field is clear. */
    public static boolean textFocused(Object screen, AbstractContainerMenu menu) {
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return false;
        try {
            var window = Focus.WINDOW.invoke(screen);
            if (window == null) return false;
            var manager = Focus.MANAGER.invoke(window);
            return (manager == null ? Focus.LOCAL.invoke(window) : Focus.ACTIVE.invoke(manager)) != null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot query McJtyLib text focus", failure);
        }
    }

    // Resolve only when a hosted McJty screen asks for focus. Each concrete
    // machine inherits getWindow and can also reference other optional mods.
    private static final class Focus {
        static final Method WINDOW, MANAGER, LOCAL, ACTIVE;

        static {
            try {
                WINDOW = Class.forName("mcjty.lib.gui.IKeyReceiver").getMethod("getWindow");
                MANAGER = WINDOW.getReturnType().getMethod("getWindowManager");
                LOCAL = WINDOW.getReturnType().getMethod("getTextFocus");
                ACTIVE = MANAGER.getReturnType().getMethod("getTextFocus");
            } catch (ReflectiveOperationException failure) {
                throw new ExceptionInInitializerError(failure);
            }
        }
    }

    static void initializeClient(int tabletSize) {
        if (!DesktopEnvironment.isModLoaded("mcjtylib")) return;
        DesktopClientApi.onClientStarted(client -> McJtyMenus.install());
        McJtyMenus.forInstalled((mod, name) ->
                NativeWindowPolish.installTemplate(mod, mod + ":" + name, () -> new McJtyWindows(name, tabletSize)));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return remoteScreen() ? tablet(context.nativeView(), tabletSize) : layout(name, context.nativeView());
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context.model() instanceof NativeCraftingOwner target && context instanceof DesktopNativeContext<?, ?> owner)
            target.siu$recipeOwner(owner);
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context.model() instanceof NativeCraftingOwner target) target.siu$recipeOwner(null);
        if (context.model() instanceof StorageList list) list.siu$rows(null);
    }

    public interface StorageList {
        Slot getSlotByInventoryAndIndex(String inventory, int index);
        @Nullable Rows siu$rows();
        void siu$rows(@Nullable Rows rows);
    }

    public interface Rows {
        @Nullable Slot siu$resolve(double x, double y);
    }

    @Override public @Nullable DesktopSlotHit slotAt(DesktopSlotContext<AbstractContainerMenu, Void> c, double x, double y) {
        if (!name.equals("modular_storage") || !(c.model() instanceof StorageList list)
                || !(c instanceof DesktopNativeContext<?, ?> context)) return null;
        var rows = list.siu$rows();
        var point = context.nativeSourceAt(x, y).orElse(null);
        // Only the list has virtual cells. Leave the scrollbar, module bank,
        // player slots and the adjacent crafting grid to the ordinary route.
        if (rows == null || point == null || point.x() < 5 || point.x() >= 240 || point.y() < 3
                || point.y() >= context.nativeView().imageBounds().height() - 86) return null;
        var slot = rows.siu$resolve(point.x(), point.y());
        if (slot == null || slot.y >= 0 || slot.index < 3 || !slot.isActive()
                || c.model().getSlot(slot.index) != slot || !slot.hasItem() && c.carriedStack().isEmpty()) return null;
        return DesktopSlotHit.of(slot.index, (int) x - 8, (int) y - 8);
    }

    @Override public DesktopWindowBounds nativeSlotBounds(int index, DesktopWindowBounds cell) {
        // GuiTabletScreen uses the same menu as the placed machine but only
        // displays the live monitor. No module or player slot is drawn there.
        if (remoteScreen()) return null;
        // ModularStorageContainer parks its unused second card at (-18,-18).
        // Its Y is then shifted with the row count, into the recipe sidebar.
        // The stock UI never exposes it as a usable card or recipe cell.
        if (name.equals("modular_storage") && index == 1 && cell.x() == -19) return null;
        return cell;
    }

    private boolean remoteScreen() {
        return name.equals("screen_remote") || name.equals("screen_remote_creative");
    }

    static DesktopNativeLayout tablet(DesktopNativeView view, int pixels) {
        // ScreenRenderer draws at (25,20) inside a two-pixel frame. The
        // rendered square grew from 128 to 150 with the extractor renderer.
        int side = pixels + 4;
        var image = view.imageBounds();
        return DesktopNativeLayout.builder()
                .keep("monitor", new DesktopWindowBounds(23, 18, side, side), 0, 0)
                .exterior("help-style", new DesktopWindowBounds(image.width(), (image.height() - 20) / 2 - 8, 18, 36),
                        DesktopInsets.SALT.horizontal() + side, DesktopInsets.SALT.top() + (side - 36) / 2)
                .build();
    }

    static DesktopNativeLayout layout(String name, DesktopNativeView view) {
        int width = view.imageBounds().width();
        int height = view.imageBounds().height();
        int playerTop = height, playerLeft = width;
        for (var slot : view.slots()) {
            if (!slot.player()) continue;
            playerTop = Math.min(playerTop, slot.bounds().y());
            playerLeft = Math.min(playerLeft, slot.bounds().x());
        }
        // The two-pixel bevel belongs to the publisher's outside window.
        // The remaining inset contains gauges as close as three pixels to the edge.
        // The crafter frames its four outputs in orange starting three
        // pixels above the first inventory row. Move the complete surround.
        int bankTop = playerTop - (name.equals("crafter") ? 3 : 0);
        int bodyHeight = playerTop == height ? height - 4 : bankTop - 2;
        // XNet's .gui files specify sidesize(80,0). The extra strip is part
        // of the connector list, including channels 1–3 and the local column.
        int left = name.equals("controller") || name.equals("router") ? -78 : 2;
        int bodyWidth = width - 2 - left;
        var layout = DesktopNativeLayout.builder();
        boolean shapeEditor = name.equals("composer") || name.equals("projector");
        boolean column = shapeEditor || name.equals("screen") || name.equals("controller");
        if (column && playerTop < height) {
            // These editors extend the same list or module grid past the first
            // player row. Split vertically through the gutter, never through a row.
            int bankWidth = playerLeft - left;
            int bankHeight = height - (shapeEditor ? 18 : 4);
            layout.keep("controls", new DesktopWindowBounds(left, 2, bankWidth, bankHeight), 0, 0)
                    .keep("machine", new DesktopWindowBounds(playerLeft, 2, bodyWidth - bankWidth, bodyHeight),
                            bankWidth, (bankHeight - bodyHeight) / 2);
            bodyHeight = bankHeight;
        } else {
            layout.keep("machine", new DesktopWindowBounds(left, 2, bodyWidth, bodyHeight), 0, 0);
        }
        if (!column && playerTop < height && playerLeft >= 24) {
            // Large machines put real sockets, filters and energy gauges next to
            // the inventory. Keep the entire bank together, clear of the player.
            int bankWidth = playerLeft - 2;
            // The scanner and crafter reserve fourteen unused pixels below
            // their 224px artwork. Stop before its bevel, five pixels past
            // the hotbar, even if the image bounds include that blank strip.
            int bottom = name.equals("crafter") || name.equals("scanner")
                    ? Math.min(height - 2, playerTop + 81) : height - 2;
            int bankHeight = bottom - bankTop;
            layout.keep("controls", new DesktopWindowBounds(2, bankTop, bankWidth, bankHeight),
                    bodyWidth + 2, Math.max(0, (bodyHeight - bankHeight) / 2));
            bodyWidth += bankWidth + 2;
        }
        if (name.equals("modular_storage") || name.equals("storage_scanner") || name.equals("storage_scanner_remote")) {
            // The native nine-cell ghost pattern and the quantity buttons
            // occupy a separate 66 x 208 panel two pixels west of the image.
            layout.exterior("pattern", new DesktopWindowBounds(-68, 0, 66, 208), -66, DesktopInsets.SALT.top());
        }
        // GuiSideWindow anchors its manual and style buttons on the nominal
        // image, even on inventory-free dials and redstone editors.
        layout.exterior("help-style", new DesktopWindowBounds(width, (height - 20) / 2 - 8, 18, 36),
                DesktopInsets.SALT.horizontal() + bodyWidth,
                DesktopInsets.SALT.top() + Math.max(0, (bodyHeight - 36) / 2));
        return layout.build();
    }
}
