package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.Screen;

/** Waystones' Balm settings, list and Shogi editor. Cancel the draft before travelling. */
public enum ShogiEditor {
    CONFIG, SEARCH, LIST, RULE, SUGGEST, COMPLETE, PARAMETERS, CANCEL, REOPEN, RETURN, BACK, CLOSE;

    private static final String PACKAGE = "net.blay09.mods.waystones.client.config.";
    private static final String COST = "is_inventory_button -> $xp_points_cost = 3";
    private static final String PREFIX = "is_inventory_button -> cooldown_cos";
    public final String label = "shogi-" + name().toLowerCase(Locale.ROOT);

    public static boolean available(String version) {
        return version.equals("26.2") || version.equals("26.3");
    }

    public boolean capture() {
        return this == SEARCH || this == LIST || this == SUGGEST || this == PARAMETERS || this == REOPEN;
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        var field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    private static ContainerEventHandler row(Screen screen, String type) throws ReflectiveOperationException {
        var list = (ContainerEventHandler) field(screen, "list");
        for (Object entry : list.children())
            if (entry.getClass().getName().equals(PACKAGE + type)) return (ContainerEventHandler) entry;
        throw new IllegalStateException("Missing " + type + " in " + screen);
    }

    private static void click(Screen screen, String version, Object control) {
        var button = (AbstractWidget) control;
        if (!button.visible || !button.active) throw new IllegalStateException("Inactive " + button);
        HostedInput.click(screen, version, button.getX() + button.getWidth() / 2.0, button.getY() + button.getHeight() / 2.0);
    }

    public void perform(String version, Object active, Consumer<Screen> open) {
        var screen = (Screen) active;
        try {
            switch (this) {
                case CONFIG -> {
                    var factory = Class.forName(PACKAGE + "WaystonesConfigScreenFactory");
                    open.accept((Screen) factory.getMethod("create", Screen.class).invoke(null, screen));
                }
                case SEARCH -> {
                    click(screen, version, field(screen, "searchBox"));
                    CreativeInput.type(screen, "warp requirements", false);
                }
                case LIST -> click(screen, version, row(screen, "WarpRequirementsConfigEntry").children().get(0));
                case RULE, REOPEN -> click(screen, version, field(row(screen, "WarpRequirementListEditorEntry"), "editButton"));
                case SUGGEST -> {
                    CreativeInput.tap(screen, InputConstants.KEY_END, false);
                    for (int i = 0; i < COST.length(); i++) CreativeInput.tap(screen, InputConstants.KEY_BACKSPACE, false);
                    CreativeInput.type(screen, PREFIX, false);
                }
                case COMPLETE -> CreativeInput.tap(screen, InputConstants.KEY_RETURN, false);
                case PARAMETERS -> CreativeInput.type(screen, "(", false);
                case CANCEL, RETURN, BACK, CLOSE -> CreativeInput.tap(screen, InputConstants.KEY_ESCAPE, false);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to drive " + label, failure);
        }
    }

    public boolean ready(Object active) {
        if (this == CLOSE) return active == null;
        if (!(active instanceof Screen screen)) return false;
        String owner = screen.getClass().getSimpleName();
        switch (this) {
            case CONFIG, BACK -> { return owner.equals("BalmConfigScreen"); }
            case SEARCH -> { return screen.getFocused() instanceof EditBox box && box.getValue().equals("warp requirements"); }
            case LIST, CANCEL, RETURN -> { return owner.equals("BalmConfigListEditorScreen"); }
            default -> { }
        }
        if (!screen.getClass().getName().equals(PACKAGE + "WarpRequirementRuleEditScreen")) return false;
        var box = screen.getFocused();
        if (box == null || !box.getClass().getName().equals("net.blay09.mods.shogi.client.gui.RuleEditBox")) return false;
        try {
            var value = box.getClass().getMethod("getValue").invoke(box);
            if (this == RULE || this == REOPEN) return COST.equals(value);
            if (this == COMPLETE) return (PREFIX + "t").equals(value);
            boolean suggesting = this == SUGGEST;
            var popup = field(box, suggesting ? "suggestionPopup" : "parameterTooltipPopup");
            if (!(boolean) popup.getClass().getMethod("isVisible").invoke(popup)) return false;
            return suggesting ? PREFIX.equals(value) && "cooldown_cost".equals(popup.getClass().getMethod("selectedValue").invoke(popup))
                    : (PREFIX + "t(").equals(value);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to inspect " + label, failure);
        }
    }
}
