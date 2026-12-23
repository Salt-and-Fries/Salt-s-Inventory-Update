package com.salts_inventory_update.compat.draconic.mixin;

import codechicken.lib.gui.modular.elements.GuiElement;
import codechicken.lib.gui.modular.elements.GuiRectangle;
import codechicken.lib.gui.modular.elements.GuiText;
import com.brandon3055.draconicevolution.inventory.GrinderMenu;
import com.salts_inventory_update.compat.draconic.DraconicWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The heading shares its row with live controls on some machines. */
@Pseudo
@Mixin(targets = "com.brandon3055.brandonscore.client.gui.GuiToolkit", remap = false)
abstract class DraconicHeadingMixin {
    @Inject(method = "playerInvTitle", at = @At("RETURN"))
    private void siu$inventoryHeading(GuiElement<?> parent, CallbackInfoReturnable<GuiText> callback) {
        if (parent.getModularGui().getScreen() instanceof DraconicWindow<?> owner) {
            callback.getReturnValue().setEnabled(false);
            // The grinder wraps only the player's cells and heading in a
            // shaded rectangle. Retain its constraints, omit its artwork.
            if (owner.getMenu() instanceof GrinderMenu && parent.getParent() instanceof GuiRectangle panel)
                panel.setEnabled(false);
        }
    }
}
