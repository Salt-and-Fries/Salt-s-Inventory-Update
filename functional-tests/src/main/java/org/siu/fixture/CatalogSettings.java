package org.siu.fixture;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Publisher screens reachable through Laser Bridges configuration and Fusion resource packs. */
public final class CatalogSettings {
    private static final String DEIMOS = "com.mars.deimos.config.DeimosConfig$DeimosConfigScreen";
    private static final String FUSION = "com.supermartijn642.fusion.resources.MinimumVersionWarningScreen";
    private static final String PACK = "file/siu-fusion-check";
    private final String version;
    private final Supplier<Object> active;
    private final Consumer<Screen> open;
    private final Consumer<String> capture;
    private final Minecraft mc = Minecraft.getInstance();
    private PackSelectionScreen packs;
    private int original;

    public CatalogSettings(String version, Supplier<Object> active, Consumer<Screen> open, Consumer<String> capture) {
        this.version = version;
        this.active = active;
        this.open = open;
        this.capture = capture;
    }

    public void schedule(KeyBindings.Steps steps) {
        steps.add("deimos-length", () -> {
            original = value();
            config();
        }, () -> showing(DEIMOS) && length().getValue().equals(String.valueOf(original)),
                () -> capture.accept("deimos-length"), 8);
        String changed = "12";
        // Deimos previews the field on tick. Cancel reloads the saved file.
        steps.add("deimos-edit", () -> edit(changed), () -> length().getValue().equals(changed)
                && value() == 12 && original != 12, () -> capture.accept("deimos-edit"), 6);
        steps.add("deimos-cancel", () -> press(CommonComponents.GUI_CANCEL),
                () -> active.get() == null && value() == original, () -> {}, 6);
        steps.add("deimos-reopen", this::config, () -> showing(DEIMOS) && length().getValue().equals(String.valueOf(original)),
                () -> edit(changed), 7);
        steps.add("deimos-save", () -> press(CommonComponents.GUI_DONE), () -> active.get() == null && value() == 12,
                () -> {}, 6);
        steps.add("deimos-saved", this::config, () -> showing(DEIMOS) && length().getValue().equals(changed),
                () -> edit(String.valueOf(original)), 7);
        steps.add("deimos-restore", () -> press(CommonComponents.GUI_DONE), () -> active.get() == null && value() == original,
                () -> {}, 6);

        steps.add("fusion-packs", () -> {
            packs = new PackSelectionScreen(mc.getResourcePackRepository(), repository -> open.accept(null),
                    mc.getResourcePackDirectory(), Component.translatable("resourcePack.title"));
            open.accept(packs);
        }, () -> inList(false), () -> capture.accept("fusion-packs"), 9);
        steps.add("fusion-warning", () -> move(false), () -> showing(FUSION), () -> capture.accept("fusion-warning"), 9);
        steps.add("fusion-cancel", () -> click((AbstractWidget) field(active.get(), "cancelButton")),
                () -> inList(false), () -> {}, 6);
        steps.add("fusion-reselect", () -> move(false), () -> showing(FUSION), () -> {}, 5);
        steps.add("fusion-confirm", () -> click((AbstractWidget) field(active.get(), "confirmButton")),
                () -> inList(true), () -> capture.accept("fusion-confirm"), 8);
        steps.add("fusion-remove", () -> move(true), () -> inList(false), () -> {}, 5);
        steps.add("fusion-close", () -> packs.onClose(), () -> active.get() == null
                && !mc.getResourcePackRepository().getSelectedIds().contains(PACK), () -> {}, 6);
    }

    private boolean showing(String type) {
        return active.get() != null && active.get().getClass().getName().equals(type);
    }

    private static Object field(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot find " + name + " in " + owner, failure);
        }
    }

    private static int value() {
        try {
            return Class.forName("com.mars.laserbridges.LaserBridgesConfig").getField("max_length").getInt(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Laser Bridges length", failure);
        }
    }

    private void config() {
        try {
            // Same publisher factory used by both Mod Menu and the loader mod list.
            var factory = Class.forName(DEIMOS).getMethod("getScreen", Screen.class, String.class);
            open.accept((Screen) factory.invoke(null, null, "laserbridges"));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open Laser Bridges settings", failure);
        }
    }

    private EditBox length() {
        var list = (AbstractSelectionList<?>) field(active.get(), "list");
        List<?> rows = list.children();
        for (Object row : rows) {
            var info = field(row, "info");
            if (info == null || !(field(info, "field") instanceof java.lang.reflect.Field property)
                    || !property.getName().equals("max_length")) continue;
            for (Object control : (List<?>) field(row, "buttons"))
                if (control instanceof EditBox box) return box;
        }
        throw new IllegalStateException("No editable laser bridge length");
    }

    private void edit(String number) {
        var box = length();
        click(box);
        try {
            CreativeInput.replace((Screen) active.get(), box, number, CreativeInput.classic(version));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit Laser Bridges length", failure);
        }
    }

    private void press(Component action) {
        click(((Screen) active.get()).children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(button -> button.getMessage().equals(action))
                .findFirst().orElseThrow(() -> new IllegalStateException("No " + action + " control")));
    }

    private void click(AbstractWidget target) {
        if (!target.visible || !target.active) throw new IllegalStateException("Inactive " + target.getMessage());
        HostedInput.click((Screen) active.get(), version, target.getX() + target.getWidth() / 2.,
                target.getY() + target.getHeight() / 2.);
    }

    private TransferableSelectionList list(boolean selected) {
        return (TransferableSelectionList) field(packs, selected ? "selectedPackList" : "availablePackList");
    }

    private int index(boolean selected) {
        List<?> entries = list(selected).children();
        for (int i = 0; i < entries.size(); i++) {
            Object row = entries.get(i);
            if (row instanceof TransferableSelectionList.PackEntry pack && pack.getPackId().equals(PACK)) return i;
        }
        return -1;
    }

    private boolean inList(boolean selected) {
        return active.get() == packs && index(selected) >= 0 && index(!selected) == -1;
    }

    private void move(boolean selected) {
        var list = list(selected);
        try {
            var method = AbstractSelectionList.class.getDeclaredMethod("getRowTop", int.class);
            method.setAccessible(true);
            int top = (int) method.invoke(list, index(selected));
            HostedInput.click(packs, version, list.getRowLeft() + (selected ? 8 : 24), top + 18);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate Fusion resource pack", failure);
        }
    }
}
