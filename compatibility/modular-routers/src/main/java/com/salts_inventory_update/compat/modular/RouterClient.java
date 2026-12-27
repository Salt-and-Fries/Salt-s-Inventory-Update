package com.salts_inventory_update.compat.modular;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import me.desht.modularrouters.client.gui.filter.InspectionFilterScreen;
import me.desht.modularrouters.client.gui.filter.RegexFilterScreen;
import me.desht.modularrouters.container.ModuleMenu;
import me.desht.modularrouters.item.smartfilter.InspectionFilter;
import me.desht.modularrouters.item.smartfilter.RegexFilter;
import me.desht.modularrouters.item.smartfilter.SmartFilterItem;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class RouterClient {
    private RouterClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> RouterMenus.bind());
        NativeWindowPolish.installTemplate("modularrouters", RouterMenus.ROUTER,
                () -> new CompactNativeTemplate<>(RouterClient::router));
        for (String id : RouterMenus.MODULES)
            NativeWindowPolish.installTemplate(id.substring(0, id.indexOf(':')), id, ModuleWindow::new);
        for (String id : RouterMenus.FILTERS)
            NativeWindowPolish.installTemplate("modularrouters", id, FilterWindow::new);
    }

    /** The no-menu editors normally reread the router's client block entity.
     * With resource handlers only the menu slot has the latest filter.
     * Back asks the server to open a fresh module, so release its old lifetime. */
    public static boolean openDialog(DesktopNativeContext<?, ?> context, ModuleMenu menu, int index) {
        var sample = menu.getSlot(index).getItem();
        if (!(sample.getItem() instanceof SmartFilterItem filter) || filter.hasMenu()
                || !(filter instanceof RegexFilter || filter instanceof InspectionFilter)) return false;
        var locator = RouterLinks.filter(menu, index);
        if (locator == null) return false;
        Screen editor = filter instanceof RegexFilter ? new RegexFilterScreen(sample.copy(), locator)
                : new InspectionFilterScreen(sample.copy(), locator);
        if (context.windowHandle().close()) RouterScreens.open(context.minecraft(), editor);
        return true;
    }

    /** Publisher controls overlap the old title bevel. Isolate their whole
     * source rectangles before native layout, including the focus outline.
     * Native scopes are client-thread only and may be nested during resize. */
    abstract static class EditorWindow extends CompactNativeTemplate<Void> {
        private static int depth;
        private static final NativeScope EXIT = () -> depth--;

        EditorWindow(boolean module) {
            super(view -> editor(view, module));
        }

        @Override public NativeScope enterNativeScope(AbstractContainerMenu menu) {
            depth++;
            return EXIT;
        }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            var title = context.originalTitle();
            if (RouterMenus.position(context.model()) == null) return title;
            return title.copy().append(" ").append(Component.translatable("modularrouters.guiText.label.installed"));
        }
    }

    public static boolean capturingEditor() {
        return EditorWindow.depth != 0;
    }

    private static final class ModuleWindow extends EditorWindow {
        ModuleWindow() {
            super(true);
        }

        @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> context, int x, int y) {
            return context.model() instanceof RouterHelp host && host.siu$popup().draw(context, x, y);
        }
    }

    private static DesktopNativeLayout router(DesktopNativeView view) {
        // The native status row shares its centre with the old caption. Keep the
        // warning, eco mode and redstone control, including their original hot areas.
        var layout = DesktopNativeLayout.builder()
                .keep("router", new DesktopWindowBounds(4, 4, 166, 86), 0, 0)
                .hide(new DesktopWindowBounds(24, 4, 106, 11));
        if (view.widgets().stream().anyMatch(w -> w.visible() && w.bounds().x() < 0))
            layout.exterior("energy", new DesktopWindowBounds(-24, 8, 28, 78), -26, 24);
        return layout.build();
    }

    private static DesktopNativeLayout editor(DesktopNativeView view, boolean module) {
        int width = view.imageBounds().width();
        int bottom = view.slots().stream().filter(DesktopNativeView.Slot::player)
                .mapToInt(slot -> slot.bounds().y()).min().orElse(view.imageBounds().height() - 83);
        // The first slot row starts directly below the caption. Back and Help
        // occupy opposite corners of the caption and must remain actionable.
        var layout = DesktopNativeLayout.builder()
                .keep("editor", new DesktopWindowBounds(4, 16, width - 8, bottom - 17), 0, 0);
        int y = 0;
        for (var widget : view.widgets()) {
            if (!widget.visible() || widget.bounds().y() >= 16) continue;
            if (!widget.type().endsWith("BackButton") && !(module && widget.type().contains("MouseOverHelp"))) continue;
            var b = widget.bounds();
            layout.keep(widget.id(), b, width - 5, y);
            y += b.height() + 2;
        }
        return layout.build();
    }
}
