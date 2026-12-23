package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.client.container.CraftingTerminalMenu", remap = false)
abstract class ArsLecternMenuMixin implements NativeCraftingOwner {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$lectern;

    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$lectern; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$lectern = owner; }
    @Override public String siu$craftTransferHandler() {
        return "com.hollingsworth.arsnouveau.client.jei.CraftingTerminalTransferHandler";
    }
    @Override public boolean siu$hasCraftingGrid() {
        return ((AbstractContainerMenu) (Object) this).getSlot(0).isActive();
    }
}
