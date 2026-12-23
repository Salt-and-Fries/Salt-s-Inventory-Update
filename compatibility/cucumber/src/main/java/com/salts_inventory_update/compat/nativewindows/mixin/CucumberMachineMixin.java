package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import com.salts_inventory_update.compat.nativewindows.CucumberMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Cucumber's slots wrap handlers and its menu checks distance alone. */
@Pseudo
@Mixin(targets = "com.blakebr0.cucumber.container.BaseContainerMenu", remap = false)
abstract class CucumberMachineMixin implements DesktopNativeBlockSource {
    @Shadow public abstract BlockPos getBlockPos();

    @Override public @Nullable BlockPos desktopSourcePosition() {
        var menu = (AbstractContainerMenu) (Object) this;
        return CucumberMenus.hosted(menu.getType()) ? getBlockPos() : null;
    }
}
