package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import me.almana.logisticsnetworks.menu.ClipboardMenu;
import me.almana.logisticsnetworks.menu.FilterMenu;
import me.almana.logisticsnetworks.menu.NodeMenu;
import me.almana.logisticsnetworks.menu.PatternSetterMenu;
import me.almana.logisticsnetworks.menu.RecipeCardMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

public final class LogisticsMenus {
    static final String MOD = "logisticsnetworks";
    static final List<String> EDITORS = List.of("filter", "pattern_setter", "recipe_card", "clipboard", "node");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    private static final DesktopMenuBindings.SlotAccess SLOTS = new DesktopMenuBindings.SlotAccess() {
        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

        @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
            // Both upstream private slot types precede the 36 player cells.
            return (menu instanceof FilterMenu || menu instanceof ClipboardMenu)
                    && slot.index >= 0 && slot.index < menu.slots.size() - 36;
        }
    };
    private static final DesktopServerWindowHandler<AbstractContainerMenu, LogisticsState> EDITOR = new DesktopServerWindowHandler<>() {
        @Override public LogisticsState createState(DesktopServerSessionContext<AbstractContainerMenu, LogisticsState> context) {
            return new LogisticsState();
        }

        @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, LogisticsState> context) {
            context.state().tick(context);
        }

        @Override public boolean usesNativeOpening() { return true; }

        @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
            return menu instanceof FilterMenu || menu instanceof PatternSetterMenu || menu instanceof NodeMenu;
        }

        @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
            // Graph edits return to a live, full-screen graph. Never detach their children.
            if (menu instanceof NodeMenu node) return node.getReturnContext() == null;
            if (menu instanceof FilterMenu filter) {
                if (filter.getGraphContext() != null) return false;
                if (filter.isNodeFilter()) return true;
            }
            if (menu instanceof RecipeCardMenu recipe && recipe.isNodeTarget()) return true;
            // A drawn Curios wrench is not a held item. Leave that path native
            // unless we can acquire its real equipment slot.
            return menu instanceof DesktopNativeItemSource source && !source.desktopSourceItem(player).isEmpty();
        }
    };

    private LogisticsMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() { CompatibilityRegistrations.register(MOD, LogisticsMenus::bind); }

    private static synchronized void bind() {
        for (String name : EDITORS) {
            var type = NativeMenuSupport.type(MOD + ":" + name + "_menu");
            if (type == null || !INSTALLED.add(type)) continue;
            NativeMenuSupport.bindNative(type, true, SLOTS, null);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            DesktopServerApi.registerWindow(type, EDITOR);
            LogisticsActions.bind(name, type);
        }
        // The manager owns its temporary wrench, the graph owns the camera
        // and modal transitions. Neither the rack nor the area tool has slots.
        for (String name : List.of("computer", "node_graph", "server_rack", "mass_placement")) {
            var type = NativeMenuSupport.type(MOD + ":" + name + "_menu");
            if (type != null && INSTALLED.add(type)) DesktopServerApi.registerWindow(type,
                    new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                        @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) { return false; }
                    });
        }
    }
}
