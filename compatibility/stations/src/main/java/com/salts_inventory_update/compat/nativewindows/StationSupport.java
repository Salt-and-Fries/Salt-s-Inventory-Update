package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Method;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The station owns discovery, filter versions, view requests, origin refunds and recipe filling. */
final class StationSupport {
    static final String MOD = "justenoughcraftingtables";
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
            NativeMenuSupport.support(type, MENU, true);
            DesktopServerApi.registerOpeningData(type, (player, menu, buffer) -> {
                try { write.invoke(menu, buffer); }
                catch (ReflectiveOperationException failure) { throw new IllegalStateException("Station opening data", failure); }
            });
            StationPackets.register(type);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported crafting station protocol", failure);
        }
    }

    /** Only codecs explicitly registered for this menu can reach this method. */
    static void receive(DesktopServerPayloadContext<AbstractContainerMenu> context, Object packet) {
        var menu = context.menu();
        if (!menu.getClass().getName().equals(MENU) || context.player().isSpectator()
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
            } else if (type.getName().equals(ROOT + "net.FillRecipePayload"))
                menu.getClass().getMethod("handleFill", type).invoke(menu, packet);
            else throw new IllegalArgumentException("Unexpected station packet " + type);
            context.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Station action " + type, failure);
        }
    }
}
