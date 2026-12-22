package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** One wheel notch selects the next value without opening Ender IO's large chooser. */
public final class EnderIoFixture {
    public static final int BUTTON_X = 162;
    public static final int IO_Y = 33;
    public static final String SMELTER = "eio-alloy_smelter";
    public static final String PANEL = "eio-control-io";

    private EnderIoFixture() {}

    public static String filterMenu(String item) {
        if (item.equals("enderio:redstone_counting_filter")) return "enderio:redstone_count_filter";
        if (item.startsWith("enderio:redstone_") && !item.equals("enderio:redstone_timer_filter"))
            return "enderio:redstone_and_filter";
        return item;
    }

    public static List<Setting> settings() {
        return List.of(new Setting("mode", "getMode", 69), new Setting("redstone", "getRedstoneControl", 51));
    }

    private static Object read(Object owner, String getter) {
        try {
            return owner.getClass().getMethod(getter).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(getter, failure);
        }
    }

    public static final class Setting {
        public final String name;
        public final int y;
        private final String getter;
        private Object original;
        private Object selected;

        private Setting(String name, String getter, int y) {
            this.name = "eio-control-" + name;
            this.getter = getter;
            this.y = y;
        }

        public void start(AbstractContainerMenu menu) {
            original = read(menu, getter);
        }

        public void wheel(AbstractContainerScreen<?> screen) {
            start(screen.getMenu());
            try {
                double x = (int) read(screen, "getGuiLeft") + BUTTON_X;
                double top = (int) read(screen, "getGuiTop");
                screen.getClass().getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                        .invoke(screen, x, top + y, 0.0, -1.0);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot scroll " + name, failure);
            }
        }

        public boolean changed(AbstractContainerMenu menu) {
            selected = read(menu, getter);
            return selected != null && selected != original;
        }

        public boolean stored(AbstractContainerMenu menu) {
            return selected != null && selected != original && read(read(menu, "getBlockEntity"), getter) == selected;
        }
    }
}
