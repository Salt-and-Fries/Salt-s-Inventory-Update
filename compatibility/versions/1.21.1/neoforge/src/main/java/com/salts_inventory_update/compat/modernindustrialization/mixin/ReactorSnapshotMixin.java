package com.salts_inventory_update.compat.modernindustrialization.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.desktop.DesktopSynchronization;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** MI 2.5.14's server grid retains live hatches, so the previous and current
 * tile compare equal even after a coolant change. Keep MI's transmitted value. */
@Pseudo
@Mixin(targets = "aztech.modern_industrialization.machines.gui.MachineMenuServer", remap = false)
abstract class ReactorSnapshotMixin extends AbstractContainerMenu {
    @Shadow(remap = false) @Final protected List<Object> trackedData;
    @Unique private int siu$reactor = -1;
    @Unique private StreamCodec<RegistryFriendlyByteBuf, ?> siu$reactorCodec;

    private ReactorSnapshotMixin() { super(null, 0); }

    @Override
    @SuppressWarnings("unchecked")
    public void setSynchronizer(ContainerSynchronizer sync) {
        super.setSynchronizer(sync);
        siu$reactor = -1;
        if (!DesktopSynchronization.isDesktopSynchronizer(sync)) return;
        for (int i = 0; i < trackedData.size(); i++) {
            Object entry = trackedData.get(i);
            if (entry == null || !entry.getClass().getName().equals(
                    "aztech.modern_industrialization.machines.guicomponents.NuclearReactorGui$Data")) continue;
            try {
                siu$reactorCodec = (StreamCodec<RegistryFriendlyByteBuf, ?>)
                        entry.getClass().getField("STREAM_CODEC").get(null);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Missing MI reactor display codec", error);
            }
            siu$reactor = i;
            // Invalidate the constructor's live value once. MI broadcasts the first
            // snapshot even when a formed reactor is opened while idle.
            trackedData.set(i, null);
            return;
        }
    }

    @WrapOperation(method = "lambda$broadcastChanges$0", at = @At(value = "INVOKE",
            target = "Ljava/util/List;set(ILjava/lang/Object;)Ljava/lang/Object;"), require = 1, allow = 1)
    private Object siu$freezeGrid(List<?> cache, int index, Object current, Operation<Object> update,
                                   @Local RegistryFriendlyByteBuf payload) {
        if (index == siu$reactor) {
            int end = payload.readerIndex();
            try {
                payload.readerIndex(0);
                current = siu$reactorCodec.decode(payload);
            } finally {
                payload.readerIndex(end);
            }
        }
        return update.call(cache, index, current);
    }
}
