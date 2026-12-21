package com.salts_inventory_update.integration;

import net.minecraft.client.Minecraft;

/** Client-only events must never be resolved from the common server bootstrap. */
public final class DesktopClientEvents {
    public static final DesktopEvent<Minecraft> STARTED = new DesktopEvent<>("client-started");
    public static final DesktopEvent<Minecraft> END_TICK = new DesktopEvent<>("client-tick");

    private DesktopClientEvents() { }
}
