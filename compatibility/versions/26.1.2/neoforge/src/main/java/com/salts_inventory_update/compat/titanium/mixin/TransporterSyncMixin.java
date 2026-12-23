package com.salts_inventory_update.compat.titanium.mixin;

import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** IF 3.7.5 stores Transporters in saveAdditional, outside Titanium's
 * annotated fields. Use the same update packet as ConveyorTile so clients
 * see placed connectors, changed filters and regulator settings immediately. */
@Pseudo
@Mixin(targets = "com.buuz135.industrial.block.transportstorage.tile.TransporterTile", remap = false)
abstract class TransporterSyncMixin {
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((BlockEntity) (Object) this);
    }
}
