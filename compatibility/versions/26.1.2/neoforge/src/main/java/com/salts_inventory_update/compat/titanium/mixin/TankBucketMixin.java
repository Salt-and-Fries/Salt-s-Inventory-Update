package com.salts_inventory_update.compat.titanium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Titanium simulates a bucket exchange with ItemAccess.forStack, which cannot
 * change the underlying item. The server already uses a replaceable cursor. */
@Pseudo
@Mixin(targets = "com.hrznstudio.titanium.client.screen.addon.TankScreenAddon", remap = false)
abstract class TankBucketMixin {
    @Unique private static final boolean siu$bucketSimulation = ModList.get().getModContainerById("titanium")
            .map(mod -> "4.0.19".equals(mod.getModInfo().getVersion().toString())).orElse(false);

    @WrapOperation(method = {"mouseClicked", "getTooltipLines"}, at = @At(value = "INVOKE",
            target = "Lcom/hrznstudio/titanium/client/screen/addon/TankScreenAddon;getCarriedHandler(Lnet/minecraft/world/item/ItemStack;)Lnet/neoforged/neoforge/transfer/ResourceHandler;"))
    private ResourceHandler<FluidResource> siu$bucketPreview(ItemStack stack, Operation<ResourceHandler<FluidResource>> original) {
        if (!siu$bucketSimulation || !(stack.getItem() instanceof BucketItem || stack.is(Items.MILK_BUCKET))
                || DesktopNativeWidgetInput.hostedScreenFor((GuiEventListener) (Object) this) == null)
            return original.call(stack);
        // Match the publisher's oneByOne exchange without touching live player inventory during hover.
        var preview = new ItemStacksResourceHandler(1);
        preview.set(0, ItemResource.of(stack), 1);
        return ItemAccess.forHandlerIndexStrict(preview, 0).oneByOne().getCapability(Capabilities.Fluid.ITEM);
    }
}
