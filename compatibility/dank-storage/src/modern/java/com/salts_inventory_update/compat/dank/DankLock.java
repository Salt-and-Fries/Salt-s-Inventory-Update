package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import tfar.dankstorage.network.server.C2SLockSlotPacket;

final class DankLock {
    private DankLock() {}

    static boolean toggle(DesktopInputContext<?, ?> context, int slot) {
        if (!(context.model() instanceof DankContents menu) || slot < 0 || slot >= 9 * menu.siu$dankRows()) return false;
        context.sendPayload(C2SLockSlotPacket.TYPE.id(), new C2SLockSlotPacket(slot), C2SLockSlotPacket.STREAM_CODEC);
        return true;
    }
}
