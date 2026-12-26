package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Legal materials for every Ice and Fire CE station. Never start the
 * dragon forge with arbitrary fuel or put a generic block on the podium. */
public final class MythMachine {
    private MythMachine() {}

    public static final String INLET = "iceandfire:dragonforge_fire_input";
    public static final String INGOT = "iceandfire:dragonsteel_fire_ingot";
    private static final String CORE = "iceandfire:dragonforge_fire_core";
    public static final String BLOOD = "iceandfire:fire_dragon_blood";

    /** The west inlet faces the player. Let the publisher's first tick activate the disabled core. */
    public static void assemble(ServerLevel level, BlockPos inlet, Function<String, Block> block) {
        var center = inlet.east();
        var bone = block.apply("iceandfire:dragon_bone_block");
        var brick = block.apply("iceandfire:dragonforge_fire_brick");
        for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
            var pos = center.offset(x, y, z);
            if (pos.equals(center)) continue;
            var part = pos.equals(inlet) ? block.apply(INLET) : x * y * z != 0 ? bone : brick;
            level.setBlock(pos, part.defaultBlockState(), 3);
        }
        level.setBlock(center, block.apply(CORE + "_disabled").defaultBlockState(), 3);
    }

    public static boolean assembled(Level level, BlockPos inlet, Function<String, Block> block) {
        return level.getBlockState(inlet).is(block.apply(INLET))
                && level.getBlockState(inlet.east()).is(block.apply(CORE));
    }

    /** Supply two pulses through the block's dragon-breath API. The forge resolves and consumes the recipe. */
    public static void heat(ServerLevel level, BlockPos inlet, Item blood, boolean finish) {
        var core = level.getBlockEntity(inlet.east());
        if (!(core instanceof Container slots)) throw new IllegalStateException("Missing active dragon forge");
        if (!finish) {
            slots.setItem(0, new ItemStack(Items.IRON_INGOT));
            slots.setItem(1, new ItemStack(blood));
            slots.setChanged();
        }
        try {
            int time = ((Number) core.getClass().getMethod("getMaxCookTime").invoke(core)).intValue();
            if (time != 1000) throw new IllegalStateException("Wrong dragonsteel recipe duration " + time);
            // CE 2.0-beta.15 still takes integer heat despite exposing the newer menu properties.
            java.lang.reflect.Method transfer;
            try {
                transfer = core.getClass().getMethod("transferPower", int.class);
            } catch (NoSuchMethodException newer) {
                transfer = core.getClass().getMethod("transferPower", double.class);
            }
            transfer.invoke(core, finish ? time : time / 2);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Dragon forge heat API", failure);
        }
    }

    public static boolean firing(AbstractContainerMenu menu, Item blood, boolean legacy) {
        if (!menu.getSlot(0).getItem().is(Items.IRON_INGOT) || menu.getSlot(0).getItem().getCount() != 1
                || !menu.getSlot(1).getItem().is(blood) || menu.getSlot(1).getItem().getCount() != 1
                || menu.getSlot(2).hasItem()) return false;
        try {
            int time;
            if (legacy) {
                var data = menu.getClass().getMethod("getPropertyDelegate").invoke(menu);
                time = data.getClass().getField("cookTime").getInt(data);
            } else {
                if ((int) menu.getClass().getMethod("getMaxCookTime").invoke(menu) != 1000) return false;
                time = (int) menu.getClass().getMethod("getCookTime").invoke(menu);
            }
            return time > 0 && time < 1000;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Dragon forge progress", failure);
        }
    }

    public static boolean forged(AbstractContainerMenu menu, Item ingot) {
        var result = menu.getSlot(2).getItem();
        return !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem() && result.is(ingot)
                && result.getCount() == 1 && menu.getCarried().isEmpty();
    }

    public enum Turn {
        INTRO("iaf-intro", "indexButtons"), NEXT("iaf-next", "nextPage"),
        BACK("iaf-back", "previousPage"), INDEX("iaf-index", "previousPage");

        public final String label;
        private final String control;

        Turn(String label, String control) {
            this.label = label;
            this.control = control;
        }

        private static Object field(Screen screen, String name) {
            try {
                return screen.getClass().getField(name).get(screen);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Bestiary " + name, failure);
            }
        }

        private static AbstractWidget intro(Screen screen) {
            return (AbstractWidget) ((java.util.List<?>) field(screen, "indexButtons")).get(0);
        }

        public void click(Screen screen, String version) {
            var button = this == INTRO ? intro(screen) : (AbstractWidget) field(screen, control);
            if (!button.active || !button.visible) throw new IllegalStateException("Inactive Bestiary " + label);
            HostedInput.click(screen, version, button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        }

        public boolean opened(Screen screen) {
            return (int) field(screen, "bookPages") == (this == NEXT ? 1 : 0)
                    && intro(screen).visible == (this == INDEX)
                    && (this == INDEX ? intro(screen).active : field(screen, "pageType") != null);
        }
    }

    public static void supply(String machine, Container storage, Function<String, Item> lookup) {
        if (machine.equals("iceandfire:lectern")) {
            storage.setItem(0, new ItemStack(lookup.apply("iceandfire:bestiary")));
            storage.setItem(1, new ItemStack(lookup.apply("iceandfire:manuscript"), 6));
        } else if (machine.equals("iceandfire:podium_oak")) {
            storage.setItem(0, new ItemStack(lookup.apply("iceandfire:dragonegg_red")));
        } else {
            storage.setItem(0, new ItemStack(Items.IRON_INGOT, 3));
        }
        storage.setChanged();
    }
}
