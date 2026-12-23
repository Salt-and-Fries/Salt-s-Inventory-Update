package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.compat.logistics.LogisticsState;
import me.almana.logisticsnetworks.entity.LogisticsNodeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = {"me.almana.logisticsnetworks.entity.LogisticsNodeEntity",
        "me.almana.logisticsnetworks.data.LogisticsNetwork"}, remap = false)
abstract class LogisticsRevisionMixin implements LogisticsState.Revisions {
    @Unique private long[] siu$logisticsRevisions;

    @Override public long siu$logisticsRevision(int index) {
        if (siu$logisticsRevisions == null)
            siu$logisticsRevisions = new long[LogisticsNodeEntity.CHANNEL_COUNT];
        return siu$logisticsRevisions[index];
    }

    @Override public void siu$logisticsChanged(int index) {
        if (siu$logisticsRevisions != null && index >= 0 && index < siu$logisticsRevisions.length)
            siu$logisticsRevisions[index]++;
    }
}
