package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.core.sync.BasePacket;
import appeng.core.sync.packets.FillCraftingGridFromRecipePacket;
import appeng.core.sync.packets.InventoryActionPacket;
import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import com.salts_inventory_update.compat.ae2.menu.MenuPacketScope;
import java.util.function.Supplier;
import com.salts_inventory_update.compat.ae2.menu.DesktopNativeTransport;

/** Native signature adapter; ordinary AE2 widgets keep their original transport. */
public final class NativeMenuPacketScope {
    private NativeMenuPacketScope() { }
    public static <T> T call(AEBaseMenu menu, Supplier<T> action) { return MenuPacketScope.call(menu, action); }
    public static void run(AEBaseMenu menu, Runnable action) { MenuPacketScope.run(menu, action); }
    /** AE2 15's recipe helpers and some addon widgets bypass AEBaseMenu entirely. */
    public static boolean routeDirect(BasePacket packet) {
        if (!(MenuPacketScope.current() instanceof AEBaseMenu menu) || menu.desktopSyncId() == null) return false;
        boolean recipe = menu instanceof NativeRecipeMenu.Network
                && (packet instanceof FillCraftingGridFromRecipePacket || packet instanceof InventoryActionPacket);
        if (!recipe && !ExtendedAePackets.supports(menu)
                && !menu.getClass().getName().startsWith("com.almostreliable.merequester.")) return false;
        menu.sendPacketToServer(packet);
        return true;
    }

    public static void send(BasePacket packet) {
        MenuPacketScope.send(packet, (menu, action) -> ((AEBaseMenu) menu).sendPacketToServer(action),
                DesktopNativeTransport::sendDefault);
    }
}
