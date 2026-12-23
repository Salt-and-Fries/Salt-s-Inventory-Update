package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.cyclops.cyclopscore.inventory.container.ItemInventoryContainer;
import org.cyclops.integrateddynamics.inventory.container.ContainerLogicProgrammerPortable;
import org.cyclops.integrateddynamics.inventory.container.ContainerWrenchConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {
        "org.cyclops.integrateddynamics.inventory.container.ContainerLabeller",
        "org.cyclops.integrateddynamics.inventory.container.ContainerOnTheDynamicsOfIntegration",
        "org.cyclops.integrateddynamics.inventory.container.ContainerWrenchConfig",
        "org.cyclops.integrateddynamics.inventory.container.ContainerLogicProgrammerPortable"
}, remap = false)
abstract class DynamicsOwnerMixin implements DesktopNativeItemSource {
    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        Object menu = this;
        if (menu instanceof ItemInventoryContainer<?> item) return item.getItemStack(owner);
        if (menu instanceof ContainerWrenchConfig wrench) return wrench.getItemStack();
        return ((ContainerLogicProgrammerPortable) menu).getItemStack(owner);
    }
}
