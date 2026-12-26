package org.siu.fixture;

import java.util.UUID;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Compare an installed program disk with the empty tunnelled manager. */
public final class AutomationFixture {
    public static final String GLASSES = "advancedperipherals:smart_glasses";
    public static final String KEYBOARD = "advancedperipherals:keyboard";
    public static final String CARD = "advancedperipherals:memory_card";
    public static final String GUN = "sfm:labelgun";
    public static final String NAME = "intake";

    private AutomationFixture() {}

    public static final String PROGRAM = "every 20 ticks do input minecraft:emerald from intake output to outlet end";

    /** A real SFM cable connects two barrels. Only the named resource may leave the source. */
    private static void network(ServerLevel level, BlockPos origin, ItemStack disk, Item cable) {
        BlockPos junction = origin.north();
        level.setBlockAndUpdate(junction, Block.byItem(cable).defaultBlockState());
        level.setBlockAndUpdate(junction.west(), Blocks.BARREL.defaultBlockState());
        level.setBlockAndUpdate(junction.east(), Blocks.BARREL.defaultBlockState());
        var input = (Container) level.getBlockEntity(junction.west());
        input.setItem(0, new ItemStack(Items.EMERALD, 7));
        input.setItem(1, new ItemStack(Items.DIRT, 3));
        try {
            var labels = Class.forName("ca.teamdman.sfm.common.label.LabelPositionHolder");
            var add = labels.getMethod("add", String.class, BlockPos.class);
            var contents = add.invoke(labels.getMethod("empty").invoke(null), NAME, junction.west());
            contents = add.invoke(contents, "outlet", junction.east());
            labels.getMethod("save", ItemStack.class).invoke(contents, disk);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot seed SFM cable labels", failure);
        }
    }

    public static void typeProgram(Screen screen, String version) {
        var editor = screen.children().stream()
                .filter(child -> child.getClass().getSimpleName().equals("MyMultiLineEditBox"))
                .map(AbstractWidget.class::cast).findFirst().orElseThrow();
        HostedInput.click(screen, version, editor.getX() + 6, editor.getY() + 6);
        CreativeInput.type(screen, PROGRAM, CreativeInput.classic(version));
    }

    public static void saveProgram(Screen screen, String version) {
        var done = screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(widget -> widget.visible && widget.active
                        && widget.getMessage().getString().equals(CommonComponents.GUI_DONE.getString()))
                .findFirst().orElseThrow();
        HostedInput.click(screen, version, done.getX() + done.getWidth() / 2, done.getY() + done.getHeight() / 2);
    }

    public static boolean reopened(Object editor) {
        if (!Page.EDIT.showing(editor)) return false;
        try {
            var context = editor.getClass().getMethod("openContext").invoke(editor);
            return PROGRAM.equals(context.getClass().getMethod("initialValue").invoke(context));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the reopened SFM program", failure);
        }
    }

    public static boolean saved(ItemStack disk) {
        if (disk.isEmpty()) return false;
        try {
            return PROGRAM.equals(disk.getItem().getClass().getMethod("getProgramString", ItemStack.class).invoke(null, disk));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the SFM disk", failure);
        }
    }

    public static boolean transferred(ServerLevel level, BlockPos origin) {
        var manager = level.getBlockEntity(origin);
        var input = (Container) level.getBlockEntity(origin.north().west());
        var output = (Container) level.getBlockEntity(origin.north().east());
        try {
            var state = (Enum<?>) manager.getClass().getMethod("getState").invoke(manager);
            return state.name().equals("RUNNING") && saved(((Container) manager).getItem(0))
                    && input.countItem(Items.EMERALD) == 0 && input.countItem(Items.DIRT) == 3
                    && output.countItem(Items.EMERALD) == 7 && output.countItem(Items.DIRT) == 0;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect SFM runtime state", failure);
        }
    }

    public static boolean named(Screen screen) {
        return screen.children().stream().anyMatch(child -> child instanceof net.minecraft.client.gui.components.EditBox box
                && NAME.equals(box.getValue()));
    }

    /** The module and peripheral pages reuse the same screen coordinates for different slots. */
    public enum Glasses {
        MODULES("ap-module", "advancedperipherals:nightvision_module", 11, 41),
        PERIPHERALS("ap-speaker", "computercraft:speaker", 12, 36);

        public final String label, item;
        public final int from, to;

        Glasses(String label, String item, int from, int to) {
            this.label = label;
            this.item = item;
            this.from = from;
            this.to = to;
        }

        public void select(Screen screen) {
            var controls = screen.children().stream()
                    .filter(child -> child.getClass().getSimpleName().equals("SmartGlassesSettingsSwitch"))
                    .map(AbstractWidget.class::cast)
                    .sorted(java.util.Comparator.comparingInt(AbstractWidget::getY)).toList();
            if (controls.size() != 2) throw new IllegalStateException("Expected both smart glasses tabs");
            var button = controls.get(this == MODULES ? 1 : 0);
            HostedInput.click(screen, "1.21.1", button.getX() + button.getWidth() / 2.0,
                    button.getY() + button.getHeight() / 2.0);
        }

        public boolean visible(AbstractContainerMenu menu) {
            return menu.slots.size() == 83 && menu.getSlot(to).isActive()
                    && !menu.getSlot(this == MODULES ? PERIPHERALS.to : MODULES.to).isActive();
        }

        public static void stock(ServerPlayer player, Function<String, Item> items) {
            for (var accessory : values()) player.getInventory().setItem(accessory.from, new ItemStack(items.apply(accessory.item)));
        }

        public static boolean retained(Player player, Function<String, Item> items) {
            var menu = player.containerMenu;
            if (menu.slots.size() != 83 || !menu.getCarried().isEmpty() || !player.getMainHandItem().is(items.apply(GLASSES)))
                return false;
            for (var accessory : values()) {
                var moved = menu.getSlot(accessory.to).getItem();
                if (!moved.is(items.apply(accessory.item)) || moved.getCount() != 1
                        || !player.getInventory().getItem(accessory.from).isEmpty()) return false;
            }
            return true;
        }
    }

    public static boolean echoed(Player player, String text) {
        var menu = player.containerMenu;
        if (menu == player.inventoryMenu) return false;
        try {
            var terminal = menu.getClass().getMethod("getTerminal").invoke(menu);
            var read = terminal.getClass().getMethod("getLine", int.class);
            int height = (int) terminal.getClass().getMethod("getHeight").invoke(terminal);
            for (int y = 0; y < height; y++) if (read.invoke(terminal, y).toString().contains(text)) return true;
            return false;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect CC keyboard echo", error);
        }
    }

    public static boolean transferredCard(Player player, AbstractContainerMenu menu, Level level, BlockPos pos,
                                          String version, Item card, boolean bound, boolean insert) {
        var inventory = player.getInventory();
        var slot = menu.getSlot(36);
        return (insert ? slot.getItem().is(card) && inventory.getItem(bound ? 12 : 9).isEmpty() : !slot.hasItem())
                && inventory.countItem(card) == (insert ? 2 : 3) && inventory.getItem(10).is(card)
                && owner(level, pos, version, bound && insert ? player.getUUID() : null);
    }

    public static boolean owner(Level level, BlockPos pos, String version, UUID expected) {
        var manager = level.getBlockEntity(pos);
        if (manager == null) return false;
        try {
            String accessor = version.equals("1.20.1") ? "getOwner" : "getOwnerUUID";
            return java.util.Objects.equals(manager.getClass().getMethod(accessor).invoke(manager), expected);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Inventory Manager ownership", error);
        }
    }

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
        if (label.equals("ap-inventory")) {
            player.getInventory().setItem(9, new ItemStack(items.apply(CARD)));
            player.getInventory().setItem(11, new ItemStack(items.apply("minecraft:clay_ball"), 3));
            // Insertion consumes the owner UUID. Bind fresh cards for manual and quick transfer.
            for (int index : new int[]{10, 12}) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(items.apply(CARD)));
                player.getMainHandItem().use(level, player, InteractionHand.MAIN_HAND);
                player.getInventory().setItem(index, player.getMainHandItem());
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }
        }
        if (label.equals("sfm-manager")) {
            var disk = items.apply("sfm:disk");
            var manager = (Container) storage;
            var program = new ItemStack(disk);
            network(level, pos, program, items.apply("sfm:cable"));
            manager.setItem(0, program);
            if (!manager.getItem(0).is(disk)) throw new IllegalStateException("Manager rejected program disk");
        }
        player.inventoryMenu.broadcastFullState();
    }
}
