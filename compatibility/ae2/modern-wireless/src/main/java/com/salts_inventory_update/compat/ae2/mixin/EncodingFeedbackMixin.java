package com.salts_inventory_update.compat.ae2.mixin;

import appeng.integration.modules.itemlists.TransferHelper;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** AE2's encoder reports actual JEI input views instead of crafting-grid indices. */
@Pseudo
@Mixin(targets = "appeng.client.integrations.jei.transfer.EncodePatternTransferHandler$ErrorRenderer", remap = false)
abstract class EncodingFeedbackMixin implements NativeRecipeMenu.IngredientFeedback {
    @Shadow public abstract List<?> craftableSlots();

    @Override public List<Component> siu$tooltip() {
        // JEI normally supplies the title separately. SIU paints the complete tooltip.
        return TransferHelper.createEncodingTooltip(!craftableSlots().isEmpty(), true);
    }

    @Override public List<Integer> siu$craftableSlots(List<?> inputs) {
        return craftableSlots().stream().map(inputs::indexOf).toList();
    }
}
