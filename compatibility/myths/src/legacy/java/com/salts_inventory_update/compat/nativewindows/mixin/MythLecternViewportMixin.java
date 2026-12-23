package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** CE's 1.x and 2.0 lecterns draw the animated book in a hard-coded
 * viewport and then reset to the entire game window. The desktop uses
 * a smaller target for this draw. Preserve the existing target at both
 * boundaries or the parchment, page choices and costs land outside it. */
@Pseudo
@Mixin(targets = "com.iafenvoy.iceandfire.screen.gui.LecternScreen", remap = false)
abstract class MythLecternViewportMixin {
    @Unique private final int[] siu$viewport = new int[4];
    @Unique private boolean siu$hosted;

    @Redirect(method = {"renderBg", "m_7286_", "method_2389"}, require = 1,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;viewport(IIII)V", ordinal = 0))
    private void siu$bookViewport(int x, int y, int width, int height,
                                  GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        siu$hosted = DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
        if (siu$hosted) {
            // 1.21.1 also queues the paper before changing its viewport.
            graphics.flush();
            GL11.glGetIntegerv(GL11.GL_VIEWPORT, siu$viewport);
            var pose = graphics.pose().last().pose();
            var window = Minecraft.getInstance().getWindow();
            x += (int) Math.round(pose.m30() * window.getGuiScale());
            // GL's origin is at the lower left. GUI coordinates start at the top.
            y += siu$viewport[3] - window.getHeight() - (int) Math.round(pose.m31() * window.getGuiScale());
        }
        RenderSystem.viewport(x, y, width, height);
    }

    @Redirect(method = {"renderBg", "m_7286_", "method_2389"}, require = 1,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;viewport(IIII)V", ordinal = 1))
    private void siu$paperViewport(int x, int y, int width, int height) {
        if (siu$hosted) RenderSystem.viewport(siu$viewport[0], siu$viewport[1], siu$viewport[2], siu$viewport[3]);
        else RenderSystem.viewport(x, y, width, height);
    }
}
