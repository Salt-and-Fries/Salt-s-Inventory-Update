package org.siu.fixture;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The two exact AE2 menu classes named by the shipped Crafting Tweaks providers. */
public enum CraftingTerminalFixture {
    WIRED("table-ae-wired", "ae2:crafting_terminal"),
    WIRELESS("table-ae-wireless", WirelessTerminalFixture.CRAFTING);

    public final String label, id;

    /** Load exact copies of the disabled provider records from the installed
     * JAR. The QA client deletes only its own temporary files. Calling this
     * with false reloads the untouched directory and drops those providers. */
    public static void providers(String version, boolean enabled) {
        var files = new ArrayList<Path>();
        try {
            var loader = Class.forName("net.blay09.mods.craftingtweaks.registry.ConfigJsonCompatLoader");
            if (enabled) {
                boolean legacy = legacyMatrix(version);
                var config = Class.forName(legacy ? "net.blay09.mods.balm.api.Balm" : "net.blay09.mods.balm.Balm")
                        .getMethod(legacy ? "getConfig" : "config");
                var root = (java.io.File) config.getReturnType().getMethod("getConfigDir").invoke(config.invoke(null));
                var directory = Files.createDirectories(root.toPath().resolve("craftingtweaks/grids"));
                for (var resource : java.util.List.of("ae2", "ae2_wireless")) {
                    try (var stream = loader.getResourceAsStream("/craftingtweaks/grids/" + resource + ".json")) {
                        if (stream == null) throw new IOException("Missing installed grid " + resource);
                        var data = com.google.gson.JsonParser.parseString(
                                new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                        if (data.get("enabled").getAsBoolean()) throw new IOException("Expected disabled grid " + resource);
                        data.addProperty("enabled", true);
                        var path = Files.createTempFile(directory, "siu-" + resource, ".json");
                        files.add(path);
                        Files.writeString(path, data.toString());
                    }
                }
            }
            loader.getMethod("load").invoke(null);
        } catch (ReflectiveOperationException | IOException failure) {
            throw new IllegalStateException("Cannot load Crafting Tweaks user grids", failure);
        } finally {
            for (var path : files) {
                try { Files.delete(path); }
                catch (IOException failure) { throw new java.io.UncheckedIOException(failure); }
            }
        }
    }

    CraftingTerminalFixture(String label, String id) {
        this.label = label;
        this.id = id;
    }

    public void prepare(MinecraftServer server, ServerPlayer player, BlockPos pos, String version,
                        Function<String, Item> lookup) {
        player.getInventory().clearContent();
        if (this == WIRED) {
            AePartFixture.mount(server, player, pos, id, lookup);
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                    "setblock " + pos.getX() + " " + pos.getY() + " " + (pos.getZ() + 1) + " ae2:creative_energy_cell");
        } else {
            WirelessTerminalFixture.prepare(server, player, pos, id, label, version, false, false, lookup);
        }
    }

    public boolean ready(Minecraft mc, BlockPos pos, Item item) {
        return this == WIRED ? AePartFixture.ready(mc, pos, item) : mc.player.getMainHandItem().is(item);
    }

    public void open(Minecraft mc, BlockPos pos) {
        if (this == WIRED) AePartFixture.use(mc, pos);
        else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    public int grid(AbstractContainerMenu menu) {
        String type = "appeng.menu.me.items." + (this == WIRED ? "" : "Wireless") + "CraftingTermMenu";
        if (!menu.getClass().getName().equals(type)) throw new IllegalStateException("Unexpected menu " + menu.getClass());
        var cells = menu.slots.stream().filter(slot -> slot.getClass().getName().equals("appeng.menu.slot.CraftingMatrixSlot")).toList();
        if (cells.size() != 9 || cells.get(8).index != cells.get(0).index + 8)
            throw new IllegalStateException("Unexpected crafting matrix " + cells);
        return cells.get(0).index;
    }

    public void seed(AbstractContainerMenu menu) {
        menu.getSlot(grid(menu)).set(new ItemStack(Items.IRON_INGOT, 4));
        menu.broadcastFullState();
    }

    private static boolean legacyMatrix(String version) {
        return version.equals("1.20.1") || version.equals("1.21.1");
    }

    /** CT 18.x and 21.x operate on Slot.container. The vanilla-facing container is empty on
     * AE2's matrix slots even when the actual internal inventory contains items. */
    public boolean original(String version, CraftingTweakFixture action, AbstractContainerMenu menu, Player player) {
        int first = grid(menu);
        if (!legacyMatrix(version)) return action.matches(menu, player, first);
        for (int i = 0; i < 9; i++) {
            if (menu.getSlot(first + i).container.getContainerSize() != 0) return false;
        }
        return CraftingTweakFixture.seeded(menu, player, first);
    }

    public boolean contents(AbstractContainerMenu menu, Player player, int a, int b, int inventory) {
        int first = grid(menu);
        for (int i = 0; i < 9; i++) {
            var stack = menu.getSlot(first + i).getItem();
            int count = i == 0 ? a : i == 1 ? b : 0;
            if (count == 0 ? !stack.isEmpty() : !stack.is(Items.IRON_INGOT) || stack.getCount() != count) return false;
        }
        return player.getInventory().countItem(Items.IRON_INGOT) == inventory && menu.getCarried().isEmpty();
    }
}
