package com.salts_inventory_update.compat.circuitry.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.swedz.little_big_redstone.gui.logicconfig.reference.HeldItemLogicConfigReference;
import net.swedz.little_big_redstone.gui.logicconfig.reference.LogicConfigReference;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Held configuration stores a hand, not a stack. A component edited on a board has no held owner. */
@Pseudo
@Mixin(targets = "net.swedz.little_big_redstone.gui.logicconfig.LogicConfigMenu", remap = false)
abstract class ConfigSourceMixin implements DesktopNativeItemSource {
    @Shadow @Final private LogicConfigReference reference;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return reference instanceof HeldItemLogicConfigReference item
                ? owner.getItemInHand(item.hand()) : ItemStack.EMPTY;
    }
}
