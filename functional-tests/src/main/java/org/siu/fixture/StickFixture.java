package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** A native stick options screen can be opened with either network link intact. */
public enum StickFixture {
    APPLIED("ae2-stick", "appliedsticks", "AE2Util"),
    REFINED("rs-stick", "refinedsticks", "RSUtil");

    public static final String ITEM = "constructionstick:diamond_stick";
    public static final int SOURCE = 11;
    private static final String CLIENT = "mrbysco.constructionstick.client.";
    public final String label;
    final String mod;
    private final String link;

    StickFixture(String label, String mod, String type) {
        this.label = label;
        this.mod = mod;
        this.link = "com.benbenlaw." + mod + ".integration." + type;
    }

    public static boolean available(String version) {
        return version.equals("1.21.1") || version.equals("26.1.2");
    }

    public static void bindController(Minecraft mc, BlockPos origin) {
        var controller = origin.south();
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(controller).add(-0.5, 0, 0), Direction.WEST, controller, false));
    }

    public static Slot input(AbstractContainerMenu menu) {
        return AePartFixture.firstSlot(menu, "MACHINE_INPUT");
    }

    public static Slot output(AbstractContainerMenu menu) {
        return AePartFixture.firstSlot(menu, "MACHINE_OUTPUT");
    }

    public boolean linked(ItemStack stack, BlockPos origin) {
        if (stack.isEmpty()) return false;
        try {
            var access = this == APPLIED ? origin : origin.south();
            var pos = (GlobalPos) Class.forName(link).getMethod("getLinkedPos", ItemStack.class).invoke(null, stack);
            return pos != null && pos.dimension().equals(Level.OVERWORLD) && pos.pos().equals(access);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect stick link", failure);
        }
    }

    public void inspect(Minecraft mc, ItemStack stack, boolean linked) {
        HostedInput.modified("SHIFT", () -> {
            var lines = (List<?>) Screen.class.getMethod("getTooltipFromItem", Minecraft.class, ItemStack.class)
                    .invoke(null, mc, stack);
            String label = Component.translatable("tooltip." + mod + (linked ? ".linked" : ".unlinked")).getString();
            if (lines.stream().map(Component.class::cast).filter(c -> c.getString().equals(label)).count() != 1)
                throw new IllegalStateException("Expected one " + label + " in " + lines);
        });
    }

    public static void equip(ServerPlayer player, boolean fuzzySearch) {
        if (!player.getMainHandItem().isEmpty()) throw new IllegalStateException("Occupied stick hand");
        var stick = player.getInventory().removeItemNoUpdate(SOURCE);
        player.setItemInHand(InteractionHand.MAIN_HAND, stick);
        player.inventoryMenu.broadcastFullState();
        if (fuzzySearch) {
            // Invasive Optimizations targets AEItemKey's damage cap, not a screen.
            try {
                var type = Class.forName("appeng.api.stacks.AEItemKey");
                var key = type.getMethod("of", ItemStack.class).invoke(null, stick);
                int max = (int) type.getMethod("getFuzzySearchMaxValue").invoke(key);
                if (max <= 0 || max != stick.getMaxDamage()) throw new IllegalStateException("Wrong AE2 damage cap " + max);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot query fuzzy search cap", failure);
            }
        }
    }

    public static final class Shortcut {
        private final boolean hold;
        private KeyMapping pending;
        private int ticks;

        public Shortcut(String version) {
            hold = version.equals("1.21.1");
        }

        public void open() {
            try {
                var keys = Class.forName(CLIENT + "KeybindHandler");
                var key = (KeyMapping) keys.getField("KEY_OPEN_GUI").get(null);
                // 1.5.1 polls isDown() on the next client tick. 3.2.2 consumes a click.
                if (hold) {
                    pending = key;
                    ticks = 2;
                    key.setDown(true);
                } else {
                    HostedInput.click(key, () -> {});
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot open stick options", failure);
            }
        }

        public boolean ready(Object screen) {
            boolean visible = screen != null && screen.getClass().getName().equals(CLIENT + "StickScreen");
            // Release the in-game mapping even if the screen never opens.
            if (pending != null && (visible || ticks-- == 0)) {
                pending.setDown(false);
                pending = null;
            }
            return visible;
        }
    }

    public static void change(Object view, BiConsumer<Integer, Integer> click) {
        option(view, 1, click);
    }

    public static void option(Object view, int index, BiConsumer<Integer, Integer> click) {
        var buttons = ((Screen) view).children().stream().filter(Button.class::isInstance).map(Button.class::cast).toList();
        if (buttons.size() != 6) throw new IllegalStateException("Unexpected Stick Options layout");
        var button = buttons.get(index);
        if (!button.active || !button.visible) throw new IllegalStateException("Stick option disabled " + index);
        click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    public static boolean replacement(ItemStack stick) {
        try {
            var type = Class.forName("mrbysco.constructionstick.basics.option.StickOptions");
            var options = type.getConstructor(ItemStack.class).newInstance(stick);
            var upgrades = type.getField("upgrades").get(options);
            return "constructionstick:upgrade_replacement".equals(upgrades.getClass().getMethod("getValueString").invoke(upgrades));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read stick upgrade", failure);
        }
    }

    public static boolean horizontal(ItemStack stick) {
        try {
            var type = Class.forName("mrbysco.constructionstick.basics.option.StickOptions");
            var options = type.getConstructor(ItemStack.class).newInstance(stick);
            var lock = type.getField("lock").get(options);
            return ((Enum<?>) lock.getClass().getMethod("get").invoke(lock)).name().equals("HORIZONTAL");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read stick restriction", failure);
        }
    }
}
