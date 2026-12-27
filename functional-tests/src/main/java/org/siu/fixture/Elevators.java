package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Native elevator controls send packets to a position. Only the separate shulker has inventory slots. */
public final class Elevators {
    public static final String TAB = "elevatorid:elevators_tab";
    public static final String BOX = "dyenamics:amber_shulker_box";
    private static final String WHITE = "elevatorid:elevator_white";
    private static final String AMBER = "dyenamicsandfriends:elevatorid_amber_elevator";
    private static final String DYE = "dyenamics:amber_dye";
    private static final int HEIGHT = 5;
    public final String name;
    public final String id;

    public Elevators(boolean amber) {
        name = amber ? "amber" : "lift";
        id = amber ? AMBER : WHITE;
    }

    public enum Page {
        OPEN(false, true, Direction.NORTH, true),
        DIRECTION(true, true, Direction.NORTH, true),
        ARROW(true, false, Direction.NORTH, true),
        FACING(true, false, Direction.EAST, true),
        RESET(true, false, Direction.EAST, false),
        REOPEN(true, false, Direction.EAST, false),
        DISABLE(false, false, Direction.EAST, false);

        final boolean directional, arrow, disguised;
        final Direction facing;

        Page(boolean directional, boolean arrow, Direction facing, boolean disguised) {
            this.directional = directional;
            this.arrow = arrow;
            this.facing = facing;
            this.disguised = disguised;
        }

        public String label(Elevators lift) {
            return lift.name + "-" + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private static String item(ItemStack stack) {
        return String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static Block block(String id) {
        var blocks = BuiltInRegistries.BLOCK;
        return blocks.stream().filter(block -> id.equals(String.valueOf(blocks.getKey(block)))).findFirst().orElseThrow();
    }

    public static boolean catalog(boolean amber, java.util.List<ItemStack> visible) {
        var entries = CreativeCategoriesFixture.tab(TAB).getDisplayItems().stream().map(Elevators::item).toList();
        return entries.contains(WHITE) && entries.contains(AMBER) == amber
                && entries.equals(visible.stream().map(Elevators::item).toList());
    }

    private static BooleanProperty property(BlockState state, String key) {
        return (BooleanProperty) state.getBlock().getStateDefinition().getProperty(key);
    }

    private BlockState initial() {
        var state = block(id).defaultBlockState();
        return state.setValue(property(state, "directional"), false)
                .setValue(property(state, "show_arrow"), true)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
    }

    public void place(ServerPlayer player, ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, initial());
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean placed(Minecraft client, BlockPos pos) {
        return client.level.getBlockState(pos).is(block(id)) && client.level.getBlockEntity(pos) != null
                && client.player.getMainHandItem().is(Items.STONE);
    }

    public static void emptyHand(ServerPlayer player) {
        if (!player.getMainHandItem().is(Items.STONE)) throw new IllegalStateException("Unexpected camouflage cost");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
    }

    public static void use(Minecraft client, BlockPos pos) {
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, HostedInput.hit(client, pos));
    }

    private static Object field(Object owner, String key) {
        try {
            var field = owner.getClass().getDeclaredField(key);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing elevator control " + key, error);
        }
    }

    private static AbstractWidget button(Screen screen, String key) {
        return (AbstractWidget) field(screen, key);
    }

    private static AbstractWidget facing(Screen screen, Direction target) {
        return screen.children().stream().filter(widget -> widget.getClass().getSimpleName().equals("FacingButton"))
                .filter(widget -> field(widget, "direction") == target)
                .map(AbstractWidget.class::cast).findFirst().orElseThrow();
    }

    public static void click(Minecraft client, Object active, BlockPos pos, Page page, String version) {
        if (page == Page.OPEN || page == Page.REOPEN) {
            use(client, pos);
            return;
        }
        var screen = (Screen) active;
        var target = switch (page) {
            case DIRECTION, DISABLE -> button(screen, "dirButton");
            case ARROW -> button(screen, "hideArrowButton");
            case FACING -> facing(screen, page.facing);
            case RESET -> button(screen, "resetCamoButton");
            default -> throw new IllegalArgumentException(page.name());
        };
        if (!target.active || !target.visible) throw new IllegalStateException("Disabled elevator action " + page);
        HostedInput.click(screen, version, target.getX() + 5, target.getY() + 5);
    }

    public static void exit(Object active, String version) {
        CreativeInput.tap((Screen) active, InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    public static boolean camo(Level level, BlockPos pos, boolean expected) {
        var tile = level.getBlockEntity(pos);
        if (tile == null) return false;
        try {
            var cover = (BlockState) tile.getClass().getMethod("getHeldState").invoke(tile);
            return expected ? cover != null && cover.is(Blocks.STONE) : cover == null;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read elevator camouflage", error);
        }
    }

    public boolean configured(Level level, BlockPos pos, Page page) {
        var state = level.getBlockState(pos);
        return id.equals(String.valueOf(BuiltInRegistries.BLOCK.getKey(state.getBlock())))
                && state.getValue(property(state, "directional")) == page.directional
                && state.getValue(property(state, "show_arrow")) == page.arrow
                && state.getValue(BlockStateProperties.HORIZONTAL_FACING) == page.facing
                && camo(level, pos, page.disguised);
    }

    public boolean ready(Minecraft client, Object active, BlockPos pos, Page page) {
        if (!(active instanceof AbstractContainerScreen<?> screen)
                || !screen.getClass().getSimpleName().equals("ElevatorScreen")
                || screen.getMenu() != client.player.containerMenu || !screen.getMenu().slots.isEmpty()
                || !configured(client.level, pos, page)) return false;
        return button(screen, "hideArrowButton").visible == page.directional
                && button(screen, "resetCamoButton").active == page.disguised
                && facing(screen, page.facing).visible == page.directional
                && (!page.directional || !facing(screen, page.facing).active);
    }

    public void platforms(ServerPlayer player, ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos.above(HEIGHT), initial());
        player.teleportTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
    }

    public static boolean arrived(Player player, BlockPos pos, boolean up) {
        return player.blockPosition().equals(pos.above(up ? HEIGHT + 1 : 1)) && player.onGround();
    }

    // Newer NeoForge releases listen to InputEvent.Key, reading the last
    // sampled movement input. Send a press and release it after the game
    // has processed the key. The earlier releases listen to client ticks.
    public static void travel(Minecraft client, String version, boolean up, boolean down) {
        var mapping = up ? client.options.keyJump : client.options.keyShift;
        if (CreativeInput.classic(version)) {
            mapping.setDown(down);
            return;
        }
        try {
            var type = Class.forName("net.minecraft.client.input.KeyEvent");
            var keyboard = client.keyboardHandler;
            var send = keyboard.getClass().getDeclaredMethod("keyPress", long.class, int.class, type);
            send.setAccessible(true);
            var window = client.getWindow().getClass().getMethod("handle").invoke(client.getWindow());
            int key = HostedInput.key(mapping).getValue();
            int code = CreativeInput.sdlKeys() ? CreativeInput.sdlCode(key) : 0;
            var event = type.getConstructor(int.class, int.class, int.class).newInstance(key, code, 0);
            int action = InputConstants.class.getField(down ? "PRESS" : "RELEASE").getInt(null);
            send.invoke(keyboard, window, action, event);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot send elevator key", failure);
        }
    }

    public static boolean landed(Minecraft client, String version, BlockPos pos, boolean up) {
        var mapping = up ? client.options.keyJump : client.options.keyShift;
        if (mapping.isDown()) {
            var input = client.player.input;
            try {
                if (CreativeInput.classic(version)) {
                    if (!client.player.blockPosition().equals(pos.above(up ? HEIGHT + 1 : 1))) return false;
                } else {
                    var keys = input.getClass().getField("keyPresses").get(input);
                    if (!(boolean) keys.getClass().getMethod(up ? "jump" : "shift").invoke(keys)) return false;
                }
                travel(client, version, up, false);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read elevator input", failure);
            }
        }
        return arrived(client.player, pos, up);
    }

    public static void shulker(ServerPlayer player, ServerLevel level, BlockPos pos) {
        player.teleportTo(pos.getX() - 1.5, pos.getY(), pos.getZ() + 0.5);
        level.setBlockAndUpdate(pos, block(BOX).defaultBlockState());
        var items = BuiltInRegistries.ITEM;
        var dye = items.stream().filter(type -> DYE.equals(String.valueOf(items.getKey(type)))).findFirst().orElseThrow();
        player.getInventory().setItem(9, new ItemStack(dye, 7));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean shulkerReady(Minecraft client, BlockPos pos) {
        return client.level.getBlockState(pos).is(block(BOX)) && dye(client.player.getInventory().getItem(9));
    }

    private static boolean dye(ItemStack stack) {
        return stack.getCount() == 7 && DYE.equals(item(stack));
    }

    public static boolean cargo(AbstractContainerMenu menu, boolean loaded) {
        if (menu.slots.size() != 63 || !"minecraft:shulker_box".equals(String.valueOf(BuiltInRegistries.MENU.getKey(menu.getType())))
                || !menu.getCarried().isEmpty()) return false;
        var box = menu.getSlot(26).getItem();
        var pack = menu.getSlot(27).getItem();
        return loaded ? dye(box) && pack.isEmpty() : dye(pack) && box.isEmpty();
    }

    public static boolean stored(ServerPlayer player, ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof Container box && dye(box.getItem(26))
                && player.getInventory().getItem(9).isEmpty() && player.containerMenu == player.inventoryMenu;
    }
}
