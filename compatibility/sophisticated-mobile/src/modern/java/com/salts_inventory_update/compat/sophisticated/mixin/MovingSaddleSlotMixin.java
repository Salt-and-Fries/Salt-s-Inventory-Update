package com.salts_inventory_update.compat.sophisticated.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.sophisticated.MovingSaddleSlot;
import java.util.List;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Both menus fetch the equipment slots before passing them to Sophisticated Core. */
@Pseudo
@Mixin(targets = {
    "net.p3pp3rf1y.sophisticatedstorageinmotion.common.gui.MovingStorageContainerMenu",
    "net.p3pp3rf1y.sophisticatedstorageinmotion.common.gui.MovingTankEntityContainerMenu"
}, remap = false)
abstract class MovingSaddleSlotMixin {
    @WrapOperation(method = {"<init>", "instantiateExtraSlots"}, at = @At(value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedstorageinmotion/entity/IMovingStorageEntity;instantiateExtraSlots()Ljava/util/List;"),
            require = 1, remap = false)
    private static List<Slot> salts_inventory_update$useSaddleOwner(@Coerce Object owner, Operation<List<Slot>> factory) {
        return MovingSaddleSlot.repair(owner, factory.call(owner));
    }
}
