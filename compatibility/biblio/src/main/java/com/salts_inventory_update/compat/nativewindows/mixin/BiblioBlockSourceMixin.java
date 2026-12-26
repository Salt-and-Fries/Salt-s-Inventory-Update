package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The port wraps each station in NeoForge item handlers. Bind to the
 * actual block entity even when none of the slots expose a Container. */
@Pseudo
@Mixin(targets = "at.minecraftschurli.mods.bibliocraft.util.block.BCMenu", remap = false)
abstract class BiblioBlockSourceMixin implements DesktopNativeBlockSource {
    @Shadow public abstract BlockPos getBlockPos();

    @Override public BlockPos desktopSourcePosition() { return getBlockPos(); }
}
