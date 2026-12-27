package com.salts_inventory_update.mixin.client;

import com.salts_inventory_update.client.CreativeCatalog;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla adds search labels in its own creative screen, which the desktop replaces. */
@Mixin(Screen.class)
abstract class CreativeTooltipMixin {
    @Inject(method = "getTooltipFromItem", at = @At("RETURN"), cancellable = true)
    private static void salts$catalogLabels(Minecraft mc, ItemStack stack,
                                             CallbackInfoReturnable<List<Component>> result) {
        var hit = CreativeCatalog.tooltipFor(stack);
        if (hit == null || result.getReturnValue().isEmpty()) return;
        var lines = new ArrayList<>(result.getReturnValue());
        hit.insertCatalogLabels(lines, tab -> tab.getType() == CreativeModeTab.Type.SEARCH, true, null);
        result.setReturnValue(lines);
    }
}
