package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.support.AbstractBaseContainerMenu;
import com.refinedmods.refinedstorage.common.support.packet.c2s.UseSlotReferencedItemPacket;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.ultramega.universalgrid.common.ClientUtils;
import com.ultramega.universalgrid.common.interfaces.MixinDisabledSlot;
import com.ultramega.universalgrid.common.packet.c2s.SetCursorPosStackPacket;
import com.ultramega.universalgrid.common.packet.c2s.UpdateDisabledSlotPacket;
import com.ultramega.universalgrid.common.packet.c2s.UseUniversalGridOnServerPacket;
import com.ultramega.universalgrid.common.packet.s2c.SetDisabledSlotPacket;
import com.ultramega.universalgrid.common.packet.s2c.UseUniversalGridOnClientPacket;
import com.ultramega.universalgrid.common.wirelessuniversalgrid.WirelessUniversalGridItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** Tab changes reopen the same item. Keep the request, the client's mode choice and the
 * final open in the session that owns that stack. Ordinary hand use still goes to RS. */
final class RefinedUniversal {
    private RefinedUniversal() {}

    static boolean hasTabs(AbstractContainerMenu menu, Player player) {
        return menu instanceof AbstractBaseContainerMenu base && ClientUtils.isUniversalGrid(base, player);
    }

    // The monitor's opening data contains tasks only. The publisher normally asks
    // from screen.init before the detached screen owns a session. Request the
    // server's slot once the session is live, using the same codec as the ordinary screen.
    static boolean requestMonitorSource(DesktopInputContext<?, ?> input) {
        return !(input.model() instanceof MixinDisabledSlot host) || host.universalgrid$getDisabledSlot() != null
                || input.sendPayload(UpdateDisabledSlotPacket.PACKET_TYPE.id(), new UpdateDisabledSlotPacket(),
                        UpdateDisabledSlotPacket.STREAM_CODEC);
    }

    static void bind(MenuType<AbstractContainerMenu> type, boolean monitor) {
        if (monitor) RefinedWindows.bindOrdered(type, UpdateDisabledSlotPacket.PACKET_TYPE,
                UpdateDisabledSlotPacket.STREAM_CODEC, UpdateDisabledSlotPacket::handle);
        RefinedWindows.bindOrdered(type, SetCursorPosStackPacket.PACKET_TYPE, SetCursorPosStackPacket.STREAM_CODEC,
                (packet, ctx) -> {
                    var player = ctx.getPlayer();
                    if (owns(player, RefinedVersion.resolve(packet.slotReference(), player)))
                        SetCursorPosStackPacket.handle(packet, ctx);
                });
        RefinedWindows.bindOrdered(type, UseSlotReferencedItemPacket.PACKET_TYPE, UseSlotReferencedItemPacket.STREAM_CODEC,
                (packet, ctx) -> {
                    var player = ctx.getPlayer();
                    if (owns(player, RefinedVersion.resolve(RefinedVersion.activatedSlot(packet), player)))
                        UseSlotReferencedItemPacket.handle(packet, ctx);
                });
        RefinedWindows.bindOrdered(type, UseUniversalGridOnServerPacket.PACKET_TYPE, UseUniversalGridOnServerPacket.STREAM_CODEC,
                (packet, ctx) -> {
                    var player = (ServerPlayer) ctx.getPlayer();
                    var live = RefinedVersion.resolve(packet.slotReference(), player);
                    if (owns(player, live) && packet.grid().is(live.getItem())) {
                        // The publisher chooses an item implementation from the transmitted
                        // stack. Use the locked server stack, with the same publisher operation.
                        ((WirelessUniversalGridItem) live.getItem()).useGridCorrectly(
                                player, player.level(), packet.slotReference(), packet.gridType());
                    }
                });
    }

    private static boolean owns(Player player, ItemStack requested) {
        if (!(player.containerMenu instanceof MixinDisabledSlot host)
                || requested.isEmpty() || !(requested.getItem() instanceof WirelessUniversalGridItem item)
                || !item.isBound(requested)) return false;
        var source = host.universalgrid$getDisabledSlot();
        return source != null && RefinedVersion.resolve(source, player) == requested;
    }

    static void updates() {
        RefinedUpdates.register(UseUniversalGridOnClientPacket.PACKET_TYPE, UseUniversalGridOnClientPacket.class,
                UseUniversalGridOnClientPacket.STREAM_CODEC, UseUniversalGridOnClientPacket::handle);
        RefinedUpdates.register(SetDisabledSlotPacket.PACKET_TYPE, SetDisabledSlotPacket.class,
                SetDisabledSlotPacket.STREAM_CODEC, SetDisabledSlotPacket::handle);
    }
}
