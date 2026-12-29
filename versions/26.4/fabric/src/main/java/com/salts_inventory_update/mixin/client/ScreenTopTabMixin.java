package com.salts_inventory_update.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.client.DesktopTopTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Screen.class)
public abstract class ScreenTopTabMixin {
    @WrapMethod(method = "extractRenderStateWithTooltipAndSubtitles")
    private void salts$topTab(GuiGraphicsExtractor graphics, Operation<Void> original) {
        var mc = Minecraft.getInstance();
        int x = graphics.mouseX(), y = graphics.mouseY();
        if (mc.gui.screen() == (Object)this && DesktopTopTab.covers(mc, x, y))
            graphics.extractWithoutMouse(() -> original.call(graphics));
        else original.call(graphics);
        if (mc.gui.screen() == (Object)this) DesktopTopTab.extract(mc, graphics, x, y);
    }
}
