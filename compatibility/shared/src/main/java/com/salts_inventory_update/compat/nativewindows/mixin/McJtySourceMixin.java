package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import com.salts_inventory_update.compat.nativewindows.McJtyMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** GenericContainer.stillValid checks access on its cached block entity. A
 * replacement at the same position must not inherit the old window. */
@Pseudo
@Mixin(targets = "mcjty.lib.container.GenericContainer", remap = false)
abstract class McJtySourceMixin implements DesktopNativeBlockSource {
    @Shadow public abstract BlockPos getPos();

    @Override public @Nullable BlockPos desktopSourcePosition() {
        var menu = (AbstractContainerMenu) (Object) this;
        return McJtyMenus.hosted(menu.getType()) ? getPos() : null;
    }
}
