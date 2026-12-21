package com.salts_inventory_update.compat.platform;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

public final class LoaderMenus {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, "salts_inventory_compat");

    private LoaderMenus() { }

    public static void initialize(IEventBus events) {
        MENUS.register(events);
    }

    public static <T extends AbstractContainerMenu> void register(
            String id, Supplier<MenuType<T>> factory, Consumer<MenuType<T>> bind) {
        MENUS.register(id, () -> {
            var type = factory.get();
            bind.accept(type);
            return type;
        });
    }

    public static <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerEntity(
            String id, Supplier<MenuType<T>> factory) {
        return MENUS.register(id, factory);
    }
}
