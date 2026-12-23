package org.siu.fixture;

import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
        if (id.equals(COMPUTER) || id.equals(TABLE)) state = state.setValue(BlockStateProperties.POWERED, true);
        level.setBlock(pos, state, 3);
        block.setPlacedBy(level, pos, state, player, new ItemStack(block.asItem()));
        if (id.equals(POST)) ((Container) level.getBlockEntity(pos)).setItem(0, new ItemStack(Items.EMERALD, 7));
        if (id.equals(TABLE)) ((Container) level.getBlockEntity(pos)).setItem(0, new ItemStack(Items.OAK_PLANKS, 64));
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
        int packages = ((Queue<?>) read(read(box, "getMailbox"), "queue")).size();
        var contents = (Container) box;
        for (int i = 0; i < contents.getContainerSize(); i++) {
            if (!contents.getItem(i).isEmpty()) packages += contents.getItem(i).getCount();
        }
        return packages == 1 && ((Container) level.getBlockEntity(origin)).isEmpty();
    }
}
