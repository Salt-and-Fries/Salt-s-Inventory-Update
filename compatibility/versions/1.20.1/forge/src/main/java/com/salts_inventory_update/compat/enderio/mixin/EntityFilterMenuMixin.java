package com.salts_inventory_update.compat.enderio.mixin;

import com.enderio.api.capability.StoredEntityData;
import com.enderio.base.common.menu.EntityFilterSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.compat.enderio.ServerEntityFilterSlot;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.enderio.base.common.menu.EntityFilterMenu", remap = false)
abstract class EntityFilterMenuMixin {
    @WrapOperation(method = "<init>", at = @At(value = "NEW",
            target = "com/enderio/base/common/menu/EntityFilterSlot"), require = 1, allow = 1)
    private EntityFilterSlot siu$sampleLevel(Consumer<StoredEntityData> setter, int index, int x, int y,
            Operation<EntityFilterSlot> create, @Local(argsOnly = true) Inventory inventory) {
        return inventory.player instanceof ServerPlayer owner ? new ServerEntityFilterSlot(setter, index, x, y, owner)
                : create.call(setter, index, x, y);
    }
}
