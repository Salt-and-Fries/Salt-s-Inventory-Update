package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.client.automatic.AutomaticNativeScope;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory;
import com.salts_inventory_update.network.DesktopPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;

/** Full native presentation of a live desktop menu. The authenticated cursor lane
 * stays in charge; native clicks never target an unrelated vanilla server menu. */
public final class NativeContainerView {
    public record Input(AbstractContainerScreen<?> screen, DesktopInputContext<?, ?> context) {
        public int sessionId() {
            var player = Minecraft.getInstance().player;
            return player != null && screen.getMenu() == player.inventoryMenu ? DesktopPackets.PLAYER_MENU_SESSION : context.sessionId();
        }
    }
    private static @Nullable NativeContainerView active;
    private static @Nullable Screen retiring;
    private static @Nullable NativeContainerView retiringView;
    private static boolean switching;
    private final InventoryDesktopScreen desktop;
    private final AbstractContainerScreen<?> screen;
    private Screen presentation;
    private @Nullable NativeDialogPath<Screen> dialogs;
    private final AbstractContainerMenu previousMenu;
    private final DesktopInputContext<?, ?> context;

    private NativeContainerView(InventoryDesktopScreen desktop, AbstractContainerScreen<?> screen,
            AbstractContainerMenu previousMenu, DesktopInputContext<?, ?> context) {
        this.desktop = desktop; this.screen = screen; this.presentation = screen; this.previousMenu = previousMenu; this.context = context;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static @Nullable AbstractContainerScreen<?> create(Minecraft mc, AbstractContainerMenu menu, Component title,
            @Nullable DesktopContainerSession session) {
        if (mc.player == null) return null;
        if (menu == mc.player.inventoryMenu) return new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player);
        var inventory = PhysicalPlayerInventory.get(mc.player);
        if (session != null && menu instanceof net.minecraft.world.inventory.HorseInventoryMenu horse
                && session.mountEntity(mc) instanceof net.minecraft.world.entity.animal.horse.AbstractHorse entity)
            return new net.minecraft.client.gui.screens.inventory.HorseInventoryScreen(horse, inventory, entity, session.columns());
        var registered = DesktopClientApi.createNativeScreen(menu, inventory, title);
        if (registered != null) return registered;
        var factory = InventoryDesktopScreen.nativeContainerConstructor(menu.getType());
        if (factory == null) return null;
        Object screen = ((net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor)factory).create(menu, inventory, title);
        return screen instanceof AbstractContainerScreen<?> container ? container : null;
    }

    public static void open(Minecraft mc, InventoryDesktopScreen desktop, AbstractContainerScreen<?> screen,
            DesktopInputContext<?, ?> context) {
        if (mc.player == null || switching) return;
        if (active != null) {
            if (!isActive(mc) || active.desktop != desktop || active.dialogs != null || active.nativePage()) return;
            retiring = active.presentation;
            retiringView = active;
        }
        // A server-side menu transition replaces the maximized screen. Preserve the
        // menu from before maximizing, never a retired desktop session.
        active = new NativeContainerView(desktop, screen, active == null ? mc.player.containerMenu : active.previousMenu, context);
        mc.player.containerMenu = screen.getMenu();
        switching = true;
        try { mc.setScreen(screen); }
        catch (RuntimeException failure) {
            var previous = active.previousMenu;
            retiring = screen; retiringView = active; active = null;
            mc.player.containerMenu = previous;
            try { mc.setScreen(desktop); }
            finally { retiring = null; retiringView = null; }
            throw failure;
        }
        finally { retiring = null; retiringView = null; switching = false; }
    }

    public static boolean isActive(Minecraft mc) { return active != null && mc.screen == active.presentation; }

    /** A mod may switch from the player inventory to a separate, vanilla-owned
     * equipment menu. Let its slots and buttons use the mod's normal transport. */
    private boolean nativePage() {
        return dialogs == null && presentation instanceof AbstractContainerScreen<?> page
            && page.getMenu() != screen.getMenu();
    }
    public static boolean owns(Object screen) { return active != null && (active.screen == screen || active.presentation == screen) || retiring != null && retiring == screen; }

    /** Player and mount menus may have no registered type. Their ordinary packets
     * must not enter a type-keyed native-template handler lookup. */
    public static @Nullable MenuType<?> registeredMenuType(AbstractContainerMenu menu) {
        try { return menu.getType(); }
        catch (UnsupportedOperationException untypedMenu) { return null; }
    }

    public static @Nullable Input input() {
        var scope = AutomaticNativeScope.current();
        if (scope != null && scope.input() != null) return new Input(scope.screen(), scope.input());
        var mc = Minecraft.getInstance();
        var view = retiringView != null ? retiringView : isActive(mc) ? active : null;
        var input = view != null && !view.nativePage() ? new Input(view.screen, view.context) : null;
        return input != null && input.sessionId() >= 0 ? input : null;
    }

    public static void restore(Minecraft mc) {
        NativeContainerView view = active;
        if (view == null) return;
        active = null;
        retiring = view.presentation;
        retiringView = view;
        switching = true;
        try {
            if (mc.player != null) {
                if (view.nativePage() && mc.player.containerMenu == ((AbstractContainerScreen<?>) view.presentation).getMenu())
                    mc.player.closeContainer();
                mc.player.containerMenu = view.previousMenu;
            }
            if (mc.player != null && InventoryDesktopScreen.current(mc) == view.desktop)
                mc.setScreen(view.desktop.hasTopTabWindows() ? view.desktop : null);
        } finally { retiring = null; retiringView = null; switching = false; }
    }

    private static @Nullable Screen dialogParent(@Nullable Screen incoming) {
        if (!(incoming instanceof DesktopNativeDialog dialog)) return null;
        if (incoming instanceof AbstractContainerScreen<?> container && (container.getMenu().containerId != 0
                || registeredMenuType(container.getMenu()) != null)) return null;
        var frame = AutomaticNativeScope.current();
        var owner = frame != null && frame.input() != null ? frame.screen() : active != null ? active.presentation : null;
        return dialog.desktopNativeParent(owner);
    }

    private boolean beginDialog(Minecraft mc, Screen incoming, Screen parent, boolean fromDesktop) {
        if (presentation != screen || context.sessionId() <= DesktopPackets.PLAYER_MENU_SESSION) return false;
        var session = InventoryDesktopScreen.sessionForNetworking(mc, context.sessionId());
        dialogs = NativeDialogPath.begin(screen, screen.getMenu(), session == null ? null : session.menu(),
                incoming, parent, fromDesktop);
        if (dialogs == null) return false;
        if (!fromDesktop) {
            retiring = presentation;
            retiringView = this;
        }
        presentation = incoming;
        return true;
    }

    /** GUI changes from a native back/close button return to the saved workspace. */
    public static boolean changingScreen(Minecraft mc, @Nullable Screen incoming) {
        if (switching) return false;
        var parent = dialogParent(incoming);
        if (active == null) {
            if (parent == null || mc.player == null || !(mc.screen instanceof InventoryDesktopScreen desktop))
                return false;
            var scope = AutomaticNativeScope.current();
            if (scope == null || scope.input() == null || parent != scope.screen()) return false;
            var view = new NativeContainerView(desktop, scope.screen(), mc.player.containerMenu, scope.input());
            if (view.beginDialog(mc, incoming, parent, true)) {
                active = view;
                mc.player.containerMenu = view.screen.getMenu();
            }
            return false;
        }
        if (incoming == null && isActive(mc)) { restore(mc); return true; }
        if (active.dialogs != null) {
            var change = active.dialogs.change(incoming, parent);
            if (change == NativeDialogPath.Change.RESTORE_DESKTOP) { restore(mc); return true; }
            retiring = active.presentation;
            retiringView = active;
            if (change == NativeDialogPath.Change.DETACH) {
                // A different server menu may already own the player. Never replace it.
                if (mc.player != null && mc.player.containerMenu == active.screen.getMenu())
                    mc.player.containerMenu = active.previousMenu;
                active = null;
            } else {
                active.presentation = incoming;
                if (incoming == active.screen) active.dialogs = null;
            }
            return false;
        }
        if (parent != null && isActive(mc) && active.beginDialog(mc, incoming, parent, false)) return false;
        // Native inventory tabs may install another server-owned menu (Aether,
        // Accessories) or return to a new InventoryScreen. Only follow the actual
        // menu assigned by the client packet listener, never a detached preview.
        if (isActive(mc) && mc.player != null && active.screen.getMenu() == mc.player.inventoryMenu
                && incoming instanceof AbstractContainerScreen<?> page
                && (page.getMenu() == mc.player.inventoryMenu
                    || page.getMenu().containerId > 0 && page.getMenu() == mc.player.containerMenu)) {
            retiring = active.presentation;
            retiringView = active;
            active.presentation = page;
            mc.player.containerMenu = page.getMenu();
            return false;
        }
        if (incoming != null && isActive(mc)
                && (!(incoming instanceof AbstractContainerScreen<?> container) || container.getMenu() == active.screen.getMenu())
                && (incoming == active.screen || com.salts_inventory_update.api.client.desktop.DesktopScreenInterceptors.continuesNativeView(active.screen, incoming))) {
            // Keep the original menu/context as the authenticated input owner, but
            // follow the actual page for E, Escape, the return tab and cleanup.
            retiring = active.presentation;
            retiringView = active;
            active.presentation = incoming;
            return false;
        }
        if (incoming == active.desktop) {
            if (mc.player != null) mc.player.containerMenu = active.previousMenu;
            retiring = active.presentation;
            retiringView = active;
            active = null;
        }
        return false;
    }

    public static void changedScreen() { if (!switching) { retiring = null; retiringView = null; } }

    public static void tick(Minecraft mc) {
        if (active == null) return;
        if (mc.player == null || mc.level == null || InventoryDesktopScreen.current(mc) != active.desktop) { reset(mc); return; }
        if (active.context.sessionId() > DesktopPackets.PLAYER_MENU_SESSION
                && InventoryDesktopScreen.sessionForNetworking(mc, active.context.sessionId()) == null) restore(mc);
    }

    public static void reset(Minecraft mc) {
        var view = active;
        boolean visible = view != null && mc.screen == view.presentation;
        if (view != null && mc.player != null && mc.player.containerMenu == view.screen.getMenu())
            mc.player.containerMenu = mc.player.inventoryMenu;
        active = null;
        retiring = view == null ? null : view.presentation;
        retiringView = view;
        switching = true;
        try { if (visible) mc.setScreen(null); }
        finally { retiring = null; retiringView = null; switching = false; DesktopTopTab.reset(); }
    }

    /** Cancel vanilla prediction and use the existing serialized, server-validated native click. */
    public static boolean click(Minecraft mc, int menuId, int slotId, int button, ClickType input) {
        if (!isActive(mc) || mc.player == null || active.nativePage()) return false;
        // Local pages use menu 0 for display slots. Those are never player inventory clicks.
        if (active.dialogs != null && menuId == 0) return true;
        if (active.screen.getMenu().containerId != menuId) return false;
        AbstractContainerMenu menu = active.screen.getMenu();
        var target = input();
        if (target == null) return false; // Legacy menus already use the ordinary native wire protocol.
        if (!DesktopItemSources.shouldRejectClick(mc.player, menu, slotId, button, input, menu.getCarried()))
            DesktopContainerClient.clickSlot(0, target.sessionId(), slotId, button, input, menu.getCarried());
        return true;
    }
}
