package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Bound the rotating dragon and banner to the portrait, above all six stat lines. */
@Pseudo
@Mixin(targets = "com.iafenvoy.iceandfire.screen.gui.DragonScreen", remap = false)
abstract class MythDragonPortraitMixin {
    @WrapOperation(method = {"renderBg", "m_7286_", "method_2389"}, require = 1, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;renderEntityInInventory("
                    + "Lnet/minecraft/client/gui/GuiGraphics;IIILorg/joml/Quaternionf;Lorg/joml/Quaternionf;"
                    + "Lnet/minecraft/world/entity/LivingEntity;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;m_280432_("
                    + "Lnet/minecraft/client/gui/GuiGraphics;IIILorg/joml/Quaternionf;Lorg/joml/Quaternionf;"
                    + "Lnet/minecraft/world/entity/LivingEntity;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/class_490;method_48472("
                    + "Lnet/minecraft/class_332;IIILorg/joml/Quaternionf;Lorg/joml/Quaternionf;Lnet/minecraft/class_1309;)V")
    })
    private void siu$clipPortrait(GuiGraphics graphics, int x, int y, int size,
                                  Quaternionf rotation, Quaternionf camera, LivingEntity creature, Operation<Void> draw) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var menu = screen.getMenu();
        boolean clip = DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
        if (clip) {
            int left = (screen.width - 176) / 2, top = (screen.height - 214) / 2;
            graphics.enableScissor(left + 26, top + 18, left + 151, top + 70);
        }
        try {
            draw.call(graphics, x, y, size, rotation, camera, creature);
        } finally {
            if (clip) graphics.disableScissor();
        }
    }
}
