package com.salts_inventory_update.compat.reactors.mixin;

import com.salts_inventory_update.compat.reactors.SyncOwner;
import it.zerono.mods.zerocore.lib.item.inventory.container.ModContainer;
import it.zerono.mods.zerocore.lib.item.inventory.container.data.sync.ContainerDataHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** ZeroCore clears the buffer before handlePacket if no vanilla container is open.
 * Select the schema before its decoder consumes the ID, count or entry data. */
@Pseudo
@Mixin(targets = "it.zerono.mods.zerocore.lib.item.inventory.container.data.sync.ContainerDataHandler",
        remap = false)
abstract class PortDecoderMixin implements SyncOwner.Schema {
    @Shadow(remap = false) @Final private ModContainer _container;
    @Unique private boolean siu$published;

    @Override public int siu$containerId() {
        return _container.containerId;
    }

    @Override public void siu$publish() {
        // Set before publishing through the concurrent map. Leave this true on the decoder
        // itself so an in-flight decode finishing after close still carries its stale identity.
        siu$published = true;
    }

    @ModifyVariable(method = "deserializeSyncSet", at = @At("STORE"), ordinal = 0)
    private static ContainerDataHandler siu$schema(ContainerDataHandler original, RegistryFriendlyByteBuf buffer) {
        if (buffer.readableBytes() < Integer.BYTES) return original;
        return SyncOwner.select(buffer.getInt(buffer.readerIndex()), original,
                original == null ? -1 : ((SyncOwner.Schema) original).siu$containerId());
    }

    @Inject(method = "getUpdates(Lnet/minecraft/network/RegistryFriendlyByteBuf;)Lit/zerono/mods/zerocore/lib/item/inventory/container/data/sync/ContainerDataHandler$SyncSet;",
            at = @At("RETURN"))
    private void siu$rememberDecoder(RegistryFriendlyByteBuf buffer, CallbackInfoReturnable<Object> callback) {
        // The shared empty sentinel has ID -1. Never attach an owner to it or to vanilla data.
        var data = (SyncOwner.Decoded) callback.getReturnValue();
        if (siu$published && data.containerId() > 0)
            data.siu$decodedBy((ContainerDataHandler) (Object) this);
    }
}
