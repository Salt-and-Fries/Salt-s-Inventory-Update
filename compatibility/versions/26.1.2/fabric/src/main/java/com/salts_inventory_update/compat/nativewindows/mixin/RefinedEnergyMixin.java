package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.common.api.support.slotreference.PlayerSlotReference;
import com.refinedmods.refinedstorage.common.content.DataComponents;
import com.salts_inventory_update.compat.refined.RefinedSources;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** RS 3 changes energy on a copy, then writes the copy back through Curios.
 * An identical stack inserted by any other path still invalidates the lease. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.support.slotreference.PlayerSlotReferenceEnergyItemContext",
        remap = false)
abstract class RefinedEnergyMixin {
    @Shadow @Final private Player player;
    @Shadow @Final private PlayerSlotReference playerSlotReference;

    @WrapMethod(method = "setStack", remap = false)
    private void siu$trackEnergyWrite(ItemStack next, Operation<Void> write) {
        var host = player instanceof ServerPlayer && playerSlotReference instanceof RefinedSources.Equipped slot
                ? slot.siu$host() : null;
        if (host == null) {
            write.call(next);
            return;
        }
        ItemStack previous = playerSlotReference.get(player);
        write.call(next);
        if (!host.owns(previous) || next.isEmpty() || playerSlotReference.get(player) != next) return;
        var energy = DataComponents.INSTANCE.getEnergy();
        Long remaining = next.get(energy);
        if (remaining == null || remaining.equals(previous.get(energy))) return;
        var expected = previous.copy();
        expected.set(energy, remaining);
        if (ItemStack.matches(expected, next)) host.replaced(previous, next);
    }
}
