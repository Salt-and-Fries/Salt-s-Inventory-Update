package com.salts_inventory_update.integration;

import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** Client-only events must never be resolved from the common server bootstrap. */
public final class DesktopClientEvents {
    public static final DesktopEvent<Minecraft> STARTED = new DesktopEvent<>("client-started");
    public static final DesktopEvent<Minecraft> END_TICK = new DesktopEvent<>("client-tick");

    private static final DesktopEvent<Focus> FOCUS = new DesktopEvent<>("mouse-focus");

    public static DesktopSubscription registerMouseFocus(DesktopMouseFocus owner) {
        Objects.requireNonNull(owner);
        return FOCUS.subscribe(request -> {
            if (!request.reserved) request.reserved = owner.reserved(request.code, request.button, request.stack);
        });
    }

    public static boolean hasFocusListeners() { return FOCUS.hasListeners(); }

    public static boolean reserveMouseFocus(int code, boolean button, ItemStack hover) {
        if (hover.isEmpty()) return false;
        var request = new Focus(code, button, hover.copy());
        FOCUS.fire(request);
        return request.reserved;
    }

    private static final class Focus {
        final int code;
        final boolean button;
        final ItemStack stack;
        boolean reserved;

        Focus(int code, boolean button, ItemStack stack) {
            this.code = code;
            this.button = button;
            this.stack = stack;
        }
    }

    private DesktopClientEvents() { }
}
