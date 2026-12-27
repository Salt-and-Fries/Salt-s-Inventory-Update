package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Client-only targets for NativeWindowsMixinPlugin's 21.11.0 recipe type guard. */
@Pseudo
@Mixin(targets = {
        "dev.ftb.mods.ftbxmodcompat.ftbquests.jei.QuestRecipeManagerPlugin",
        "dev.ftb.mods.ftbxmodcompat.ftbquests.jei.LootCrateRecipeManagerPlugin"
}, remap = false)
abstract class FtbRecipeTypeMixin {}
