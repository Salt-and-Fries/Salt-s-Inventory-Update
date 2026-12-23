package com.salts_inventory_update.compat.enviro.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.valoryk.vlib.core.ui.client.VLContainerScreen;
import com.valoryk.vlib.core.ui.client.screen.element.container.base.BaseContainerElement;
import com.valoryk.vlib.core.ui.client.screen.util.GuiUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The publisher's raw GL scissor uses the screen height. Use GUI coordinates
 * for the hosted framebuffer so list rows follow their original viewport. */
@Pseudo
@Mixin(targets = "com.valoryk.vlib.core.ui.client.screen.element.container.ScissorContainerElement", remap = false)
abstract class CategoryClipMixin {
    @Unique private boolean siu$hostedList() {
        if (!(((BaseContainerElement) (Object) this).getScreen() instanceof VLContainerScreen<?> owner)) return false;
        var menu = owner.getMenu();
        var type = BuiltInRegistries.MENU.getKey(menu.getType());
        return type != null && type.getNamespace().equals("envirocore")
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
    }

    @Unique private void siu$start(GuiGraphics graphics, int x, int y, int w, int h) {
        if (siu$hostedList()) graphics.enableScissor(x, y, x + w, y + h);
        else GuiUtils.guiScissorStart(x, y, w, h);
    }

    @Unique private void siu$stop(GuiGraphics graphics) {
        if (siu$hostedList()) graphics.disableScissor();
        else GuiUtils.guiScissorEnd();
    }

    @Redirect(method = "renderBg", at = @At(value = "INVOKE",
            target = "Lcom/valoryk/vlib/core/ui/client/screen/util/GuiUtils;guiScissorStart(IIII)V"))
    private void siu$clipBg(int x, int y, int w, int h, GuiGraphics graphics, double mx, double my, float delta) {
        siu$start(graphics, x, y, w, h);
    }

    @Redirect(method = "renderBg", at = @At(value = "INVOKE",
            target = "Lcom/valoryk/vlib/core/ui/client/screen/util/GuiUtils;guiScissorEnd()V"))
    private void siu$restoreBg(GuiGraphics graphics, double mx, double my, float delta) {
        siu$stop(graphics);
    }

    @Redirect(method = "renderFg", at = @At(value = "INVOKE",
            target = "Lcom/valoryk/vlib/core/ui/client/screen/util/GuiUtils;guiScissorStart(IIII)V"))
    private void siu$clipFg(int x, int y, int w, int h, GuiGraphics graphics, double mx, double my) {
        siu$start(graphics, x, y, w, h);
    }

    @Redirect(method = "renderFg", at = @At(value = "INVOKE",
            target = "Lcom/valoryk/vlib/core/ui/client/screen/util/GuiUtils;guiScissorEnd()V"))
    private void siu$restoreFg(GuiGraphics graphics, double mx, double my) {
        siu$stop(graphics);
    }
}
