package org.siu.fixture;

/** Chisel Reborn reads this option when constructing both the menu and the screen. */
public final class RebornFixture {
    public static final String COMPACT = "carving-compact-tool";
    private static final String OPTION = "compact_chisel_gui";

    private RebornFixture() {}

    /** Toggle the publisher's own setting between uses in the isolated test world. */
    public static void compact(boolean enabled) {
        try {
            var config = Class.forName("com.periut.cryonicconfig.CryonicConfig")
                    .getMethod("getConfig", String.class).invoke(null, "chisel");
            var read = config.getClass().getMethod("getBoolean", String.class, boolean.class);
            if ((boolean) read.invoke(config, OPTION, false) == enabled)
                throw new IllegalStateException("Unexpected initial state for " + OPTION);
            config.getClass().getMethod("setBoolean", String.class, boolean.class).invoke(config, OPTION, enabled);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot set Chisel Reborn compact mode", failure);
        }
    }
}
