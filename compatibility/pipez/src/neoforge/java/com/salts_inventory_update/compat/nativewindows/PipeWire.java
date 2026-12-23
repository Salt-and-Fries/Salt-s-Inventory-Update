package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.compat.nativewindows.PipeSessions.Control;
import de.maxhenkel.pipez.corelib.net.Message;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import java.lang.reflect.Proxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

final class PipeWire {
    static void register(MenuType<AbstractContainerMenu> type, boolean editor) {
        for (Control action : Control.values()) {
            if (action.accepts(editor)) DesktopServerApi.registerNativePayload(type, action.create.get().type().id(),
                    c -> PipeSessions.receive(c, action));
        }
    }

    static Control control(Control channel, FriendlyByteBuf data) { return channel; }

    static Message<?> decode(Message<?> packet, FriendlyByteBuf bytes, ServerPlayer player) {
        return packet.fromBytes(new RegistryFriendlyByteBuf(bytes, player.registryAccess()));
    }

    static void execute(Message<?> packet, ServerPlayer player) {
        // The seven original handlers only ask for the sender. They already run on the server thread.
        var context = (IPayloadContext) Proxy.newProxyInstance(IPayloadContext.class.getClassLoader(),
                new Class<?>[]{IPayloadContext.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "player" -> player;
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "toString" -> "Pipez menu context";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        packet.executeServerSide(context);
    }
}
