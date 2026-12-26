package com.salts_inventory_update.compat.ae2.mixin;

import appeng.menu.locator.ItemMenuHostLocator;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.ae2.server.CurioTerminals;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** WTLib 26.2.0 only searches the vanilla inventory. Preserve every existing match. */
@Pseudo
@Mixin(targets = "de.mari_023.ae2wtlib.api.terminal.WUTHandler", remap = false)
abstract class WornTerminalMixin {
    @Inject(method = "findTerminal", at = @At("RETURN"), cancellable = true)
    private static void salts$equippedTerminal(Player player, @Coerce Object definition,
                                               CallbackInfoReturnable<ItemMenuHostLocator> result) {
        if (result.getReturnValue() != null || !DesktopEnvironment.isModLoaded("curios")) return;
        var equipped = CurioTerminals.find(player, definition);
        if (equipped != null) result.setReturnValue(equipped);
    }
}
