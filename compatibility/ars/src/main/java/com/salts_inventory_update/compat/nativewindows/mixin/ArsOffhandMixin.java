package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Both original item-use paths pass 1 for OFF_HAND. Both network factories
 * interpret that as inventory slot 1, so another bag there becomes the client
 * capability. Keep the original negative equipment code and main-hand index. */
@Pseudo
@Mixin(targets = {
    "alexthw.ars_elemental.common.items.CurioHolder",
    "alexthw.ars_elemental.common.items.CasterHolder"
}, remap = false)
abstract class ArsOffhandMixin {
    @ModifyVariable(method = "openContainer", at = @At("HEAD"), ordinal = 0, argsOnly = true, require = 1)
    private int siu$offhandIndex(int original, Level level, Player player, ItemStack source, int index) {
        return original == 1 && player instanceof ServerPlayer owner && DesktopSessions.shouldCapture(owner)
                && owner.getOffhandItem() == source ? Inventory.SLOT_OFFHAND : original;
    }
}
