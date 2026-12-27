package org.siu.fixture;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Exercise the registered Mods-list factories, including their return screen, with the world still loaded. */
final class BuildingSettings {
    private static final String CLOTH = "me.shedaniel.clothconfig2.gui.ClothConfigScreen";
    private static final String CLOTH_DEMO = "me.shedaniel.clothconfig2.gui.GlobalizedClothConfigScreen";
    private static final String SECTION = "net.neoforged.neoforge.client.gui.ConfigurationScreen$ConfigurationSectionScreen";
    private static final String LIGHTS = "com.mgen256.al.client.gui.AdditionalLightsConfigScreen";
    private static final String SALT = "com.salts_inventory_update.client.SaltsInventoryConfigScreen";
    private final String version;
    private final boolean fabric;
    private final boolean desktop;
    private final Supplier<?> active;
    private final Consumer<Screen> show;
    private Screen parent;
    private Screen measurements;
    private String initial;

    BuildingSettings(String version, boolean fabric, boolean desktop, Supplier<?> active, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.desktop = desktop;
        this.active = active;
        this.show = show;
    }

    void schedule(KeyBindings.Steps steps, Consumer<String> capture, BooleanSupplier enabled) {
        steps.add("building-parent", () -> {
            parent = new PauseScreen(true);
            show.accept(parent);
        }, () -> active.get() == parent, () -> {}, 5);
        settings(steps, capture, "bridge-options", "bridgingmod", "dev.isxander.yacl3.gui.YACLScreen");
        settings(steps, capture, "cloth-options", fabric ? "cloth-config" : "cloth_config", CLOTH_DEMO);
        if (!fabric && !version.equals("1.20.1"))
            steps.add("building-config-port", this::verifyConfigPort, () -> active.get() == parent, () -> {}, 3);
        if (fabric || !version.equals("1.20.1"))
            settings(steps, capture, "measure-options", "measurements", fabric && version.startsWith("1.") ? CLOTH : SECTION);
        if (!CreativeInput.classic(version))
            settings(steps, capture, "lights-options", "additional_lights",
                    !fabric ? SECTION : version.startsWith("26.") ? LIGHTS : CLOTH);
        if (desktop) {
            settings(steps, capture, "core-options", "salts_inventory_update", SALT);
            if (fabric) settings(steps, capture, "compat-options", "salts_inventory_compat", SALT);
        }
        steps.add("building-return", this::escape, () -> active.get() == null && enabled.getAsBoolean()
                && Minecraft.getInstance().player.inventoryMenu.getCarried().isEmpty(), () -> {}, 6);
    }

    private void settings(KeyBindings.Steps steps, Consumer<String> capture, String label, String mod, String expected) {
        steps.add(label, () -> show.accept(factory(mod)), () -> is(expected), () -> capture.accept(label), 10);
        if (expected.equals(CLOTH_DEMO)) {
            steps.add("cloth-expand", this::toggleSidebar, () -> expanded() && sliderPosition() > 14,
                    () -> capture.accept("cloth-expand"), 15);
            steps.add("cloth-collapse", this::toggleSidebar, () -> !expanded() && sliderPosition() == 14, () -> {}, 10);
        }
        if (mod.equals("measurements") && expected.equals(SECTION)) {
            steps.add("measure-fields", () -> {
                measurements = (Screen) active.get();
                var edit = widgets(measurements).stream().filter(Button.class::isInstance)
                        .filter(w -> w.visible && w.active && w.getY() < measurements.height / 2).findFirst().orElseThrow();
                HostedInput.click(measurements, version, edit.getX() + 4, edit.getY() + 4);
            }, () -> is(SECTION) && active.get() != measurements && measurementRowsPositioned((Screen) active.get()), () -> {
                verifyMeasureFields((Screen) active.get());
                capture.accept("measure-fields");
            }, 8);
            steps.add("measure-fields-close", this::escape, () -> active.get() == measurements, () -> {}, 5);
        }
        if (expected.equals(LIGHTS)) {
            steps.add("lights-change", () -> {
                Button change = fire();
                initial = change.getMessage().getString();
                HostedInput.click((Screen) active.get(), version, change.getX() + 4, change.getY() + 4);
            }, () -> !initial.equals(fire().getMessage().getString()), () -> {}, 5);
            steps.add("lights-cancel", this::escape, () -> active.get() == parent, () -> {}, 5);
            steps.add("lights-verify", () -> show.accept(factory(mod)),
                    () -> is(LIGHTS) && initial.equals(fire().getMessage().getString()), () -> {}, 6);
        }
        steps.add(label.equals("bridge-options") ? "bridge-close" : label + "-close",
                this::escape, () -> active.get() == parent, () -> {}, 6);
    }

    private boolean is(String name) {
        return active.get() instanceof Screen screen && screen.getClass().getName().equals(name) && !screen.children().isEmpty();
    }

    private void toggleSidebar() {
        var screen = (Screen) active.get();
        HostedInput.click(screen, version, sliderPosition() - 7, screen.height / 2);
    }

    private int sliderPosition() {
        try {
            var method = active.get().getClass().getDeclaredMethod("getSideSliderPosition");
            method.setAccessible(true);
            return (int) method.invoke(active.get());
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Cloth sidebar", e); }
    }

    private boolean expanded() {
        try { return (boolean) active.get().getClass().getMethod("isExpanded").invoke(active.get()); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read Cloth sidebar", e); }
    }

    static List<AbstractWidget> widgets(ContainerEventHandler parent) {
        var widgets = new ArrayList<AbstractWidget>();
        for (var child : parent.children()) {
            if (child instanceof AbstractWidget widget) widgets.add(widget);
            if (child instanceof ContainerEventHandler nested) widgets.addAll(widgets(nested));
        }
        return widgets;
    }

    private static boolean measurementRowsPositioned(Screen screen) {
        // OptionsList.Entry positions its children during rendering. A slow hosted frame can
        // span several ticks after the new screen has already become the active screen.
        String name = Component.translatable("measurements.configuration.lineColor").getString();
        return widgets(screen).stream().anyMatch(w -> w instanceof StringWidget && w.visible && w.getY() > 0
                && w.getMessage().getString().equals(name));
    }

    private static void verifyMeasureFields(Screen screen) {
        var rows = widgets(screen);
        for (String key : List.of("lineColor", "textColor", "textSize", "lineWidth", "lineWidthMax")) {
            var name = Component.translatable("measurements.configuration." + key).getString();
            var label = rows.stream().filter(w -> w instanceof StringWidget && w.visible && w.getMessage().getString().equals(name))
                    .findFirst().orElseThrow(() -> new IllegalStateException("Missing measurement label " + name));
            if (rows.stream().noneMatch(w -> w.visible && w.active && w.getX() > label.getX()
                    && Math.abs(w.getY() - label.getY()) <= 2))
                throw new IllegalStateException("No editable measurement field " + name);
        }
    }

    private Button fire() {
        var screen = (Screen) active.get();
        return screen.children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(button -> button.active && button.getY() == 88).findFirst().orElseThrow();
    }

    private void escape() {
        CreativeInput.tap((Screen) active.get(), com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE,
                CreativeInput.classic(version));
    }

    private Screen factory(String mod) {
        return factory(version, fabric, mod, parent);
    }

    static Screen factory(String version, boolean fabric, String mod, Screen parent) {
        return lookup(version, fabric, mod, parent)
                .orElseThrow(() -> new IllegalStateException("No configuration for " + mod));
    }

    private void verifyConfigPort() {
        try {
            boolean legacy = version.equals("1.21.1");
            var environment = Class.forName("net.neoforged.fml.loading.FMLEnvironment");
            boolean production = legacy ? environment.getField("production").getBoolean(null)
                    : (boolean) environment.getMethod("isProduction").invoke(null);
            String api = "fuzs.forgeconfigapiport.neoforge.api." + (legacy ? "forge.v4" : "v5");
            var registry = Class.forName(api + ".ForgeConfigRegistry").getField("INSTANCE").get(null);
            if (!registry.getClass().getSimpleName().equals("ForgeConfigRegistryImpl"))
                throw new IllegalStateException("Unexpected config port registry " + registry);

            // CommonAbstractions.isDevelopmentEnvironment(String) adds a mod-specific JVM
            // opt-in on top of the loader mode. Running a dev client alone is insufficient.
            boolean optedIn = Boolean.getBoolean("forgeconfigapiport.isDevelopmentEnvironment");
            boolean expected = !legacy && !production && optedIn;
            var view = lookup(version, false, "forgeconfigapiport", parent);
            var type = Class.forName("net.neoforged.fml.config.ModConfig$Type");
            var configs = Class.forName("net.neoforged.fml.config.ModConfigs");
            var filename = Class.forName("net.neoforged.fml.config.ModConfig").getMethod("getFileName");
            var configSet = configs.getMethod("getConfigSet", type);
            boolean sample = false;
            for (Object category : type.getEnumConstants())
                for (Object config : (Iterable<?>) configSet.invoke(null, category))
                    if ("forgeconfigapiport-server-forge.toml".equals(filename.invoke(config))) sample = true;
            if (view.isPresent() != expected || sample != expected)
                throw new IllegalStateException("Config port production=" + production + ", opt-in=" + optedIn
                        + ", sample=" + sample + ", screen=" + view);
            System.out.println("Forge Config API Port production=" + production + ", opt-in=" + optedIn + ", sample=" + sample
                    + ", factory=" + view.isPresent());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Forge Config API Port", failure);
        }
    }

    static Optional<Screen> lookup(String version, boolean fabric, String mod, Screen parent) {
        try {
            if (fabric) {
                var api = Class.forName("com.terraformersmc.modmenu.ModMenu");
                return Optional.ofNullable((Screen) api.getMethod("getConfigScreen", String.class, Screen.class)
                        .invoke(null, mod, parent));
            }
            var registration = registration(version, mod);
            return registration.isPresent() ? Optional.of(registration.get().create(parent)) : Optional.empty();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot open " + mod, failure); }
    }

    interface SettingsFactory {
        Screen create(Screen parent) throws ReflectiveOperationException;
    }

    // Some factories launch an external editor when invoked. Those entries may only be inspected.
    @SuppressWarnings("unchecked")
    static Optional<SettingsFactory> registration(String version, String mod) {
        try {
            boolean forge = version.equals("1.20.1");
            String fml = forge ? "net.minecraftforge.fml." : "net.neoforged.fml.";
            var list = Class.forName(fml + "ModList");
            var containerType = Class.forName(fml + "ModContainer");
            var container = ((Optional<?>) list.getMethod("getModContainerById", String.class)
                    .invoke(list.getMethod("get").invoke(null), mod)).orElseThrow();
            var info = containerType.getMethod("getModInfo").invoke(container);
            var handler = Class.forName(forge ? "net.minecraftforge.client.ConfigScreenHandler"
                    : "net.neoforged.neoforge.client.gui.IConfigScreenFactory");
            var method = Arrays.stream(handler.getMethods()).filter(m -> m.getParameterCount() == 1
                    && m.getName().equals(forge ? "getScreenFactoryFor" : "getForMod")
                    && m.getParameterTypes()[0].isInstance(info)).findFirst().orElseThrow();
            var factory = (Optional<?>) method.invoke(null, info);
            if (factory.isEmpty()) return Optional.empty();
            if (forge) return Optional.of(parent -> ((BiFunction<Minecraft, Screen, Screen>) factory.get())
                    .apply(Minecraft.getInstance(), parent));
            return Optional.of(parent -> (Screen) handler.getMethod("createScreen", containerType, Screen.class)
                    .invoke(factory.get(), container, parent));
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot inspect " + mod, failure); }
    }
}
