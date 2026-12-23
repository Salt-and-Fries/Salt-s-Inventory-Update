package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.laserio.common.containers.CardEnergyContainer;
import com.direwolf20.laserio.common.containers.CardItemContainer;
import com.direwolf20.laserio.common.containers.CardRedstoneContainer;
import com.direwolf20.laserio.common.containers.LaserNodeContainer;
import com.direwolf20.laserio.common.containers.customslot.FilterBasicSlot;
import com.direwolf20.laserio.common.items.CardCloner;
import com.direwolf20.laserio.common.items.cards.BaseCard;
import com.direwolf20.laserio.common.items.filters.BaseFilter;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Keep node, card and filter actions with the exact editor that sent them. */
final class LaserActions {
    private LaserActions() {}

    static boolean filters(String name) {
        return name.equals("card_item") || name.equals("card_fluid") || name.equals("card_chemical");
    }

    static boolean ghost(AbstractContainerMenu menu, int slot) {
        if (slot < 0 || slot >= menu.slots.size() || !(menu.getSlot(slot) instanceof FilterBasicSlot)) return false;
        return !(menu instanceof CardItemContainer) || menu.getSlot(0).getItem().getItem() instanceof BaseFilter;
    }

    static boolean card(AbstractContainerMenu menu, int slot, BlockPos pos) {
        return menu instanceof LaserNodeContainer node && slot >= 0 && slot < 9
                && node.tile.getBlockPos().equals(pos) && node.getSlot(slot).getItem().getItem() instanceof BaseCard;
    }

    static boolean filter(AbstractContainerMenu menu, int slot) {
        return menu instanceof CardItemContainer && slot == 0 && menu.getSlot(0).getItem().getItem() instanceof BaseFilter;
    }

    static boolean node(AbstractContainerMenu menu, BlockPos position, byte side) {
        if (side < 0 || side > 5) return false;
        if (menu instanceof LaserNodeContainer node) return node.tile.getBlockPos().equals(position);
        if (menu instanceof CardItemContainer card) return card.direction == side && card.sourceContainer.equals(position);
        if (menu instanceof CardEnergyContainer energy) return energy.direction == side && energy.sourceContainer.equals(position);
        return menu instanceof CardRedstoneContainer redstone
                && redstone.direction == side && redstone.sourceContainer.equals(position);
    }

    static boolean cloner(DesktopServerPayloadContext<AbstractContainerMenu> context, int slot) {
        return context.menu() instanceof LaserNodeContainer node && slot >= 0 && slot < 9
                && node.getSlot(slot).getItem().getItem() instanceof BaseCard
                && context.carriedStack().getItem() instanceof CardCloner;
    }

    static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context, boolean cloner, Runnable handle) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) return;
        if (menu instanceof LaserNodeContainer node && (node.tile == null || node.tile.isRemoved()
                || player.level().getBlockEntity(node.tile.getBlockPos()) != node.tile)) return;
        DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
            if (!cloner) {
                handle.run();
                return;
            }
            menu.setCarried(context.carriedStack());
            try {
                handle.run();
                context.setCarriedStack(menu.getCarried());
            } finally {
                menu.setCarried(ItemStack.EMPTY);
            }
        });
        context.broadcastChanges();
    }
}
