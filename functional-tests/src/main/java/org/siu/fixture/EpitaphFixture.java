package org.siu.fixture;

import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Use the operator commands in a fresh hosted world. Do not manufacture a preview menu. */
public final class EpitaphFixture {
    private String timestamp;
    private volatile BlockPos grave;
    private static final String GRAVE_ENTITY = "dev.satherov.epitaphs.common.block.GraveBlockEntity";

    public void death(HostedSteps steps, String version, Supplier<Screen> screen, Consumer<Consumer<ServerPlayer>> submit,
                      BooleanSupplier done, BooleanSupplier ready, Consumer<String> capture) {
        var mc = Minecraft.getInstance();
        steps.add("ep-fall", () -> submit.accept(p -> die(p, version)), () -> done.getAsBoolean()
                && HostedInput.respawn(screen.get()) != null, () -> capture.accept("ep-fall"), 8);
        steps.add("ep-respawn", () -> HostedInput.revive(screen.get(), version),
                () -> mc.player != null && mc.player.isAlive() && screen.get() == null && ready.getAsBoolean(),
                () -> empty(mc.player), 14);
        steps.add("ep-locate", () -> submit.accept(this::locate), () -> done.getAsBoolean()
                && mc.player.position().distanceToSqr(Vec3.atCenterOf(grave)) < 15
                && mc.level.getBlockEntity(grave) != null && tracked(mc.player),
                () -> HostedInput.aim(mc, Vec3.atCenterOf(grave)), 8);
        steps.add("ep-highlight", () -> {}, () -> screen.get() == null && tracked(mc.player),
                () -> capture.accept("ep-highlight"), 16);
        steps.add("ep-clear", () -> submit.accept(p -> command(p.level().getServer(), p, "highlight clear")),
                () -> done.getAsBoolean() && !tracked(mc.player), () -> {}, 5);
        steps.add("ep-grave", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                        HostedInput.outlineHit(mc, grave)), () -> mc.level.getBlockEntity(grave) == null
                        && recovered(mc.player), () -> {}, 9);
        steps.add("ep-grave-server", () -> submit.accept(p -> {
            if (!recovered(p) || p.level().getBlockEntity(grave) != null || tracked(p))
                throw new IllegalStateException("Grave recovery left stale contents or a stale marker");
            System.out.println("EPITAPHS_GRAVE recovered at " + grave + " by " + p.getUUID());
        }), done, () -> {}, 6);
    }

    private void die(ServerPlayer player, String version) {
        var server = player.level().getServer();
        var source = server.createCommandSourceStack().withEntity(player).withSuppressedOutput();
        var commands = server.getCommands();
        commands.performPrefixedCommand(source, "gamemode survival @s");
        commands.performPrefixedCommand(source, version.equals("1.21.1")
                ? "gamerule keepInventory false" : "gamerule minecraft:keep_inventory false");
        var pos = player.blockPosition();
        // Give the publisher's safe-position finder a level patch in the disposable flat world.
        for (var cell : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, -1, 2)))
            server.overworld().setBlockAndUpdate(cell, Blocks.STONE.defaultBlockState());
        grave = pos;
        player.getInventory().clearContent();
        player.getInventory().setItem(10, new ItemStack(Items.EMERALD, 7));
        player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.CLOCK));
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
        player.inventoryMenu.broadcastFullState();
        commands.performPrefixedCommand(source, "kill @s");
    }

    private void locate(ServerPlayer player) {
        empty(player);
        var server = player.level().getServer();
        BlockPos found = null;
        for (var cell : BlockPos.betweenClosed(grave.offset(-4, -4, -4), grave.offset(4, 4, 4))) {
            var tile = server.overworld().getBlockEntity(cell);
            if (tile == null || !tile.getClass().getName().equals(GRAVE_ENTITY)) continue;
            if (found != null) throw new IllegalStateException("Multiple graves for one death");
            found = cell.immutable();
        }
        if (found == null) throw new IllegalStateException("No grave found around " + grave);
        grave = found;
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withEntity(player)
                .withSuppressedOutput(), "tp @s " + (grave.getX() + 0.5) + " " + grave.getY() + " " + (grave.getZ() - 1.5));
        command(server, player, "highlight latest");
    }

    private boolean tracked(Player player) {
        try {
            var key = Class.forName("dev.satherov.epitaphs.core.EPRegistry").getField("TRACKED_LOCATION_DATA").get(null);
            var marker = player.getClass().getMethod("getData", Supplier.class).invoke(player, key);
            if ((boolean) marker.getClass().getMethod("isEmpty").invoke(marker)) return false;
            var location = (net.minecraft.core.GlobalPos) marker.getClass().getMethod("pos").invoke(marker);
            if (!location.pos().equals(grave) || !location.dimension().equals(player.level().dimension()))
                throw new IllegalStateException("Wrong grave highlighted " + location);
            return true;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot inspect grave marker", e); }
    }

    private static void empty(Player player) {
        if (player.getInventory().countItem(Items.EMERALD) != 0 || !player.getOffhandItem().isEmpty()
                || !player.getItemBySlot(EquipmentSlot.HEAD).isEmpty())
            throw new IllegalStateException("Player retained grave items before recovery");
    }

    private static boolean recovered(Player player) {
        var inventory = player.getInventory();
        return inventory.countItem(Items.EMERALD) == 7 && inventory.getItem(10).is(Items.EMERALD)
                && player.getItemBySlot(EquipmentSlot.HEAD).is(Items.GOLDEN_HELMET)
                && player.getOffhandItem().is(Items.CLOCK) && player.containerMenu == player.inventoryMenu
                && player.inventoryMenu.getCarried().isEmpty();
    }

    public void denied(MinecraftServer server, ServerPlayer player, String version) {
        var operator = server.createCommandSourceStack().withEntity(player).withSuppressedOutput();
        CommandSourceStack guest;
        try {
            if (version.equals("1.21.1")) {
                guest = (CommandSourceStack) CommandSourceStack.class.getMethod("withPermission", int.class).invoke(operator, 0);
            } else {
                var permissions = Class.forName("net.minecraft.server.permissions.PermissionSet");
                guest = (CommandSourceStack) CommandSourceStack.class.getMethod("withPermission", permissions)
                        .invoke(operator, permissions.getField("NO_PERMISSIONS").get(null));
            }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot create ordinary player source", e); }
        var commands = server.getCommands();
        var root = commands.getDispatcher().getRoot().getChild("epitaphs");
        var previous = files(server, player.getUUID());
        var actions = version.equals("1.21.1") ? List.of("save", "recover") : List.of("save", "recover", "preview");
        for (var action : actions) {
            var node = root.getChild(action);
            if (!node.canUse(operator) || node.canUse(guest)) throw new IllegalStateException("Wrong access to " + action);
            commands.performPrefixedCommand(guest, "epitaphs " + action
                    + (action.equals("save") ? " @s" : " player @s " + timestamp));
        }
        if (player.containerMenu != player.inventoryMenu || player.getInventory().countItem(Items.AMETHYST_SHARD) != 0
                || !previous.equals(files(server, player.getUUID())))
            throw new IllegalStateException("Denied commands changed the backup, player or menu");
    }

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
