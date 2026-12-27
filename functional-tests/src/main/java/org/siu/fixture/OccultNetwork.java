package org.siu.fixture;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Open one server-owned store directly, then through its proxy and bound remote. */
public enum OccultNetwork {
    CONTROLLER("controller", "storage_controller"),
    WORMHOLE("wormhole", "stable_wormhole"),
    REMOTE("remote", "storage_remote");

    public final String label, id;
    OccultNetwork(String label, String path) {
        this.label = "occnet-" + label;
        this.id = "occultism:" + path;
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ()), Direction.NORTH, pos, false);
    }

    public static void place(Level level, BlockPos origin, Function<String, Block> blocks) {
        level.setBlock(origin, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(origin, blocks.apply(CONTROLLER.id).defaultBlockState(), 3);
    }

    public void seed(ServerPlayer player, Level level, BlockPos origin, Function<String, Block> blocks, Function<String, Item> items) {
        try {
            player.getInventory().clearContent();
            if (this == CONTROLLER) {
                place(level, origin, blocks);
                var controller = level.getBlockEntity(origin);
                var insert = controller.getClass().getMethod("insertStack", ItemStack.class, boolean.class);
                if ((int) insert.invoke(controller, new ItemStack(Items.EMERALD, 23), false) != 0
                        || (int) insert.invoke(controller, new ItemStack(Items.DIAMOND, 7), false) != 0)
                    throw new IllegalStateException("Occultism controller rejected fixture items");
            } else if (this == WORMHOLE) {
                var pos = origin.east();
                level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
                level.setBlock(pos, blocks.apply(id).defaultBlockState(), 3);
                var proxy = level.getBlockEntity(pos);
                var controller = level.getBlockEntity(origin);
                var link = controller.getClass().getMethod("getLinkedStorageControllerPosition").invoke(controller);
                proxy.getClass().getMethod("setLinkedStorageControllerPosition", link.getClass()).invoke(proxy, link);
                proxy.setChanged();
                var state = level.getBlockState(pos);
                level.sendBlockUpdated(pos, state, state, 3);
            } else {
                var remote = new ItemStack(items.apply(id));
                player.setItemInHand(InteractionHand.MAIN_HAND, remote);
                remote.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(origin)));
            }
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to prepare Occultism terminal", failure);
        }
    }

    public boolean ready(Minecraft mc, Function<String, Block> blocks, Function<String, Item> items, BlockPos origin) {
        if (this == REMOTE) return mc.player.getMainHandItem().is(items.apply(id));
        var pos = this == WORMHOLE ? origin.east() : origin;
        return mc.level.getBlockState(pos).is(blocks.apply(id)) && mc.level.getBlockEntity(pos) != null;
    }

    public void open(Minecraft mc, BlockPos origin) {
        if (this == REMOTE) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        else mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit(this == WORMHOLE ? origin.east() : origin));
    }

    /** Exercise the same admission predicate used by both terminal blocks. The
     * guest is a second server identity, not a second network connection. */
    public static boolean reservations(ServerPlayer user, ServerLevel level, BlockPos origin,
                                       boolean controller, boolean wormhole) {
        try {
            var guest = ServerPeer.at(level, user, new UUID(0, 16473), "OccultGuest");
            var type = Class.forName("com.klikli_dev.occultism.common.container.storage.StorageControllerContainerBase");
            var canOpen = type.getMethod("canOpen", Player.class, BlockPos.class);
            boolean direct = (boolean) canOpen.invoke(null, guest, origin);
            boolean proxy = (boolean) canOpen.invoke(null, guest, origin.east());
            System.out.println("OCCULT_GUEST controllerAllowed=" + direct + " wormholeAllowed=" + proxy);
            return direct != controller && proxy != wormhole
                && (boolean) canOpen.invoke(null, user, origin)
                && (boolean) canOpen.invoke(null, user, origin.east());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot consult Occultism terminal reservations", failure);
        }
    }

    public boolean owner(Level level, BlockPos origin, AbstractContainerMenu menu) {
        return owner(level, origin, menu, 7);
    }

    public boolean owner(Level level, BlockPos origin, AbstractContainerMenu menu, int expectedDiamonds) {
        return owner(level, origin, menu, expectedDiamonds, 23);
    }

    private boolean owner(Level level, BlockPos origin, AbstractContainerMenu menu, int expectedDiamonds, int expectedEmeralds) {
        try {
            var controller = menu.getClass().getMethod("getStorageController").invoke(menu);
            return controller != null && controller == level.getBlockEntity(origin)
                && contains(controller.getClass().getMethod("getStacks").invoke(controller), expectedDiamonds, expectedEmeralds);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing Occultism controller", error);
        }
    }

    public boolean populated(AbstractContainerMenu menu) {
        return populated(menu, 7);
    }

    public boolean populated(AbstractContainerMenu menu, int expectedDiamonds) {
        try {
            var cache = menu.getClass().getMethod("getClientStorageCache").invoke(menu);
            return cache != null && contains(cache.getClass().getMethod("stacks").invoke(cache), expectedDiamonds, 23);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing Occultism storage cache", error);
        }
    }

    public static boolean emeraldGrid(AbstractContainerMenu menu) {
        if (!menu.getSlot(0).getItem().is(Items.EMERALD_BLOCK)) return false;
        for (int slot = 1; slot <= 9; slot++) {
            var stack = menu.getSlot(slot).getItem();
            if (!stack.is(Items.EMERALD) || stack.getCount() != 1) return false;
        }
        return true;
    }

    /** Some releases refill the grid after taking a result. Count real items only. */
    public boolean conserved(ServerPlayer player, Level level, BlockPos origin, AbstractContainerMenu menu, boolean crafted) {
        if (!player.inventoryMenu.getCarried().isEmpty()) return false;
        int blocks = 0;
        int emeralds = 0;
        for (int index = 0; index < player.getInventory().getContainerSize(); index++) {
            var stack = player.getInventory().getItem(index);
            if (stack.is(Items.EMERALD_BLOCK)) blocks += stack.getCount();
            if (stack.is(Items.EMERALD)) emeralds += stack.getCount();
        }
        for (int slot = 1; slot <= 9; slot++) {
            var stack = menu.getSlot(slot).getItem();
            if (stack.is(Items.EMERALD)) emeralds += stack.getCount();
        }
        return blocks == (crafted ? 1 : 0) && owner(level, origin, menu, 7, 23 - 9 * blocks - emeralds);
    }

    private static boolean contains(Object values, int expectedDiamonds, int expectedEmeralds) {
        if (!(values instanceof List<?> stacks)) return false;
        int emerald = 0, diamond = 0;
        for (var entry : stacks) {
            if (entry instanceof ItemStack item && item.is(Items.EMERALD)) emerald += item.getCount();
            if (entry instanceof ItemStack item && item.is(Items.DIAMOND)) diamond += item.getCount();
        }
        return emerald == expectedEmeralds && diamond == expectedDiamonds;
    }
}
