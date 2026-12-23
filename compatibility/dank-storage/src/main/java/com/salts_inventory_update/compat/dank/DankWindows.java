package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import tfar.dankstorage.menu.ChangeFrequencyMenu;
import tfar.dankstorage.menu.DankMenu;
import tfar.dankstorage.network.server.C2SLockSlotPacket;
import tfar.dankstorage.network.server.C2SModPacket;
import tfar.dankstorage.network.server.C2SSetFrequencyPacket;

/** Portable and docked bags share the tier menus and the publisher's server operations. */
public final class DankWindows {
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private DankWindows() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("dankstorage", DankWindows::install));
    }

    static synchronized Set<MenuType<?>> install() {
        var available = new LinkedHashSet<MenuType<?>>();
        for (int tier = 0; tier <= 7; tier++) {
            boolean repair = tier == 0;
            var type = NativeMenuSupport.type("dankstorage:" + (repair ? "change_frequency" : "dank_" + tier));
            if (type == null) continue;
            available.add(type);
            if (!INSTALLED.add(type)) continue;
            NativeMenuSupport.support(type, (repair ? ChangeFrequencyMenu.class : DankMenu.class).getName(), false);
            // The edit box sends a validation request for each change; saving can then
            // replace the menu. Keep both actions in order against the original session.
            DesktopServerApi.registerNativePayload(type, C2SSetFrequencyPacket.TYPE.id(),
                    receiver(C2SSetFrequencyPacket.STREAM_CODEC));
            if (!repair) DesktopServerApi.registerNativePayload(type, C2SLockSlotPacket.TYPE.id(),
                    receiver(C2SLockSlotPacket.STREAM_CODEC));
        }
        return Set.copyOf(available);
    }

    private static <P extends C2SModPacket> DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> receiver(
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec) {
        return context -> {
            P packet = DesktopPayloadCodecs.decode(context.player().registryAccess(), codec, context.data());
            var owner = context.menu();
            if (!(owner instanceof DankMenu || owner instanceof ChangeFrequencyMenu)
                    || (packet instanceof C2SLockSlotPacket lock && (!(owner instanceof DankMenu bag)
                    || lock.slot() < 0 || lock.slot() >= bag.dankInventory.slotCount()))) {
                context.reject("Invalid Dank Storage menu or lock target");
                return;
            }
            DesktopSessions.withSessionTransition(context.player(), context.sessionId(),
                    () -> packet.handleServer(context.player()));
            context.broadcastChanges();
        };
    }
}
