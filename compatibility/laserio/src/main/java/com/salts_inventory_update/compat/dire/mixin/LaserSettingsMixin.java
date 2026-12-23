package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.laserio.common.containers.LaserNodeContainer;
import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The color dialog has no menu of its own. Match its actual originating node. */
@Pseudo
@Mixin(targets = "com.direwolf20.laserio.client.screens.LaserNodeSettingsScreen", remap = false)
abstract class LaserSettingsMixin implements DesktopNativeDialog {
    @Shadow @Final protected LaserNodeContainer container;
    @Unique private boolean siu$hosted;

    @Override public @Nullable Screen desktopNativeParent(@Nullable Screen owner) {
        if (!(owner instanceof AbstractContainerScreen<?> parent) || parent.getMenu() != container) return null;
        siu$hosted = true;
        return parent;
    }

    // Only NeoForge has two wheel axes. LaserIO still reads the first one.
    @ModifyVariable(method = "mouseScrolled(DDDD)Z", at = @At("HEAD"), argsOnly = true, index = 5, require = 0)
    private double siu$wheel(double axis, double x, double y, double horizontal, double vertical) {
        return siu$hosted && vertical != 0 ? vertical : axis;
    }
}
