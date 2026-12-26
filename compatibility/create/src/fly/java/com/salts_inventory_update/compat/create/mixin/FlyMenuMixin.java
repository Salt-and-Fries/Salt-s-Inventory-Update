package com.salts_inventory_update.compat.create.mixin;

import com.salts_inventory_update.compat.create.FlyHost;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.zurrtum.create.foundation.gui.menu.MenuBase", remap = false)
abstract class FlyMenuMixin extends AbstractContainerMenu implements FlyHost {
    @Unique private MenuType<?> siu$type;
    @Unique private Object siu$screen;

    protected FlyMenuMixin(MenuType<?> type, int id) { super(type, id); }

    @Override public void siu$attach(MenuType<?> type, Object screen) {
        siu$type = type;
        siu$screen = screen;
    }

    @Override public Object siu$screen() { return siu$screen; }

    @Override public MenuType<?> getType() {
        return siu$type == null ? super.getType() : siu$type;
    }
}
