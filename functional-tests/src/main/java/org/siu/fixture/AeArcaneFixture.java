package org.siu.fixture;

import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Check the publisher's recipe, substitution and amount callbacks in both presentations. */
public final class AeArcaneFixture {
    private AeArcaneFixture() {}

    public static final String TERMINAL = "appliedthaumaturge:arcane_terminal";
    public static final String INSCRIBER = "appliedthaumaturge:arcane_inscriber";
    public static final String EMITTER = "appliedthaumaturge:essentia_level_emitter";
    public static final int PLAYER_SLOT = 11;

    public static void prepare(ServerPlayer player) {
        player.getInventory().setItem(PLAYER_SLOT, new ItemStack(Items.OAK_LOG));
        AeArcaneRail.prepare(player);
    }

    public static Slot grid(AbstractContainerMenu menu) {
        return AePartFixture.firstSlot(menu, "CRAFTING_GRID");
    }

    public static Slot result(AbstractContainerMenu menu) {
        return AePartFixture.firstSlot(menu, "CRAFTING_RESULT");
    }

    public static boolean craftable(AbstractContainerMenu menu) {
        return grid(menu).getItem().is(Items.OAK_LOG) && planks(result(menu).getItem());
    }

    public static boolean planks(ItemStack stack) {
        return stack.is(Items.OAK_PLANKS) && stack.getCount() == 4;
    }

    public static boolean crafted(ServerPlayer player, AbstractContainerMenu menu) {
        return planks(player.getInventory().getItem(PLAYER_SLOT)) && grid(menu).getItem().isEmpty()
                && result(menu).getItem().isEmpty() && menu.getCarried().isEmpty();
    }

    public static final class Edit {
        public final String label;
        private final boolean substitutions;
        private long expected;

        public Edit(String id) {
            if (!id.equals(INSCRIBER) && !id.equals(EMITTER)) throw new IllegalArgumentException(id);
            substitutions = id.equals(INSCRIBER);
            label = substitutions ? "ae2-arcane-substitutions" : "ae2-essentia-threshold";
        }

        public void press(AbstractContainerScreen<?> screen, BiConsumer<Integer, Integer> click) {
            long previous = read(screen.getMenu());
            expected = substitutions ? 1 - previous : previous + 100;
            try {
                if (substitutions) {
                    var member = screen.getClass().getDeclaredField("substitutionsButton");
                    member.setAccessible(true);
                    var toggle = (AbstractWidget) member.get(screen);
                    click.accept(toggle.getX() + 4, toggle.getY() + 4);
                } else {
                    int left = (int) screen.getClass().getMethod("getGuiLeft").invoke(screen);
                    int top = (int) screen.getClass().getMethod("getGuiTop").invoke(screen);
                    click.accept(left + 110, top + 26);
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot reach " + label, failure);
            }
        }

        public boolean changed(AbstractContainerMenu menu) {
            return read(menu) == expected;
        }

        private long read(AbstractContainerMenu menu) {
            try {
                if (substitutions) return menu.getClass().getField("substitute").getBoolean(menu) ? 1 : 0;
                return (long) menu.getClass().getMethod("getCurrentValue").invoke(menu);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read " + label, failure);
            }
        }
    }
}
