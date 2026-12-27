package org.siu.fixture;

import static org.siu.fixture.WorkshopFixture.read;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** The registered Configured browser for a real Framework consumer, with a live settings round trip. */
public final class ConfiguredMenu {
    private static final String PACKAGE = "com.mrcrayfish.configured.client.screen.";
    private static final String MOD = "refurbished_furniture";
    private final String version;
    private final boolean fabric;
    private final Supplier<?> active;
    private final Consumer<Screen> show;
    private Screen parent;
    private Screen files;
    private Object property;
    private boolean initial;

    public ConfiguredMenu(String version, boolean fabric, Supplier<?> active, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.active = active;
        this.show = show;
    }

    public void schedule(KeyBindings.Steps steps, Consumer<String> capture, BiConsumer<Integer, Integer> pointer) {
        steps.add("configured-parent", () -> {
            parent = new PauseScreen(true);
            show.accept(parent);
        }, () -> active.get() == parent, () -> {}, 5);
        steps.add("configured-files", () -> {
            property = doorbellProperty();
            initial = value();
            files = BuildingSettings.factory(version, fabric, MOD, parent);
            show.accept(files);
        }, () -> active.get() == files && showing("ModConfigSelectionScreen") && file("CLIENT").active,
                () -> capture.accept("configured-files"), 9);
        steps.add("configured-editor", () -> click(file("CLIENT")),
                () -> editing(initial) && rows().size() > 1, () -> capture.accept("configured-editor"), 8);
        steps.add("configured-search", () -> {
            var search = (EditBox) field(screen(), "searchTextField");
            click(search);
            CreativeInput.type(screen(), "doorbell", CreativeInput.classic(version));
        }, () -> rows().size() == 1 && editing(initial), () -> capture.accept("configured-search"), 8);
        steps.add("configured-help", () -> {
            var button = toggle();
            pointer.accept(button.getX() - 30, button.getY() + 8);
        }, () -> field(doorbell(), "tooltip") instanceof List<?> lines && !lines.isEmpty()
                && lines.equals(field(screen(), "tooltipText")), () -> capture.accept("configured-help"), 12);
        steps.add("configured-change", () -> {
            var button = toggle();
            pointer.accept(button.getX() + 6, button.getY() + 6);
            click(button);
        },
                () -> editing(!initial) && save().active && value() == initial,
                () -> capture.accept("configured-change"), 5);
        steps.add("configured-save", () -> {
            pointer.accept(0, 0);
            click(save());
        }, () -> active.get() == files && value() != initial, () -> {}, 8);
        steps.add("configured-reopen", () -> click(file("CLIENT")),
                () -> editing(!initial) && !save().active, () -> capture.accept("configured-reopen"), 8);
        steps.add("configured-restore", () -> click(toggle()),
                () -> editing(initial) && save().active && value() != initial, () -> {}, 5);
        steps.add("configured-file-return", () -> click(save()),
                () -> active.get() == files && value() == initial, () -> {}, 8);
        steps.add("configured-again", () -> click(file("CLIENT")),
                () -> editing(initial) && !save().active, () -> {}, 7);
        steps.add("configured-unsaved", () -> click(toggle()),
                () -> editing(!initial) && save().active && value() == initial, () -> {}, 5);
        steps.add("configured-cancel", () -> click(button(CommonComponents.GUI_CANCEL)),
                () -> showing("ActiveConfirmationScreen") && value() == initial,
                () -> capture.accept("configured-cancel"), 10);
        steps.add("configured-discard", () -> click(button(CommonComponents.GUI_YES)),
                () -> active.get() == files && value() == initial, () -> {}, 8);
        steps.add("configured-unchanged", () -> click(file("CLIENT")),
                () -> editing(initial) && !save().active, () -> capture.accept("configured-unchanged"), 7);
        steps.add("configured-clean-exit", () -> click(button(CommonComponents.GUI_CANCEL)),
                () -> active.get() == files && value() == initial, () -> {}, 6);
        // Use only the real integrated-server route. Do not request edit permission or mutate any server field.
        steps.add("configured-server", () -> click(file("SERVER_SYNC")),
                () -> showing("ConfigScreen") && type(read(screen(), "getActiveConfig")).equals("SERVER_SYNC")
                        && rows().size() > 1 && !save().active,
                () -> capture.accept("configured-server"), 9);
        steps.add("configured-server-exit", () -> click(button(CommonComponents.GUI_CANCEL)),
                () -> active.get() == files && value() == initial, () -> {}, 6);
        steps.add("configured-close", () -> click(button(CommonComponents.GUI_BACK)),
                () -> active.get() == parent, () -> {}, 5);
        steps.add("configured-return", () -> CreativeInput.tap(parent, InputConstants.KEY_ESCAPE, CreativeInput.classic(version)),
                () -> active.get() == null && value() == initial, () -> {}, 5);
    }

    public void scheduleHotkey(KeyBindings.Steps steps, BiConsumer<String, String> dispatch, Consumer<String> capture) {
        if (fabric || !version.equals("26.2")) return;
        steps.add("configured-modlist", () -> openModList(dispatch),
                () -> active.get() != null && active.get().getClass().getName()
                        .equals("net.neoforged.neoforge.client.gui.modlist.ModListScreen")
                        && !screen().children().isEmpty(),
                () -> capture.accept("configured-modlist"), 9);
        steps.add("configured-modlist-close", () -> CreativeInput.tap(screen(), InputConstants.KEY_ESCAPE, false),
                () -> active.get() == null && value() == initial, () -> {}, 7);
    }

    private static void openModList(BiConsumer<String, String> dispatch) {
        try {
            var owner = Class.forName("com.mrcrayfish.configured.client.ClientHandler");
            var mapping = (KeyMapping) owner.getField("KEY_OPEN_MOD_LIST").get(null);
            var old = HostedInput.key(mapping);
            try {
                mapping.setKey(InputConstants.getKey("key.keyboard.f23"));
                KeyMapping.resetMapping();
                try { dispatch.accept("KEY_F23", "PRESS"); }
                finally { dispatch.accept("KEY_F23", "RELEASE"); }
            } finally {
                mapping.setKey(old);
                KeyMapping.resetMapping();
            }
            if (mapping.isDown() || !HostedInput.key(mapping).equals(old))
                throw new IllegalStateException("Configured shortcut did not reset");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot access the Configured mod list binding", failure);
        }
    }

    private Screen screen() { return (Screen) active.get(); }

    private boolean showing(String type) {
        return active.get() != null && active.get().getClass().getName().equals(PACKAGE + type);
    }

    private List<?> rows() { return ((AbstractSelectionList<?>) field(screen(), "list")).children(); }

    private static String type(Object config) { return ((Enum<?>) read(config, "getType")).name(); }

    private Button button(Component label) {
        return screen().children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(w -> w.visible && w.getMessage().getString().equals(label.getString()))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing " + label + " in " + screen()));
    }

    private Button file(String requested) {
        for (Object row : rows()) {
            if (!row.getClass().getSimpleName().equals("FileItem")) continue;
            Object config = field(row, "config");
            if (config.getClass().getSimpleName().equals("FrameworkModConfig") && MOD.equals(read(config, "getModId"))
                    && type(config).equals(requested))
                return (Button) field(row, "modifyButton");
        }
        throw new IllegalStateException("Missing Furniture " + requested + " file in Configured");
    }

    private static Object doorbellProperty() {
        try {
            var owner = Class.forName("com.mrcrayfish.furniture.refurbished.Config").getField("CLIENT").get(null);
            return field(owner, "doorbellNotification");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot access Furniture client config", failure);
        }
    }

    private Object doorbell() {
        for (Object row : rows()) {
            if (row.getClass().getSimpleName().equals("BooleanItem")
                    && field(field(row, "holder"), "property") == property) return row;
        }
        throw new IllegalStateException("Missing Furniture doorbell property in Configured");
    }

    private boolean value() { return (boolean) read(property, "get"); }
    private boolean editing(boolean expected) {
        return showing("ConfigScreen") && (boolean) read(field(doorbell(), "holder"), "get") == expected;
    }

    private Button toggle() { return (Button) field(doorbell(), "button"); }
    private Button save() { return (Button) field(screen(), "saveButton"); }

    private void click(AbstractWidget widget) {
        if (!widget.visible || !widget.active) throw new IllegalStateException("Unavailable " + widget.getMessage());
        HostedInput.click(screen(), version, widget.getX() + widget.getWidth() / 2, widget.getY() + 6);
    }

    private static Object field(Object owner, String name) {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException inherited) {
                // ListMenuScreen, ConfigItem and TooltipScreen hold shared state for the concrete rows.
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException("Inaccessible " + name, failure);
            }
        }
        throw new IllegalStateException("Missing " + name + " in " + owner.getClass());
    }
}
