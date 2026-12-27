package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.client.desktop.DesktopHudView;
import com.salts_inventory_update.compat.nativewindows.EnchantmentHover;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Screen.class)
abstract class EnchantmentTooltipMixin {
    @WrapMethod(method = {"getTooltipFromItem", "method_25408"}, remap = false, require = 1)
    private static List<Component> salts$describeHoveredStack(Minecraft mc, ItemStack stack,
                                                              Operation<List<Component>> original) {
        if (!mc.isSameThread() || !(mc.screen instanceof DesktopHudView)) return original.call(mc, stack);
        return EnchantmentHover.with(stack, () -> original.call(mc, stack));
    }
}
