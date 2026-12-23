package org.siu.reference;

import java.io.IOException;
import java.util.function.BiConsumer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod("atm_ui_reference")
public final class ReferenceLoader {
    static final boolean FABRIC = false;
    public ReferenceLoader() throws IOException {
        var reference = new NativeReference();
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> reference.tick());
    }

    static void mods(BiConsumer<String, String> record) {
        for (var mod : ModList.get().getMods()) record.accept(mod.getModId(), mod.getVersion().toString());
    }
}
