package com.salts_inventory_update.compat.modular.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "me.desht.modularrouters.client.gui.MouseOverHelp", remap = false)
public interface RouterHelpAccess {
    @Invoker("onMouseOver") void siu$drawHelp(GuiGraphicsExtractor graphics, int mouseX, int mouseY);
}
