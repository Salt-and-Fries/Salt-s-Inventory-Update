package com.salts_inventory_update.compat.security.mixin;

import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.inventory.CustomizeBlockMenu;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The entity constructor stores an entity ID and the position at opening.
 * Older releases check only that position. Since 26.2 the validity method
 * unconditionally casts the module inventory to a block entity. */
@Pseudo
@Mixin(targets = "net.geforcemods.securitycraft.inventory.CustomizeBlockMenu", remap = false)
abstract class CustomizeEntityMenuMixin {
    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$validateEntity(Player player, CallbackInfoReturnable<Boolean> result) {
        var menu = (CustomizeBlockMenu) (Object) this;
        if (menu.entityId == -1) return; // Leave the separate block constructor's checks intact.
        result.setReturnValue(menu.moduleInv instanceof Entity entity && entity.isAlive()
                && player.level().getEntity(menu.entityId) == entity
                && player.isWithinEntityInteractionRange(entity, 4.0)
                && entity instanceof IOwnable ownable && ownable.isOwnedBy(player));
    }
}
