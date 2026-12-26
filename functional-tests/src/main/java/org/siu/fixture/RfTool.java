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
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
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

    private static final String RECEIVER = "Salt";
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
        if (this == PORTER) {
            // Both tools must receive the actual destination from the server.
            var pos = origin.north(3);
            var receiver = level.getBlockEntity(pos);
            boolean shifted = player.isShiftKeyDown();
            try {
                receiver.getClass().getMethod("setName", String.class).invoke(receiver, RECEIVER);
                player.setShiftKeyDown(true);
                stack.useOn(new UseOnContext(player, hand, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unable to name the matter receiver", failure);
            } finally {
                player.setShiftKeyDown(shifted);
            }
        } else if (this == CHAMBER) {
            // A placed receiver joins the destination network on its first
            // server tick. Allow it to tick while the chamber is inspected.
            var receiver = ((BlockItem) items.apply("rftoolsutility:matter_receiver")).getBlock();
            McJtyFixture.place(player, level, origin.north(3), receiver, label);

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
        if (this == SHAPE) return true;
        try {
            if (this == PORTER) {
                var fields = gui.getClass().getDeclaredField("destinations");
                fields.setAccessible(true);
                var first = ((Object[]) fields.get(gui))[0];
                return first != null && ((String) first.getClass().getMethod("getText").invoke(first)).contains(RECEIVER);
            }
            if (this == PROBE) {
                var list = gui.getClass().getDeclaredField("destinationList");
                list.setAccessible(true);
                if (!(list.get(null) instanceof List<?> destinations)) return false;
                for (Object info : destinations) {
                    // 1.20 inherits from the destination, later releases wrap it in a record.
                    Object destination = info.getClass().isRecord() ? info.getClass().getMethod("destination").invoke(info) : info;
                    if (RECEIVER.equals(destination.getClass().getMethod("getName").invoke(destination))) return true;
                }
                return false;
            }
            var field = gui.getClass().getDeclaredField("items");
            field.setAccessible(true);
            return field.get(null) instanceof Map<?, ?> counts && Integer.valueOf(1).equals(counts.get(Blocks.IRON_BLOCK.defaultBlockState()));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing " + label + " contents", failure);
        }
    }

    public static boolean hasCardEditor(String label) {
        return label.equals("rf-builder") || label.equals("rf-composer");
    }

    public static Slot cardSlot(AbstractContainerMenu menu, String label) {
        if (label.equals("rf-builder")) return menu.getSlot(0);
        // Exercise the first nonzero Composer input, not its output. Its menu
        // index differs from the machine index because player slots intervene.
        try {
            return (Slot) menu.getClass().getMethod("getSlotByInventoryAndIndex", String.class, int.class)
                    .invoke(menu, "container", 1);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate the Composer card input", failure);
        }
    }

    /** Replace a Builder without changing its coordinates or the visible card,
     * reproducing a second player dismantling it while the editor is open. */
    public static void replaceBuilder(ServerPlayer player, Level level, BlockPos pos) {
        try {
            var before = level.getBlockEntity(pos);
            var block = level.getBlockState(pos).getBlock();
            var inventory = before.getClass().getMethod("getItems");
            var items = inventory.invoke(before);
            // The Builder overrides this method in an inaccessible anonymous
            // class. Invoke its public API so ordinary virtual dispatch applies.
            var set = inventory.getReturnType().getMethod("setStackInSlot", int.class, ItemStack.class);
            var card = installedCard(level, pos).copy();
            set.invoke(items, 0, ItemStack.EMPTY);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            McJtyFixture.place(player, level, pos, block, "rf-builder");
            var replacement = level.getBlockEntity(pos);
            if (replacement == before || !before.isRemoved()) throw new IllegalStateException("Old Builder survived replacement");
            set.invoke(inventory.invoke(replacement), 0, card);
            replacement.setChanged();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot replace Builder", failure);
        }
    }

    public static ItemStack installedCard(Level level, BlockPos pos) {
        try {
            var tile = level.getBlockEntity(pos);
            var inventory = tile.getClass().getMethod("getItems");
            return (ItemStack) inventory.getReturnType().getMethod("getStackInSlot", int.class).invoke(inventory.invoke(tile), 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Builder card", failure);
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
