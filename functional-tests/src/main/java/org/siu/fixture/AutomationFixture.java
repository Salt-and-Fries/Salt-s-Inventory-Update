package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Compare an installed program disk with the empty tunnelled manager. */
public final class AutomationFixture {
    public static final String GLASSES = "advancedperipherals:smart_glasses";
    public static final String KEYBOARD = "advancedperipherals:keyboard";
    public static final String CARD = "advancedperipherals:memory_card";
    public static final String GUN = "sfm:labelgun";
    public static final String NAME = "intake";

    private AutomationFixture() {}

    public enum Page {
        LOGS("logs", "LogsScreen"), EXAMPLES("examples", "ExamplesScreen"), EDIT("edit", "SFMTextEditScreenV");

        private final String button;
        private final String screen;

        Page(String button, String screen) {
            this.button = button;
            this.screen = screen;
        }

        public String label() { return "sfm-" + button; }

        public boolean showing(Object current) {
            return current != null && current.getClass().getSimpleName().startsWith(screen);
        }

        public void open(Object owner, java.util.function.BiConsumer<Integer, Integer> click) {
            try {
                var handle = owner.getClass().getDeclaredField(button + "Button");
                handle.setAccessible(true);
                var widget = (AbstractWidget) handle.get(owner);
                if (!widget.active || !widget.visible) throw new IllegalStateException("Disabled SFM " + button);
                click.accept(widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Missing SFM " + button, e);
            }
        }
    }

    public static boolean logs(Object owner) {
        try {
            return owner.getClass().getField("isLogScreenOpen").getBoolean(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing SFM log subscription", e);
        }
    }

    public static void confirmLabel(Screen screen, boolean classic) {
        try {
            CreativeInput.key(screen, 257, classic);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot commit SFM label", e);
        }
    }

    public static boolean labelled(ItemStack gun) {
        try {
            return NAME.equals(gun.getItem().getClass().getMethod("getActiveLabel", ItemStack.class).invoke(null, gun));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing label gun", e);
        }
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String label,
                             Block block, Function<String, Item> items) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.removeBlock(pos, false);
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
        var storage = level.getBlockEntity(pos);
        if (label.equals("ap-inventory")) player.getInventory().setItem(9, new ItemStack(items.apply(CARD)));
        if (label.equals("sfm-manager")) {
            var disk = items.apply("sfm:disk");
            var manager = (Container) storage;
            manager.setItem(0, new ItemStack(disk));
            if (!manager.getItem(0).is(disk)) throw new IllegalStateException("Manager rejected program disk");
        }
        player.inventoryMenu.broadcastFullState();
    }
}
