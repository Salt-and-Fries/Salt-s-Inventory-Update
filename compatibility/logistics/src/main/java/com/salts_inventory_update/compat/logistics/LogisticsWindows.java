package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.SessionFragments;
import java.util.LinkedHashMap;
import java.util.Map;
import me.almana.logisticsnetworks.client.screen.ClipboardScreen;
import me.almana.logisticsnetworks.client.screen.FilterScreen;
import me.almana.logisticsnetworks.client.screen.NodeEditorScreen;
import me.almana.logisticsnetworks.menu.FilterMenu;
import me.almana.logisticsnetworks.menu.NodeMenu;
import me.almana.logisticsnetworks.network.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class LogisticsWindows {
    public static final int PATTERN_FEEDBACK_Y = 17;
    public static final DesktopWindowBounds SETTINGS = new DesktopWindowBounds(46, 25, 164, 150);

    private LogisticsWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> LogisticsMenus.install());
        for (String name : LogisticsMenus.EDITORS)
            NativeWindowPolish.installTemplate(LogisticsMenus.MOD, LogisticsMenus.MOD + ":" + name + "_menu",
                    () -> new LogisticsEditor(name));
    }

    static DesktopNativeLayout layout(String name, int filterPlayerY, DesktopWindowBounds detail) {
        if (detail != null) return DesktopNativeLayout.builder().keep("details", detail, 0, 0).build();
        // The two large panels have toolbar buttons on their title line. The
        // filter's header also contains the bound editor's only return control.
        var bounds = switch (name) {
            case "node", "clipboard" -> new DesktopWindowBounds(4, 2, 248, 197);
            case "pattern_setter" -> new DesktopWindowBounds(4, 15, 168, 55);
            case "recipe_card" -> new DesktopWindowBounds(4, 16, 180, 142);
            case "filter" -> new DesktopWindowBounds(4, 3, 168, filterPlayerY - 15);
            default -> throw new IllegalArgumentException("Unknown logistics editor " + name);
        };
        return DesktopNativeLayout.builder().keep("editor", bounds, 0, 0).build();
    }

    abstract static class Editor implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        private final String name;
        private final SessionFragments stream = new SessionFragments();
        private final Map<Class<?>, Object> awaitingScreen = new LinkedHashMap<>();

        Editor(String name) { this.name = name; }

        @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            stream.clear();
            awaitingScreen.clear();
        }

        final void receive(DesktopWindowContext<AbstractContainerMenu, Void> context, byte[] fragment) {
            var player = context.minecraft().player;
            if (player == null || context.model().containerId != context.sessionId()) return;
            var bytes = stream.receive(fragment);
            if (bytes == null) return;
            var update = LogisticsUpdates.decode(player, bytes);
            if (update instanceof SyncChannelDataPayload p) {
                if (context.model() instanceof NodeMenu editor && editor.getNodeId() == p.entityId()
                        && editor.getNode() != null) LogisticsWire.applyChannel(player, editor, p);
                return;
            }
            // A reply can arrive while another screen covers this editor.
            // Retain only the latest snapshot of each kind for that window.
            awaitingScreen.put(update.getClass(), update);
            deliver(context);
        }

        @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (!awaitingScreen.isEmpty()) deliver(context);
        }

        private void deliver(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context instanceof DesktopNativeContext<?, ?> host && host.runNativeAction(screen -> {
                for (var update : awaitingScreen.values()) apply(screen, update);
            })) awaitingScreen.clear();
        }

        private void apply(Screen screen, Object update) {
            if (screen instanceof NodeEditorScreen<?> node) {
                if (update instanceof SyncNetworkListPayload p) node.receiveNetworkList(p.networks());
                else if (update instanceof SyncNetworkLabelsPayload p) node.receiveNetworkLabels(p.labels());
                else if (update instanceof SyncStorageUpgradeCatalogPayload p
                        && p.containerId() == node.getMenu().containerId && p.entityId() == node.getMenu().getNodeId())
                    node.receiveStorageUpgradeCatalog(p);
            } else if (screen instanceof ClipboardScreen clipboard) {
                if (update instanceof SyncNetworkListPayload p) clipboard.receiveNetworkList(p.networks());
                else if (update instanceof SyncNetworkLabelsPayload p) clipboard.receiveNetworkLabels(p.labels());
                else if (update instanceof SyncChannelListPayload p)
                    clipboard.receiveChannelList(p.networkId(), p.channelNames());
                else LogisticsOpening.apply(screen, update);
            } else if (screen instanceof FilterScreen filter) {
                if (update instanceof SyncFilterScanResultPayload p) {
                    if (!filter.getMenu().canScanAttachedStorage()) return;
                    filter.getMenu().applySyncedFilter(p.filter());
                    filter.showScanResult(p.added(), p.storageFound(), p.filterFull());
                } else LogisticsOpening.apply(screen, update);
            }
        }

        @Override public boolean supportsGhostIngredients() { return !name.equals("pattern_setter"); }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            int inventory = context.model() instanceof FilterMenu filter ? filter.getPlayerInventoryY() : 0;
            return layout(name, inventory, context.nativeView().widgetBounds(LogisticsPage.ID).orElse(null));
        }
    }
}
