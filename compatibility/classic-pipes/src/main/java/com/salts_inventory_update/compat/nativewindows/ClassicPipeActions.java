package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import jagm.classicpipes.inventory.menu.FilterSlot;
import jagm.classicpipes.inventory.menu.RecipePipeMenu;
import jagm.classicpipes.inventory.menu.RequestMenu;
import jagm.classicpipes.network.ServerBoundRequestPayload;
import jagm.classicpipes.network.ServerBoundSetFilterPayload;
import jagm.classicpipes.network.ServerBoundSlotDirectionPayload;
import jagm.classicpipes.network.ServerBoundTransferRecipePayload;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Validate the fields the publisher normally trusts from its own screen. */
final class ClassicPipeActions {
    @FunctionalInterface
    interface Binding {
        void accept(MenuType<AbstractContainerMenu> type);
    }

    private ClassicPipeActions() {}

    static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context, Object payload, Runnable action) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) return;
        if (payload instanceof ServerBoundRequestPayload request) {
            // The pipe network verifies availability and reports missing ingredients.
            if (!(menu instanceof RequestMenu terminal) || !request.requestPos().equals(terminal.getRequestPos())
                    || request.stack().isEmpty() || request.stack().getCount() > 999) return;
        } else if (payload instanceof ServerBoundSlotDirectionPayload change) {
            int slot = change.slot();
            if (!(menu instanceof RecipePipeMenu recipe) || !change.pos().equals(recipe.getPos())
                    || slot < 0 || slot >= 10 || !recipe.slotHasItem(slot) || !recipe.hasAvailableDirections()) return;
            var current = recipe.getSlotDirection(slot);
            if (change.direction() != recipe.nextDirection(current) && change.direction() != recipe.prevDirection(current))
                return;
        } else if (payload instanceof ServerBoundSetFilterPayload sample) {
            if (sample.slot() < 0 || sample.slot() >= menu.slots.size()
                    || !(menu.getSlot(sample.slot()) instanceof FilterSlot) || sample.stack().isEmpty()
                    || sample.stack().getCount() > 999) return;
        } else if (payload instanceof ServerBoundTransferRecipePayload transfer) {
            if (!(menu instanceof RecipePipeMenu) || !recipeSlots(transfer.slots(), transfer.recipe().size())) return;
            for (var item : transfer.recipe()) if (item.isEmpty() || item.getCount() > 999) return;
        }
        DesktopSessions.withSessionTransition(player, context.sessionId(), action);
        context.broadcastChanges();
    }

    static boolean recipeSlots(List<Integer> slots, int stacks) {
        if (slots.size() != stacks || stacks < 1 || stacks > 10) return false;
        int seen = 0;
        for (int slot : slots) {
            if (slot < 0 || slot >= 10 || (seen & 1 << slot) != 0) return false;
            seen |= 1 << slot;
        }
        return true;
    }
}
