package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A nested Filter is an actual item. Return it to the cursor of the
 * authenticated menu that owns this slot before SIU reconciles the cursor. */
@Pseudo
@Mixin(targets = "de.ellpeck.actuallyadditions.mod.inventory.slot.SlotFilter", remap = false)
abstract class ActuallyFilterCursorMixin {
    @Redirect(method = "slotClick", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"))
    private AbstractContainerMenu siu$cursor(Player player) {
        if (player instanceof ServerPlayer server) {
            var menu = DesktopSessions.activeNetworkMenu(server).orElse(null);
            var slot = (Slot) (Object) this;
            if (menu != null && slot.index >= 0 && slot.index < menu.slots.size() && menu.getSlot(slot.index) == slot)
                return menu;
        }
        return player.containerMenu;
    }
}
