package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A publisher-provided book and its recipe lookup with the packs' unmodified Patchouli settings. */
public final class PatchouliFixture {
    public record Guide(String prefix, String item, String book, String sample, String entry) {
        public void seed(ServerPlayer player, String version, Item guide, Item ingredient) {
            var inventory = player.getInventory();
            inventory.clearContent();
            String[] id = book.split(":", 2);
            var stack = item.equals("patchouli:guide_book") ? stack(version, id[0], id[1]) : new ItemStack(guide);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            inventory.setItem(9, new ItemStack(ingredient));
            player.inventoryMenu.broadcastFullState();
        }

        public boolean opened(Object page, boolean lookup) {
            return PatchouliFixture.opened(page, book, lookup ? entry : null);
        }
    }

    public static final Guide LASER = new Guide("laser-guide", "patchouli:guide_book", "laserio:laseriobook",
            "laserio:laser_node", "laserio:laser_node");
    public static final Guide TREES = new Guide("trees-guide", "patchouli:guide_book", "productivetrees:guide",
            "productivelib:upgrade_pollen_sieve", "productivetrees:stuff/pollen_sieve");
    public static final Guide CROPS = new Guide("crop-guide", "croptopia:guide", "croptopia:guide",
            "croptopia:almond_brittle", "croptopia:desserts/almond_brittle");
    public static final String BUTTON = "vazkii.patchouli.client.gui.GuiButtonInventoryBook";
    public static final String LANDING = "vazkii.patchouli.client.book.gui.GuiBookLanding";
    public static final String ENTRY = "vazkii.patchouli.client.book.gui.GuiBookEntry";

    private PatchouliFixture() {}

    static ItemStack stack(String version, String namespace, String path) {
        try {
            var key = Class.forName(version.startsWith("26.") ? "net.minecraft.resources.Identifier"
                    : "net.minecraft.resources.ResourceLocation");
            var id = version.equals("1.20.1") ? key.getConstructor(String.class, String.class).newInstance(namespace, path)
                    : key.getMethod("fromNamespaceAndPath", String.class, String.class).invoke(null, namespace, path);
            var api = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            return (ItemStack) Class.forName(api.getName() + "$IPatchouliAPI").getMethod("getBookStack", key)
                    .invoke(api.getMethod("get").invoke(null), id);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare " + namespace + ":" + path, error);
        }
    }

    public static boolean ready(Player player, Item guide, Item node) {
        var sample = player.getInventory().getItem(9);
        return player.getMainHandItem().is(guide) && player.getMainHandItem().getCount() == 1
                && sample.is(node) && sample.getCount() == 1 && player.inventoryMenu.getCarried().isEmpty()
                && player.containerMenu == player.inventoryMenu;
    }

    static boolean opened(Object page, String id, String target) {
        if (page == null || !page.getClass().getName().equals(target != null ? ENTRY : LANDING)) return false;
        try {
            var book = page.getClass().getField("book").get(page);
            if (!id.equals(book.getClass().getField("id").get(book).toString())) return false;
            if (target == null) return true;
            var field = page.getClass().getDeclaredField("entry");
            field.setAccessible(true);
            var entry = field.get(page);
            return target.equals(entry.getClass().getMethod("getId").invoke(entry).toString());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the current Patchouli entry", failure);
        }
    }

    public static void noReader(HostedSteps steps, java.util.function.Supplier<Minecraft> client, String version, Item guide, Item food,
                                BooleanSupplier world, BiConsumer<String, Runnable> tooltip, boolean desktop) {
        // The native route is scheduled before connecting. Resolve the player at step execution.
        class Inventory {
            CompletableFuture<Boolean> pending;

            void inspect(boolean seed) {
                var mc = client.get();
                var server = mc.getSingleplayerServer();
                var id = mc.player.getUUID();
                pending = CompletableFuture.supplyAsync(() -> {
                    var player = server.getPlayerList().getPlayer(id);
                    if (seed) CROPS.seed(player, version, guide, food);
                    return ready(player, guide, food);
                }, server);
            }

            boolean synced() {
                return pending.isDone() && pending.join() && ready(client.get().player, guide, food);
            }
        }
        var state = new Inventory();
        steps.add("crop-reader-seed", () -> state.inspect(true), state::synced, () -> {}, 8);
        steps.add("crop-reader-use", () -> client.get().gameMode.useItem(client.get().player, InteractionHand.MAIN_HAND),
                () -> world.getAsBoolean() && ready(client.get().player, guide, food), () -> {}, 12);
        tooltip.accept("crop-reader", () -> {
            var mc = client.get();
            String hint = "Guide unavailable without Patchouli";
            var lines = Screen.getTooltipFromItem(mc, mc.player.getMainHandItem());
            if (lines.stream().filter(line -> hint.equals(line.getString())).count() != (desktop ? 1 : 0)
                    || Screen.getTooltipFromItem(mc, mc.player.getInventory().getItem(9)).stream()
                    .anyMatch(line -> hint.equals(line.getString())))
                throw new IllegalStateException("Wrong Croptopia tooltip " + lines);
        });
        steps.add("crop-reader-server", () -> state.inspect(false), state::synced, () -> {}, 6);
    }

    public static void control(boolean down) {
        try {
            HostedInput.hold(InputConstants.KEY_LCONTROL, down);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change hosted Control state", failure);
        }
    }
}
