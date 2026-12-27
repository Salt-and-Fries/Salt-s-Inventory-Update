package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Deeper and Darker uses an ordinary barrel menu even when the player is out of reach. */
public final class SculkTransmitter {
    public static final String ID = "deeperdarker:sculk_transmitter";

    private SculkTransmitter() {}

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos origin, Item item) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(origin.above(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(origin, Blocks.BARREL.defaultBlockState());
        var barrel = (Container) level.getBlockEntity(origin);
        barrel.clearContent();
        barrel.setItem(0, new ItemStack(Items.DIAMOND, 11));
        move(player, level, origin.north(3));
    }

    public static void move(ServerPlayer player, ServerLevel level, BlockPos position) {
        level.setBlockAndUpdate(position.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(position, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(position.above(), Blocks.AIR.defaultBlockState());
        player.teleportTo(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
    }

    public static boolean equipped(Minecraft mc) {
        return ID.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem())));
    }

    public static boolean linked(ItemStack stack) {
        try {
            return (boolean) stack.getItem().getClass().getMethod("isLinked", ItemStack.class).invoke(null, stack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect Deeper and Darker link", e);
        }
    }

    public static boolean remote(Minecraft mc, BlockPos origin) {
        return !mc.player.isCrouching() && mc.player.blockPosition().equals(origin.north(12));
    }

    public static void link(Minecraft mc, BlockPos origin) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, origin));
    }

    public static void open(Minecraft mc) {
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    public static boolean conserved(ServerPlayer player, ServerLevel level, BlockPos origin, AbstractContainerMenu menu) {
        return player.blockPosition().equals(origin.north(12)) && linked(player.getMainHandItem())
                && menu.getSlot(0).container == level.getBlockEntity(origin) && menu.stillValid(player)
                && FireproofBoat.contents(menu, 0, 0) && player.inventoryMenu.getCarried().isEmpty()
                && player.getInventory().countItem(Items.DIAMOND) == 11;
    }

    public static void remove(ServerPlayer player) {
        if (!linked(player.getMainHandItem())) throw new IllegalStateException("Lost transmitter before removal");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
    }
}
