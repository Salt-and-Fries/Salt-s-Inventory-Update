package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.mrbysco.forcecraft.menu.ItemCardMenu", remap = false)
abstract class ForceCardMenuMixin implements NativeCraftingOwner {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$card;
    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$card; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$card = owner; }
    @Override public String siu$craftTransferHandler() {
        return "com.mrbysco.forcecraft.compat.jei.transfer.ItemCardTransferHandler";
    }
}
