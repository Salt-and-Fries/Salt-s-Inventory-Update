package com.salts_inventory_update.compat.draconic.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The six derived fuel cells read and replace player.containerMenu's cursor.
 * Only their authenticated click owns the detached menu's cursor. */
@Pseudo
@Mixin(targets = "com.brandon3055.draconicevolution.inventory.ReactorMenu", remap = false)
abstract class DraconicReactorCursorMixin {
    @Redirect(method = "clicked", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"),
            require = 3)
    private AbstractContainerMenu siu$cursor(Player player) {
        if (player instanceof ServerPlayer server && DesktopSessions.activeNetworkMenu(server).orElse(null) == (Object) this)
            return (AbstractContainerMenu) (Object) this;
        return player.containerMenu;
    }
}
