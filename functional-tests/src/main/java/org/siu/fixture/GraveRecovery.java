package org.siu.fixture;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One survival death with a live chest. Corail creates the grave, the key and the recovery contents. */
public final class GraveRecovery {
    private static final String KEY = "ovh.corail.tombstone.item.ItemGraveKey";
    private static final String GRAVE = "ovh.corail.tombstone.block.entity.BlockEntityPlayerGrave";
    private volatile BlockPos grave;
    private BlockPos chest;
    private long arrived;

    public void seed(ServerPlayer player, ServerLevel level, BlockPos pos) {
        command(level, "gamemode survival @a");
        chest = pos;
        level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
        ((Container) level.getBlockEntity(chest)).setItem(0, new ItemStack(Items.DIAMOND, 3));
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 11));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_INGOT, 5));
        player.inventoryMenu.broadcastFullState();
    }

    private static void command(ServerLevel level, String command) {
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    public static void die(ServerLevel level) {
        command(level, "kill @a");
    }

    private static ItemStack key(Player player) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.getItem().getClass().getName().equals(KEY)) return stack;
        }
        return ItemStack.EMPTY;
    }

    public static boolean waiting(Player player) {
        return player != null && player.isAlive() && !key(player).isEmpty()
                && count(player, Items.EMERALD) == 0 && count(player, Items.IRON_INGOT) == 0;
    }

    private static int count(Player player, Item item) {
        int total = 0;
        for (var slot : player.inventoryMenu.slots) {
            var stack = slot.getItem();
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static boolean contents(Player player) {
        return count(player, Items.EMERALD) == 11 && count(player, Items.IRON_INGOT) == 5
                && count(player, Items.DIAMOND) == 0 && key(player).isEmpty();
    }

    public static boolean chestReady(Minecraft mc, BlockPos pos) {
        return contents(mc.player) && mc.level.getBlockState(pos).is(Blocks.CHEST)
                && mc.player.blockPosition().equals(pos.west(2));
    }

    public static boolean chestOpen(AbstractContainerMenu menu) {
        return menu instanceof ChestMenu && menu.slots.size() == 63 && menu.getCarried().isEmpty()
                && menu.getSlot(0).getItem().is(Items.DIAMOND) && menu.getSlot(0).getItem().getCount() == 3;
    }

    public static void use(Minecraft mc, BlockPos pos) {
        HostedInput.aim(mc, Vec3.atCenterOf(pos));
        var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
        if (!result.consumesAction()) throw new IllegalStateException("Block use failed at " + pos + ": " + result);
    }

    private static void travel(ServerPlayer player, BlockPos target) {
        var stand = target.west(2);
        player.teleportTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
    }

    public void locate(ServerPlayer player, ServerLevel level) {
        if (!waiting(player)) throw new IllegalStateException("Expected only the new grave key and no returned stacks");
        try {
            var stack = key(player);
            var item = stack.getItem();
            var owner = (Optional<?>) item.getClass().getMethod("getOwnerId", ItemStack.class).invoke(item, stack);
            if (!owner.orElseThrow().equals(player.getUUID())) throw new IllegalStateException("Grave key owner changed");
            var location = item.getClass().getMethod("getTombPos", ItemStack.class).invoke(item, stack);
            grave = (BlockPos) location.getClass().getMethod("getPos").invoke(location);
            var tile = level.getBlockEntity(grave);
            if (tile == null || !tile.getClass().getName().equals(GRAVE)) throw new IllegalStateException("Missing grave at " + grave);
            var inventory = tile.getClass().getMethod("getInventory").invoke(tile);
            int slots = (int) inventory.getClass().getMethod("getSlots").invoke(inventory);
            var get = inventory.getClass().getMethod("getStackInSlot", int.class);
            int emeralds = 0, iron = 0;
            for (int i = 0; i < slots; i++) {
                var stored = (ItemStack) get.invoke(inventory, i);
                if (stored.is(Items.EMERALD)) emeralds += stored.getCount();
                if (stored.is(Items.IRON_INGOT)) iron += stored.getCount();
                if (stored.is(Items.DIAMOND)) throw new IllegalStateException("Chest contents moved into grave");
            }
            if (emeralds != 11 || iron != 5) throw new IllegalStateException("Unexpected grave inventory " + emeralds + ", " + iron);
            travel(player, grave);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Corail grave key or inventory", failure);
        }
    }

    public boolean ready(Minecraft mc) {
        if (grave == null || !mc.player.blockPosition().equals(grave.west(2)) || !waiting(mc.player)) return false;
        var tile = mc.level.getBlockEntity(grave);
        if (tile == null || !tile.getClass().getName().equals(GRAVE)) return false;
        HostedInput.aim(mc, Vec3.atCenterOf(grave));
        // Corail rejects use for the first 30 grave ticks, including after a chunk reload.
        if (arrived == 0) arrived = mc.level.getGameTime();
        return mc.level.getGameTime() - arrived > 30;
    }

    public void recover(Minecraft mc) {
        use(mc, grave);
    }

    public boolean restored(Player player, Level level) {
        return contents(player) && player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty()
                && level.getBlockEntity(grave) == null;
    }

    public void verify(ServerPlayer player, ServerLevel level) {
        if (!restored(player, level)) throw new IllegalStateException("Recovery did not consume the key and return both stacks");
        for (var entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(grave).inflate(5))) {
            var stack = entity.getItem();
            if (stack.is(Items.EMERALD) || stack.is(Items.IRON_INGOT) || stack.is(Items.DIAMOND))
                throw new IllegalStateException("Recovery also dropped " + stack);
        }
        travel(player, chest);
    }
}
