package org.siu.reference;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.BiConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class ReferenceLoader implements ClientModInitializer {
    static final boolean FABRIC = true;
    private int previousContainer = -1;

    @Override public void onInitializeClient() {
        try {
            var reference = new NativeReference();
            ClientTickEvents.END_CLIENT_TICK.register(client -> reference.tick());
            // A publisher screen can close itself before the next client tick.
            ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> {
                if (screen instanceof AbstractContainerScreen<?> container) record("client", container.getMenu());
            });
            ServerTickEvents.START_SERVER_TICK.register(server -> {
                for (var player : server.getPlayerList().getPlayers()) {
                    if (previousContainer == player.containerMenu.containerId) continue;
                    previousContainer = player.containerMenu.containerId;
                    record("server", player.containerMenu);
                }
            });
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    private static void record(String side, AbstractContainerMenu menu) {
        System.out.println("ATM_REFERENCE_CONTAINER " + side + " id=" + menu.containerId
                + " type=" + menu.getClass().getSimpleName() + " slots=" + menu.slots.size());
    }

    static void mods(BiConsumer<String, String> record) {
        for (var mod : FabricLoader.getInstance().getAllMods()) {
            var metadata = mod.getMetadata();
            record.accept(metadata.getId(), metadata.getVersion().getFriendlyString());
        }
    }
}
