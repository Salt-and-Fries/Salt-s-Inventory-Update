package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Register independently. Only a successfully installed launcher reserves space for later controls. */
final class CharacterLaunchers {
    private WaystoneBindings waystones;
    private MufflerBindings muffler;

    // Callback names are compiler-generated and change between builds. Require a unique exact signature.
    static Method callback(Class<?> handler, Class<?>... args) throws NoSuchMethodException {
        Method match = null;
        for (Method method : handler.getDeclaredMethods()) {
            if (method.getReturnType() != void.class || !Modifier.isStatic(method.getModifiers())
                    || !Arrays.equals(method.getParameterTypes(), args)) continue;
            if (match != null) throw new NoSuchMethodException("Ambiguous callback on " + handler.getName());
            match = method;
        }
        if (match == null) throw new NoSuchMethodException("Missing callback on " + handler.getName());
        match.setAccessible(true);
        return match;
    }

    void waystones(Class<?> graphics, boolean balmEvent, Consumer<WaystoneBindings> register) {
        if (!DesktopEnvironment.isModLoaded("waystones")) return;
        CompatibilityRegistrations.register("waystones", () -> {
            var bindings = WaystoneBindings.bind(graphics, balmEvent);
            register.accept(bindings);
            waystones = bindings;
        });
    }

    void muffler(boolean legacy, BiConsumer<MufflerBindings, WaystoneBindings> register) {
        if (!DesktopEnvironment.isModLoaded("extremesoundmuffler")) return;
        CompatibilityRegistrations.register("extremesoundmuffler", () -> {
            var bindings = MufflerBindings.bind(legacy);
            register.accept(bindings, waystones);
            muffler = bindings;
        });
    }

    void attributes(String mod, Class<?> graphics, Consumer<AttributePanel.Bindings> register) {
        if (!DesktopEnvironment.isModLoaded(mod)) return;
        CompatibilityRegistrations.register(mod, () ->
            register.accept(AttributePanel.Bindings.bind(mod, graphics, muffler, waystones)));
    }

    void cosmetics(BiConsumer<CosmeticArmorButton.Bindings, WaystoneBindings> register) {
        if (!DesktopEnvironment.isModLoaded(CosmeticArmorPanel.MOD)) return;
        CompatibilityRegistrations.register(CosmeticArmorPanel.MOD, () ->
            NativeWindowPolish.installTemplate(CosmeticArmorPanel.MOD, CosmeticArmorPanel.MENU, CosmeticArmorPanel::new));
        CompatibilityRegistrations.register(CosmeticArmorPanel.MOD, () ->
            register.accept(CosmeticArmorButton.Bindings.bind(), waystones));
    }

    void advancements(Consumer<AdvancementTab.Bindings> register) {
        if (!DesktopEnvironment.isModLoaded("betteradvancements")) return;
        CompatibilityRegistrations.register("betteradvancements", () -> register.accept(AdvancementTab.Bindings.bind()));
    }
}
