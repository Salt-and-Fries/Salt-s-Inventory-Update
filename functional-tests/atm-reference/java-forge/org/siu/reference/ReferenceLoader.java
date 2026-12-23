package org.siu.reference;

import java.io.IOException;
import java.util.function.BiConsumer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod("atm_ui_reference")
public final class ReferenceLoader {
    static final boolean FABRIC = false;
    public ReferenceLoader() throws IOException {
        var reference = new NativeReference();
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) reference.tick();
        });
    }

    static void mods(BiConsumer<String, String> record) {
        for (var mod : ModList.get().getMods()) record.accept(mod.getModId(), mod.getVersion().toString());
    }
}
