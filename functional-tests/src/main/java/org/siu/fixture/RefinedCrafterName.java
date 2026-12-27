package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;

/** RS, Cable Tiers and Extra Storage share the same Edit, Enter and Escape interaction. */
public final class RefinedCrafterName {
    private static final String SAVED = "Copper 19";
    private String original;

    public static boolean applies(String label) {
        return label.equals("rs-autocrafter") || label.equals("rs-cable-elite_autocrafter")
                || label.equals("rs-extra-gold_crafter");
    }

    private static Object field(Screen screen, String name) {
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing autocrafter control " + name, failure);
        }
    }

    private static String caption(Screen screen) {
        try {
            var field = screen.getClass().getSuperclass().getDeclaredField("titleMarquee");
            field.setAccessible(true);
            var marquee = field.get(screen);
            return ((Component) marquee.getClass().getMethod("getText").invoke(marquee)).getString();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing autocrafter caption", failure);
        }
    }

    public AbstractWidget edit(Screen owner) {
        if (original == null) original = caption(owner);
        return (AbstractWidget) field(owner, "editButton");
    }

    public boolean editing(Screen owner) {
        var box = (EditBox) field(owner, "nameField");
        return box.visible && box.isFocused() && !edit(owner).visible;
    }

    public void type(Screen owner, Screen input, String version, boolean save) {
        var box = (EditBox) field(owner, "nameField");
        if (!box.getValue().equals(original)) throw new IllegalStateException("Autocrafter draft leaked into Edit");
        try {
            CreativeInput.replace(input, box, save ? SAVED : "Discard", CreativeInput.classic(version));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to type the autocrafter name", failure);
        }
    }

    public void finish(Screen input, String version, boolean save) {
        CreativeInput.tap(input, save ? InputConstants.KEY_RETURN : InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    public boolean displayed(Screen owner, boolean save) {
        var box = (EditBox) field(owner, "nameField");
        String expected = save ? SAVED : original;
        return edit(owner).visible && !box.visible && expected.equals(box.getValue()) && expected.equals(caption(owner));
    }

    public boolean authoritative(Object block, boolean save) {
        return block instanceof MenuProvider provider && (save ? SAVED : original).equals(provider.getDisplayName().getString());
    }
}
