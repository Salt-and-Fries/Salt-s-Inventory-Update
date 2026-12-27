package org.siu.fixture;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;

/** Use the publisher's shrinking device, room generation, preview packet and widget. */
public final class CompactRoom {
    private CompactRoom() {}
    public static final String DEVICE = "compactmachines:personal_shrinking_device";
    public static final String MENU = "compactmachines:room_upgrades";
    private static final String ROOT = "dev.compactmods.machines.";

    public static String machine(boolean forge) {
        return "compactmachines:" + (forge ? "machine_tiny" : "new_machine");
    }

    /** NeoForge 7 ships these as two opt-in data packs. Never alter a pack user's world. */
    public static WorldDataConfiguration upgradesWorld() {
        var base = WorldDataConfiguration.DEFAULT;
        try {
            var packs = base.dataPacks().getClass().getConstructor(List.class, List.class).newInstance(List.of(
                    "vanilla", "mod/compactmachines:data/compactmachines/datapacks/basic_templates",
                    "mod/compactmachines:data/compactmachines/datapacks/room_upgrades"), List.of());
            var flags = Class.forName(ROOT + "feature.CMFeatureFlags").getField("ROOM_UPGRADES").get(null);
            var current = base.enabledFeatures();
            return new WorldDataConfiguration(packs, current.join(current.getClass().cast(flags)));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot select Compact Machines data packs", failure);
        }
    }

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, Block block, Item device, boolean forge) {
        player.getInventory().clearContent();
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        if (!forge) {
            try {
                var id = Class.forName("net.minecraft.resources.ResourceLocation");
                var tiny = id.getMethod("fromNamespaceAndPath", String.class, String.class).invoke(null, "compactmachines", "tiny");
                var machine = level.getBlockEntity(pos);
                machine.getClass().getMethod("setTemplate", id).invoke(machine, tiny);
                // The publisher represents upgrades as a component on a normal tool.
                var axe = new ItemStack(Items.DIAMOND_AXE);
                var cutter = Class.forName(ROOT + "room.upgrade.example.TreeCutterUpgradeComponent").getConstructor().newInstance();
                var upgrades = Class.forName(ROOT + "api.room.upgrade.component.RoomUpgradeComponentList")
                        .getConstructor(List.class).newInstance(List.of(cutter));
                var type = ((Supplier<?>) Class.forName(ROOT + "api.component.CMDataComponents")
                        .getField("UPGRADE_LIST_COMPONENT").get(null)).get();
                ItemStack.class.getMethod("set", Class.forName("net.minecraft.core.component.DataComponentType"), Object.class)
                        .invoke(axe, type, upgrades);
                player.getInventory().setItem(9, axe);
                player.getInventory().setItem(10, new ItemStack(Items.EMERALD, 7));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot seed the tiny room and tree cutter", failure);
            }
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(device));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean inside(Minecraft mc) {
        return mc.level != null && mc.level.dimension() != Level.OVERWORLD;
    }

    public static void mark(ServerPlayer player, ServerLevel level) {
        if (level.dimension() == Level.OVERWORLD) throw new IllegalStateException("Expected Compact Machine interior");
        for (var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var pos = player.blockPosition().relative(direction);
            if (level.getBlockState(pos).isAir()) {
                level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.GOLD_BLOCK.defaultBlockState());
                return;
            }
        }
        throw new IllegalStateException("No free room cell for preview marker");
    }

    public static void clearHand(ServerPlayer player) {
        player.getInventory().setItem(11, player.getMainHandItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
    }

    public static void useBlock(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    public static boolean preview(Screen screen) {
        return screen != null && screen.getClass().getSimpleName().equals("MachineRoomScreen");
    }

    public static boolean experimentalBackup(Screen screen) {
        return screen != null && screen.getClass().getName().equals("net.minecraft.client.gui.screens.BackupConfirmScreen")
                && screen.getTitle().getString().equals(net.minecraft.network.chat.Component.translatable(
                        "selectWorld.backupQuestion.experimental").getString());
    }

    public static void backupAndLoad(Screen screen, String version) {
        if (!experimentalBackup(screen)) throw new IllegalStateException("Expected the Room Upgrades experimental prompt");
        var message = net.minecraft.network.chat.Component.translatable("selectWorld.backupJoinConfirmButton").getString();
        var button = screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(b -> b.visible && b.active && message.equals(b.getMessage().getString())).findFirst().orElseThrow();
        HostedInput.click(screen, version, button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    /** The unmodified keybinding reads an unsynced string. Ask for the original
     * isolated menu using the same packet and the synchronized room record. */
    public static void isolatedReference(Minecraft mc) {
        try {
            var data = Class.forName(ROOT + "api.attachment.CMDataAttachments");
            var read = mc.player.getClass().getMethod("getExistingData", Supplier.class);
            var info = (java.util.Optional<?>) read.invoke(mc.player, data.getField("CURRENT_ROOM_DEBUG_INFO").get(null));
            var room = info.orElseThrow(() -> new IllegalStateException("No client room attachment"));
            var code = room.getClass().getMethod("roomCode").invoke(room);
            if (((java.util.Optional<?>) read.invoke(mc.player, data.getField("CURRENT_ROOM_CODE").get(null))).isPresent())
                throw new IllegalStateException("Publisher now synchronizes the room code directly. Recheck the native binding.");
            var packet = Class.forName(ROOT + "network.room.PlayerRequestedUpgradeUIPacket")
                    .getConstructor(String.class, boolean.class).newInstance(code, true);
            var payload = Class.forName("net.minecraft.network.protocol.common.custom.CustomPacketPayload");
            Class.forName("net.neoforged.neoforge.network.PacketDistributor")
                    .getMethod("sendToServer", payload, payload.arrayType())
                    .invoke(null, packet, java.lang.reflect.Array.newInstance(payload, 0));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot request the native isolated room menu", failure);
        }
    }

    public static void isolatedUpgrades() {
        try {
            var binding = Class.forName(ROOT + "client.keybinds.room.RoomUpgradeUIMapping");
            var mapping = (net.minecraft.client.KeyMapping) binding.getField("MAPPING").get(null);
            HostedInput.click(mapping, () -> {});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot trigger Room Upgrades keybinding", failure);
        }
    }

    public static void requestUpgrades(Screen preview) {
        // The second button is the shrinking device. Require both controls before clicking the left one.
        var buttons = preview.children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(b -> b.getWidth() == 12 && b.getHeight() == 12)
                .sorted(Comparator.comparingInt(AbstractWidget::getX)).toList();
        if (buttons.size() != 2) throw new IllegalStateException("Expected upgrade and device controls, got " + buttons);
        var button = buttons.get(0);
        try {
            for (var event : List.of("mouseClicked", "mouseReleased"))
                Screen.class.getMethod(event, double.class, double.class, int.class)
                        .invoke(preview, button.getX() + 6.0, button.getY() + 6.0, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot click room upgrades", failure);
        }
    }

    public static boolean installed(Player player, AbstractContainerMenu menu) {
        return menu.slots.size() == 45 && menu.getCarried().isEmpty() && menu.getSlot(0).getItem().is(Items.DIAMOND_AXE)
                && menu.getSlot(0).getItem().getCount() == 1 && menu.slots.subList(1, 9).stream().noneMatch(slot -> slot.hasItem())
                && player.getInventory().countItem(Items.DIAMOND_AXE) == 0
                && player.getInventory().countItem(Items.EMERALD) == 7;
    }

    public record Upgrade(String room, UUID instance) {
        public static Upgrade read(ServerPlayer player, AbstractContainerMenu menu) {
            if (!installed(player, menu) || !menu.stillValid(player))
                throw new IllegalStateException("Expected a live Compact Machine and one installed upgrade");
            try {
                var code = (String) menu.getClass().getField("roomCode").get(menu);
                var type = ((Supplier<?>) Class.forName(ROOT + "api.component.CMDataComponents")
                        .getField("UPGRADE_INSTANCE_ID").get(null)).get();
                var instance = (UUID) ItemStack.class.getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                        .invoke(menu.getSlot(0).getItem(), type);
                if (code.isBlank() || instance == null) throw new IllegalStateException("Missing room or upgrade identity");
                return new Upgrade(code, instance);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot verify the installed tree cutter", failure);
            }
        }
    }
}
