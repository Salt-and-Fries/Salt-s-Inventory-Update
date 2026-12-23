package org.siu.fixture;

import java.util.List;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Use the operator commands in a fresh hosted world. Do not manufacture a preview menu. */
public final class EpitaphFixture {
    private String timestamp;

    private static void command(MinecraftServer server, ServerPlayer player, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withEntity(player),
                "epitaphs " + command);
    }

    private static List<?> files(MinecraftServer server, UUID player) {
        try {
            return (List<?>) Class.forName("dev.satherov.epitaphs.common.data.DataHandler")
                    .getMethod("listFiles", MinecraftServer.class, UUID.class).invoke(null, server, player);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to enumerate Epitaphs backups", e);
        }
    }

    public void save(MinecraftServer server, ServerPlayer player) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.AMETHYST_SHARD, 17));
        player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SPYGLASS));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        var previous = files(server, player.getUUID());
        command(server, player, "save @s");
        var added = files(server, player.getUUID()).stream().filter(f -> !previous.contains(f)).toList();
        if (added.size() != 1) throw new IllegalStateException("Expected one fresh backup, got " + added);
        timestamp = added.get(0).toString().substring(0, 19);
        player.getInventory().clearContent();
        player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
    }

    public void preview(MinecraftServer server, ServerPlayer player) {
        command(server, player, "preview player @s " + timestamp);
    }

    public static boolean previewing(Player player) {
        var menu = player.containerMenu;
        return menu.getClass().getName().equals("dev.satherov.epitaphs.common.menu.PreviewMenu")
                && menu.slots.stream().anyMatch(slot -> slot.getItem().is(Items.AMETHYST_SHARD)
                        && slot.getItem().getCount() == 17)
                && player.getInventory().countItem(Items.AMETHYST_SHARD) == 0;
    }

    public void recover(MinecraftServer server, ServerPlayer player) {
        if (player.containerMenu != player.inventoryMenu || player.getInventory().countItem(Items.AMETHYST_SHARD) != 0)
            throw new IllegalStateException("Backup preview changed live inventory or did not close");
        command(server, player, "recover player @s " + timestamp);
        if (!restored(player)) throw new IllegalStateException("Epitaphs did not restore all three inventory sections");
    }

    public static boolean restored(Player player) {
        return player.getInventory().getItem(9).is(Items.AMETHYST_SHARD)
                && player.getInventory().countItem(Items.AMETHYST_SHARD) == 17
                && player.getOffhandItem().is(Items.SPYGLASS)
                && player.getItemBySlot(EquipmentSlot.FEET).is(Items.IRON_BOOTS);
    }
}
