package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** FramedBlocks' AE2 mode keeps recipe samples local. Only the blank and encoded slots store items. */
public final class FramingPattern {
    public enum Stage {
        SCROLL(78, 62), SEARCH(145, 10), SELECT(57, 31), PICK, MARK(28, 32), RESTORE, DENY(231, 99),
        BLANK, LOAD, ENCODE(231, 99), TAKE;

        private final int x, y;
        Stage() { this(0, 0); }
        Stage(int x, int y) { this.x = x; this.y = y; }
        public int x() { return x; }
        public int y() { return y; }
        public String label() { return "fb-encode-" + name().toLowerCase(java.util.Locale.ROOT); }
        public boolean frame() { return this == SCROLL || this == SEARCH || this == RESTORE || this == LOAD || this == ENCODE; }

        public void point(Screen screen, String version, double px, double py) {
            if (this == SCROLL) HostedInput.scroll(screen, version, px, py, -1);
            else {
                HostedInput.click(screen, version, px, py);
                if (this == SEARCH) CreativeInput.type(screen, "framed cube", CreativeInput.classic(version));
            }
        }
    }

    private final Item blank, encoded, slab, cube;
    private final String pkg, resultMethod;

    public FramingPattern(String version, Function<String, Item> items) {
        boolean classic = version.equals("1.21.1");
        pkg = (classic ? "" : "io.github.") + "xfacthd.framedblocks.common.compat.ae2.";
        resultMethod = classic ? "getResult" : "getResultStack";
        blank = items.apply("ae2:blank_pattern");
        encoded = items.apply("framedblocks:framing_saw_pattern");
        slab = items.apply("framedblocks:framed_slab");
        cube = items.apply("framedblocks:framed_cube");
    }

    public void stock(ServerPlayer player) {
        var inventory = player.getInventory();
        inventory.clearContent();
        inventory.setItem(9, new ItemStack(blank));
        inventory.setItem(10, new ItemStack(slab, 2));
        player.inventoryMenu.broadcastFullState();
        player.containerMenu.broadcastFullState();
    }

    public boolean ready(Player player) {
        return player.getInventory().getItem(9).is(blank) && player.getInventory().getItem(10).is(slab)
                && player.getInventory().getItem(10).getCount() == 2;
    }

    public boolean matches(Stage stage, AbstractContainerMenu menu, Player player, ItemStack cursor) {
        if (!(boolean) read(menu, "isInEncoderMode") || (int) read(menu, "getSelectedRecipeIndex") != 0) return false;
        for (int i = 0; i <= 4; i++) if (menu.getSlot(i).hasItem()) return false;
        var inv = player.getInventory();
        boolean sample = stage == Stage.PICK || stage == Stage.MARK;
        if (sample ? !cursor.is(slab) || cursor.getCount() != 2
                : stage == Stage.BLANK ? !cursor.is(blank) || cursor.getCount() != 1 : !cursor.isEmpty()) return false;
        if (inv.countItem(slab) != (sample ? 0 : 2) || inv.countItem(cube) != 0) return false;
        var input = menu.getSlot(41).getItem();
        var output = menu.getSlot(42).getItem();
        if (stage == Stage.LOAD ? !input.is(blank) || input.getCount() != 1 : !input.isEmpty()) return false;
        if (inv.countItem(blank) != (stage.ordinal() < Stage.BLANK.ordinal() ? 1 : 0)
                || inv.countItem(encoded) != (stage == Stage.TAKE ? 1 : 0)) return false;
        if (stage == Stage.ENCODE) return pattern(output);
        if (!output.isEmpty()) return false;
        if (stage == Stage.TAKE) {
            for (int i = 0; i < 36; i++) if (inv.getItem(i).is(encoded)) return pattern(inv.getItem(i));
            return false;
        }
        return true;
    }

    public boolean visible(Stage stage, Object screen) {
        if (stage == Stage.SCROLL) return (float) screenField(screen, "scrollOffset") > 0;
        if (stage == Stage.SEARCH) {
            var found = (List<?>) screenField(screen, "filteredRecipes");
            return (boolean) screenField(screen, "hasEffectiveSearchQuery")
                    && found.size() == 1 && ((ItemStack) read(read(found.get(0), "getRecipe"), resultMethod)).is(cube);
        }
        if (stage == Stage.MARK || stage == Stage.RESTORE || stage == Stage.LOAD) {
            var ghost = (ItemStack) read(screen, "getInputStack");
            return ghost.is(slab) && ghost.getCount() == 2;
        }
        return true;
    }

    private static Object screenField(Object screen, String name) {
        try {
            var field = screen.getClass().getSuperclass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(screen);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing framing saw " + name, error);
        }
    }

    private static Object read(Object owner, String method) {
        try {
            var getter = owner.getClass().getMethod(method);
            getter.setAccessible(true);
            return getter.invoke(owner);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing pattern " + method, error);
        }
    }

    private boolean pattern(ItemStack stack) {
        if (!stack.is(encoded) || stack.getCount() != 1) return false;
        try {
            var component = Class.forName(pkg + "AppliedEnergisticsCompat$GuardedAccess")
                    .getDeclaredField("DC_TYPE_ENCODED_SAW_PATTERN");
            component.setAccessible(true);
            var pattern = ItemStack.class.getMethod("get", Supplier.class).invoke(stack, component.get(null));
            if (pattern == null) return false;
            var input = (ItemStack) read(pattern, "input");
            var output = (ItemStack) read(pattern, "output");
            return input.is(slab) && input.getCount() == 2 && ((List<?>) read(pattern, "additives")).isEmpty()
                    && output.is(cube) && output.getCount() == 1;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing encoded saw pattern", error);
        }
    }
}
