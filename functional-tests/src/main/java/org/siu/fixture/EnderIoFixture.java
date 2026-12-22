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

    public static Edit edit(String id) {
        return switch (id) {
            case "enderio:advanced_item_filter" -> new Edit(false, 2, 130);
            case "enderio:basic_fluid_filter" -> new Edit(true, 1, 148);
            default -> null;
        };
    }

    public record Edit(boolean fluid, int rows, int toggleX) {
        public net.minecraft.world.item.ItemStack sample() {
            return new net.minecraft.world.item.ItemStack(fluid
                    ? net.minecraft.world.item.Items.WATER_BUCKET : net.minecraft.world.item.Items.DIAMOND, fluid ? 1 : 7);
        }

        public boolean matches(AbstractContainerMenu menu) {
            var slot = menu.getSlot(0);
            if (fluid) return read(read(slot, "getResource"), "getFluid") == net.minecraft.world.level.material.Fluids.WATER;
            return slot.getItem().is(net.minecraft.world.item.Items.DIAMOND) && slot.getItem().getCount() == 1;
        }

        public boolean inverted(AbstractContainerMenu menu) {
            return Boolean.TRUE.equals(read(menu, "isInverted"));
        }

        public boolean saved(AbstractContainerMenu menu) {
            var inventory = menu.getSlot(rows * 9).getItem();
            return matches(menu) && inverted(menu) && inventory.is(sample().getItem())
                    && inventory.getCount() == sample().getCount() && menu.getCarried().isEmpty();
        }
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

        public int optionOffset() {
            return ((Enum<?>) original).ordinal() == 0 ? 23 : -21;
        }

        public void pick(AbstractContainerScreen<?> screen,
                         java.util.function.BiConsumer<Integer, Integer> click) {
            start(screen.getMenu());
            click.accept((int) read(screen, "getGuiLeft") + BUTTON_X + optionOffset(),
                    (int) read(screen, "getGuiTop") + y + 29);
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
