package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The station owns discovery, filter versions, view requests, origin refunds and recipe filling. */
final class StationSupport {
    static final String MOD = CraftingGridActions.STATIONS;
    static final String ID = MOD + ":crafting_station";
    static final String ROOT = "com.breakinblocks.justenoughcraftingtables.";
    static final String MENU = ROOT + "menu.StationMenu";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private StationSupport() {}

    static void initialize() {
        DesktopEnvironment.onServerStarting(server -> register());
    }

    // Both logical sides need the same native payload allowlist.
    static synchronized void register() {
        var type = NativeMenuSupport.type(ID);
        if (type == null || !BOUND.add(type)) return;
        try {
            Method write = Class.forName(MENU).getMethod("writeOpenData", StationPackets.BUFFER);
            NativeMenuSupport.bindNative(type, true, menu -> menu.slots.size(), StationSupport::prepareView);
            NativeMenuSupport.support(type, MENU, true);
            DesktopServerApi.registerOpeningData(type, (player, menu, buffer) -> {
                try { write.invoke(menu, buffer); }
                catch (ReflectiveOperationException failure) { throw new IllegalStateException("Station opening data", failure); }
            });
            StationPackets.register(type);
            DesktopServerPayloadHandler<?> tweaks = DesktopServerApi.findPayloadHandler(
                    MenuType.CRAFTING, ReviewedNativeWindows.CRAFTING_TWEAKS);
            if (tweaks instanceof CraftingGridActions grids)
                DesktopServerApi.registerNativePayload(type, ReviewedNativeWindows.CRAFTING_TWEAKS, grids::handleTable);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported crafting station protocol", failure);
        }
    }

    // JECT deliberately replaces slots 10..63 in initializeContents with its
    // client window. Its first ViewState can arrive before the desktop menu
    // exists. Seed the brand new window from the server's opening snapshot.
    // Later side, page and filter changes stay entirely under JECT's control.
    private static void prepareView(AbstractContainerMenu menu, List<ItemStack> items) {
        if (items.size() != 100 || menu.slots.size() != 100 || !menu.getClass().getName().equals(MENU)) return;
        for (int i = 10; i < 64; i++) {
            var slot = menu.getSlot(i);
            if (slot.isActive() && !items.get(i).isEmpty()) slot.set(items.get(i).copy());
        }
    }

    // RecipeFill may scan all player cells. Never let a template consume a protected item source.
    static boolean permitsFill(Player player, List<?> templates) {
        if (player == null || player.isSpectator() || templates.isEmpty() || templates.size() > 9) return false;
        for (Object template : templates)
            if (!(template instanceof ItemStack stack) || DesktopItemSources.matchesLockedSource(player, stack)) return false;
        return true;
    }

    /** Only codecs explicitly registered for this menu can reach this method. */
    static void receive(DesktopServerPayloadContext<AbstractContainerMenu> context, Object packet) {
        var menu = context.menu();
        // stillValid checks the same dimension, station block entity identity and reach.
        if (!context.visible() || menu.containerId != context.sessionId()
                || !menu.getClass().getName().equals(MENU) || context.player().isSpectator()
                || !menu.stillValid(context.player())) return;
        var type = packet.getClass();
        try {
            boolean fragment = type.getName().equals(ROOT + "net.ViewFragmentPayload");
            var addressed = fragment ? type.getMethod("view").invoke(packet) : packet;
            if ((int) addressed.getClass().getMethod("containerId").invoke(addressed) != menu.containerId) return;
            if (fragment) menu.getClass().getMethod("handleViewFragment", type).invoke(menu, packet);
            else if (type.getName().equals(ROOT + "net.ViewPayload")) {
                var request = type.getMethod("request");
                menu.getClass().getMethod("handleViewRequest", int.class, int.class, request.getReturnType()).invoke(menu,
                    type.getMethod("requestId").invoke(packet), type.getMethod("sidesVersion").invoke(packet), request.invoke(packet));
            } else if (type.getName().equals(ROOT + "net.FillRecipePayload")) {
                if (!context.carriedStack().isEmpty() || !permitsFill(context.player(),
                        (List<?>) type.getMethod("templates").invoke(packet))) return;
                menu.getClass().getMethod("handleFill", type).invoke(menu, packet);
            } else throw new IllegalArgumentException("Unexpected station packet " + type);
            context.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Station action " + type, failure);
        }
    }
}
