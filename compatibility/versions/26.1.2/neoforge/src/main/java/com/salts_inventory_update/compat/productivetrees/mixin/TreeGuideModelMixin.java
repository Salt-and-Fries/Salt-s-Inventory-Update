package com.salts_inventory_update.compat.productivetrees.mixin;

import java.util.Map;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientItemInfoLoader.LoadedClientInfos.class, remap = false)
abstract class TreeGuideModelMixin {
    // The book requests productivetrees:book. Version 1.3.1 ships its item model
    // and texture but omits items/book.json. Use the loader's fresh map on each
    // reload so higher priority resource packs can supply their own definition.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$treeGuideModel(Map<Identifier, ClientItem> items, CallbackInfo ci) {
        items.putIfAbsent(Identifier.parse("productivetrees:book"),
                new ClientItem(ItemModelUtils.plainModel(Identifier.parse("productivetrees:item/book")),
                        ClientItem.Properties.DEFAULT));
    }
}
