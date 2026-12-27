package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.EnderKeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Expose the publisher's existing methods without a hard dependency on the mod. */
@Pseudo
@Mixin(targets = "dev.gigaherz.enderthing.gui.IContainerInteraction", remap = false)
public interface EnderKeyViewerMixin extends EnderKeyBinding.Viewer {}
