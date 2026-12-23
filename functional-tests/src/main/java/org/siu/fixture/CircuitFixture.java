package org.siu.fixture;

/** Observe the publisher's actual editor widgets and server-owned program.
 * Reflection keeps dependency classes out of every other hosted profile. */
public final class CircuitFixture {
    public static final String PROGRAM = "r=7";
    public static final int EDIT_X = 45, EDIT_Y = 16, RUN_X = 202, RUN_Y = 20;

    private CircuitFixture() {}

    public static boolean editor(Object screen, boolean running) {
        try {
            Object text = widget(screen, "textbox");
            Object start = widget(screen, "start_stop");
            return PROGRAM.equals(text.getClass().getMethod("getValue").invoke(text))
                    && Boolean.valueOf(running).equals(start.getClass().getMethod("checked").invoke(start));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Redstone Pen editor", failure);
        }
    }

    private static Object widget(Object screen, String field) throws ReflectiveOperationException {
        var member = screen.getClass().getDeclaredField(field);
        member.setAccessible(true);
        return member.get(screen);
    }

    public static boolean installed(Object menu, boolean running) {
        try {
            Object box = menu.getClass().getMethod("te").invoke(menu);
            return PROGRAM.equals(box.getClass().getMethod("getCode").invoke(box))
                    && Boolean.valueOf(running).equals(box.getClass().getMethod("getEnabled").invoke(box));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Redstone Pen program", failure);
        }
    }
}
