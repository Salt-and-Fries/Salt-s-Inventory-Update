package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.mininggadgets.common.containers.ModificationTableCommands;
import com.direwolf20.mininggadgets.common.containers.ModificationTableContainer;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

final class MiningTable {
    private MiningTable() {}

    private static ModificationTableContainer table(DesktopServerPayloadContext<AbstractContainerMenu> context,
            BlockPos target) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !context.menu().stillValid(player)
                || !(context.menu() instanceof ModificationTableContainer table)
                || !table.getTE().getBlockPos().equals(target)
                || player.level().getBlockEntity(target) != table.getTE()) return null;
        return table;
    }

    static void insert(DesktopServerPayloadContext<AbstractContainerMenu> context, BlockPos target, ItemStack sent) {
        var table = table(context, target);
        var carried = context.carriedStack();
        if (table == null || carried.isEmpty() || !ItemStack.matches(carried, sent)) return;
        // Invoke the publisher on this player's actual menu. Its normal packet handler
        // reconstructs a container and would clear the entire detached cursor.
        if (ModificationTableCommands.insertButton(table, carried.copyWithCount(1))) {
            carried.shrink(1);
            context.setCarriedStack(carried);
            context.broadcastChanges();
        }
    }

    static void extract(DesktopServerPayloadContext<AbstractContainerMenu> context, BlockPos target, String name) {
        var table = table(context, target);
        if (table == null || name.isEmpty() || name.length() > 100 || !context.carriedStack().isEmpty()) return;
        ModificationTableCommands.extractButton(table, context.player(), name);
        context.broadcastChanges();
    }
}
