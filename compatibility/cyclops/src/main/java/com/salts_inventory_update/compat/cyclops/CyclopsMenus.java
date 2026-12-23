package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.inventory.slot.SlotExtended;
import org.cyclops.cyclopscore.network.PacketBase;
import org.cyclops.cyclopscore.network.packet.ButtonClickPacket;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;

final class CyclopsMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final CyclopsMenus INSTANCE = new CyclopsMenus();

    private CyclopsMenus() {}

    static void bind(String id, boolean openingData, Consumer<MenuType<AbstractContainerMenu>> controls) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, openingData, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                return slot instanceof SlotExtended extended && extended.isPhantom();
            }
        }, null);
        // Variables, cards and processor inputs have assigned positions.
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerWindow(type, INSTANCE);
        route(type, ButtonClickPacket.TYPE, ButtonClickPacket.CODEC);
        controls.accept(type);
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof ContainerExtended && menu instanceof CyclopsHost;
    }

    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        var menu = (ContainerExtended) context.menu();
        // Preserve values established in the constructor, then let Cyclops send
        // its listener initialization and subsequent deltas through this session.
        for (int key : menu.getValueIds()) {
            context.sendToClient(ValueNotifyPacket.TYPE.id(), new ValueNotifyPacket(menu.getType(), key, menu.getValue(key)),
                    ValueNotifyPacket.CODEC);
        }
        ((CyclopsHost) menu).siu$bindValues(context.sessionId());
    }

    @Override public void closed(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        ((CyclopsHost) context.menu()).siu$releaseValues();
    }

    static <P extends CustomPacketPayload> void route(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<RegistryFriendlyByteBuf, P> codec) {
        route(type, channel, codec, (menu, packet) -> true);
    }

    static <P extends CustomPacketPayload> void route(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<RegistryFriendlyByteBuf, P> codec,
            BiPredicate<AbstractContainerMenu, P> valid) {
        DesktopServerApi.registerNativePayload(type, channel.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var menu = context.menu();
            if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) return;
            P packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            if (!(packet instanceof PacketBase<?> message) || !valid.test(menu, packet)) {
                context.reject("Invalid Cyclops editor control");
                return;
            }
            // Publisher handlers read player.containerMenu. Expose this exact
            // authenticated menu only for the duration of that synchronous call.
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> message.actionServer(player.level(), player));
            context.broadcastChanges();
        });
    }
}
