package com.salts_inventory_update.compat.borderless;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.OptionInstance;

/** The published option instances outlive their screens. Cancel resets only the config. */
public final class DisplayOptions {
    private final List<Value> values;

    private DisplayOptions(List<Value> values) {
        this.values = values;
    }

    public static DisplayOptions capture(String guiPackage) {
        try {
            String config = guiPackage.endsWith(".neoforge.client.gui")
                    ? "de.nekeras.borderless.neoforge.client.config.Config" : "de.nekeras.borderless.config.Config";
            Object general = Class.forName(config).getField("GENERAL").get(null);
            Class<?> options = Class.forName(guiPackage + ".ConfigScreenOption");
            return new DisplayOptions(List.of(value(options, general, "enabled"),
                    value(options, general, "fullscreenMode"), value(options, general, "focusLoss")));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Borderless Window options", error);
        }
    }

    @SuppressWarnings("unchecked")
    private static Value value(Class<?> options, Object general, String name) throws ReflectiveOperationException {
        Supplier<?> config = (Supplier<?>) general.getClass().getField(name).get(general);
        var option = (OptionInstance<Object>) options.getField(name).get(null);
        Object initial = config.get();
        if (!initial.equals(option.get())) option.set(initial);
        return new Value(config, option, initial);
    }

    public void restore() {
        for (Value value : values) value.restore();
    }

    private record Value(Supplier<?> config, OptionInstance<Object> option, Object initial) {
        void restore() {
            // The widget callback writes the config only when its displayed value changes.
            if (!initial.equals(option.get())) option.set(initial);
            if (!initial.equals(config.get())) {
                try {
                    config.getClass().getMethod("set", Object.class).invoke(config, initial);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Cannot restore Borderless Window option", error);
                }
            }
        }
    }
}
