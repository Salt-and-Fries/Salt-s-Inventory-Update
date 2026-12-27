package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** MI's JEI action locks the input and output templates without taking any items. */
@Pseudo
@Mixin(targets = {
        "aztech.modern_industrialization.machines.gui.MachineMenuClient",
        "aztech.modern_industrialization.client.machines.gui.MachineMenuClient"
}, remap = false)
abstract class ModernRecipeLockMixin implements NativeCraftingOwner {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$machineOwner;

    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$machineOwner; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$machineOwner = owner; }

    @Override public String siu$craftTransferHandler() {
        return getClass().getName().startsWith("aztech.modern_industrialization.client.")
                ? "aztech.modern_industrialization.client.compat.viewer.impl.jei.MachineSlotLockingHandler"
                : "aztech.modern_industrialization.compat.viewer.impl.jei.MachineSlotLockingHandler";
    }
}
