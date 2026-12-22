package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** One wheel notch selects the next value without opening Ender IO's large chooser. */
public final class EnderIoFixture {
    public static final String SELECTOR = "enderio:coordinate_selector";
    public static final String PRINTOUT = "enderio:location_printout";
    public static final int BUTTON_X = 162;
    public static final int IO_Y = 33;
    public static final String SMELTER = "eio-alloy_smelter";
    public static final String PANEL = "eio-control-io";

    private EnderIoFixture() {}

    public static void prepareSelector(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.Item item) {
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(item));
        player.getInventory().setItem(9, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.PAPER, 2));
        player.inventoryMenu.broadcastFullState();
    }

    public static void useSelector(net.minecraft.client.Minecraft minecraft, net.minecraft.core.BlockPos origin) {
        var pos = origin.below();
        minecraft.gameMode.useItemOn(minecraft.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0.5, 0),
                        net.minecraft.core.Direction.UP, pos, false));
    }

    public static void typeName(net.minecraft.client.gui.screens.Screen screen) {
        try {
            var base = net.minecraft.client.gui.screens.Screen.class;
            try {
                var key = base.getMethod("charTyped", char.class, int.class);
                for (char c : "Home".toCharArray()) key.invoke(screen, c, 0);
            } catch (NoSuchMethodException modern) {
                var event = Class.forName("net.minecraft.client.input.CharacterEvent");
                var key = base.getMethod("charTyped", event);
                var constructor = event.getConstructor(int.class, int.class);
                for (char c : "Home".toCharArray()) key.invoke(screen, constructor.newInstance((int) c, 0));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Coordinate selector keyboard input failed", failure);
        }
    }

    public static boolean named(AbstractContainerMenu menu, net.minecraft.core.BlockPos origin) {
        return "Home".equals(read(menu, "getName")) && origin.below().equals(read(read(menu, "getSelection"), "pos"));
    }

    public static boolean printed(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.Item printout) {
        int sheets = 0;
        int printed = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.is(net.minecraft.world.item.Items.PAPER)) sheets += stack.getCount();
            if (stack.is(printout)) {
                if (!stack.getHoverName().getString().equals("Home")) return false;
                printed += stack.getCount();
            }
        }
        return sheets == 1 && printed == 1;
    }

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
