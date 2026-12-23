package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.manager.ManagerScanner;
import com.benbenlaw.routers.manager.ManagerSessions;
import com.benbenlaw.routers.manager.ManagerSnapshot;
import com.benbenlaw.routers.networking.packets.EditLinkFromManager;
import com.benbenlaw.routers.networking.packets.OpenRouterFromManager;
import com.benbenlaw.routers.networking.packets.RenameRouterFromManager;
import com.benbenlaw.routers.screen.RouterManagerMenu;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.OrderedFrames;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The publisher's replies carry neither position nor menu id. Address every chart to its owning session. */
final class ManagerUpdates implements DesktopServerWindowHandler<AbstractContainerMenu, ManagerUpdates.Poll> {
    static final class Poll { int remaining; }

    static void install(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerWindow(type, new ManagerUpdates());
        BblMenus.route(type, RenameRouterFromManager.TYPE, RenameRouterFromManager.STREAM_CODEC,
                RenameRouterFromManager.HANDLER, (menu, request) -> owns(menu, request.managerPos()));
        BblMenus.route(type, EditLinkFromManager.TYPE, EditLinkFromManager.STREAM_CODEC,
                EditLinkFromManager.HANDLER, (menu, request) -> owns(menu, request.managerPos()));
        BblMenus.route(type, OpenRouterFromManager.TYPE, OpenRouterFromManager.STREAM_CODEC,
                OpenRouterFromManager.HANDLER, (menu, request) -> owns(menu, request.managerPos()));
    }

    private static boolean owns(AbstractContainerMenu menu, BlockPos pos) {
        return menu instanceof RouterManagerMenu graph && graph.getBlockPos().equals(pos);
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public Poll createState(DesktopServerSessionContext<AbstractContainerMenu, Poll> context) {
        return new Poll();
    }

    @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, Poll> context) {
        var player = context.player();
        if (!context.visible() || !(context.menu() instanceof RouterManagerMenu graph)
                || !graph.stillValid(player) || --context.state().remaining > 0) return;
        if (!ManagerSessions.allow(player, "request", 10)) {
            context.state().remaining = 10;
            return;
        }
        context.state().remaining = 40;
        var snapshot = ManagerScanner.scanCached(player.level(), graph.getBlockPos());
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(256, OrderedFrames.LIMIT), player.registryAccess());
        try {
            ManagerSnapshot.STREAM_CODEC.encode(buffer, snapshot);
            OrderedFrames.send(buffer.nioBuffer(), bytes ->
                    DesktopSessions.sendSessionPayload(player, context.sessionId(), ManagerSnapshot.TYPE.id(), bytes));
        } finally {
            buffer.release();
        }
    }
}
