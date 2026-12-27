package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.client.desktop.DesktopHudView;
import com.salts_inventory_update.compat.nativewindows.EnchantmentHover;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;

/** Iceberg on Fabric reconstructs tooltips here after Screen.getTooltipFromItem has returned. */
@Mixin(ItemStack.class)
abstract class EnchantmentTooltipMixin {
    @WrapMethod(method = {"getTooltipLines", "method_7950"}, remap = false, require = 1)
    private List<Component> salts$describeHoveredStack(Item.TooltipContext context, Player player,
                                                       TooltipFlag flag, Operation<List<Component>> original) {
        var mc = Minecraft.getInstance();
        if (mc == null || !mc.isSameThread() || !(mc.screen instanceof DesktopHudView))
            return original.call(context, player, flag);
        return EnchantmentHover.with((ItemStack) (Object) this, () -> original.call(context, player, flag));
    }
}
