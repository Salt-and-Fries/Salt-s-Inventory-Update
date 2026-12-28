package org.siu.fixture;

import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;

/** A stationary vanilla diamond makes both of OctoLib / ShatterLib's UI layers observable. */
final class UiParticles {
    private final String root;
    private final String hudField;
    private final Map<Screen, Object> emitted = new java.util.IdentityHashMap<>();
    private Object current;

    UiParticles(String version) {
        hudField = version.equals("26.2") || version.equals("26.3") ? "HUD_PARTICLES" : "GUI_PARTICLES";
        root = (version.equals("1.21.1") ? "it.hurts.octostudios.octolib" : "it.hurts.shatterbyte.shatterlib")
                + ".client.particle.";
    }

    void emit(Screen screen) {
        try {
            Class<?> type = Class.forName(root + "UIParticle");
            Class<?> texture = Class.forName(type.getName() + "$Texture2D");
            Class<?> layer = Class.forName(type.getName() + "$Layer");
            var path = BuiltInRegistries.ITEM.getKey(Items.DIAMOND).withPath("textures/item/diamond.png");
            var image = texture.getConstructor(path.getClass(), int.class, int.class).newInstance(path, 16, 16);
            Object particle = type.getConstructor(texture, float.class, int.class, float.class, float.class, layer, float.class)
                    .newInstance(image, 0f, 60, 48f, 60f, layer.getField(screen == null ? "GUI" : "SCREEN").get(null), 0f);
            current = particle;
            emitted.put(screen, particle);
            if (screen != null) {
                type.getMethod("setScreen", Screen.class).invoke(particle, screen);
            }
            type.getMethod("instantiate").invoke(particle);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not emit the library UI particle", error);
        }
    }

    boolean rendering() {
        return (int) WorkshopFixture.read(current, "getTime") > 0 && !(boolean) WorkshopFixture.read(current, "isExpired");
    }

    boolean expired() {
        for (Object particle : emitted.values())
            if (!(boolean) WorkshopFixture.read(particle, "isExpired")) return false;
        try {
            Class<?> system = Class.forName(root + "ParticleSystem");
            var hud = system.getDeclaredField(hudField);
            var screens = system.getDeclaredField("SCREEN_PARTICLES");
            hud.setAccessible(true);
            screens.setAccessible(true);
            var attached = (Map<?, ?>) screens.get(null);
            for (Screen screen : emitted.keySet())
                if (screen != null && attached.containsKey(screen)) return false;
            return !((List<?>) hud.get(null)).contains(emitted.get(null));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot confirm particle cleanup", error);
        }
    }
}
