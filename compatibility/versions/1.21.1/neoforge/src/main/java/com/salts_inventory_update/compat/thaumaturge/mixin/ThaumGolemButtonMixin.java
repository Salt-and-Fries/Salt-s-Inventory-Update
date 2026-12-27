package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.leclowndu93150.thaumaturge.client.screen.golem.GolemBuilderScreen;
import com.leclowndu93150.thaumaturge.client.screen.golem.GolemLogisticsScreen;
import com.leclowndu93150.thaumaturge.client.screen.golem.SealScreen;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {
        "com.leclowndu93150.thaumaturge.client.screen.golem.GolemBuilderScreen$CraftButton",
        "com.leclowndu93150.thaumaturge.client.screen.golem.SealScreen$StateButton",
        "com.leclowndu93150.thaumaturge.client.screen.widget.TTSlider",
        "com.leclowndu93150.thaumaturge.client.screen.widget.TTHoverButton",
        "com.leclowndu93150.thaumaturge.client.screen.widget.TTImageButton"
}, remap = false)
abstract class ThaumGolemButtonMixin {
    @WrapMethod(method = "renderWidget", remap = false, require = 1)
    private void siu$keepPanel(GuiGraphics graphics, int x, int y, float tick, Operation<Void> draw) {
        var screen = Minecraft.getInstance().screen;
        boolean solid = screen instanceof GolemBuilderScreen || screen instanceof GolemLogisticsScreen;
        if (screen instanceof SealScreen seal) {
            // Only the interior buttons sit on opaque wax. The redstone switch and
            // panel tabs orbit the same (88,72) center at radius 86 over empty space.
            var control = (AbstractWidget)(Object)this;
            int dx = control.getX() + control.getWidth() / 2 - seal.getGuiLeft() - 88;
            int dy = control.getY() + control.getHeight() / 2 - seal.getGuiTop() - 72;
            solid = dx * dx + dy * dy <= 52 * 52;
        }
        LegacyFluidLayer.blended(solid, draw, graphics, x, y, tick);
    }
}
