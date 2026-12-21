package com.salts_inventory_update.compat.forge;

import com.salts_inventory_update.compat.platform.LoaderMenus;
import java.util.function.Supplier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.MinecraftForge;

/** Register the original untyped entity menus during Forge's registry event. */
public final class ReviewedEntityMenuRegistration {
    private ReviewedEntityMenuRegistration() { }

    public static Supplier<MenuType<AbstractContainerMenu>> register(String id, Supplier<MenuType<AbstractContainerMenu>> factory) {
        var type = LoaderMenus.registerEntity(id, factory);
        if ("wolf".equals(id)) {
            MinecraftForge.EVENT_BUS.addListener(ReviewedWolfOpening::opened);
        }
        return type;
    }
}
