package com.salts_inventory_update.compat.ae2.nativeview;

import static com.salts_inventory_update.compat.ae2.menu.AdvancedAeProtocol.ADDON;
import static com.salts_inventory_update.compat.ae2.menu.AdvancedAeProtocol.LIB;
import static com.salts_inventory_update.compat.ae2.menu.AdvancedAeProtocol.PACKET;
import static com.salts_inventory_update.compat.ae2.menu.AdvancedAeProtocol.owns;
import static com.salts_inventory_update.compat.ae2.nativeview.AddonFields.field;

import appeng.api.config.Setting;
import appeng.api.util.IConfigurableObject;
import appeng.core.sync.BasePacket;
import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.ae2.menu.AdvancedAeProtocol;
import com.salts_inventory_update.compat.ae2.menu.AdvancedArmorSlots;
import com.salts_inventory_update.compat.ae2.menu.DesktopMenuUpdatePacket;
import com.salts_inventory_update.compat.ae2.menu.DesktopNativeTransport;
import com.salts_inventory_update.compat.ae2.menu.MenuPacketScope;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Forge 15 uses an independent addon protocol. Keep its native codecs and
 * handlers, but address them through the desktop's existing AE packet queue. */
public final class AdvancedAePackets extends BasePacket {
    public static final ResourceLocation CHANNEL = ResourceIds.of("salts_inventory_compat", "advanced_ae/menu");
    private static final String CONFIG = AdvancedAeProtocol.configAction(false);
    private static final String TANK = LIB + "network.serverPacket.FluidTankItemUsePacket";
    private static final Map<String, String> MENUS = AdvancedAeProtocol.forgeActions();
    private static final Map<String, List<AdvancedAeProtocol.Callback>> CALLBACKS = AdvancedAeProtocol.forgeUpdates();
    private static final List<String> ACTIONS = Stream.concat(MENUS.keySet().stream(), Stream.of(CONFIG)).sorted().toList();
    private static final List<String> UPDATES = CALLBACKS.keySet().stream().sorted().toList();

    private record Codec(Constructor<?> constructor, Method write) {}
    private static final ClassValue<Codec> CODECS = new ClassValue<>() {
        @Override protected Codec computeValue(Class<?> type) {
            try {
                var write = type.getDeclaredMethod("write", FriendlyByteBuf.class);
                write.setAccessible(true);
                return new Codec(type.getConstructor(FriendlyByteBuf.class), write);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Missing native Forge codec for " + type.getName(), e);
            }
        }
    };

    private final Object packet;

    private AdvancedAePackets(Object packet) {
        this.packet = packet;
    }

    public static boolean armorMenu(AEBaseMenu menu) {
        return menu.getClass().getName().equals(ADDON + "gui.QuantumArmorConfigMenu");
    }

    public static void requestArmorState(AEBaseMenu menu) {
        // 1.3.6 calls updateClient during construction, before either end
        // has a desktop session ID. Repeat its own request after binding.
        try {
            menu.getClass().getMethod("updateClient").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot request Quantum Armor upgrades", failure);
        }
    }

    public static boolean clientSend(Object packet) {
        if (!(MenuPacketScope.current() instanceof AEBaseMenu menu) || menu.desktopSyncId() == null
                || !menu.getClass().getName().startsWith(ADDON + "gui.")
                || !ACTIONS.contains(packet.getClass().getName())) return false;
        menu.sendPacketToServer(new AdvancedAePackets(packet));
        return true;
    }

    public static boolean serverSend(Object packet, ServerPlayer player) {
        if (!(DesktopSessions.activeNetworkMenu(player).orElse(null) instanceof AEBaseMenu menu)
                || menu.desktopSyncId() == null || menu.getPlayer() != player
                || !menu.getClass().getName().startsWith(ADDON + "gui.")
                || !CALLBACKS.containsKey(packet.getClass().getName())) return false;
        DesktopNativeTransport.sendUpdate(menu, menu.desktopSyncId(), new AdvancedAePackets(packet));
        return true;
    }

    public byte[] encode(boolean action) {
        var id = (action ? ACTIONS : UPDATES).indexOf(packet.getClass().getName());
        if (id < 0) throw new IllegalArgumentException("Wrong Advanced AE packet direction");
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeByte(id);
            CODECS.get(packet.getClass()).write.invoke(packet, buffer);
            int limit = action ? DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES : DesktopMenuUpdatePacket.MAX_DATA_BYTES;
            if (buffer.readableBytes() > limit) throw new IllegalArgumentException("Advanced AE payload too large");
            var data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return data;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot encode Advanced AE payload", failure);
        } finally {
            buffer.release();
        }
    }

    public static AdvancedAePackets decode(boolean action, byte[] data) {
        var names = action ? ACTIONS : UPDATES;
        int limit = action ? DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES : DesktopMenuUpdatePacket.MAX_DATA_BYTES;
        if (data.length == 0 || data.length > limit || Byte.toUnsignedInt(data[0]) >= names.size())
            throw new IllegalArgumentException("Invalid Advanced AE payload");
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            var type = Class.forName(names.get(buffer.readUnsignedByte()));
            var packet = CODECS.get(type).constructor.newInstance(buffer);
            if (buffer.isReadable()) throw new IllegalArgumentException("Trailing Advanced AE packet data");
            return new AdvancedAePackets(packet);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalArgumentException("Cannot decode Advanced AE payload", failure);
        } finally {
            buffer.release();
        }
    }

    public static boolean accepts(AEBaseMenu menu, Object packet) {
        var name = packet.getClass().getName();
        if (name.equals(CONFIG)) {
            return menu.getClass().getName().startsWith(ADDON + "gui.") && "advanced_ae".equals(field(packet, "modId"))
                    && menu.getTarget() instanceof IConfigurableObject host
                    && field(packet, "option") instanceof Setting<?> option && host.getConfigManager().hasSetting(option);
        }
        var expected = MENUS.get(name);
        if (expected == null || !owns(menu, ADDON + "gui." + expected)) return false;
        if (name.equals(AdvancedAeProtocol.ARMOR_STYLE)) return AdvancedArmorSlots.accepts(menu, field(packet, "slots"));
        if (name.equals(TANK)) {
            int index = (int) field(packet, "index"), button = (int) field(packet, "button");
            return (index == 0 || index == 1) && (button == 0 || button == 1);
        }
        return true;
    }

    @Override public void serverPacketData(ServerPlayer player) {
        if (!(DesktopSessions.activeNetworkMenu(player).orElse(null) instanceof AEBaseMenu menu)
                || player.containerMenu != menu || !accepts(menu, packet))
            throw new IllegalArgumentException("Advanced AE action does not belong to this menu");
        try {
            packet.getClass().getMethod("serverPacketData", ServerPlayer.class).invoke(packet, player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot dispatch Advanced AE action", failure);
        }
    }

    /** The native client handler uses Minecraft.screen, which owns the entire desktop. */
    public void apply(Object screen) {
        var name = packet.getClass().getName();
        var callbacks = CALLBACKS.get(name);
        if (name.equals(PACKET + "QuantumCrafterTerminalPacket")) {
            deliver(screen, callbacks.get((boolean) field(packet, "fullUpdate") ? 0 : 1));
        } else {
            for (var callback : callbacks) deliver(screen, callback);
        }
    }

    private void deliver(Object screen, AdvancedAeProtocol.Callback callback) {
        if (!owns(screen, ADDON + "client.gui." + callback.screen())) return;
        var names = callback.fields();
        var values = new Object[names.length];
        var types = new Class<?>[names.length];
        try {
            for (int i = 0; i < names.length; i++) {
                types[i] = names[i].equals("dirMap") ? java.util.HashMap.class
                        : packet.getClass().getDeclaredField(names[i]).getType();
                values[i] = AddonFields.optionalField(packet, names[i]);
            }
            if (callback.method().equals("playDownSound")) {
                Class.forName(AdvancedAeProtocol.soundOwner(false)).getMethod(callback.method(), types).invoke(null, values);
            } else {
                screen.getClass().getMethod(callback.method(), types).invoke(screen, values);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot apply Advanced AE update " + callback.method(), failure);
        }
    }
}
