package com.salts_inventory_update.compat.neural.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import dev.shadowsoffire.hostilenetworks.gui.DataCenterScreen;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A broken shell always reports the missing layers. Keep those exact messages
 * in a dedicated strip below the machine instead of a pointer-only tooltip. */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.gui.DataCenterScreen", remap = false)
abstract class DataCenterWarningMixin {
    @Redirect(method = "renderShellInvalidTooltip", at = @At(value = "INVOKE",
            target = "Ldev/shadowsoffire/hostilenetworks/gui/DataCenterScreen;drawOnLeft(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Ljava/util/List;II)V"))
    private void siu$shellReport(DataCenterScreen screen, GuiGraphicsExtractor graphics,
                                 List<? extends FormattedText> lines, int top, int width) {
        if (DesktopNativeRenderTarget.current().isEmpty()) {
            screen.drawOnLeft(graphics, lines, top, width);
            return;
        }
        var font = Minecraft.getInstance().font;
        int x = screen.getLeftPos() + 9; // Publisher shifts this call three pixels left.
        int y = screen.getTopPos() + 229;
        for (var message : lines) {
            for (var line : font.split(message, 218)) {
                graphics.text(font, line, x, y, 0xFFFFFFFF, false);
                y += 10;
            }
        }
    }
}
