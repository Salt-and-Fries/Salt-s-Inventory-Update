package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import me.almana.logisticsnetworks.item.WrenchItem;
import me.almana.logisticsnetworks.menu.ClipboardMenu;
import me.almana.logisticsnetworks.menu.FilterMenu;
import me.almana.logisticsnetworks.menu.RecipeCardMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Resolve the original slot, including the inventory shortcut and the wrench's nested filters. */
@Pseudo
@Mixin(targets = {
        "me.almana.logisticsnetworks.menu.FilterMenu",
        "me.almana.logisticsnetworks.menu.PatternSetterMenu",
        "me.almana.logisticsnetworks.menu.RecipeCardMenu",
        "me.almana.logisticsnetworks.menu.ClipboardMenu"
}, remap = false)
public abstract class LogisticsSourceMixin implements DesktopNativeItemSource {
    @Shadow(remap = false) @Final private InteractionHand hand;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        Object menu = this;
        if (menu instanceof FilterMenu filter) {
            if (filter.isNodeFilter()) return ItemStack.EMPTY;
            if (!filter.isClipboardFilter()) return filter.getOpenedStack();
        }
        if (hand == null || menu instanceof RecipeCardMenu card && card.isNodeTarget()) return ItemStack.EMPTY;
        var stack = owner.getItemInHand(hand);
        boolean wrench = menu instanceof ClipboardMenu || menu instanceof FilterMenu
                || menu instanceof RecipeCardMenu card && card.isEntryTarget();
        return wrench && !(stack.getItem() instanceof WrenchItem) ? ItemStack.EMPTY : stack;
    }
}
