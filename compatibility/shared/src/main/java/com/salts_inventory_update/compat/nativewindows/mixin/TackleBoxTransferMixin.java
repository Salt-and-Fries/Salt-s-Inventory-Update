package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The publisher compares the slot number and both move ranges against the
 * storage grid alone, omitting the rod and its four accessory slots. */
@Pseudo
@Mixin(targets = "com.teammetallurgy.aquaculture.inventory.container.TackleBoxContainer", remap = false)
abstract class TackleBoxTransferMixin {
    @Definition(id = "rows", field = "Lcom/teammetallurgy/aquaculture/inventory/container/TackleBoxContainer;rows:I", remap = false)
    @Definition(id = "columns", field = "Lcom/teammetallurgy/aquaculture/inventory/container/TackleBoxContainer;collumns:I", remap = false)
    @Expression("this.rows * this.columns")
    @ModifyExpressionValue(method = {"quickMoveStack", "m_7648_"}, at = @At("MIXINEXTRAS:EXPRESSION"), require = 3)
    private int siu$firstPlayerSlot(int cells) {
        var menu = (AbstractContainerMenu) (Object) this;
        int firstPlayer = cells + 5;
        return menu.slots.size() == firstPlayer + 36 && menu.getSlot(firstPlayer).container instanceof Inventory
                ? firstPlayer : cells;
    }
}
