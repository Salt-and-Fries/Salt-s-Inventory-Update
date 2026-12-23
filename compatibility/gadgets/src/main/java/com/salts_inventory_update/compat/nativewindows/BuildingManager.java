package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.buildinggadgets2.common.containers.TemplateManagerContainer;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class BuildingManager {
    private BuildingManager() {}

    static boolean active(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        return context.visible() && !context.player().isSpectator()
                && context.menu() instanceof TemplateManagerContainer manager
                && context.menu().stillValid(context.player())
                && context.player().level().getBlockEntity(manager.getTe().getBlockPos()) == manager.getTe();
    }

    static boolean accepts(AbstractContainerMenu menu, BlockPos pos, int mode, String name) {
        if (!(menu instanceof TemplateManagerContainer manager)
                || !manager.getTe().getBlockPos().equals(pos) || name.length() > 50) return false;
        return switch (mode) {
            case 0 -> menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem()
                    && !menu.getSlot(1).getItem().is(net.minecraft.world.item.Items.PAPER);
            case 1 -> menu.getSlot(1).hasItem();
            default -> false;
        };
    }
}
