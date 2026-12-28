package org.siu.fixture;

import static org.siu.fixture.WorkshopFixture.member;
import static org.siu.fixture.WorkshopFixture.read;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Exercise renderer controls through the pause menu, shortcut and title screen. */
public final class VideoControls {
    private final String version;
    private final Supplier<Screen> current;
    private Screen pause, options, video, shaders;
    private boolean enabledBeforeSearch;

    public VideoControls(String version, Supplier<Screen> current) {
        this.version = version;
        this.current = current;
    }

    public void schedule(HostedSteps steps, Consumer<Screen> open, Consumer<String> capture, Runnable inventory, String scenario) {
        steps.add("video-pause", () -> open.accept(pause = new PauseScreen(true)),
                () -> current.get() == pause, () -> {}, 10);
        steps.add("video-options", () -> button("menu.options"), () -> is("OptionsScreen"), () -> {
            options = current.get();
            capture.accept("video-options");
        }, 14);
        steps.add("video-sodium", () -> button("options.video"), () -> is(scenario.equals("oculus")
                ? "EmbeddiumVideoOptionsScreen" : version.equals("1.20.1") ? "SodiumOptionsGUI" : "VideoSettingsScreen"), () -> {
            video = current.get();
            capture.accept("video-sodium");
        }, 18);
        if (!scenario.equals("oculus")) steps.add("video-extra", () -> {
            if (!Component.translatable("sodium-extra.option.show_fps").getString().equals("Show FPS"))
                throw new IllegalStateException("Sodium Extra option is not present");
            if (version.equals("1.20.1")) extrasTab();
            else type((EditBox) member(member(video, "searchWidget"), "searchBox"), "show fps");
        }, () -> current.get() == video && extraVisible(),
                () -> capture.accept("video-extra"), 15);
        steps.add("video-restore", () -> video.onClose(), () -> current.get() == options, () -> {}, 8);
        steps.add("video-close", () -> {
            // In 1.20.1 Escape leaves the menus altogether. Done restores the parent.
            if (version.equals("1.20.1")) button("gui.done");
            else options.onClose();
        }, () -> current.get() == pause, () -> {}, 8);
        steps.add("video-world", () -> pause.onClose(), () -> current.get() == null, () -> {}, 8);
        if (!scenario.equals("sodiumonly")) shaderSearch(steps, capture);
        inventory.run();
    }

    private void extrasTab() {
        String extras = Component.translatable("sodium-extra.option.extras").getString();
        var button = video.children().stream().filter(w -> w.getClass().getSimpleName().equals("FlatButtonWidget")
                && ((Component) read(w, "getLabel")).getString().equals(extras)).findFirst().orElseThrow();
        var dim = member(button, "dim");
        HostedInput.click(video, version, (int) read(dim, "getCenterX"), (int) read(dim, "getCenterY"));
    }

    private boolean extraVisible() {
        if (!version.equals("1.20.1")) return "show fps".equals(member(member(video, "searchWidget"), "query"));
        var options = (List<?>) read(member(video, "currentPage"), "getOptions");
        return options.stream().anyMatch(o -> ((Component) read(o, "getName")).getString().equals("Show FPS"));
    }

    private void shaderSearch(HostedSteps steps, Consumer<String> capture) {
        steps.add("video-packs", this::iris, () -> is("ShaderPackScreen"), () -> {
            shaders = current.get();
            if (version.equals("1.20.1")) enabledBeforeSearch = enabled();
            capture.accept("video-packs");
            var names = packs();
            if (names.stream().noneMatch(n -> n.contains("Euphoria")) ||
                    names.stream().noneMatch(n -> n.startsWith("BSL_")))
                throw new IllegalStateException("Missing patched or original shader pack " + names);
        }, 20);
        steps.add("video-filter", () -> type((EditBox) member(shaders, "irisSearch$packSearchBox"), "bsl"),
                () -> current.get() == shaders && packs().size() == 1 && packs().get(0).startsWith("BSL_"),
                () -> {
                    if (version.equals("1.20.1") && enabledBeforeSearch != enabled())
                        throw new IllegalStateException("Shader search clicked the enable toggle");
                    capture.accept("video-filter");
                }, 15);
        steps.add("video-exit", () -> shaders.onClose(), () -> current.get() == null, () -> {}, 12);
    }

    // Select the actual generated pack at the title. Keep shader compilation out of the test world.
    void settings(HostedSteps steps, Consumer<Screen> open, Consumer<String> capture) {
        steps.add("shader-list", () -> {
            pause = current.get();
            try {
                var api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                var iris = api.getMethod("getInstance").invoke(null);
                open.accept((Screen) api.getMethod("openMainIrisScreenObj", Object.class).invoke(iris, pause));
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot open the Iris settings", error);
            }
        }, () -> is("ShaderPackScreen"), () -> shaders = current.get(), 16);
        steps.add("shader-patched", () -> type((EditBox) member(shaders, "irisSearch$packSearchBox"), "euphoria"),
                () -> !packs().isEmpty() && packs().stream().allMatch(name -> name.contains("Euphoria")), () -> {}, 12);
        steps.add("shader-selected", this::selectPatchedPack, () -> {
            Object selected = read(member(shaders, "shaderPackList"), "getSelected");
            return selected != null && ((String) read(selected, "getPackName")).contains("Euphoria")
                    && ((AbstractWidget) member(shaders, "screenSwitchButton")).active;
        }, () -> capture.accept("shader-selected"), 10);
        steps.add("shader-settings", () -> click((AbstractWidget) member(shaders, "screenSwitchButton")),
                () -> current.get() == shaders && (boolean) member(shaders, "optionMenuOpen")
                        && member(shaders, "shaderOptionList") != null,
                () -> capture.accept("shader-settings"), 25);
        steps.add("shader-search", () -> {
            Object options = member(shaders, "shaderOptionList");
            int left = (int) read(options, "irisSearch$getHeaderRowX");
            int top = (int) read(options, "irisSearch$getHeaderRowY");
            HostedInput.click(shaders, version, left + 16., top + 8.);
        }, () -> (boolean) read(member(shaders, "shaderOptionList"), "irisSearch$isSearchModeActive")
                && member(shaders, "irisSearch$searchBox") instanceof EditBox box && box.visible && box.active,
                () -> {}, 10);
        steps.add("shader-bloom", () -> type((EditBox) member(shaders, "irisSearch$searchBox"), "bloom"), () -> {
            Object options = member(shaders, "shaderOptionList");
            return (boolean) read(options, "irisSearch$isSearchModeActive")
                    && "bloom".equals(read(options, "irisSearch$getTypedSearchQuery"))
                    && ((List<?>) read(options, "children")).size() > 1;
        }, () -> capture.accept("shader-bloom"), 15);
        steps.add("shader-return", () -> shaders.onClose(), () -> current.get() == pause, () -> {}, 10);
        steps.add("shader-off", () -> {
            try {
                var api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object config = api.getMethod("getConfig").invoke(api.getMethod("getInstance").invoke(null));
                var type = Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig");
                type.getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, false);
                if ((boolean) type.getMethod("areShadersEnabled").invoke(config))
                    throw new IllegalStateException("Shader pack still active");
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot disable shaders before world join", error);
            }
        }, () -> current.get() == pause, () -> {}, 12);
    }

    private void selectPatchedPack() {
        Object list = member(shaders, "shaderPackList");
        var entries = (List<?>) read(list, "children");
        for (int i = 0; i < entries.size(); i++) {
            if (!entries.get(i).getClass().getSimpleName().equals("ShaderPackEntry")) continue;
            try {
                var method = list.getClass().getDeclaredMethod("getRowTop", int.class);
                method.setAccessible(true);
                int y = (int) method.invoke(list, i);
                HostedInput.click(shaders, version, shaders.width / 2., y + 7.);
                return;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot locate the Euphoria pack", error);
            }
        }
        throw new IllegalStateException("No Euphoria entry");
    }

    private boolean enabled() {
        return (boolean) member(read(member(shaders, "shaderPackList"), "getTopButtonRow"), "shadersEnabled");
    }

    private List<String> packs() {
        var rows = (List<?>) read(member(shaders, "shaderPackList"), "children");
        return rows.stream().filter(row -> row.getClass().getSimpleName().equals("ShaderPackEntry"))
                .map(row -> (String) read(row, "getPackName")).toList();
    }

    private void button(String key) {
        String text = Component.translatable(key).getString();
        click(BuildingSettings.widgets(current.get()).stream()
                .filter(w -> w.active && w.visible && w.getMessage().getString().equals(text))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing " + text + " on " + current.get())));
    }

    private void click(AbstractWidget widget) {
        HostedInput.click(current.get(), version, widget.getX() + widget.getWidth() / 2.,
                widget.getY() + widget.getHeight() / 2.);
    }

    private void type(EditBox field, String text) {
        if (field == null || !field.visible || !field.active) throw new IllegalStateException("No search field for " + text);
        click(field);
        CreativeInput.type(current.get(), text, CreativeInput.classic(version));
    }

    private boolean is(String simple) {
        return current.get() != null && current.get().getClass().getSimpleName().equals(simple);
    }

    private void iris() {
        try {
            var key = Class.forName("net.irisshaders.iris.Iris").getDeclaredField("shaderpackScreenKeybind");
            key.setAccessible(true);
            HostedInput.press((KeyMapping) key.get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot use the shader pack key", failure);
        }
    }
}
