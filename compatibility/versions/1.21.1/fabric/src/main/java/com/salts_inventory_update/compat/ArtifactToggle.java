package com.salts_inventory_update.compat;

import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Artifacts 13.2.4 (Fabric) and 13.2.5 (NeoForge) invoke the key hint only on
 * the logical server. Leave ability descriptions, key state and styling to Artifacts.
 */
final class ArtifactToggle {
    private ArtifactToggle() {}

    static void append(ItemStack stack, List<Component> lines) {
        if (Minecraft.getInstance().player == null || stack.isEmpty()) return;
        Bindings.INSTANCE.appendHint(stack, lines);
    }

    // Resolve the optional components after both loaders have finished registration.
    private record Bindings(DataComponentType<?> toggle, DataComponentType<?> disabled,
                            Supplier<?> showTooltips, Method cosmetic, Method tooltip) {
        static final Bindings INSTANCE = resolve();

        private static Bindings resolve() {
            try {
                var types = Class.forName("artifacts.registry.ModDataComponents");
                var config = Class.forName("artifacts.Artifacts").getField("CONFIG").get(null);
                var client = config.getClass().getField("client").get(config);
                return new Bindings(component(types, "TOGGLE_KEY"), component(types, "DISABLED_BY_TOGGLE"),
                        (Supplier<?>) client.getClass().getField("showTooltips").get(client),
                        Class.forName("artifacts.util.TooltipHelper").getMethod("isCosmetic", ItemStack.class),
                        Class.forName("artifacts.client.ToggleKeyHandlers").getMethod("addTooltip",
                                Class.forName("artifacts.component.ToggleIdentifier"), boolean.class, Consumer.class));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot resolve Artifacts key hints", failure);
            }
        }

        private static DataComponentType<?> component(Class<?> types, String name) throws ReflectiveOperationException {
            return (DataComponentType<?>) ((Supplier<?>) types.getField(name).get(null)).get();
        }

        void appendHint(ItemStack stack, List<Component> lines) {
            var action = stack.get(toggle);
            if (action == null || !Boolean.TRUE.equals(showTooltips.get())) return;
            try {
                if (!(boolean) cosmetic.invoke(null, stack)) {
                    tooltip.invoke(null, action, stack.has(disabled), (Consumer<Component>) lines::add);
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot render Artifacts key hint", failure);
            }
        }
    }
}
