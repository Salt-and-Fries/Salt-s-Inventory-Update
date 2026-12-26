package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.support.AbstractBaseContainerMenu;
import com.ultramega.universalgrid.common.ClientUtils;
import com.ultramega.universalgrid.common.packet.c2s.UpdateDisabledSlotPacket;
import com.ultramega.universalgrid.common.packet.s2c.SetDisabledSlotPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Hand activation and cursor memory use an explicit slot reference and stay
 * native. The monitor alone asks for its disabled source through the open menu. */
final class RefinedUniversal {
    private RefinedUniversal() {}

    static boolean hasTabs(AbstractContainerMenu menu, Player player) {
        return menu instanceof AbstractBaseContainerMenu base && ClientUtils.isUniversalGrid(base, player);
    }

    static void monitor(MenuType<AbstractContainerMenu> type) {
        RefinedWindows.bind(type, UpdateDisabledSlotPacket.PACKET_TYPE,
                UpdateDisabledSlotPacket.STREAM_CODEC, UpdateDisabledSlotPacket::handle);
    }

    static void updates() {
        RefinedUpdates.register(SetDisabledSlotPacket.PACKET_TYPE, SetDisabledSlotPacket.class,
                SetDisabledSlotPacket.STREAM_CODEC, SetDisabledSlotPacket::handle);
    }
}
