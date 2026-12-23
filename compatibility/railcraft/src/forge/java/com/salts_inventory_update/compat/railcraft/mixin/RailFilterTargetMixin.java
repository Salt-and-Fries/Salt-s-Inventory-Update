package com.salts_inventory_update.compat.railcraft.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.compat.railcraft.RailFilterTarget;
import com.salts_inventory_update.compat.railcraft.RailFilterWire;
import mods.railcraft.network.play.SetFilterSlotMessage;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mods.railcraft.integrations.jei.GhostIngredientHandler$1", remap = false)
abstract class RailFilterTargetMixin implements RailFilterTarget {
    @Shadow @Final private Slot val$slot;
    @Unique private AbstractContainerScreen<?> siu$owner;

    @Override public void siu$source(AbstractContainerScreen<?> source) {
        siu$owner = source;
    }

    @Inject(method = "accept", at = @At("HEAD"), cancellable = true)
    private void siu$filter(Object ingredient, CallbackInfo ci) {
        if (siu$owner == null || !(ingredient instanceof ItemStack sample)) return;
        var update = new SetFilterSlotMessage(val$slot.index, sample.copy());
        if (DesktopClientApi.routeNativePayload(siu$owner, RailFilterWire.FILTER, RailFilterWire.encode(update))
                != DesktopNativePayload.UNHOSTED) ci.cancel();
    }
}
