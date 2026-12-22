package org.siu.reference;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.BiConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

public final class ReferenceLoader implements ClientModInitializer {
    @Override public void onInitializeClient() {
        try {
            var reference = new NativeReference();
            ClientTickEvents.END_CLIENT_TICK.register(client -> reference.tick());
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    static void mods(BiConsumer<String, String> record) {
        for (var mod : FabricLoader.getInstance().getAllMods()) {
            var metadata = mod.getMetadata();
            record.accept(metadata.getId(), metadata.getVersion().getFriendlyString());
        }
    }
}
