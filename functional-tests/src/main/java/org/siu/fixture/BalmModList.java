package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Fabric 26.3 Balm exposes its own launcher when Mod Menu is absent. */
public enum BalmModList {
    PAUSE, MODS, SEARCH, SETTINGS, RETURN, BACK, RESUME;

    private static final String VERSION = "26.3";
    private static final String LIST = "net.blay09.mods.balm.fabric.client.internal.config.FabricModListScreen";
    public final String label = "balm-" + name().toLowerCase(Locale.ROOT);

    public static boolean available(String version, boolean fabric) {
        return fabric && VERSION.equals(version);
    }

    public boolean capture() {
        return this == PAUSE || this == MODS || this == SEARCH || this == SETTINGS;
    }

    private static AbstractWidget button(Screen screen) {
        String name = Component.translatable("gui.balm.mods.button").getString();
        return screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(w -> w.visible && w.active && w.getMessage().getString().equals(name)).findFirst().orElseThrow();
    }

    private static List<?> entries(Screen screen) {
        return screen.children().stream().filter(w -> w.getClass().getName().equals(LIST + "$ConfigList"))
                .map(w -> ((ContainerEventHandler) w).children()).findFirst().orElseThrow();
    }

    private static EditBox search(Screen screen) {
        return screen.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).findFirst().orElseThrow();
    }

    private static AbstractWidget waystones(Screen screen) {
        var rows = entries(screen);
        if (rows.size() != 1) throw new IllegalStateException("Expected only Waystones in the filtered list");
        return (AbstractWidget) ((ContainerEventHandler) rows.get(0)).children().get(0);
    }

    private static void click(Screen screen, AbstractWidget button) {
        if (!button.visible || !button.active) throw new IllegalStateException("Disabled " + button.getMessage());
        HostedInput.click(screen, VERSION, button.getX() + button.getWidth() / 2D, button.getY() + button.getHeight() / 2D);
    }

    public void perform(Minecraft client, Object active) {
        var screen = (Screen) active;
        switch (this) {
            case PAUSE -> client.pauseGame(false);
            case MODS -> click(screen, button(screen));
            case SEARCH -> {
                click(screen, search(screen));
                CreativeInput.type(screen, "waystones", false);
            }
            case SETTINGS -> click(screen, waystones(screen));
            case RETURN, BACK, RESUME -> CreativeInput.tap(screen, InputConstants.KEY_ESCAPE, false);
        }
    }

    public boolean ready(Object active) {
        if (this == RESUME) return active == null;
        if (!(active instanceof Screen screen)) return false;
        return switch (this) {
            case PAUSE, BACK -> screen instanceof PauseScreen && button(screen).getWidth() == 20;
            case MODS, RETURN -> screen.getClass().getName().equals(LIST) && !entries(screen).isEmpty();
            case SEARCH -> screen.getClass().getName().equals(LIST) && search(screen).getValue().equals("waystones")
                    && waystones(screen).getMessage().getString().equalsIgnoreCase("Waystones");
            case SETTINGS -> screen.getClass().getSimpleName().equals("BalmConfigScreen")
                    && screen.getTitle().getString().toLowerCase(Locale.ROOT).contains("waystones");
            case RESUME -> false;
        };
    }
}
