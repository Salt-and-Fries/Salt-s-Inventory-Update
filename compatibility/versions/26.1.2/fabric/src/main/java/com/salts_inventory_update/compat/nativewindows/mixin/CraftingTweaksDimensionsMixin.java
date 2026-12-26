package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.blay09.mods.craftingtweaks.registry.ModFileJsonCompatLoader", remap = false)
abstract class CraftingTweaksDimensionsMixin {
    // 26.1.2.4 ships the six large Extended Crafting tables with gridSize
    // alone. Its factory infers dimensions only for zero, but Gson leaves
    // both omitted dimensions at the registration class's 3x3 defaults.
    @Inject(method = "load(Ljava/lang/String;Lnet/blay09/mods/craftingtweaks/registry/CraftingTweaksRegistrationData;)"
            + "Lnet/blay09/mods/craftingtweaks/api/CraftingGridProvider;", at = @At("HEAD"), require = 1)
    private static void siu$extendedTables(String source, @Coerce Object data, CallbackInfoReturnable<?> ci) {
        if (!"craftingtweaks".equals(source)) return;
        try {
            var type = data.getClass();
            if (!"extendedcrafting".equals(type.getMethod("getModId").invoke(data))) return;
            int side = switch ((String) type.getMethod("getContainerClass").invoke(data)) {
                case "com.blakebr0.extendedcrafting.container.AdvancedTableContainer",
                     "com.blakebr0.extendedcrafting.container.AdvancedAutoTableContainer" -> 5;
                case "com.blakebr0.extendedcrafting.container.EliteTableContainer",
                     "com.blakebr0.extendedcrafting.container.EliteAutoTableContainer" -> 7;
                case "com.blakebr0.extendedcrafting.container.UltimateTableContainer",
                     "com.blakebr0.extendedcrafting.container.UltimateAutoTableContainer" -> 9;
                default -> 0;
            };
            if (side == 0 || (int) type.getMethod("getGridSize").invoke(data) != side * side
                    || (int) type.getMethod("getGridWidth").invoke(data) != 3
                    || (int) type.getMethod("getGridHeight").invoke(data) != 3) return;
            type.getMethod("setGridWidth", int.class).invoke(data, side);
            type.getMethod("setGridHeight", int.class).invoke(data, side);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Crafting Tweaks provider dimensions", failure);
        }
    }
}
