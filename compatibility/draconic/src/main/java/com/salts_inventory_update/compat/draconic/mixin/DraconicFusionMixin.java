package com.salts_inventory_update.compat.draconic.mixin;

import com.brandon3055.draconicevolution.inventory.FusionCraftingCoreMenu;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.draconic.DraconicWindow;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.brandon3055.draconicevolution.inventory.FusionCraftingCoreMenu", remap = false)
abstract class DraconicFusionMixin implements NativeCraftingOwner {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$owner;

    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$owner; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$owner = owner; }

    @Override public boolean siu$hasCraftingGrid() {
        return !((FusionCraftingCoreMenu) (Object) this).tile.isCrafting();
    }

    @Override public String siu$craftTransferHandler() {
        return "com.brandon3055.draconicevolution.integration.jei.FusionRecipeTransferHelper";
    }

    @Override public void siu$invokeRecipeTransfer(Runnable action) {
        if (siu$hasRecipeTarget()) siu$recipeOwner().runNativeAction(screen -> {
            if (screen instanceof DraconicWindow<?> owner && owner.getMenu() == (Object) this)
                owner.recipeTransfer(action);
        });
    }
}
