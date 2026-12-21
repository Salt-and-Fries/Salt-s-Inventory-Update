package com.salts_inventory_update.compat;

import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

/** Use live loader registries for both menu registration and numeric enchantment IDs. */
public final class GameRegistries {
    private static final RegistryAccess BUILT_INS = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

    public static final Registry<MenuType<?>> MENU = BUILT_INS.registryOrThrow(Registries.MENU);
    public static final Registry<Item> ITEM = BUILT_INS.registryOrThrow(Registries.ITEM);
    public static final Registry<Block> BLOCK = BUILT_INS.registryOrThrow(Registries.BLOCK);
    public static final Registry<Enchantment> ENCHANTMENT = BUILT_INS.registryOrThrow(Registries.ENCHANTMENT);

    private GameRegistries() { }
}
