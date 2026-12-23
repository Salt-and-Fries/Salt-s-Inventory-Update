package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.container.BaseContainerMenu;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.netty.buffer.Unpooled;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.network.NetworkDirection;

public final class ClassicWindows {
    public static final ResourceLocation ACTION = ResourceIds.of("salts_inventory_compat", "refined_classic/action");
    static final ResourceLocation UPDATE = ResourceIds.of("salts_inventory_compat", "refined_classic/update");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    private static final List<String> MENUS = List.of(
            "controller", "grid", "detector", "exporter", "external_storage", "filter", "importer", "network_transmitter",
            "relay", "disk_drive", "storage_block", "fluid_storage_block", "security_manager", "interface",
            "fluid_interface", "wireless_transmitter", "storage_monitor", "constructor", "destructor",
            "disk_manipulator", "crafter", "crafter_manager", "crafting_monitor", "wireless_crafting_monitor");
    private static final ThreadLocal<BaseContainerMenu> OBSERVER = new ThreadLocal<>();

    private ClassicWindows() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register("refinedstorage", ClassicWindows::install));
    }

    static synchronized Set<MenuType<?>> install() {
        var types = new LinkedHashSet<MenuType<?>>();
        for (String id : MENUS) {
            var type = NativeMenuSupport.type("refinedstorage:" + id);
            if (type == null) continue;
            types.add(type);
            if (INSTALLED.add(type)) {
                DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> input = ClassicWindows::handle;
                DesktopServerApi.registerNativePayload(type, ACTION, input);
            }
        }
        return Set.copyOf(types);
    }

    private static void handle(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        try {
            int id = data.isReadable() ? data.readUnsignedByte() : -1;
            if (!(context.menu() instanceof BaseContainerMenu menu) || id < 0 || id >= ClassicPackets.ACTIONS.size()) {
                context.reject("Unknown Refined Storage control");
                return;
            }
            var action = ClassicPackets.ACTIONS.get(id);
            var player = context.player();
            if (!action.owner().isInstance(menu)
                    || !ClassicActions.allowed(player, menu, action.type(), new FriendlyByteBuf(data.duplicate()))) {
                context.reject("Refined Storage control does not belong to this menu");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
                menu.setCarried(context.carriedStack());
                action.receive(data, player.connection.connection, NetworkDirection.PLAY_TO_SERVER);
                if (DesktopSessions.hasOpenSessionMatching(player, open -> open == menu))
                    context.setCarriedStack(menu.getCarried());
            });
            context.broadcastChanges();
        } finally {
            data.release();
        }
    }

    /** A shared storage cache can call two listeners during one action.
     * The observer's menu takes precedence over the initiating session. */
    public static void observing(BaseContainerMenu menu, Runnable operation) {
        var previous = OBSERVER.get();
        OBSERVER.set(menu);
        try {
            operation.run();
        } finally {
            if (previous == null) OBSERVER.remove();
            else OBSERVER.set(previous);
        }
    }

    public static boolean send(ServerPlayer player, Object message) {
        int id = ClassicPackets.find(ClassicPackets.UPDATES, message);
        if (id < 0) return false;
        var observed = OBSERVER.get();
        var menu = observed != null ? observed : DesktopSessions.activeNetworkMenu(player).orElse(null);
        var packet = ClassicPackets.UPDATES.get(id);
        if (!packet.owner().isInstance(menu) || !DesktopSessions.hasOpenSessionMatching(player, open -> open == menu))
            return false;
        ClassicChunks.send(packet.encode(id, message),
                bytes -> DesktopSessions.sendSessionPayload(player, menu.containerId, UPDATE, bytes));
        return true;
    }
}
