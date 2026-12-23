package com.salts_inventory_update.compat.draconic.mixin;

import codechicken.lib.gui.modular.lib.GuiRender;
import com.brandon3055.brandonscore.client.gui.modulargui.ShaderEnergyBar;
import com.salts_inventory_update.compat.draconic.DraconicWindow;
import java.awt.Rectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Only a captured DE machine has a different framebuffer from the Minecraft window. */
@Pseudo
@Mixin(targets = "com.brandon3055.brandonscore.client.gui.modulargui.ShaderEnergyBar", remap = false)
abstract class DraconicEnergyMixin {
    @Redirect(method = "renderBackground", at = @At(value = "INVOKE",
            target = "Lcom/brandon3055/brandonscore/client/gui/modulargui/ShaderEnergyBar;toScreenSpace(DDDD)Ljava/awt/Rectangle;"))
    private Rectangle siu$barOrigin(ShaderEnergyBar bar, double x, double y, double width, double height,
                                     GuiRender render, double mouseX, double mouseY, float partialTick) {
        return render instanceof DraconicWindow.PanelRender panel ? panel.energyBar(x, y, width, height)
                : bar.toScreenSpace(x, y, width, height);
    }
}
