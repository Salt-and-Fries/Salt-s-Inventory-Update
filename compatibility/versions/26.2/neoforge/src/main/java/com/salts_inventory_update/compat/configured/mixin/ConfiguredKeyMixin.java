package com.salts_inventory_update.compat.configured.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Select the optional client subscriber before NeoForge discovers its key handler. */
@Pseudo
@Mixin(targets = "com.mrcrayfish.configured.client.NeoForgeClientEvents", remap = false)
abstract class ConfiguredKeyMixin {}
