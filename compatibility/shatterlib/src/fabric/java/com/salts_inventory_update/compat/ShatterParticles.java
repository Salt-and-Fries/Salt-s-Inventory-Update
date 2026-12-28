package com.salts_inventory_update.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** 26.1.2 moved screen extraction from GameRenderer.render to extractGui.
 * ShatterLib's optional render injection misses it. NeoForge has its own event. */
final class ShatterParticles {
    private ShatterParticles() {}

    static void register() {
        var mod = FabricLoader.getInstance().getModContainer("shatterlib");
        if (mod.isEmpty() || !mod.get().getMetadata().getVersion().getFriendlyString().equals("0.7.0.2+26.1.2")) return;
        // Resolve the optional public entry point once. ShatterLib owns ticking and particle cleanup.
        MethodHandle render;
        try {
            var type = Class.forName("it.hurts.shatterbyte.shatterlib.client.particle.ParticleSystem", false,
                    ShatterParticles.class.getClassLoader());
            render = MethodHandles.publicLookup().findStatic(type, "renderScreenParticles",
                    MethodType.methodType(void.class, Screen.class, GuiGraphicsExtractor.class, float.class));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot link ShatterLib screen particles", e);
        }
        ScreenEvents.AfterExtract draw = (screen, graphics, mouseX, mouseY, partialTick) -> {
            try {
                render.invokeExact(screen, graphics, partialTick);
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Throwable e) {
                throw new IllegalStateException("ShatterLib screen particle extraction failed", e);
            }
        };
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> ScreenEvents.afterExtract(screen).register(draw));
    }
}
