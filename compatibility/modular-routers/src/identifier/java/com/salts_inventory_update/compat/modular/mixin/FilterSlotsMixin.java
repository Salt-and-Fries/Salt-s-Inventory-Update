package com.salts_inventory_update.compat.modular.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.modular.RouterRelease;
import java.util.stream.Stream;
import me.desht.modularrouters.core.ModDataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** MFLocator addresses the exact slot the player clicked. Compacting empty
 * samples on read shifts that address to a different filter or an empty slot. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.container.handler.BaseModuleHandler", remap = false)
abstract class FilterSlotsMixin {
    @Shadow @Final private DataComponentType<ItemContainerContents> componentType;

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/item/component/ItemContainerContents;nonEmptyItemCopyStream()Ljava/util/stream/Stream;"),
            require = 0)
    private Stream<ItemStack> siu$preservePositions(ItemContainerContents contents, Operation<Stream<ItemStack>> original) {
        if (RouterRelease.SNAPSHOT_FILTERS && componentType == ModDataComponents.FILTER.get())
            return contents.allItemsCopyStream();
        return original.call(contents);
    }
}
