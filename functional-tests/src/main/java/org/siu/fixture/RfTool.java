package org.siu.fixture;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Standalone editors and readouts, with no menu to capture or detach. */
public enum RfTool {
    SHAPE("shape", "rftoolsbuilder:shape_card_def", "GuiShapeCard"),
    CHAMBER("chamber", "rftoolsbuilder:space_chamber_card", "GuiChamberDetails"),
    PORTER("porter", "rftoolsutility:advanced_charged_porter", "GuiAdvancedPorter"),
    PROBE("probe", "rftoolsutility:teleport_probe", "GuiTeleportProbe");

    public final String label, item;
    private final String screen;

    RfTool(String name, String item, String screen) {
        label = "rf-tool-" + name;
        this.item = item;
        this.screen = (item.startsWith("rftoolsbuilder:") ? "mcjty.rftoolsbuilder.modules.builder.client."
                : "mcjty.rftoolsutility.modules.teleporter.client.") + screen;
    }

    public void equip(ServerPlayer player, Level level, BlockPos origin, Function<String, Item> items) {
        var hand = InteractionHand.MAIN_HAND;
        var stack = new ItemStack(items.apply(item));
        player.setItemInHand(hand, stack);
        if (this == CHAMBER) {
            // Link a real channel with a known block, avoiding an unbound
            // card or a stale chamber count left over from a prior screen.
            var pos = origin.east(5).above();
            var corner = ((BlockItem) items.apply("rftoolsbuilder:space_chamber")).getBlock();
            for (int i = 1; i < 8; i++) {
                level.setBlock(pos.offset((i & 1) * 3, ((i >> 1) & 1) * 3, (i >> 2) * 3), corner.defaultBlockState(), 3);
            }
            level.setBlock(pos.offset(1, 1, 1), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            var block = ((BlockItem) items.apply("rftoolsbuilder:space_chamber_controller")).getBlock();
            McJtyFixture.place(player, level, pos, block, label);
            var tile = level.getBlockEntity(pos);
            try {
                tile.getClass().getMethod("createChamber", Player.class).invoke(tile, player);
                if (!pos.offset(1, 1, 1).equals(tile.getClass().getMethod("getMinCorner").invoke(tile)))
                    throw new IllegalStateException("Space chamber formation failed");
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing space chamber operation", failure);
            }
            stack.useOn(new UseOnContext(player, hand, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
        }
        player.inventoryMenu.broadcastFullState();
    }

    public boolean retained(Player player, Item source, ShapeEdit edit) {
        var stack = player.getMainHandItem();
        return player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty()
                && stack.is(source) && stack.getCount() == 1 && (this != SHAPE || edit.saved(stack, source));
    }

    public boolean shown(Object gui) {
        if (gui == null || !gui.getClass().getName().equals(screen)) return false;
        if (this != CHAMBER) return true;
        try {
            var field = gui.getClass().getDeclaredField("items");
            field.setAccessible(true);
            return field.get(null) instanceof Map<?, ?> counts && Integer.valueOf(1).equals(counts.get(Blocks.IRON_BLOCK.defaultBlockState()));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing chamber contents", failure);
        }
    }

    public static final class ShapeEdit {
        private boolean expected;

        public void toggle(Object gui, BiConsumer<Integer, Integer> click) {
            try {
                var label = gui.getClass().getDeclaredField("solidLabel");
                label.setAccessible(true);
                var window = gui.getClass().getMethod("getWindow").invoke(gui);
                var panel = window.getClass().getMethod("getToplevel").invoke(window);
                var target = center(panel, label.get(gui));
                if (target == null) throw new IllegalStateException("Missing shape mode control");
                expected = !solid(card(gui));
                click.accept(target.x, target.y);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot locate shape card controls", failure);
            }
        }

        private static Point center(Object widget, Object wanted) throws ReflectiveOperationException {
            var box = (Rectangle) widget.getClass().getMethod("getBounds").invoke(widget);
            if (widget == wanted) return new Point(box.x + box.width / 2, box.y + box.height / 2);
            if (widget.getClass().getSimpleName().equals("Panel")) {
                for (var child : (List<?>) widget.getClass().getMethod("getChildren").invoke(widget)) {
                    var target = center(child, wanted);
                    if (target != null) {
                        target.translate(box.x, box.y);
                        return target;
                    }
                }
            }
            return null;
        }

        public boolean changed(Object gui) {
            return SHAPE.shown(gui) && solid(card(gui)) == expected;
        }

        public boolean saved(ItemStack stack, Item item) {
            return stack.is(item) && stack.getCount() == 1 && solid(stack) == expected;
        }

        private static ItemStack card(Object gui) {
            try {
                var read = gui.getClass().getDeclaredMethod("getStackToEdit");
                read.setAccessible(true);
                return (ItemStack) read.invoke(gui);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing shape card", failure);
            }
        }

        private static boolean solid(ItemStack stack) {
            try {
                return (boolean) stack.getItem().getClass().getMethod("isSolid", ItemStack.class).invoke(null, stack);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing shape settings", failure);
            }
        }
    }
}
