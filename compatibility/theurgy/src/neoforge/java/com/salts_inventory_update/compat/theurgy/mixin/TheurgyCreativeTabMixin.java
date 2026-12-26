package com.salts_inventory_update.compat.theurgy.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStackLinkedSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Theurgy 1.119.0 and 1.118.1 emit both filters twice. NeoForge's development
 * validation rejects the entire creative inventory on the repeated pair. */
@Pseudo
@Mixin(targets = "com.klikli_dev.theurgy.registry.CreativeModeTabRegistry", remap = false)
public abstract class TheurgyCreativeTabMixin {
    @ModifyVariable(method = "lambda$static$2(Lnet/minecraft/world/item/CreativeModeTab$ItemDisplayParameters;"
        + "Lnet/minecraft/world/item/CreativeModeTab$Output;)V", at = @At("HEAD"),
        argsOnly = true, ordinal = 0, require = 0, remap = false)
    private static CreativeModeTab.Output salts$uniqueFilters(CreativeModeTab.Output target) {
        if (net.neoforged.fml.loading.FMLEnvironment.isProduction()) return target;
        var emitted = ItemStackLinkedSet.createTypeAndComponentsSet();
        return (stack, visibility) -> {
            if (visibility == CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS && stack.getCount() == 1) {
                var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (id.getNamespace().equals("theurgy")
                        && (id.getPath().equals("list_filter") || id.getPath().equals("attribute_filter"))
                        && !emitted.add(stack.copy())) return;
            }
            target.accept(stack, visibility);
        };
    }
}
