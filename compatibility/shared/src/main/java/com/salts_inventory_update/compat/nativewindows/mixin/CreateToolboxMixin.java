package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.CreateMenuHost;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Respect Create's unequip rules when the player edits a connected toolbox. */
@Pseudo
@Mixin(targets = {"com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity",
        "com.zurrtum.create.content.equipment.toolbox.ToolboxBlockEntity"}, remap = false)
public abstract class CreateToolboxMixin {
    @Inject(method = "isOpenInContainer", at = @At("RETURN"), cancellable = true, require = 1)
    private void salts$editing(Player player, CallbackInfoReturnable<Boolean> ci) {
        if (!ci.getReturnValue() && player instanceof ServerPlayer
                && DesktopSessions.hasOpenSessionMatching(player, menu ->
                        menu instanceof CreateMenuHost host && host.salts$createHolder() == (Object) this))
            ci.setReturnValue(true);
    }
}

