package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.api.support.slotreference.SlotReference;
import com.salts_inventory_update.api.server.desktop.DesktopMenuProviderIdentity;
import com.salts_inventory_update.compat.refined.RefinedLaunchers;
import com.salts_inventory_update.compat.refined.RefinedSources;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.autocrafting.monitor.WirelessAutocraftingMonitorExtendedMenuProvider", remap = false)
abstract class RefinedMonitorProviderMixin implements DesktopMenuProviderIdentity {
    @Override public @Nullable ResourceLocation desktopMenuIdentity() {
        var slot = RefinedSources.monitorSlot(this, getClass(), "slotReference");
        return RefinedLaunchers.owner(getClass(), (SlotReference) slot);
    }
}
