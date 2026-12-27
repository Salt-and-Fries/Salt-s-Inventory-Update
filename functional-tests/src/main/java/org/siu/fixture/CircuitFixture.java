package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Observe the publisher's actual editor widgets and server-owned program.
 * Reflection keeps dependency classes out of every other hosted profile. */
public final class CircuitFixture {
    private static final String PROGRAM = "r=7";
    private static final String PREFIX = IntStream.rangeClosed(1, 22)
            .mapToObj(i -> "v" + i + " = (7+1+2+3) - (2+1+1)\n").collect(Collectors.joining());
    public static final int EDIT_X = 45, EDIT_Y = 16;

    private CircuitFixture() {}

    // The 170px editor has seven-pixel lines. Exercise the last complete
    // expression by pointer after relayout, not just the text at the top.
    public enum Change {
        CODE(PROGRAM), RUN(PROGRAM), PAUSE(PROGRAM), COPY(PROGRAM), CLEAR(""),
        PASTE(PREFIX + PROGRAM), LARGE(PREFIX + PROGRAM), LAST(PREFIX + "r=8"),
        RESTORE(PREFIX + "r=8"), REOPEN(PREFIX + "r=8");

        private final String text;
        Change(String text) { this.text = text; }

        public String label() { return "pen-" + name().toLowerCase(java.util.Locale.ROOT); }

        public void apply(Screen screen, BiConsumer<Integer, Integer> click, Runnable resize) {
            var mc = Minecraft.getInstance();
            switch (this) {
                case CODE -> CreativeInput.type(screen, PROGRAM, true);
                case RUN, PAUSE -> click.accept(202, 20);
                case COPY, PASTE -> {
                    // The same publisher button switches between Copy All and
                    // Paste All according to whether the paused editor is empty.
                    mc.keyboardHandler.setClipboard(this == PASTE ? text : "");
                    click.accept(218, 20);
                }
                case CLEAR, LAST -> {
                    click.accept(EDIT_X, this == LAST ? EDIT_Y + 22 * 7 : EDIT_Y);
                    CreativeInput.tap(screen, InputConstants.KEY_END, true);
                    for (int i = 0; i < (this == LAST ? 1 : PROGRAM.length()); ++i)
                        CreativeInput.tap(screen, InputConstants.KEY_BACKSPACE, true);
                    if (this == LAST) CreativeInput.type(screen, "8", true);
                }
                case LARGE, RESTORE -> {
                    mc.options.guiScale().set(this == LARGE ? 3 : 2);
                    resize.run();
                }
                case REOPEN -> throw new IllegalStateException("Reopen the real block");
            }
        }

        public boolean ready(Object screen) {
            var mc = Minecraft.getInstance();
            return screen != null && editor(screen, text, this == RUN)
                    && (this != COPY || text.equals(mc.keyboardHandler.getClipboard()))
                    && mc.getWindow().getGuiScale() == (this == LARGE || this == LAST ? 3 : 2);
        }

        public boolean installed(Object menu) { return CircuitFixture.installed(menu, text, this == RUN); }
    }

    private static boolean editor(Object screen, String expected, boolean running) {
        try {
            Object text = widget(screen, "textbox");
            Object start = widget(screen, "start_stop");
            return expected.equals(text.getClass().getMethod("getValue").invoke(text))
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

    private static boolean installed(Object menu, String expected, boolean running) {
        try {
            Object box = menu.getClass().getMethod("te").invoke(menu);
            var text = (String) box.getClass().getMethod("getCode").invoke(box);
            var enabled = box.getClass().getMethod("getEnabled").invoke(box);
            if (expected.equals(text) && Boolean.valueOf(running).equals(enabled)) return true;
            throw new IllegalStateException("Expected complete program and enabled=" + running
                    + ", got " + text.length() + " characters and enabled=" + enabled);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Redstone Pen program", failure);
        }
    }
}
