package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.direwolf20.buildinggadgets2.client.screen.TemplateManagerGUI", remap = false)
abstract class GadgetNameFieldMixin {
    @Unique private static final UUID siu$emptySlot = new UUID(0, 0);

    // The 1.x editor reads both slot UUIDs on every render. A random UUID for
    // an empty slot falsely signals an item change and erases the current edit.
    @WrapOperation(method = "updateAsNeeded", require = 2, at = @At(value = "INVOKE",
            target = "Lcom/direwolf20/buildinggadgets2/util/GadgetNBT;getUUID(Lnet/minecraft/world/item/ItemStack;)Ljava/util/UUID;"))
    private UUID siu$stableEmptySlot(ItemStack stack, Operation<UUID> read) {
        return stack.isEmpty() && DesktopNativeRenderTarget.current().isPresent() ? siu$emptySlot : read.call(stack);
    }
}
