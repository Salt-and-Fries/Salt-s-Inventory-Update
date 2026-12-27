package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.justdirethings.common.containers.FuelCanisterContainer;
import com.direwolf20.justdirethings.common.containers.basecontainers.BaseContainer;
import com.salts_inventory_update.compat.nativewindows.DireFuelSlot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(value = FuelCanisterContainer.class, remap = false)
abstract class DireFuelSlotMixin extends BaseContainer {
    protected DireFuelSlotMixin(MenuType<?> type, int id) {
        super(type, id);
    }

    @Override protected int addSlotRange(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> modifier,
                                          int first, int x, int y, int count, int spacing) {
        var menu = (FuelCanisterContainer) (Object) this;
        if (first == 0 && count == 1 && handler == menu.handler && menu.playerEntity instanceof ServerPlayer player) {
            addSlot(new DireFuelSlot(player, menu, handler, modifier, first, x, y));
            return first + 1;
        }
        return super.addSlotRange(handler, modifier, first, x, y, count, spacing);
    }
}
