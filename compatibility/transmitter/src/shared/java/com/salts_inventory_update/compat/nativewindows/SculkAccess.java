package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** A transmitter opens a regular vanilla menu. Only that menu can use its link. */
public final class SculkAccess {
    public interface Target {
        void siu$bindTransmitter(ItemStack stack);
    }

    // null = outside detached validation, EMPTY = a local desktop menu.
    public static final ThreadLocal<ItemStack> CHECKING = new ThreadLocal<>();

    private final List<AbstractContainerMenu> previous = new ArrayList<>();

    public SculkAccess(ServerPlayer player) {
        DesktopSessions.hasOpenSessionMatching(player, menu -> {
            previous.add(menu);
            return false;
        });
    }

    public void bind(ServerPlayer player, ItemStack stack) {
        // Synchronous opens include both MenuProvider and useWithoutItem routes.
        // A toggle, failed open or ambiguous nested open grants no new access.
        var opened = new ArrayList<Target>(1);
        DesktopSessions.hasOpenSessionMatching(player, menu -> {
            if (menu instanceof Target target && !previous.contains(menu)) opened.add(target);
            return opened.size() > 1;
        });
        if (opened.size() == 1) opened.get(0).siu$bindTransmitter(stack.copy());
    }
}
