package com.salts_inventory_update.internal;

import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Resolve the loader's live registries once, including Forge's numeric ID mappings. */
public final class GameRegistries {
    private static final RegistryAccess BUILT_INS = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

    public static final Registry<MenuType<?>> MENU = BUILT_INS.registryOrThrow(Registries.MENU);
    public static final Registry<Item> ITEM = BUILT_INS.registryOrThrow(Registries.ITEM);
    public static final Registry<Block> BLOCK = BUILT_INS.registryOrThrow(Registries.BLOCK);
    public static final Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE = BUILT_INS.registryOrThrow(Registries.BLOCK_ENTITY_TYPE);
    public static final Registry<Attribute> ATTRIBUTE = BUILT_INS.registryOrThrow(Registries.ATTRIBUTE);

    private GameRegistries() { }
}
