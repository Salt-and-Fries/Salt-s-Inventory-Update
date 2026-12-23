package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.AutomationRecipe;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = {
    "com.blakebr0.mysticalautomation.container.CrafterContainer",
    "com.blakebr0.mysticalautomation.container.InfusionAltarnatorContainer",
    "com.blakebr0.mysticalautomation.container.AwakeningAltarnatorContainer",
    "com.blakebr0.mysticalautomation.container.EnchanternatorContainer"
}, remap = false)
abstract class MysticalRecipeMixin implements AutomationRecipe {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$owner;
    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$owner; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> context) { siu$owner = context; }
}
