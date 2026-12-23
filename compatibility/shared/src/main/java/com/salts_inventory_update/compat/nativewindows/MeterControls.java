package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import io.netty.buffer.Unpooled;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The legacy SimpleChannel dispatches three message classes. Newer meters
 * use a single, menu-addressed action registry. Both execute on the real menu. */
final class MeterControls {
    static final String MOD = "energymeter";
    static final String MENU = "energymeter:meter";
    static final String MONITOR = "energymeter:monitor";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private MeterControls() {}

    static void bind(boolean legacy, BiConsumer<MenuType<AbstractContainerMenu>,
            DesktopServerPayloadHandler<AbstractContainerMenu>> register) {
        var type = NativeMenuSupport.type(MENU);
        if (type == null || !BOUND.add(type)) return;
        try {
            var owner = Class.forName(legacy ? "com.github.almostreliable.energymeter.meter.MeterContainer"
                    : "com.almostreliable.energymeter.menu.MeterMenu");
            var decode = legacy ? forge() : modern(owner);
            register.accept(type, c -> handle(c, owner, decode));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind Energy Meter actions", failure);
        }
    }

    private interface Read {
        Action read(FriendlyByteBuf data, AbstractContainerMenu menu) throws ReflectiveOperationException;
    }

    private interface Action {
        void invoke(ServerPlayer player) throws ReflectiveOperationException;
    }

    private static Read modern(Class<?> owner) throws ReflectiveOperationException {
        var receive = owner.getMethod("receiveClientData", ServerPlayer.class, CompoundTag.class);
        return (data, menu) -> {
            if (data.readInt() != menu.containerId) return null;
            var tag = data.readNbt();
            if (tag == null || !tag.contains("id") || !tag.contains("payload")) return null;
            return player -> receive.invoke(menu, player, tag);
        };
    }

    private record Legacy(Object packet, Method decode, Method handle) {}

    private static Read forge() throws ReflectiveOperationException {
        String[] actions = {"AccuracyUpdatePacket", "IOUpdatePacket", "SettingUpdatePacket"};
        Legacy[] handlers = new Legacy[actions.length];
        for (int i = 0; i < actions.length; i++) {
            var type = Class.forName("com.github.almostreliable.energymeter.network.packets." + actions[i]);
            handlers[i] = new Legacy(type.getConstructor().newInstance(), type.getMethod("decode", FriendlyByteBuf.class),
                    type.getMethod("handlePacket", type, ServerPlayer.class));
        }
        return (data, menu) -> {
            int id = data.readVarInt();
            if (id < 1 || id > handlers.length || data.readableBytes() != (id == 3 ? 4 : 8)) return null;
            var handler = handlers[id - 1];
            Object message;
            try {
                message = handler.decode.invoke(handler.packet, data);
            } catch (InvocationTargetException badValue) {
                if (badValue.getCause() instanceof IndexOutOfBoundsException) return null;
                throw badValue;
            }
            return player -> handler.handle.invoke(handler.packet, message, player);
        };
    }

    private static void handle(DesktopServerPayloadContext<AbstractContainerMenu> c, Class<?> owner, Read decode) {
        var player = c.player();
        if (!c.visible() || player.isSpectator() || !owner.isInstance(c.menu()) || !c.menu().stillValid(player)) return;
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(c.data()));
        Action action;
        try {
            action = decode.read(data, c.menu());
            if (action == null || data.isReadable()) {
                c.reject("Invalid Energy Meter action");
                return;
            }
        } catch (IndexOutOfBoundsException | io.netty.handler.codec.DecoderException malformed) {
            c.reject("Truncated Energy Meter action");
            return;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot decode Energy Meter control", failure);
        } finally {
            data.release();
        }
        DesktopSessions.withSessionTransition(player, c.sessionId(), () -> {
            try {
                action.invoke(player);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot apply Energy Meter control", failure);
            }
        });
        c.broadcastChanges();
    }
}
