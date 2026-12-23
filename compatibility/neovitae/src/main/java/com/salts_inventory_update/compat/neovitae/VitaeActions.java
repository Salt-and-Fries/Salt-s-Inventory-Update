package com.salts_inventory_update.compat.neovitae;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import io.netty.handler.codec.DecoderException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

/** Use the publisher's codecs, limits and handlers. Only admit the channels owned by each editor. */
final class VitaeActions {
    private static final String NETWORK = VitaeMenus.ROOT + "network.";

    private VitaeActions() {}

    static void install(MenuType<AbstractContainerMenu> type, String name) {
        switch (name) {
            case "routing_node" -> bind(type, name, "RoutingNode", "RoutingNodeSetGhost",
                    "RoutingNodeSetFluidGhost", "RoutingNodeSetAmount", "RoutingNodeSetComponents");
            case "sigil_holding" -> bind(type, name, "SigilHoldingSelection");
            case "arc_menu", "hellfire_forge", "teleposer", "tabula_vitae", "sanguine_crafter" -> {
                bind(type, name, "SetSideConfig", "SetOutputFace", "PasteSideConfig");
                if (name.equals("sanguine_crafter"))
                    bind(type, name, "SanguineCrafterSetting", "SanguineCrafterTemplate");
            }
        }
    }

    // NVPayloads keeps its play handlers private. Resolve them once, using the
    // same exact payload class for its TYPE, codec and handler on each release.
    @SuppressWarnings("unchecked")
    private static void bind(MenuType<AbstractContainerMenu> type, String menu, String... actions) {
        try {
            Class<?> handlers = Class.forName(NETWORK + "NVPayloads");
            Field node = menu.equals("routing_node")
                    ? Class.forName(VitaeMenus.ROOT + "menu.RoutingNodeMenu").getField("tile") : null;
            for (String action : actions) {
                Class<?> packet = Class.forName(NETWORK + action + "Payload");
                var id = (CustomPacketPayload.Type<?>) packet.getField("TYPE").get(null);
                var codec = (StreamCodec<? super RegistryFriendlyByteBuf, CustomPacketPayload>)
                        packet.getField("STREAM_CODEC").get(null);
                var handler = handlers.getDeclaredMethod("handle" + action, packet, IPayloadContext.class);
                handler.setAccessible(true);
                Method position = menu.equals("sigil_holding") ? null : packet.getMethod("pos");
                DesktopServerApi.registerNativePayload(type, id.id(),
                        (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
                    var player = context.player();
                    var owner = context.menu();
                    if (!context.visible() || player.isSpectator() || !owner.stillValid(player)) {
                        context.reject("Inactive Neo Vitae menu");
                        return;
                    }
                    CustomPacketPayload request;
                    try {
                        request = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
                    } catch (DecoderException | IllegalArgumentException | IndexOutOfBoundsException invalid) {
                        context.reject("Invalid Neo Vitae request");
                        return;
                    }
                    try {
                        if (position != null) {
                            Object tile = node == null ? ForeignMenuAccess.invoke(owner, "getTile") : node.get(owner);
                            var pos = (BlockPos) position.invoke(request);
                            if (!(tile instanceof BlockEntity block) || block.isRemoved()
                                    || !block.getBlockPos().equals(pos) || !pos.closerToCenterThan(player.position(), 8)
                                    || player.level().getBlockEntity(pos) != block) {
                                context.reject("Neo Vitae request does not belong to the open block");
                                return;
                            }
                        }
                    } catch (ReflectiveOperationException failure) {
                        throw new IllegalStateException("Cannot read the Neo Vitae action owner", failure);
                    }
                    DesktopSessions.withSessionTransition(player, context.sessionId(), () ->
                            dispatch(handler, request, new ServerPayloadContext(player.connection, id.id())));
                    context.broadcastChanges();
                });
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Neo Vitae handler for " + menu, failure);
        }
    }

    private static void dispatch(Method handler, CustomPacketPayload packet, IPayloadContext context) {
        try {
            handler.invoke(null, packet, context);
        } catch (InvocationTargetException failure) {
            throw new IllegalStateException("Neo Vitae action failed: " + packet.type(), failure.getCause());
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Inaccessible Neo Vitae action", failure);
        }
    }
}
