package com.salts_inventory_update.compat.modular;

import me.desht.modularrouters.container.AbstractSmartFilterMenu;
import me.desht.modularrouters.container.FilterSlot;
import me.desht.modularrouters.container.ModuleMenu;
import me.desht.modularrouters.container.RouterMenu;
import me.desht.modularrouters.item.module.ModuleItem;
import me.desht.modularrouters.item.smartfilter.SmartFilterItem;
import me.desht.modularrouters.util.MFLocator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Resolve links outward from a live parent before asking the mod to open the destination.
 * The publisher sends the child's locator unchanged for Back, even for a filter in a module.
 */
final class RouterLinks {
    private RouterLinks() {}

    static boolean ghost(AbstractContainerMenu menu, int index) {
        return index >= 0 && index < menu.slots.size() && menu.getSlot(index) instanceof FilterSlot;
    }

    static boolean allows(AbstractContainerMenu menu, ServerPlayer owner, String action, MFLocator requested) {
        var current = RouterMenus.locator(menu);
        var pos = RouterMenus.position(menu);
        if (menu instanceof RouterMenu) {
            if (pos == null || !action.equals("MODULE_INSTALLED")) return false;
            for (int slot = 0; slot < 9; slot++)
                if (RouterControls.same(requested, MFLocator.moduleInRouter(pos, slot)))
                    return requested.getModuleStack(owner).getItem() instanceof ModuleItem;
            return false;
        }
        if (current == null) return false;
        if (menu instanceof AbstractSmartFilterMenu)
            return RouterControls.same(current, requested)
                    && action.equals(pos == null ? "MODULE_HELD" : "MODULE_INSTALLED")
                    && !current.getModuleStack(owner).isEmpty();
        if (!(menu instanceof ModuleMenu)) return false;
        if (action.equals("ROUTER")) return pos != null && RouterControls.same(current, requested);
        if (!action.equals(pos == null ? "FILTER_HELD" : "FILTER_INSTALLED")) return false;
        var module = current.getModuleStack(owner);
        if (module.isEmpty()) return false;
        for (int slot = 0; slot < 9; slot++) {
            if (!ghost(menu, slot)) continue;
            if (pos == null) {
                for (var hand : InteractionHand.values())
                    if (owner.getItemInHand(hand) == module
                            && RouterControls.same(requested, MFLocator.filterInHeldModule(hand, slot)))
                        return requested.getTargetItem(owner).getItem() instanceof SmartFilterItem;
            } else {
                for (int installed = 0; installed < 9; installed++)
                    if (RouterControls.same(requested, MFLocator.filterInInstalledModule(pos, installed, slot)))
                        return sameSocket(current, pos, installed)
                                && requested.getTargetItem(owner).getItem() instanceof SmartFilterItem;
            }
        }
        return false;
    }

    static MFLocator filter(ModuleMenu menu, int index) {
        if (!ghost(menu, index)) return null;
        var current = menu.getLocator();
        var pos = RouterMenus.position(menu);
        if (pos != null) {
            for (int slot = 0; slot < 9; slot++)
                if (sameSocket(current, pos, slot)) return MFLocator.filterInInstalledModule(pos, slot, index);
        } else {
            for (var hand : InteractionHand.values()) {
                if (RouterControls.same(current, MFLocator.heldModule(hand))) return MFLocator.filterInHeldModule(hand, index);
                for (int slot = 0; slot < 9; slot++)
                    if (RouterControls.same(current, MFLocator.filterInHeldModule(hand, slot)))
                        return MFLocator.filterInHeldModule(hand, index);
            }
        }
        return null;
    }

    private static boolean sameSocket(MFLocator current, BlockPos pos, int installed) {
        // Resource handlers on 26.x materialize new stacks on every read. Compare
        // the exact socket instead. Back can leave the filter locator on its parent.
        if (RouterControls.same(current, MFLocator.moduleInRouter(pos, installed))) return true;
        for (int filter = 0; filter < 9; filter++) {
            if (RouterControls.same(current, MFLocator.filterInInstalledModule(pos, installed, filter))) return true;
        }
        return false;
    }
}
