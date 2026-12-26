package org.siu.fixture;

import java.util.BitSet;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Exercise the real mailbox creation, package delivery and powered workstation opening paths. */
public final class WorkshopFixture {
    public static final String MOD = "refurbished_furniture:";
    public static final String SCREEN = "com.mrcrayfish.furniture.refurbished.client.gui.screen.";
    public static final String MAT = MOD + "door_mat";
    public static final String COMPUTER = MOD + "computer";
    public static final String POST = MOD + "post_box";
    public static final String TABLE = MOD + "workbench";
    public static final String ADDRESS = "North Depot";
    public static final String NOTE = "Seven emeralds";

    private WorkshopFixture() {}

    public static void place(ServerPlayer player, Level level, BlockPos pos, String id, Function<String, Block> blocks) {
        if (level.getBlockEntity(pos) instanceof Container previous) previous.clearContent();
        if (id.equals(MAT)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(blocks.apply(MAT).asItem()));
            player.inventoryMenu.broadcastFullState();
            return;
        }
        var block = blocks.apply(id);
        var state = block.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        if (id.equals(COMPUTER) || id.equals(TABLE)) {
            if (level.getBlockEntity(pos.south(2)) instanceof Container generator) generator.clearContent();
            level.setBlock(pos.south(2), Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(pos, state, 3);
        block.setPlacedBy(level, pos, state, player, new ItemStack(block.asItem()));
        if (id.equals(COMPUTER) || id.equals(TABLE)) power(level, pos, blocks);
        if (id.equals(POST)) ((Container) level.getBlockEntity(pos)).setItem(0, new ItemStack(Items.EMERALD, 7));
        if (id.equals(TABLE)) ((Container) level.getBlockEntity(pos)).setItem(0, new ItemStack(Items.OAK_PLANKS, 64));
    }

    public static void storage(ServerPlayer player, Level level, BlockPos pos, String id, Function<String, Block> blocks) {
        // Open the same mailbox that received our parcel. Replacing it destroys the delivery.
        if (id.equals(FurnitureFixture.MAILBOX.block)) return;
        place(player, level, pos, id, blocks);
        ((Container) level.getBlockEntity(pos)).setItem(0, FurnitureFixture.sample(id));
    }

    public static boolean unpacked(ServerPlayer player, Level level, BlockPos origin) {
        // PackageItem.use drops the contents at the player's feet. Count through the pickup tick.
        int emeralds = 0;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var stack = inventory.getItem(i);
            if (FurnitureFixture.MAILBOX.matches(stack)) return false;
            if (stack.is(Items.EMERALD)) emeralds += stack.getCount();
        }
        for (var drop : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                player.getBoundingBox().inflate(3))) {
            if (drop.getItem().is(Items.EMERALD)) emeralds += drop.getItem().getCount();
        }
        return emeralds == 7 && ((Container) level.getBlockEntity(mailbox(origin))).isEmpty()
            && player.inventoryMenu.getCarried().isEmpty();
    }

    // The upstream electricity ticker immediately turns off a node with no active power source.
    private static void power(Level level, BlockPos pos, Function<String, Block> blocks) {
        var source = pos.south(2);
        level.setBlock(source, blocks.apply(MOD + "light_electricity_generator").defaultBlockState(), 3);
        var generator = level.getBlockEntity(source);
        ((Container) generator).setItem(0, new ItemStack(Items.COAL, 8));
        try {
            var node = Class.forName("com.mrcrayfish.furniture.refurbished.electricity.IElectricityNode");
            if (!(boolean) node.getMethod("connectToNode", node).invoke(generator, level.getBlockEntity(pos)))
                throw new IllegalStateException("Could not connect the workshop generator");
            generator.getClass().getMethod("togglePower").invoke(generator);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot start the workshop generator", error);
        }
    }

    public static boolean powered(Level level, BlockPos pos, Block expected) {
        var state = level.getBlockState(pos);
        return state.getBlock() == expected && state.getValue(BlockStateProperties.POWERED);
    }

    public static BlockHitResult hit(BlockPos origin, boolean mat) {
        return mat ? new BlockHitResult(Vec3.atCenterOf(origin).add(0, -0.5, 0), Direction.UP, origin.below(), false)
                   : new BlockHitResult(Vec3.atCenterOf(origin).add(0, 0, -0.5), Direction.NORTH, origin, false);
    }

    public static BlockPos mailbox(BlockPos origin) { return origin.east(); }

    public static Object member(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing furniture property " + name, error);
        }
    }

    public static Object read(Object owner, String name) {
        try {
            return owner.getClass().getMethod(name).invoke(owner);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing furniture getter " + name, error);
        }
    }

    public static final class Painting {
        private BitSet pixels;

        public void draw(Object screen, BiConsumer<Integer, Integer> click) {
            // The native pencil paints 4x4 cells on a 14x10 canvas. Draw a tick.
            var data = image(member(screen, "image"));
            if (!data.isEmpty()) throw new IllegalStateException("Door mat already has a design");
            int x = 3;
            for (int y : new int[]{5, 6, 7, 6, 5, 4, 3, 2}) click.accept(41 + 4 * x++, 6 + 4 * y);
            pixels = (BitSet) image(member(screen, "image")).clone();
            if (pixels.cardinality() != 8) throw new IllegalStateException("Expected eight pencil marks");
        }

        private static BitSet image(Object image) { return (BitSet) read(image, "getData"); }

        public boolean saved(Level level, BlockPos pos) {
            var mat = level.getBlockEntity(pos);
            return !(boolean) read(mat, "isEditable") && pixels.equals(image(read(mat, "getImage")));
        }
    }

    public static boolean smartHome(Object computer, boolean open) {
        var program = read(computer, "getProgram");
        return open ? program != null && program.getClass().getName()
            .equals("com.mrcrayfish.furniture.refurbished.computer.app.HomeControl") : program == null;
    }

    public static boolean computerReady(Object screen, boolean open) {
        return screen != null && (int) member(screen, "loading") == 0
            && (member(screen, "window") != null) == open && smartHome(read(screen, "getComputer"), open);
    }

    public static AbstractWidget computerButton(Object screen, boolean close) {
        if (close) return (AbstractWidget) read(member(screen, "window"), "getCloseButton");
        var title = Component.translatable("computer_program.refurbished_furniture.home_control").getString();
        var shortcuts = (List<?>) read(member(screen, "desktop"), "getShortcuts");
        return shortcuts.stream().map(AbstractWidget.class::cast)
            .filter(widget -> widget.active && widget.visible && widget.getMessage().getString().equals(title))
            .findFirst().orElseThrow(() -> new IllegalStateException("Missing Smart Home shortcut"));
    }

    public static AbstractWidget nameMailbox(Object screen) {
        ((EditBox) member(screen, "editBox")).setValue(ADDRESS);
        return (AbstractWidget) member(screen, "acceptButton");
    }

    public static void writeMessage(Object screen) {
        var widget = member(screen, "messageEditBox");
        try {
            widget.getClass().getMethod("setValue", String.class).invoke(widget, NOTE);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot write a test letter", error);
        }
    }

    public static boolean addressed(AbstractContainerMenu menu) {
        var destinations = (List<?>) read(menu, "getMailboxes");
        return destinations.size() == 1 && Optional.of(ADDRESS).equals(read(destinations.get(0), "getCustomName"));
    }

    public static boolean delivered(Level level, BlockPos origin) {
        var box = level.getBlockEntity(mailbox(origin));
        var mailbox = read(box, "getMailbox");
        if (mailbox instanceof Optional<?> registered) mailbox = registered.orElseThrow();
        int packages = ((Queue<?>) read(mailbox, "queue")).size();
        var contents = (Container) box;
        for (int i = 0; i < contents.getContainerSize(); i++) {
            if (!contents.getItem(i).isEmpty()) packages += contents.getItem(i).getCount();
        }
        return packages == 1 && ((Container) level.getBlockEntity(origin)).isEmpty();
    }
}
