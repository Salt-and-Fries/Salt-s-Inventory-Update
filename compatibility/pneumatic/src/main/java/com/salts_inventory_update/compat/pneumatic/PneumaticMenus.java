package com.salts_inventory_update.compat.pneumatic;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.SessionFragments;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.netty.buffer.Unpooled;
import java.util.List;
import me.desht.pneumaticcraft.common.inventory.AbstractPneumaticCraftMenu;
import me.desht.pneumaticcraft.common.inventory.LogisticsMenu;
import me.desht.pneumaticcraft.common.inventory.slot.IPhantomSlot;
import me.desht.pneumaticcraft.common.network.SyncedField;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

public final class PneumaticMenus {
    static final String MOD = "pneumaticcraft";
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    private static final DesktopMenuBindings.SlotAccess SLOTS = new DesktopMenuBindings.SlotAccess() {
        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
        @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
            return slot instanceof IPhantomSlot;
        }
    };

    /** The upstream change detector is stateful. The window owns its one reader
     * while captured. Ordinary menus keep the publisher's vanilla broadcast. */
    public interface Fields {
        List<SyncedField<?>> siu$pneumaticFields();
        void siu$pneumaticHosted(boolean hosted);
        boolean siu$desktopClosed();
    }

    private static final class State {
        private boolean initial = true;

        void sync(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            if (!context.visible()) return;
            var fields = ((Fields) context.menu()).siu$pneumaticFields();
            var player = context.player();
            FriendlyByteBuf bytes = null;
            try {
                for (int i = 0; i < fields.size(); i++) {
                    var field = fields.get(i);
                    if (!field.update() && !initial) continue;
                    if (bytes == null) bytes = PneumaticWire.buffer(Unpooled.buffer(), player);
                    PneumaticWire.write(bytes, i, field);
                }
                initial = false;
                if (bytes == null) return;
                byte[] data = new byte[bytes.readableBytes()];
                bytes.readBytes(data);
                SessionFragments.send(data, part -> DesktopSessions.sendSessionPayload(player, context.sessionId(),
                        PneumaticWire.UPDATE, part));
            } finally {
                if (bytes != null) bytes.release();
            }
        }
    }

    private static final DesktopServerWindowHandler<AbstractContainerMenu, State> MACHINE = new DesktopServerWindowHandler<>() {
        @Override public boolean usesNativeOpening() { return true; }

        @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
            return menu instanceof AbstractPneumaticCraftMenu<?> && menu instanceof Fields;
        }

        @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
            return !menu.slots.isEmpty();
        }

        @Override public State createState(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            return new State();
        }

        @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            ((Fields) context.menu()).siu$pneumaticHosted(true);
            PneumaticBoard.opened(context.menu(), context.player());
        }

        @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            context.state().sync(context);
        }

        @Override public void closed(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            ((Fields) context.menu()).siu$pneumaticHosted(false);
            try {
                if (context.individualClose() && context.visible())
                    PneumaticBoard.returnFromPractice(context.menu(), context.player());
            } finally {
                PneumaticBoard.closed(context.menu());
            }
        }
    };

    private PneumaticMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() { CompatibilityRegistrations.register(MOD, PneumaticMenus::bind); }

    private static synchronized void bind() {
        // The programmer positions its canvas from the actual display. The
        // remote designer and Amadron own their own stack of local pickers.
        for (String name : PneumaticMachines.NATIVE) {
            var type = NativeMenuSupport.type(MOD + ":" + name);
            if (type != null && INSTALLED.add(type)) DesktopServerApi.registerWindow(type,
                    new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                        @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) { return false; }
                    });
        }
        for (String name : PneumaticMachines.TYPES) {
            var type = NativeMenuSupport.type(MOD + ":" + name);
            if (type == null || !INSTALLED.add(type)) continue;
            NativeMenuSupport.bindNative(type, true, SLOTS, null);
            if (name.equals("reinforced_chest"))
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index < menu.slots.size() - 36);
            DesktopServerApi.registerWindow(type, MACHINE);
            PneumaticWire.bind(name, type);
            if (name.startsWith("logistics_frame_")) DesktopServerApi.registerNativePayload(type, PneumaticWire.FRAME,
                    (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
                if (!(context.menu() instanceof LogisticsMenu menu) || menu.logistics == null) return;
                var player = context.player();
                var bytes = PneumaticWire.buffer(Unpooled.wrappedBuffer(context.data()), player);
                try {
                    // The publisher encodes a tracking ID followed by a length-delimited
                    // frame. Only the already authenticated item or entity may receive it.
                    int target = bytes.readInt();
                    int size = bytes.readVarInt();
                    if (size != bytes.readableBytes() || !PneumaticMachines.frameTarget(
                            menu.isItemContainer(), menu.logistics.getTrackingId(), target)) return;
                    PneumaticWire.applyFrame(menu, player, bytes);
                    context.broadcastChanges();
                } finally {
                    bytes.release();
                }
            });
        }
    }
}
