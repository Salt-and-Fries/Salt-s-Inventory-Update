package com.salts_inventory_update.compat.apotheosis;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Version 7 bundled enchanting and fletching. Versions 8 and 9 ship the
 * enchanting tables separately, including the configurable Raven table. */
public enum ApothMenus {
    SALVAGE("salvage", "affix.salvaging.SalvagingMenu", true, 87),
    CUTTING("gem_cutting", "socket.gem.cutting.GemCuttingMenu", false, 93),
    REFORGING("reforging", "affix.reforging.ReforgingMenu", true, 179),
    AUGMENTING("augmenting", "affix.augmenting.AugmentingMenu", true, 135),
    GEM_CASE("gem_case", "socket.gem.storage.GemCaseMenu", true, 143),
    LIBRARY("library", "library.EnchLibraryContainer", true, 143),
    ENCHANTING("enchanting_table", "table.ApothEnchantmentMenu", !ApothNetwork.CLASSIC, 0),
    RAVEN("raven_enchanting_table", "table.RavenEnchantmentMenu", true, 0),
    FLETCHING("fletching", "village.fletching.FletchingContainer", false, 0);

    static final String APOTH = "apotheosis", ENCH = "apothic_enchanting";
    static final String ROOT = "dev.shadowsoffire.";
    private static final RegistrationSet<ApothMenus> BOUND = new RegistrationSet<>();
    final String path, menu;
    final boolean position;
    final int bodyHeight;

    ApothMenus(String path, String menu, boolean position, int height) {
        this.path = path;
        this.menu = menu;
        this.position = position;
        this.bodyHeight = height;
    }

    boolean table() { return this == ENCHANTING || this == RAVEN; }

    String mod() { return !ApothNetwork.CLASSIC && (table() || this == LIBRARY) ? ENCH : APOTH; }

    String id() { return mod() + ":" + path; }

    String className() {
        String group = !ApothNetwork.CLASSIC || this == FLETCHING ? "" :
            (table() || this == LIBRARY) ? "ench." : "adventure.";
        return ROOT + mod() + "." + group + menu;
    }

    static List<ApothMenus> routes(String owner) {
        if (ApothNetwork.CLASSIC) return List.of(SALVAGE, CUTTING, REFORGING, AUGMENTING, LIBRARY, ENCHANTING, FLETCHING);
        if (owner.equals(ENCH)) return List.of(ENCHANTING, RAVEN, LIBRARY);
        return List.of(SALVAGE, CUTTING, REFORGING, AUGMENTING, GEM_CASE);
    }

    public static void initializeCommon() { install(APOTH); }
    public static void initializeEnchanting() { install(ENCH); }

    private static void install(String mod) {
        DesktopEnvironment.onServerStarting(server -> register(mod));
    }

    static synchronized void register(String mod) {
        DesktopEnvironment.registerIntegration(mod, () -> {
            for (var route : routes(mod)) {
                var type = NativeMenuSupport.type(route.id());
                if (type == null || !BOUND.add(route)) continue;
                NativeMenuSupport.bindNative(type, route.position, new DesktopMenuBindings.SlotAccess() {
                    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                        // GemCaseSlot displays a projection of tile counts and has no backing container index.
                        return route == GEM_CASE && slot.getClass().getName().equals(
                            ROOT + "apotheosis.socket.gem.storage.GemCaseSlot");
                    }
                }, null);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
                var handler = new Handler(route);
                DesktopServerApi.registerWindow(type, handler);
                ApothNetwork.register(handler, type);
            }
        });
    }

    static boolean validUpgrade(int button) {
        // The six purities are 0..5. CRACKED cannot be upgraded from a lower tier.
        int purity = button & ~4096;
        return purity >= 1 && purity <= 5;
    }

    record Handler(ApothMenus route) implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
        @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
            return menu.getClass().getName().equals(route.className());
        }

        @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

        @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
            if (route.table() || route == AUGMENTING) ApothUpdates.open(context, route);
        }

        @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
            if (route.table() || route == AUGMENTING) ApothUpdates.flush(context);
        }

        @Override public void closed(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
            if (route.table() || route == AUGMENTING) ApothUpdates.close(context.menu());
        }

        boolean active(DesktopServerPayloadContext<AbstractContainerMenu> context) {
            var menu = context.menu();
            var player = context.player();
            return supports(player, menu) && context.visible() && !player.isSpectator()
                && context.sessionId() == menu.containerId && DesktopSessions.activeNetworkMenu(player).orElse(null) == menu
                && menu.stillValid(player);
        }

        void button(DesktopServerPayloadContext<AbstractContainerMenu> context, int button) {
            if (route != LIBRARY && (route != GEM_CASE || !validUpgrade(button))) return;
            if (active(context))
                ForeignMenuAccess.invoke(context.menu(), "onButtonClick", new Class<?>[]{int.class}, button);
        }
    }
}
