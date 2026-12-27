package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.common.api.support.slotreference.PlayerSlotReference;
import com.refinedmods.refinedstorage.common.content.DataComponents;
import com.refinedmods.refinedstorage.common.support.AbstractBaseContainerMenu;
import com.refinedmods.refinedstorage.common.support.slotreference.InventoryPlayerSlotReference;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.refined.RefinedSources;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** RS 3 energy storage exchanges the item, on NeoForge with two writes (remove, insert).
 * Validate the complete publisher debit without ever treating an empty slot as valid. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.support.network.item.NetworkItemContextImpl", remap = false)
abstract class RefinedDrainMixin {
    @Shadow @Final private Player player;
    @Shadow @Final private PlayerSlotReference playerSlotReference;

    @WrapMethod(method = "drainEnergy", remap = false)
    private void siu$trackNetworkDebit(long amount, Operation<Void> drain) {
        if (!(player instanceof ServerPlayer owner) || amount <= 0) {
            drain.call(amount);
            return;
        }
        var host = playerSlotReference instanceof RefinedSources.Equipped slot ? slot.siu$host() : null;
        var previous = playerSlotReference.get(player);
        if (host == null && (!(playerSlotReference instanceof InventoryPlayerSlotReference)
                || !DesktopSessions.hasOpenSessionMatching(owner, menu -> {
                    int source = DesktopMenuBindings.itemSourceSlot(menu);
                    return menu instanceof AbstractBaseContainerMenu && source >= 0 && playerSlotReference.isDisabled(source)
                            && DesktopMenuBindings.itemSourceFilter(menu, stack -> true).test(previous);
                }))) {
            drain.call(amount);
            return;
        }
        var energy = DataComponents.INSTANCE.getEnergy();
        long stored = previous.getOrDefault(energy, 0L);
        drain.call(amount);
        if (stored <= 0) return;
        var next = playerSlotReference.get(player);
        long remaining = Math.max(0L, stored - amount);
        if (host != null) {
            host.confirmDebit(previous, next, energy, remaining);
        } else if (next != previous && RefinedSources.matchesDebit(previous, next, energy, remaining)
                && playerSlotReference.get(player) == next) {
            // RS 3's capability replaces the stack even for a pure energy debit.
            // Preserve the locked inventory object only for that exact write.
            previous.set(energy, remaining);
            playerSlotReference.set(player, previous);
        }
    }
}
