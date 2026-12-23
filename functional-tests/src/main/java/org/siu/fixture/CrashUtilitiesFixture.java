package org.siu.fixture;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Operator in a disposable world, inspecting their own inventory through the mod's Players action. */
public final class CrashUtilitiesFixture {
    private static final String ROOT = "com.darkere.crashutils.";
    public static final String DASHBOARD = ROOT + "Screens.CUScreen";
    public static final String VIEWER = ROOT + "Screens.PlayerInvScreen";

    private CrashUtilitiesFixture() {}

    public static void prepare(Player player) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.GOLD_INGOT, 19));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SPYGLASS));
        player.inventoryMenu.broadcastFullState();
    }

    public static void open(Minecraft client) {
        try {
            var screen = Class.forName(DASHBOARD).getMethod("openCUScreen", ResourceKey.class, BlockPos.class)
                    .invoke(null, client.level.dimension(), client.player.blockPosition());
            Minecraft.class.getMethod("setScreen", Screen.class).invoke(client, screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to open Crash Utilities dashboard", failure);
        }
    }

    public static void request(Player player) {
        try {
            var message = Class.forName(ROOT + "Network.PlayerInventoryRequestMessage")
                    .getConstructor(String.class).newInstance(player.getName().getString());
            // Forge accepts Object, NeoForge accepts CustomPacketPayload.
            var channel = Class.forName(ROOT + "Network.Network");
            var send = Arrays.stream(channel.getMethods()).filter(m -> m.getName().equals("sendToServer")
                    && m.getParameterCount() == 1 && m.getParameterTypes()[0].isInstance(message))
                    .findFirst().orElseThrow();
            send.invoke(null, message);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot request player inventory", failure);
        }
    }

    public static boolean inspecting(Player player) {
        var menu = player.containerMenu;
        if (!menu.getClass().getName().equals(ROOT + "Screens.PlayerInvContainer") || menu.slots.size() != 82)
            return false;
        // Both sections display the same live player in this single-player case.
        return menu.slots.stream().filter(s -> s.getItem().is(Items.GOLD_INGOT) && s.getItem().getCount() == 19).count() == 2
                && menu.slots.stream().filter(s -> s.getItem().is(Items.IRON_BOOTS)).count() == 2
                && menu.slots.stream().filter(s -> s.getItem().is(Items.SPYGLASS)).count() == 2;
    }

    public static void inspectByCommand(MinecraftServer server, ServerPlayer player, boolean ender) {
        if (!conserved(player)) throw new IllegalStateException("Expected clean inventory after close");
        if (ender) player.getEnderChestInventory().setItem(9, new ItemStack(Items.EMERALD, 7));
        String command = "cu inventory " + (ender ? "enderchest " : "open ") + player.getName().getString();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withEntity(player), command);
    }

    public static boolean commandMenu(AbstractContainerMenu menu, boolean ender) {
        if (menu.slots.size() != (ender ? 63 : 72)) return false;
        var sample = menu.getSlot(9).getItem();
        return menu.getType() == (ender ? MenuType.GENERIC_9x3 : MenuType.GENERIC_9x4)
                && sample.is(ender ? Items.EMERALD : Items.GOLD_INGOT) && sample.getCount() == (ender ? 7 : 19);
    }

    public static boolean conserved(Player player) {
        return player.containerMenu == player.inventoryMenu && player.containerMenu.getCarried().isEmpty()
                && player.getInventory().getItem(9).is(Items.GOLD_INGOT)
                && player.getInventory().countItem(Items.GOLD_INGOT) == 19
                && player.getOffhandItem().is(Items.SPYGLASS) && player.getItemBySlot(EquipmentSlot.FEET).is(Items.IRON_BOOTS);
    }
}
