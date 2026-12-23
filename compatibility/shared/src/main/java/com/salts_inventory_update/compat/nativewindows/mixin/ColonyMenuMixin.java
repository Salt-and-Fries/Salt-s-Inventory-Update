package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.ColonyLessonWindow;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = {
        "com.minecolonies.api.inventory.container.ContainerCrafting",
        "com.minecolonies.api.inventory.container.ContainerCraftingFurnace",
        "com.minecolonies.api.inventory.container.ContainerCraftingBrewingstand"
}, remap = false)
abstract class ColonyMenuMixin implements ColonyLessonWindow.Target {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$lessonOwner;
    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$lessonOwner; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$lessonOwner = owner; }
}
