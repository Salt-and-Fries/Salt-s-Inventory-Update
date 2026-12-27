package org.siu.fixture;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Observe the publisher's actual button positions in either hosted client. */
public final class FtbFixture {
    public static final String GROUP = "dev.ftb.mods.ftblibrary.sidebar.SidebarGroupGuiButton";
    public static final String MAP = "ftbchunks:chunks";
    public static final String TRASH = "ftbessentials:trash_can";

    private FtbFixture() {}

    private static Object field(Object owner, String key) {
        try {
            var field = owner.getClass().getDeclaredField(key);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unreadable sidebar field " + key, failure);
        }
    }

    public static String id(Object button, boolean legacy) {
        try {
            var provider = legacy ? field(button, "button") : button.getClass().getMethod("getSidebarButton").invoke(button);
            return provider.getClass().getMethod("getId").invoke(provider).toString();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unreadable FTB sidebar button", failure);
        }
    }

    public static Map<String, List<Integer>> layout(Object group, boolean legacy) {
        var result = new TreeMap<String, List<Integer>>();
        Collection<?> buttons = legacy ? (List<?>) field(group, "buttons")
            : ((Map<?, ?>) field(group, "realLocationMap")).keySet();
        for (Object button : buttons) {
            String key = id(button, legacy);
            if (result.put(key, List.of((int) field(button, "x"), (int) field(button, "y"))) != null)
                throw new IllegalStateException("Duplicate FTB control " + key);
        }
        return result;
    }

    public static boolean hovered(Object group, boolean legacy, String key) {
        var button = field(group, "mouseOver");
        return button != null && key.equals(id(button, legacy));
    }
}
