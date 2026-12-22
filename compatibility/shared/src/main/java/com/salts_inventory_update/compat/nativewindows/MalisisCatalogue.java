package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import java.util.function.Supplier;

/** Keep the mod's cycling light colours inside catalogue rendering, never actual inventory stacks. */
record MalisisCatalogue(Runnable begin, Runnable end) implements DesktopBuiltinAttachment {
    static Supplier<DesktopBuiltinAttachment> bind() {
        try {
            var colours = Class.forName("dev.mostlyharmless.malisisswitchesreborn.client.IndustrialLightCatalogueColours");
            var begin = bind(colours, "begin");
            var end = bind(colours, "end");
            return () -> new MalisisCatalogue(begin, end);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind MalisisSwitches catalogue colours", failure);
        }
    }

    private static Runnable bind(Class<?> colours, String name) throws NoSuchMethodException {
        var callback = colours.getMethod(name);
        return () -> {
            try {
                callback.invoke(null);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot " + name + " MalisisSwitches catalogue rendering", failure);
            }
        };
    }

    @Override public Runnable beginCreativeCatalog() {
        begin.run();
        return end;
    }
}
