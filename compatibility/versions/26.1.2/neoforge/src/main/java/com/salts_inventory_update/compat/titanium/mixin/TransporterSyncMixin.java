package com.salts_inventory_update.compat.titanium.mixin;

import com.buuz135.industrial.api.transporter.TransporterType;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** IF 3.7.5 stores Transporters in saveAdditional, outside Titanium's
 * annotated fields. Use the same update packet as ConveyorTile so clients
 * see placed connectors, changed filters and regulator settings immediately. */
@Pseudo
@Mixin(targets = "com.buuz135.industrial.block.transportstorage.tile.TransporterTile", remap = false)
abstract class TransporterSyncMixin {
    @Shadow public abstract Map<Direction, TransporterType> getTransporterTypeMap();

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((BlockEntity) (Object) this);
    }

    // loadAdditional uses getOrDefault for each received face. Retain live
    // filter objects while a menu is open, but retire missing or changed
    // connectors before the publisher decodes the updated controls.
    @ModifyExpressionValue(method = "loadAdditional", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/ValueInput;read(Ljava/lang/String;Lcom/mojang/serialization/Codec;)Ljava/util/Optional;"))
    private Optional<CompoundTag> siu$reconcileConnectors(Optional<CompoundTag> incoming) {
        var tile = (BlockEntity) (Object) this;
        var level = tile.getLevel();
        if (level == null || !level.isClientSide() || incoming.isEmpty()) return incoming;
        var parts = getTransporterTypeMap();
        var tag = incoming.get();
        boolean changed = parts.entrySet().removeIf(entry -> {
            var id = BuiltInRegistries.ITEM.getKey(entry.getValue().getFactory().getUpgradeItem());
            var data = tag.getCompoundOrEmpty(entry.getKey().getSerializedName());
            return !id.toString().equals(data.getStringOr("factory", ""));
        });
        if (changed || parts.size() != tag.size()) level.getModelDataManager().requestRefresh(tile);
        return incoming;
    }
}
