package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.mekanism.mixin.GuiInteractionAccess;
import java.util.List;
import mekanism.common.entity.EntityRobit;
import mekanism.common.inventory.container.ISecurityContainer;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.entity.IEntityContainer;
import mekanism.common.inventory.container.entity.robit.MainRobitContainer;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.button.PacketEntityButtonPress;
import mekanism.common.network.to_server.robit.PacketRobitName;
import mekanism.common.network.to_server.robit.PacketRobitSkin;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

/** Crafting and repair are vanilla menu subclasses. All five pages share the same live entity owner. */
final class RobitMenus {
    static final List<String> MENUS = List.of("main_robit", "inventory_robit", "smelting_robit",
            "crafting_robit", "repair_robit");

    private RobitMenus() {}

    private static EntityRobit owner(ServerPlayer player, AbstractContainerMenu menu) {
        if (!(menu instanceof IEntityContainer<?> host) || !(host.getEntity() instanceof EntityRobit robit)
                || robit.level() != player.level() || !robit.isAlive()
                || player.level().getEntity(robit.getId()) != robit || !menu.stillValid(player)
                || !(menu instanceof ISecurityContainer access) || !access.canPlayerAccess(player)) return null;
        return robit;
    }

    static void bind(MenuType<AbstractContainerMenu> type, String page) {
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return owner(player, menu) != null;
            }
            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
        });
        DesktopServerApi.registerNativePayload(type, PacketEntityButtonPress.TYPE.id(), context -> {
            var player = context.player();
            var entity = owner(player, context.menu());
            if (!context.visible() || entity == null) return;
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(),
                    PacketEntityButtonPress.STREAM_CODEC, context.data());
            if (packet.entityID() != entity.getId()) {
                context.reject("Wrong Robit for navigation");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> packet.handle(new ServerPayloadContext(player.connection, packet.type().id())));
        });
        DesktopServerApi.registerNativePayload(type, PacketGuiInteract.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var entity = owner(player, context.menu());
            if (!context.visible() || entity == null || player.isSpectator()) return;
            var message = (GuiInteractionAccess) DesktopPayloadCodecs.decode(player.registryAccess(),
                    PacketGuiInteract.STREAM_CODEC, context.data());
            var action = message.siu$entityAction();
            boolean allowed = action != null && message.siu$entity() == entity.getId() && switch (action) {
                case NEXT_SECURITY_MODE, PREVIOUS_SECURITY_MODE -> true;
                case GO_HOME, FOLLOW, PICKUP_DROPS -> context.menu() instanceof MainRobitContainer;
                case CONTAINER_TRACK_SKIN_SELECT, CONTAINER_STOP_TRACKING ->
                        context.menu() instanceof MainRobitContainer && message.siu$value() == MekanismContainer.SKIN_SELECT_WINDOW;
            };
            if (!allowed) {
                context.reject("Invalid Robit control");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> action.consume(entity, player, message.siu$value()));
            context.broadcastChanges();
        });

        if (!page.equals("main_robit")) return;
        DesktopServerApi.registerNativePayload(type, PacketRobitName.TYPE.id(), context -> {
            var player = context.player();
            var entity = owner(player, context.menu());
            if (!context.visible() || player.isSpectator() || entity == null) return;
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), PacketRobitName.STREAM_CODEC, context.data());
            if (packet.entityId() != entity.getId()) {
                context.reject("Wrong Robit for renaming");
                return;
            }
            packet.handle(new ServerPayloadContext(player.connection, packet.type().id()));
        });
        DesktopServerApi.registerNativePayload(type, PacketRobitSkin.TYPE.id(), context -> {
            var player = context.player();
            var entity = owner(player, context.menu());
            if (!context.visible() || player.isSpectator() || entity == null) return;
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), PacketRobitSkin.STREAM_CODEC, context.data());
            if (packet.entityId() != entity.getId()) {
                context.reject("Wrong Robit for appearance");
                return;
            }
            packet.handle(new ServerPayloadContext(player.connection, packet.type().id()));
        });
    }
}
