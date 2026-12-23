package com.salts_inventory_update.compat.dank;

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
import java.nio.ByteBuffer;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import tfar.dankstorage.menu.AbstractDankMenu;
import tfar.dankstorage.menu.ChangeFrequencyMenu;
import tfar.dankstorage.network.IModPacket;
import tfar.dankstorage.network.client.S2CSendGhostSlotPacket;
import tfar.dankstorage.network.server.C2SLockSlotPacket;
import tfar.dankstorage.network.server.C2SModPacket;
import tfar.dankstorage.network.server.C2SSetFrequencyPacket;

/** Both legacy loaders use the same message bodies but different outer transports.
 * Intercept only the two in-menu senders, retaining the publisher's codecs and actions. */
public final class DankWindows {
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    public static final ResourceLocation FREQUENCY = ResourceIds.of("salts_inventory_compat", "dankstorage/frequency");
    public static final ResourceLocation LOCK = ResourceIds.of("salts_inventory_compat", "dankstorage/lock");
    private static final ResourceLocation GHOST = ResourceIds.of("salts_inventory_compat", "dankstorage/ghost");
    static final String GHOST_CHANNEL = GHOST.toString();

    private DankWindows() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("dankstorage", DankWindows::install));
    }

    static synchronized Set<MenuType<?>> install() {
        var result = new LinkedHashSet<MenuType<?>>();
        register(result, "change_frequency", false);
        for (int tier = 1; tier <= 7; tier++) {
            register(result, "portable_dank_" + tier, true);
            register(result, "dank_" + tier, true);
        }
        return Set.copyOf(result);
    }

    private static void register(Set<MenuType<?>> result, String path, boolean inventory) {
        var type = NativeMenuSupport.type("dankstorage:" + path);
        if (type == null) return;
        result.add(type);
        if (!INSTALLED.add(type)) return;
        NativeMenuSupport.bindNative(type, false);
        com.salts_inventory_update.api.desktop.DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> action = DankWindows::handle;
        DesktopServerApi.registerNativePayload(type, FREQUENCY, action);
        if (inventory) DesktopServerApi.registerNativePayload(type, LOCK, action);
    }

    private static void handle(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        byte[] data = context.data();
        boolean lock = LOCK.equals(context.channel());
        if (data.length != (lock ? 4 : 5) || !(context.menu() instanceof AbstractDankMenu
                || context.menu() instanceof ChangeFrequencyMenu)) {
            context.reject("Invalid Dank Storage action");
            return;
        }
        if (lock) {
            int slot = ByteBuffer.wrap(data).getInt();
            if (!(context.menu() instanceof AbstractDankMenu menu) || slot < 0 || slot >= menu.rows * 9) {
                context.reject("Invalid Dank Storage lock target");
                return;
            }
        }
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        C2SModPacket packet;
        try {
            packet = lock ? new C2SLockSlotPacket(buffer) : new C2SSetFrequencyPacket(buffer);
        } finally {
            buffer.release();
        }
        DesktopSessions.withSessionTransition(context.player(), context.sessionId(),
                () -> packet.handleServer(context.player()));
        context.broadcastChanges();
    }

    public static byte[] encode(IModPacket packet) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            packet.write(buffer);
            byte[] result = new byte[buffer.readableBytes()];
            buffer.readBytes(result);
            return result;
        } finally {
            buffer.release();
        }
    }

    static boolean sendGhost(ServerPlayer player, int owner, int slot, ItemStack stack) {
        return DesktopSessions.sendSessionPayload(player, owner, GHOST,
                encode(new S2CSendGhostSlotPacket(owner, slot, stack)));
    }

    static S2CSendGhostSlotPacket decodeGhost(Player player, byte[] data) {
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            return new S2CSendGhostSlotPacket(buffer);
        } finally {
            buffer.release();
        }
    }
}
