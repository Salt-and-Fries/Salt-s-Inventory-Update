package com.salts_inventory_update.api.server.desktop;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface DesktopServerWindowHandler<T extends AbstractContainerMenu, S> {
    /** Pure per-instance eligibility check before capture; false leaves the normal screen in charge. */
    default boolean supports(net.minecraft.server.level.ServerPlayer player, T menu) { return true; }

    /**
     * Require the publisher's native opening transport while retaining this handler's
     * lifecycle and actions. Opt in only for an original menu with a matching client
     * native template. Clients lacking or declining that template keep the original
     * screen. Leave false for custom menu factories or opening codecs.
     */
    default boolean usesNativeOpening() { return false; }

    /**
     * Opt in to one native quickMoveStack call for a matching player inventory slot.
     * That call owns the gesture even if the stack does not change, for example
     * when sampling a filter or rejecting an upgrade. Return false to leave
     * routing to the menu's regular gesture and transfer policies.
     */
    default boolean usesNativePlayerInventoryQuickMove(T menu) { return false; }

    /**
     * Resolve the initial screen title when a provider opens another object's menu.
     * Called on the server before the first snapshot. Keep this pure and preserve
     * the provider title unless the screen needs a different value for its controls.
     */
    default Component openingTitle(T menu, Component providerTitle) { return providerTitle; }

    default @Nullable S createState(DesktopServerSessionContext<T, S> context) {
        return null;
    }

    default void opened(DesktopServerSessionContext<T, S> context) {
    }

    default void tick(DesktopServerSessionContext<T, S> context) {
    }

    default void closed(DesktopServerSessionContext<T, S> context) {
    }

    default void visibilityChanged(DesktopServerSessionContext<T, S> context, boolean visible) {
    }
}
