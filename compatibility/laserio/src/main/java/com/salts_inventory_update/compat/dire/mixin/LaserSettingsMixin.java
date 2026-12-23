package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.laserio.common.containers.LaserNodeContainer;
import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import com.salts_inventory_update.compat.nativewindows.LaserWindows;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The color dialog has no menu of its own. Match its actual originating node. */
@Pseudo
@Mixin(targets = "com.direwolf20.laserio.client.screens.LaserNodeSettingsScreen", remap = false)
abstract class LaserSettingsMixin implements DesktopNativeDialog, LaserWindows.Settings {
    @Shadow @Final protected LaserNodeContainer container;

    @Override public LaserNodeContainer siu$nodeMenu() { return container; }

    @Override public @Nullable Screen desktopNativeParent(@Nullable Screen owner) {
        if (!(owner instanceof AbstractContainerScreen<?> parent) || parent.getMenu() != container) return null;
        return parent;
    }
}
