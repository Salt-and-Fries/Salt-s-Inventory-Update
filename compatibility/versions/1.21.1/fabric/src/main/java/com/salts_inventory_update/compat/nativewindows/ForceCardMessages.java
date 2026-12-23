package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

final class ForceCardMessages {
    private ForceCardMessages() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, ResourceLocation.fromNamespaceAndPath("forcecraft", "recipe_to_card"), action(false));
        DesktopServerApi.registerNativePayload(type, ResourceLocation.fromNamespaceAndPath("forcecraft", "save_card_recipe"), action(true));
    }

    private static DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> action(boolean save) {
        return context -> {
            var input = NativePayloads.buffer(context.data(), context.player().registryAccess());
            try {
                ForceCard.apply(context, input, save, () -> ItemStack.OPTIONAL_STREAM_CODEC.decode(input));
            } finally {
                input.release();
            }
        };
    }

    @SuppressWarnings("unchecked")
    static void save(ItemStack card, NonNullList<ItemStack> samples, ItemStack result) {
        var type = (DataComponentType<Object>) BuiltInRegistries.DATA_COMPONENT_TYPE
                .get(ResourceLocation.fromNamespaceAndPath("forcecraft", "recipe_contents"));
        if (type == null) throw new IllegalStateException("Missing ForceCraft card component");
        try {
            var contents = Class.forName("com.mrbysco.forcecraft.components.card.RecipeContentsData")
                    .getConstructor(NonNullList.class, ItemStack.class).newInstance(samples, result);
            card.set(type, contents);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing ForceCraft card contents", failure);
        }
    }
}
