package com.salts_inventory_update.compat.enviro.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import com.valoryk.envirotech.m_voidminer.ui.VoidMinerGUI;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.valoryk.envirotech.m_voidminer.ui.VoidMinerDropGUI", remap = false)
abstract class DropDialogMixin implements DesktopNativeDialog {
    @Shadow private VoidMinerGUI home;

    @Override public Screen desktopNativeParent(Screen inputOwner) {
        return home == inputOwner ? inputOwner : null;
    }
}
