package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.leclowndu93150.thaumaturge.client.screen.golem.GolemBuilderScreen;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {
        "com.leclowndu93150.thaumaturge.client.screen.golem.GolemBuilderScreen$CraftButton",
        "com.leclowndu93150.thaumaturge.client.screen.widget.TTHoverButton",
        "com.leclowndu93150.thaumaturge.client.screen.widget.TTImageButton"
}, remap = false)
abstract class ThaumGolemButtonMixin {
    @WrapMethod(method = "renderWidget", remap = false, require = 1)
    private void siu$keepPanel(GuiGraphics graphics, int x, int y, float tick, Operation<Void> draw) {
        LegacyFluidLayer.blended(Minecraft.getInstance().screen instanceof GolemBuilderScreen,
                draw, graphics, x, y, tick);
    }
}
