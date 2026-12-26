package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.McJtyGrid;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** The scanner's linked tablet inherits its grid but registers its own JEI handler. */
@Pseudo
@Mixin(targets = {
        "mcjty.rftoolsstorage.modules.modularstorage.blocks.ModularStorageContainer",
        "mcjty.rftoolsstorage.modules.scanner.blocks.StorageScannerContainer"
}, remap = false)
abstract class McJtyGridMixin implements NativeCraftingOwner {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$gridOwner;

    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$gridOwner; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$gridOwner = owner; }
    @Override public String siu$craftTransferHandler() {
        var menu = (AbstractContainerMenu) (Object) this;
        return McJtyGrid.handler(BuiltInRegistries.MENU.getKey(menu.getType()).getPath());
    }
}
