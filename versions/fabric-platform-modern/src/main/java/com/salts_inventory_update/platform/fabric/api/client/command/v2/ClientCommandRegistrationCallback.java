package com.salts_inventory_update.platform.fabric.api.client.command.v2;

import net.fabricmc.fabric.api.event.Event;

public final class ClientCommandRegistrationCallback {
    public static final Event<net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback> EVENT =
            net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback.EVENT;

    private ClientCommandRegistrationCallback() { }
}
