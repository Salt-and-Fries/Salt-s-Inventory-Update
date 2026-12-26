package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.common.api.support.slotreference.PlayerSlotReference;
import com.refinedmods.refinedstorage.common.content.DataComponents;
import com.salts_inventory_update.compat.refined.RefinedSources;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** NeoForge's energy capability exchanges the item with two writes (remove, insert).
 * Validate the complete publisher debit without ever treating an empty slot as valid. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.support.network.item.NetworkItemContextImpl", remap = false)
abstract class RefinedDrainMixin {
    @Shadow @Final private Player player;
    @Shadow @Final private PlayerSlotReference playerSlotReference;

    @WrapMethod(method = "drainEnergy", remap = false)
    private void siu$trackNetworkDebit(long amount, Operation<Void> drain) {
        var host = player instanceof ServerPlayer && playerSlotReference instanceof RefinedSources.Equipped slot
                ? slot.siu$host() : null;
        if (host == null || amount <= 0) {
            drain.call(amount);
            return;
        }
        var previous = playerSlotReference.get(player);
        var energy = DataComponents.INSTANCE.getEnergy();
        long stored = previous.getOrDefault(energy, 0L);
        drain.call(amount);
        if (stored > 0) {
            host.confirmDebit(previous, playerSlotReference.get(player), energy, Math.max(0L, stored - amount));
        }
    }
}
