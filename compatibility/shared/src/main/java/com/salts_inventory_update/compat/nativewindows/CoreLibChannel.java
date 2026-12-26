package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** SuperMartijn642's Core Lib uses one channel per mod, with the discriminator
 * assigned at registration. Resolve that table once. Callers select exactly
 * which classes and arguments are valid for the owning menu before dispatch. */
final class CoreLibChannel {
    private static final String NETWORK = "com.supermartijn642.core.network.";
    private final Map<Class<?>, Integer> indices;
    private final boolean legacyForge;
    private final ContextFactory context;
    private final Method verify;
    private final Method handle;

    private interface ContextFactory {
        Object create(ServerPlayer player) throws ReflectiveOperationException;
    }

    CoreLibChannel(String modClass) throws ReflectiveOperationException {
        var channel = Class.forName(modClass).getField("CHANNEL").get(null);
        var table = channel.getClass().getDeclaredField("packetsByClass");
        table.setAccessible(true);
        var mapping = new HashMap<Class<?>, Integer>();
        for (var entry : ((Map<?, ?>) table.get(channel)).entrySet()) {
            mapping.put((Class<?>) entry.getKey(), (Integer) ForeignMenuAccess.invoke(entry.getValue(), "index"));
        }
        indices = Map.copyOf(mapping);
        var packet = Class.forName(NETWORK + "BasePacket");
        var type = Class.forName(NETWORK + "PacketContext");
        verify = packet.getMethod("verify", type);
        handle = packet.getMethod("handle", type);
        var constructors = type.getConstructors();
        if (constructors.length != 1) throw new NoSuchMethodException("Unexpected Core Lib context constructors");
        var receiver = constructors[0];
        var parameters = receiver.getParameterTypes();
        legacyForge = parameters[0].getName().equals("net.minecraftforge.network.NetworkEvent$Context");
        if (legacyForge) {
            var direction = Class.forName("net.minecraftforge.network.NetworkDirection");
            var inbound = direction.getField("PLAY_TO_SERVER").get(null);
            var event = parameters[0].getDeclaredConstructor(Connection.class, direction, int.class);
            event.setAccessible(true);
            // Forge exposes the connection publicly. Resolve its type across
            // named and production mappings rather than matching its field name.
            var connection = java.util.Arrays.stream(net.minecraft.server.network.ServerGamePacketListenerImpl.class.getFields())
                    .filter(field -> field.getType() == Connection.class).findFirst()
                    .orElseThrow(() -> new NoSuchFieldException("Forge server connection"));
            context = player -> receiver.newInstance(event.newInstance(connection.get(player.connection), inbound, 0));
        } else if (parameters.length == 3 && parameters[0].getName().equals("com.supermartijn642.core.CoreSide")) {
            var side = parameters[0].getField("SERVER").get(null);
            context = player -> receiver.newInstance(side, player, player.level().getServer());
        } else {
            var name = channel.getClass().getDeclaredField("channelName");
            name.setAccessible(true);
            var id = name.get(channel);
            var neo = Class.forName("net.neoforged.neoforge.network.handling.ServerPayloadContext");
            var source = java.util.Arrays.stream(neo.getConstructors())
                    .filter(ctor -> ctor.getParameterCount() == 2 && ctor.getParameterTypes()[1] == name.getType())
                    .findFirst().orElseThrow(() -> new NoSuchMethodException("NeoForge server payload context"));
            context = player -> receiver.newInstance(source.newInstance(player.connection, id));
        }
    }

    /** Widget buttons send either a discriminator alone (held item) or an
     * undimensioned block position. Only allow the owning menu's actions. */
    DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> controls(
            String menuClass, String prefix, Set<String> names, String positionGetter) throws ReflectiveOperationException {
        boolean held = positionGetter == null;
        var actions = new HashMap<Integer, Constructor<?>>();
        for (String name : names) {
            var message = Class.forName(prefix + name);
            actions.put(index(message), held ? message.getConstructor() : message.getConstructor(BlockPos.class));
        }
        return context -> {
            var player = context.player();
            var menu = context.menu();
            if (!context.visible() || player.isSpectator() || !menu.getClass().getName().equals(menuClass)
                    || !menu.stillValid(player)) return;
            var data = ByteBuffer.wrap(context.data());
            var action = actions.get(readIndex(data));
            if (action == null || data.remaining() != (held ? 0 : 9)) return;
            var pos = held ? null : (BlockPos) ForeignMenuAccess.invoke(menu, positionGetter);
            if (!held && (pos == null || data.getLong() != pos.asLong() || data.get() != 0
                    || !pos.closerToCenterThan(player.position(), 8))) return;
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
                try {
                    receive(held ? action.newInstance() : action.newInstance(pos), player);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Cannot apply widget control for " + menuClass, error);
                }
            });
            context.broadcastChanges();
        };
    }

    int readIndex(ByteBuffer data) {
        // Forge wraps every Core Lib message in SimpleChannel's sole Payload
        // discriminator. The following four-byte action is common to all loaders.
        if (legacyForge && (!data.hasRemaining() || data.get() != 0)) return -1;
        return data.remaining() >= Integer.BYTES ? data.getInt() : -1;
    }

    int index(Class<?> packet) {
        var id = indices.get(packet);
        if (id == null) throw new IllegalStateException("Unregistered Core Lib action " + packet.getName());
        return id;
    }

    void receive(Object packet, ServerPlayer player) throws ReflectiveOperationException {
        var source = context.create(player);
        if ((boolean) verify.invoke(packet, source)) handle.invoke(packet, source);
    }
}
