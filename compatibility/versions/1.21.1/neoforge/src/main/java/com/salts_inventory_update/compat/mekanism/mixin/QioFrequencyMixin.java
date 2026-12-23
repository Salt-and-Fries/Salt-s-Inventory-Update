package com.salts_inventory_update.compat.mekanism.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.mekanism.QioDashboard;
import com.salts_inventory_update.compat.mekanism.QioDashboard.Viewer;
import com.salts_inventory_update.compat.mekanism.QioStream;
import java.util.HashSet;
import java.util.Set;
import mekanism.common.network.to_client.qio.PacketUpdateItemViewer;
import net.neoforged.neoforge.common.util.Lazy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "mekanism.common.content.qio.QIOFrequency", remap = false)
abstract class QioFrequencyMixin implements QioDashboard.Listeners {
    @Unique private final Set<Viewer> siu$subscriptions = new HashSet<>();

    @Override public Set<Viewer> siu$viewers() {
        return siu$subscriptions;
    }

    @ModifyExpressionValue(method = {"setNeedsUpdate(Lmekanism/common/lib/inventory/HashedItem;)V", "markForUpdate"},
            require = 2, at = @At(value = "INVOKE", target = "Ljava/util/Set;isEmpty()Z"))
    private boolean siu$noViewers(boolean empty) {
        return empty && siu$subscriptions.isEmpty();
    }

    // Use the same lazy delta as ordinary viewers without polling the entire network.
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/util/Lazy;of(Ljava/util/function/Supplier;)Lnet/neoforged/neoforge/common/util/Lazy;"))
    private Lazy<PacketUpdateItemViewer> siu$sync(Lazy<PacketUpdateItemViewer> packet) {
        for (var viewer : siu$subscriptions) {
            if (viewer.live()) QioStream.send(viewer, packet.get());
        }
        return packet;
    }
}
