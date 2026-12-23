package com.salts_inventory_update.compat.pocket;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.*;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.SessionFragments;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The native menu has only player slots. Its counts live in a separate shared handler. */
public final class PocketSessions implements DesktopServerWindowHandler<AbstractContainerMenu, PocketSessions.State> {
    static final String MOD = "pocketstorage";
    static final String MENU = MOD + ":psu_container";
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    public interface Revision { int siu$pocketRevision(); }

    static final class State {
        int lastSent;
        State(int revision) { lastSent = revision; }
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static synchronized void install() {
        CompatibilityRegistrations.register(MOD, () -> {
            var type = NativeMenuSupport.type(MENU);
            if (type == null || !INSTALLED.add(type)) return;
            NativeMenuSupport.bindNative(type, true);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            DesktopServerApi.registerWindow(type, new PocketSessions());
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handle = PocketSessions::action;
            DesktopServerApi.registerPayload(type, PocketData.CHANNEL, handle);
        });
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return PocketData.supports(menu);
    }

    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    @Override public State createState(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
        // The opening data already contains the initial snapshot.
        return new State(PocketData.revision(context.menu()));
    }

    private static void action(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        var action = PocketData.supports(menu)
                ? PocketAction.decode(context.data(), PocketData.size(menu), PocketData.DROP) : null;
        if (action == null) {
            context.reject("Invalid Pocket Storage cell or gesture");
            return;
        }
        menu.setCarried(context.carriedStack());
        try {
            PocketData.apply(menu, action);
        } finally {
            context.setCarriedStack(menu.getCarried());
        }
        context.broadcastChanges();
    }

    @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
        if (!context.visible()) return;
        var menu = context.menu();
        int current = PocketData.revision(menu);
        if (context.state().lastSent == current) return;
        // One snapshot per changed tick, including auto-pickup and other viewers'
        // edits. Never run the publisher's duplicated click on the client.
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeNbt(PocketData.save(menu, context.player()));
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            SessionFragments.send(bytes, part -> {
                context.sendToClient(PocketData.CHANNEL, part);
                return true;
            });
            context.state().lastSent = current;
        } finally {
            buffer.release();
        }
    }
}
