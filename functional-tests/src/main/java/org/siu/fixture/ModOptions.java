package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

/** Resolve the actual Mods list entries and keep the search field's input in its owning screen. */
public final class ModOptions {
    private static final String CREATURES = "variantsandventures";
    private static final String DROPS = "getittogetherdrops";
    private final String version;
    private final boolean fabric;
    private final Supplier<?> current;
    private final Consumer<Screen> show;
    private Screen parent;
    private Screen editor;

    public ModOptions(String version, boolean fabric, Supplier<?> current, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.current = current;
        this.show = show;
    }

    public void schedule(HostedSteps steps, Consumer<String> capture, Consumer<String> world) {
        steps.add("options-parent", () -> {
            parent = new PauseScreen(true);
            show.accept(parent);
        }, this::atParent, () -> {}, 6);
        steps.add("options-mobs", () -> open(CREATURES), this::inEditor, () -> {
            if (!search().getValue().isEmpty()) throw new IllegalStateException("Unexpected initial search");
            capture.accept("options-mobs");
        }, 10);
        steps.add("options-search", () -> {
            CreativeInput.clickSearch(editor, version, search(), false);
            boolean classic = CreativeInput.classic(version);
            CreativeInput.type(editor, "g", classic);
            CreativeInput.tap(editor, InputConstants.KEY_E, classic);
            CreativeInput.type(editor, "elid", classic);
        }, () -> inEditor() && search().isFocused() && search().getValue().equals("gelid"),
                () -> capture.accept("options-search"), 10);
        steps.add("options-clear", () -> {
            for (int i = 0; i < 5; i++) key(InputConstants.KEY_BACKSPACE);
        }, () -> inEditor() && search().getValue().isEmpty(), () -> {}, 6);
        steps.add("options-mobs-return", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 6);
        if (!fabric && version.equals("1.20.1")) {
            // This Forge release registers a server config without a config screen.
            steps.add("options-drops-absent", () -> {
                if (BuildingSettings.lookup(version, false, DROPS, parent).isPresent())
                    throw new IllegalStateException("Unexpected Forge drop settings factory");
            }, this::atParent, () -> {}, 4);
        } else {
            // NeoForge and Config API Port auto-open the sole editable section during init.
            // The factory's parent screen is no longer the active editor by the time it renders.
            boolean cloth = fabric && version.startsWith("1.");
            steps.add("options-drops", () -> open(DROPS), () -> current.get() instanceof Screen view
                    && view.getClass().getName().equals(cloth ? BuildingSettings.CLOTH : BuildingSettings.SECTION)
                    && (!cloth || view == editor) && !view.children().isEmpty(), () -> capture.accept("options-drops"), 10);
            steps.add("options-drops-return", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 6);
        }
        if (version.equals("1.20.1") || (fabric && version.equals("1.21.11"))) {
            steps.add("options-tiny-absent", () -> {
                if (BuildingSettings.lookup(version, fabric, "tinymultiblocklib", parent).isPresent())
                    throw new IllegalStateException("Unexpected preview options factory");
            }, this::atParent, () -> {}, 4);
        } else {
            steps.add("options-tiny", () -> open("tinymultiblocklib"), () -> current.get() instanceof Screen view
                    && view.getClass().getName().equals(BuildingSettings.SECTION) && !view.children().isEmpty(),
                    () -> capture.accept("options-tiny"), 10);
            steps.add("options-tiny-return", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 6);
        }
        steps.add("options-reopen", () -> open(CREATURES), () -> inEditor() && search().getValue().isEmpty(),
                () -> capture.accept("options-reopen"), 8);
        steps.add("options-close", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 5);
        steps.add("options-world", () -> key(InputConstants.KEY_ESCAPE), () -> {
            var player = Minecraft.getInstance().player;
            return current.get() == null && player.containerMenu == player.inventoryMenu
                    && player.inventoryMenu.getCarried().isEmpty();
        }, () -> {}, 5);
        new TinyPreview().schedule(steps, world);
    }

    private boolean atParent() { return current.get() == parent; }

    private void open(String id) {
        editor = BuildingSettings.factory(version, fabric, id, parent);
        show.accept(editor);
    }

    private boolean inEditor() {
        return current.get() == editor && editor != parent && !editor.children().isEmpty();
    }

    private EditBox search() {
        return BuildingSettings.widgets(editor).stream()
                .filter(w -> w.getClass().getName().equals("dev.isxander.yacl3.gui.SearchFieldWidget") && w.visible)
                .map(EditBox.class::cast).findFirst().orElseThrow(() -> new IllegalStateException(
                        "No active search in " + editor.getClass().getName()));
    }

    private void key(int code) {
        CreativeInput.tap((Screen) current.get(), code, CreativeInput.classic(version));
    }
}
