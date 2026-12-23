package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** A paid use creates a provider containing only a channel name. Bind the
 * actual hand before the native aura charge, and leave offhand use untouched. */
@Pseudo
@Mixin(targets = "de.ellpeck.naturesaura.items.ItemEnderAccess", remap = false)
abstract class EnderOcularMixin {
    @WrapMethod(method = {"use", "m_7203_"}, remap = false)
    private InteractionResultHolder<ItemStack> siu$use(Level level, Player player, InteractionHand hand,
            Operation<InteractionResultHolder<ItemStack>> original) {
        if (hand != InteractionHand.MAIN_HAND) return original.call(level, player, hand);
        var stack = player.getMainHandItem();
        return DesktopMenuBindings.openFromItem(player, stack, InteractionResultHolder.fail(stack),
                () -> original.call(level, player, hand));
    }
}
