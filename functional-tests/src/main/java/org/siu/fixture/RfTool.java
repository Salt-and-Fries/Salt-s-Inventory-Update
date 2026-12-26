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

    private static final List<String> RECEIVERS = List.of("Salt", "Pine");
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
            boolean shifted = player.isShiftKeyDown();
            try {
                player.setShiftKeyDown(true);
                for (int i = 0; i < RECEIVERS.size(); i++) {
                    var pos = receiverPosition(origin, i);
                    var receiver = level.getBlockEntity(pos);
                    receiver.getClass().getMethod("setName", String.class).invoke(receiver, RECEIVERS.get(i));
                    receiver.getClass().getMethod("storeEnergy", long.class).invoke(receiver, 100_000L);
                    stack.useOn(new UseOnContext(player, hand, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
                }
                var charge = stack.getItem().getClass().getMethod("receiveEnergyL", ItemStack.class, long.class, boolean.class);
                long max = capacity(stack);
                for (long stored = energy(stack); stored < max; ) {
                    charge.invoke(stack.getItem(), stack, max - stored, false);
                    long next = energy(stack);
                    if (next <= stored) throw new IllegalStateException("Porter stopped charging");
                    stored = next;
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unable to prepare powered destinations", failure);
            } finally {
                player.setShiftKeyDown(shifted);
            }
        } else if (this == CHAMBER) {
            // A placed receiver joins the destination network on its first
            // server tick. Allow it to tick while the chamber is inspected.
            var receiver = ((BlockItem) items.apply("rftoolsutility:matter_receiver")).getBlock();
            for (int i = 0; i < RECEIVERS.size(); i++)
                McJtyFixture.place(player, level, receiverPosition(origin, i), receiver, label);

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

    private static BlockPos receiverPosition(BlockPos origin, int index) {
        return index == 0 ? origin.north(3) : origin.east(2);
    }

    private static long energy(ItemStack stack) throws ReflectiveOperationException {
        var item = stack.getItem();
        return (long) item.getClass().getMethod("getEnergyStoredL", ItemStack.class).invoke(item, stack);
    }

    private static long capacity(ItemStack stack) throws ReflectiveOperationException {
        var item = stack.getItem();
        return (long) item.getClass().getMethod("getMaxEnergyStoredL", ItemStack.class).invoke(item, stack);
    }

    public static boolean arrived(Player player, BlockPos origin, Item porter) {
        var pos = receiverPosition(origin, 1);
        var current = player.blockPosition();
        if (current.getX() != pos.getX() || current.getZ() != pos.getZ()
                || current.getY() < pos.getY() || current.getY() > pos.getY() + 2
                || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty())
            return false;
        var stack = player.getMainHandItem();
        try {
            return stack.is(porter) && stack.getCount() == 1 && energy(stack) > 0 && energy(stack) < capacity(stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing porter energy", failure);
        }
    }

    private static Object field(Object gui, String name) throws ReflectiveOperationException {
        var field = gui.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(gui);
    }

    public static void chooseSecond(Object gui, BiConsumer<Integer, Integer> click) {
        try {
            var row = ((Object[]) field(gui, "panels"))[1];
            var children = (List<?>) row.getClass().getMethod("getChildren").invoke(row);
            // GuiItemScreen keeps its window protected. The shape editor
            // additionally implements IKeyReceiver with a public getter.
            var window = gui.getClass().getSuperclass().getDeclaredField("window");
            window.setAccessible(true);
            clickWidget(window.get(gui), children.get(1), click); // Destination, Set, Clear
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Set control", failure);
        }
    }

    public static boolean porterSelected(Object gui, int index) {
        if (gui == null || !gui.getClass().getName().equals(PORTER.screen)) return false;
        try {
            var fields = (Object[]) field(gui, "destinations");
            for (int i = 0; i < RECEIVERS.size(); i++) {
                var text = fields[i];
                if (text == null || !((String) text.getClass().getMethod("getText").invoke(text)).contains(RECEIVERS.get(i)))
                    return false;
            }
            var ids = (int[]) field(gui, "targets");
            return ids[0] != ids[1] && (int) field(gui, "target") == ids[index];
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing porter selection", failure);
        }
    }

    public boolean shown(Object gui) {
        if (gui == null || !gui.getClass().getName().equals(screen)) return false;
        if (this == SHAPE) return true;
        try {
            if (this == PORTER) return porterSelected(gui, 0);
            if (this == PROBE) {
                var list = gui.getClass().getDeclaredField("destinationList");
                list.setAccessible(true);
                if (!(list.get(null) instanceof List<?> destinations)) return false;
                var names = new java.util.HashSet<String>();
                for (Object info : destinations) {
                    // 1.20 inherits from the destination, later releases wrap it in a record.
                    Object destination = info.getClass().isRecord() ? info.getClass().getMethod("destination").invoke(info) : info;
                    names.add((String) destination.getClass().getMethod("getName").invoke(destination));
                }
                return names.containsAll(RECEIVERS);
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

    private static void clickWidget(Object window, Object widget, BiConsumer<Integer, Integer> click)
            throws ReflectiveOperationException {
        var panel = window.getClass().getMethod("getToplevel").invoke(window);
        var target = center(panel, widget);
        if (target == null) throw new IllegalStateException("Missing tool control");
        click.accept(target.x, target.y);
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

    public static final class ShapeEdit {
        private boolean expected;

        public void toggle(Object gui, BiConsumer<Integer, Integer> click) {
            try {
                expected = !solid(card(gui));
                clickWidget(gui.getClass().getMethod("getWindow").invoke(gui), field(gui, "solidLabel"), click);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot locate shape card controls", failure);
            }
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
