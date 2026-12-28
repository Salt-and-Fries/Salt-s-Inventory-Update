package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

/** Open the client registration via NeoForge's actual filtered list, including the empty-section case. */
public final class CraterSettings {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final Supplier<Screen> current;
    private Screen parent, list;

    public CraterSettings(String version, Supplier<Screen> current) {
        this.version = version;
        this.current = current;
    }

    public void schedule(HostedSteps steps, Consumer<Screen> show, Consumer<String> capture) {
        steps.add("craters-parent", () -> show.accept(parent = new PauseScreen(true)),
                () -> current.get() == parent, () -> {}, 5);
        steps.add("craters-open", () -> {
            try {
                list = (Screen) Class.forName("net.neoforged.neoforge.client.gui.modlist.ModListScreen")
                        .getConstructor(Screen.class).newInstance(parent);
                show.accept(list);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot open NeoForge's mod list", error);
            }
        }, () -> current.get() == list, () -> {}, 8);
        steps.add("craters-filter", () -> ((EditBox) WorkshopFixture.member(list, "search")).setValue("No More Craters"),
                () -> rows().size() == 1, () -> {}, 7);
        steps.add("craters-mod", () -> {
            var area = WorkshopFixture.member(list, "modList");
            HostedInput.click(list, version, (int) WorkshopFixture.read(area, "getX") + 15,
                    (int) WorkshopFixture.read(area, "getY") + 12);
        }, () -> config().active && selected(), () -> capture.accept("craters-mod"), 9);
        steps.add("craters-settings", () -> {
            var button = config();
            HostedInput.click(list, version, button.getX() + 8, button.getY() + 8);
        }, () -> current.get() != null && current.get().getClass().getName()
                .equals("net.neoforged.neoforge.client.gui.ConfigurationScreen"), () -> {
            if (BuildingSettings.widgets(current.get()).stream().anyMatch(w -> w instanceof Button
                    && w.visible && w.active && w.getY() < current.get().height / 2))
                throw new IllegalStateException("No More Craters now has an editable section");
            capture.accept("craters-settings");
        }, 12);
        steps.add("craters-return", () -> CreativeInput.tap(current.get(), InputConstants.KEY_ESCAPE, false),
                () -> current.get() == list && selected(), () -> capture.accept("craters-return"), 8);
        steps.add("craters-done", () -> list.onClose(), () -> current.get() == parent, () -> {}, 6);
        steps.add("craters-world", () -> parent.onClose(), () -> current.get() == null
                && mc.player.containerMenu == mc.player.inventoryMenu && mc.player.inventoryMenu.getCarried().isEmpty(),
                () -> {}, 6);
    }

    private List<?> rows() { return (List<?>) WorkshopFixture.read(WorkshopFixture.member(list, "modList"), "children"); }

    private Button config() { return (Button) WorkshopFixture.member(list, "configButton"); }

    private boolean selected() {
        var entry = WorkshopFixture.member(list, "selected");
        return entry != null && "nomorecraters".equals(WorkshopFixture.read(WorkshopFixture.read(entry, "getInfo"), "getModId"));
    }
}
