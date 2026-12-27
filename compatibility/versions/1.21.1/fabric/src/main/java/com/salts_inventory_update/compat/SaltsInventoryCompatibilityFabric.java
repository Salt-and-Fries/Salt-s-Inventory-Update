package com.salts_inventory_update.compat;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class SaltsInventoryCompatibilityFabric implements ModInitializer {
    @Override public void onInitialize() {
        CompatibilityBootstrap.initializeCommon();
        if (FabricLoader.getInstance().getModContainer("deeperdarker")
                .filter(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("1.3.3-plus-b")).isPresent()) {
            supportBoards("sign", BlockEntityType.SIGN);
            supportBoards("hanging_sign", BlockEntityType.HANGING_SIGN);
        }
    }

    // This release calls the vanilla sign constructors but overrides getType() with its
    // own saved type. Bind only its actual registered states, in either mod load order.
    private static void supportBoards(String name, BlockEntityType<?> parent) {
        var id = ResourceLocation.fromNamespaceAndPath("deeperdarker", name);
        var types = BuiltInRegistries.BLOCK_ENTITY_TYPE;
        types.getOptional(id).ifPresentOrElse(type -> addBoards(name, type, parent),
            () -> RegistryEntryAddedCallback.event(types).register((index, key, type) -> {
                if (key.equals(id)) addBoards(name, type, parent);
            }));
    }

    private static void addBoards(String name, BlockEntityType<?> type, BlockEntityType<?> parent) {
        for (String prefix : new String[] {"echo_", "echo_wall_", "bloom_", "bloom_wall_"}) {
            BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("deeperdarker", prefix + name))
                .filter(block -> type.isValid(block.defaultBlockState()) && !parent.isValid(block.defaultBlockState()))
                .ifPresent(block -> ((FabricBlockEntityType) parent).addSupportedBlock(block));
        }
    }
}
