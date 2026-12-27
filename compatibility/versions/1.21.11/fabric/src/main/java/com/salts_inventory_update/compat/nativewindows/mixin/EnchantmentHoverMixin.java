package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.salts_inventory_update.api.client.desktop.DesktopHudView;
import com.salts_inventory_update.compat.nativewindows.EnchantmentHover;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.darkhax.enchdesc.common.impl.EnchantmentDescriptionsMod", remap = false)
abstract class EnchantmentHoverMixin {
    @ModifyReturnValue(method = "getHoveredStack", at = @At("RETURN"), require = 1)
    private static ItemStack salts$desktopHover(ItemStack original) {
        var mc = Minecraft.getInstance();
        if (mc == null || !mc.isSameThread() || !(mc.screen instanceof DesktopHudView)) return original;
        return EnchantmentHover.fallback(original);
    }
}
