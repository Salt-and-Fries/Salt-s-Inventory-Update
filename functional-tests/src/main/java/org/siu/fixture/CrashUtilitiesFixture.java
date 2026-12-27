package org.siu.fixture;

import java.util.Arrays;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.PlayerDataStorage;

/** Operator and synthetic offline visitor in a disposable world. */
public final class CrashUtilitiesFixture {
    private static final String ROOT = "com.darkere.crashutils.";
    public static final String DASHBOARD = ROOT + "Screens.CUScreen";
    public static final String VIEWER = ROOT + "Screens.PlayerInvScreen";

    private CrashUtilitiesFixture() {}

    public static void prepare(Player player, String profile) {
        boolean expectCurios = !profile.equals("crashui");
        try {
            if (Class.forName(ROOT + "CrashUtils").getField("curiosLoaded").getBoolean(null) != expectCurios)
                throw new IllegalStateException("Unexpected Crash Utilities Curios integration state");
            if (expectCurios) {
                var handler = (java.util.Optional<?>) Class.forName("top.theillusivec4.curios.api.CuriosApi")
                        .getMethod("getCuriosInventory", net.minecraft.world.entity.LivingEntity.class).invoke(null, player);
                if (handler.isPresent() != profile.equals("crashslots"))
                    throw new IllegalStateException("Unexpected Curios capability in " + profile);
                if (handler.isPresent()) {
                    var api = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
                    var slots = (java.util.Map<?, ?>) api.getMethod("getCurios").invoke(handler.get());
                    if (slots.isEmpty()) throw new IllegalStateException("Expected registered Curios slots");
                }
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to inspect Crash Utilities startup", failure);
        }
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
        request(player.getName().getString());
    }

    private static void request(String name) {
        try {
            var message = Class.forName(ROOT + "Network.PlayerInventoryRequestMessage")
                    .getConstructor(String.class).newInstance(name);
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
        inspectByCommand(server, player, ender, player.getName().getString());
    }

    private static void inspectByCommand(MinecraftServer server, ServerPlayer player, boolean ender, String name) {
        String command = "cu inventory " + (ender ? "enderchest " : "open ") + name;
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withEntity(player), command);
    }

    public static boolean commandMenu(AbstractContainerMenu menu, boolean ender) {
        if (menu.slots.size() != (ender ? 63 : 72)) return false;
        var sample = menu.getSlot(9).getItem();
        return menu.getType() == (ender ? MenuType.GENERIC_9x3 : MenuType.GENERIC_9x4)
                && sample.is(ender ? Items.EMERALD : Items.GOLD_INGOT) && sample.getCount() == (ender ? 7 : 19);
    }

    /** Exercise the publisher's offline load/save path. The visitor never joins
     * the player list. Each reopen must therefore load a fresh inventory. */
    public abstract static class Guest {
        private final UUID id = UUID.randomUUID();
        private final String name = "Probe_" + id.toString().substring(0, 8);
        private final Minecraft game = Minecraft.getInstance();
        private final String version;

        protected Guest(String version) { this.version = version; }

        protected abstract void step(String label, Runnable start, BooleanSupplier ready, Runnable finish);
        protected abstract void server(Consumer<ServerPlayer> action);
        protected abstract boolean done();
        protected abstract AbstractContainerMenu active(boolean viewer);
        protected abstract AbstractContainerMenu authoritative(boolean viewer, ServerPlayer operator);
        protected abstract void click(boolean viewer, int slot);
        protected abstract void close(boolean viewer);
        protected abstract void capture(String label);

        public void schedule() {
            step("cu-guest-prepare", () -> server(this::seed), this::done, () -> {});
            visit("cu-guest-ender", true, false);
            visit("cu-guest-open", false, false);
            visit("cu-guest-view", false, true);
        }

        private void seed(ServerPlayer operator) {
            try {
                var level = (ServerLevel) operator.level();
                var server = level.getServer();
                var guest = ServerPeer.at(level, operator, id, name);
                var profile = guest.getGameProfile();
                if (version.startsWith("26.")) {
                    var services = MinecraftServer.class.getMethod("services").invoke(server);
                    var cache = services.getClass().getMethod("nameToIdCache").invoke(services);
                    var type = Class.forName("net.minecraft.server.players.NameAndId");
                    Class.forName("net.minecraft.server.players.UserNameToIdResolver").getMethod("add", type)
                            .invoke(cache, type.getConstructor(com.mojang.authlib.GameProfile.class).newInstance(profile));
                } else {
                    var cache = MinecraftServer.class.getMethod("getProfileCache").invoke(server);
                    cache.getClass().getMethod("add", com.mojang.authlib.GameProfile.class).invoke(cache, profile);
                }
                guest.getInventory().clearContent();
                guest.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 13));
                guest.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
                guest.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.COMPASS));
                guest.getEnderChestInventory().setItem(9, new ItemStack(Items.DIAMOND, 3));
                var storage = MinecraftServer.class.getDeclaredField("playerDataStorage");
                storage.setAccessible(true);
                ((PlayerDataStorage) storage.get(server)).save(guest);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unable to save synthetic visitor", failure);
            }
        }

        private void visit(String label, boolean ender, boolean request) {
            boolean viewer = request || !ender && version.equals("1.20.1");
            int left = viewer ? 36 : 9;
            // The first inventory command moves the visitor's stack right.
            // The dashboard then reads the same stack and moves it back.
            int from = request ? left + 1 : left;
            int to = request ? left : left + 1;
            for (boolean reopen : new boolean[]{false, true}) {
                String key = reopen ? label + "-reopen" : label;
                step(key, () -> {
                    if (request) request(name);
                    else server(p -> inspectByCommand(game.getSingleplayerServer(), p, ender, name));
                }, () -> (request || done()) && intact(active(viewer), viewer, ender, reopen ? to : from),
                        () -> capture(key));
                if (!reopen) {
                    step(label + "-take", () -> click(viewer, from),
                            () -> sample(game.player.containerMenu.getCarried(), ender), () -> {});
                    step(label + "-store", () -> click(viewer, to),
                            () -> intact(active(viewer), viewer, ender, to), () -> {});
                }
                step(key + "-server", () -> server(p -> {
                    if (!intact(authoritative(viewer, p), viewer, ender, to)
                            || p.getInventory().countItem(Items.IRON_INGOT) != 0
                            || p.getInventory().countItem(Items.DIAMOND) != 0
                            || p.getInventory().countItem(Items.GOLD_INGOT) != 19
                            || !p.getEnderChestInventory().getItem(9).is(Items.EMERALD)
                            || p.getEnderChestInventory().getItem(9).getCount() != 7)
                        throw new IllegalStateException("Guest and operator inventory mismatch at " + key);
                }), this::done, () -> {});
                step(key + "-close", () -> close(viewer),
                        () -> active(viewer) == null && conserved(game.player), () -> {});
            }
        }

        private static boolean sample(ItemStack stack, boolean ender) {
            return stack.is(ender ? Items.DIAMOND : Items.IRON_INGOT) && stack.getCount() == (ender ? 3 : 13);
        }

        private static boolean intact(AbstractContainerMenu menu, boolean viewer, boolean ender, int slot) {
            if (menu == null || menu.slots.size() != (viewer ? 82 : ender ? 63 : 72)
                    || !sample(menu.getSlot(slot).getItem(), ender) || !menu.getCarried().isEmpty()) return false;
            int left = viewer ? 36 : 9;
            if (menu.getSlot(slot == left ? left + 1 : left).hasItem()) return false;
            if (viewer && (!menu.getClass().getName().equals(ROOT + "Screens.PlayerInvContainer")
                    || !menu.getSlot(0).getItem().is(Items.GOLD_INGOT)
                    || menu.slots.stream().noneMatch(s -> s.getItem().is(Items.IRON_HELMET))
                    || menu.slots.stream().noneMatch(s -> s.getItem().is(Items.COMPASS)))) return false;
            return viewer || menu.getType() == (ender ? MenuType.GENERIC_9x3 : MenuType.GENERIC_9x4);
        }
    }

    public static boolean conserved(Player player) {
        return player.containerMenu == player.inventoryMenu && player.containerMenu.getCarried().isEmpty()
                && player.getInventory().getItem(9).is(Items.GOLD_INGOT)
                && player.getInventory().countItem(Items.GOLD_INGOT) == 19
                && player.getOffhandItem().is(Items.SPYGLASS) && player.getItemBySlot(EquipmentSlot.FEET).is(Items.IRON_BOOTS);
    }
}
