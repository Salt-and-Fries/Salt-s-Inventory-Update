package org.siu.fixture;

import java.nio.file.Path;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Both clients drive the publisher's standalone screen and wait for its real server search. */
public record Compasses(String version, Supplier<Object> active, Consumer<Consumer<ServerPlayer>> server,
                        BooleanSupplier done, BiConsumer<String, String> capture, Steps steps) {
    public interface Steps {
        void add(String label, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
    }

    public void schedule(Runnable openInventory, BooleanSupplier inventoryOpen, Runnable closeInventory,
                         Path output, boolean neoForge, Runnable desktopSteps) {
        new Route(true).run(openInventory, inventoryOpen, closeInventory, output, desktopSteps,
                false, !neoForge && version.equals("1.21.11"));
        new Route(false).run(openInventory, inventoryOpen, closeInventory, output, desktopSteps,
                neoForge && (version.equals("1.21.1") || version.equals("26.1.2")), false);
    }

    // Fabric 2.5.0 publishes its server-side cost map in the response to the first use.
    private static void verifyBiomeCosts() {
        try {
            String pkg = "com.chaosthedude.naturescompass.";
            var config = Class.forName(pkg + "config.NaturesCompassConfig");
            int limit = config.getField("maxNextSearches").getInt(null);
            var saved = switch (limit) {
                case 25 -> Map.of();
                case 3 -> Map.of("minecraft:desert", 2, "minecraft:*caves", 3);
                default -> throw new IllegalStateException("Unexpected next-search limit " + limit);
            };
            var costs = config.getField("perBiomeXpLevels").get(null);
            if (!saved.equals(costs)) throw new IllegalStateException("Biome costs changed " + costs);
            var sync = (Map<?, ?>) Class.forName(pkg + "NaturesCompass")
                    .getField("xpLevelsForAllowedBiomes").get(null);
            for (String biome : new String[]{"minecraft:desert", "minecraft:lush_caves", "minecraft:plains"}) {
                int expected = limit == 25 || biome.endsWith("plains") ? 0 : biome.endsWith("desert") ? 2 : 3;
                var value = sync.entrySet().stream().filter(e -> biome.equals(e.getKey().toString()))
                        .findFirst().orElseThrow().getValue();
                if (!Integer.valueOf(expected).equals(value))
                    throw new IllegalStateException(biome + " received " + value + " XP cost, expected " + expected);
            }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing biome costs", e); }
    }

    private record Location(String id, int x, int z) {}

    // Match the stable status and category glyphs, not coordinates, distance or the moving sky.
    private static void verifyHud(Path output, String prefix) {
        try {
            var root = output.resolve("screenshots");
            var target = javax.imageio.ImageIO.read(root.resolve(prefix + "target.png").toFile());
            var inventory = javax.imageio.ImageIO.read(root.resolve(prefix + "inventory.png").toFile());
            var restored = javax.imageio.ImageIO.read(root.resolve(prefix + "restored.png").toFile());
            var reset = javax.imageio.ImageIO.read(root.resolve(prefix + "reset.png").toFile());
            int shown = 0, covered = 0, returned = 0, cleared = 0;
            for (int y = 0; y < 138; y++) for (int x = 0; x < 200; x++) {
                if (!glyph(target, x, y)) continue;
                shown++;
                if (glyph(inventory, x, y)) covered++;
                if (glyph(restored, x, y)) returned++;
                if (glyph(reset, x, y)) cleared++;
            }
            if (shown < 180 || returned < shown * .95 || covered > shown * .05 || cleared > shown * .05)
                throw new IllegalStateException(prefix + "HUD glyphs " + shown + "/" + covered + "/" + returned + "/" + cleared);
        } catch (java.io.IOException e) { throw new IllegalStateException("Missing compass capture", e); }
    }

    private static boolean glyph(java.awt.image.BufferedImage image, int x, int y) {
        // At scale 2 the shadow sits two physical pixels down and right. The 1.21.1 compositor
        // produces 252/62 rather than 255/63 on both the publisher and desktop captures.
        int ink = image.getRGB(x, y) & 0xffffff;
        int shadow = image.getRGB(x + 2, y + 2) & 0xffffff;
        return ink == 0xfcfcfc && shadow == 0x3e3e3e
                || ink == 0xffffff && (shadow == 0x3f3f3f || shadow == 0x404040);
    }

    private final class Route {
        final Minecraft mc = Minecraft.getInstance();
        final String label, source, publisher, screenType, destination;
        final boolean biome;
        final boolean legacy = CreativeInput.classic(version);
        Location found;
        Object initialSort;
        int initialTop;
        int unfiltered;

        Route(boolean biome) {
            this.biome = biome;
            label = biome ? "compass-biome-" : "compass-structure-";
            String mod = biome ? "naturescompass" : "explorerscompass";
            String name = biome ? "NaturesCompass" : "ExplorersCompass";
            source = mod + ":" + mod;
            String pkg = "com.chaosthedude." + mod;
            publisher = pkg + "." + name;
            screenType = pkg + ".gui." + name + "Screen";
            destination = biome ? "minecraft:plains" : "minecraft:village_plains";
        }

        void run(Runnable openInventory, BooleanSupplier inventoryOpen, Runnable closeInventory,
                 Path output, Runnable desktopSteps, boolean villageActions, boolean verifyCosts) {
            var registry = BuiltInRegistries.ITEM;
            var item = registry.stream().filter(i -> source.equals(registry.getKey(i).toString())).findFirst().orElseThrow();
            steps.add(label + "equip", () -> server.accept(p -> {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                p.inventoryMenu.broadcastChanges();
            }), () -> done.getAsBoolean() && held().is(item), () -> {}, 6);
            frame("open", this::use, this::loaded);
            if (verifyCosts) steps.add(label + "costs", () -> {}, this::loaded, Compasses::verifyBiomeCosts, 3);
            frame("sort", () -> {
                initialSort = field("sortingCategory");
                press("sortByButton");
            }, () -> field("sortingCategory").getClass() != initialSort.getClass());
            frame("scroll", () -> {
                initialTop = rowTop();
                HostedInput.scroll(screen(), version, screen().width / 2.0 + 50, screen().height / 2.0, -3);
            }, () -> rowTop() < initialTop);
            steps.add(label + "cancel", () -> press("cancelButton"),
                    () -> closed() && idle(held()), () -> {}, 6);
            steps.add(label + "fresh", this::use, this::loaded, () -> unfiltered = list().children().size(), 7);
            frame("filter", () -> {
                CreativeInput.clickSearch(screen(), version, editor(), false);
                CreativeInput.type(screen(), "plains", legacy);
            }, () -> editor().getValue().equals("plains") && !list().children().isEmpty()
                    && list().children().size() < unfiltered);
            // The name ordering puts Plains before Sunflower Plains. Check the actual server identifier below.
            frame("select", () -> HostedInput.click(screen(), version, screen().width / 2.0 + 50, rowTop() + 9),
                    () -> list().getSelected() == list().children().get(0) && button(submit()).active);
            frame("target", () -> press(submit()), () -> closed() && located(held()));
            verifyTarget("authority", false);
            frame("inventory", () -> open(openInventory), () -> inventoryOpen.getAsBoolean() && unchanged());
            if (biome && version.startsWith("26.")) desktopSteps.run();
            frame("restored", closeInventory, () -> closed() && unchanged());
            frame("reopen", this::use, () -> loaded() && unchanged() && button("searchForNextButton").visible);
            if (villageActions) villages();
            else steps.add(label + "back", () -> press("cancelButton"), () -> closed() && unchanged(), () -> {}, 5);
            steps.add(label + "crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(),
                    () -> {}, 7);
            steps.add(label + "clear", this::use, () -> closed() && idle(held()),
                    () -> mc.options.keyShift.setDown(false), 6);
            frame("reset", () -> server.accept(p -> {
                if (!idle(p.getMainHandItem())) throw new IllegalStateException(label + "server still tracking");
            }), () -> done.getAsBoolean() && !mc.player.isCrouching() && closed() && idle(held()));
            steps.add(label + "hud", () -> {}, () -> true, () -> verifyHud(output, label), 5);
        }

        void villages() {
            // The disposable single-player world grants commands. Respect the publisher's permission gate.
            frame("next", () -> press("searchForNextButton"), () -> closed() && located(held()) && !unchanged());
            verifyTarget("next-server", false);
            frame("group-ready", this::use, () -> loaded() && unchanged() && button(groupButton()).active);
            frame("group", () -> press(groupButton()), () -> closed() && located(held()) && grouped(held()));
            verifyTarget("group-server", true);
            frame("travel-ready", this::use, () -> loaded() && unchanged() && button("teleportButton").active
                    && button("teleportButton").visible && !atTarget(mc.player));
            frame("travel", () -> press("teleportButton"), () -> closed() && unchanged() && atTarget(mc.player));
            steps.add(label + "travel-server", () -> server.accept(p -> {
                if (!atTarget(p) || !found.equals(readLocation(p.getMainHandItem())))
                    throw new IllegalStateException(label + "server did not travel to " + found);
            }), done, () -> {}, 5);
        }

        String groupButton() { return legacy ? "searchGroupButton" : "searchForGroupButton"; }

        boolean atTarget(net.minecraft.world.entity.player.Player player) {
            return Math.abs(player.getX() - found.x()) < 1 && Math.abs(player.getZ() - found.z()) < 1;
        }

        boolean grouped(ItemStack stack) {
            return Boolean.TRUE.equals(legacy ? property(stack, "getIsGroup") : component(stack, "IS_GROUP"));
        }

        void verifyTarget(String step, boolean group) {
            steps.add(label + step, () -> {
                found = readLocation(held());
                if (!found.id().equals(destination)) throw new IllegalStateException(label + "wrong target " + found);
                server.accept(p -> {
                    var stack = p.getMainHandItem();
                    if (!located(stack) || !found.equals(readLocation(stack)) || !p.inventoryMenu.getCarried().isEmpty()
                            || group && !grouped(stack))
                        throw new IllegalStateException(label + "server location differs from " + found);
                });
            }, done, () -> {}, 5);
        }

        void frame(String suffix, Runnable action, BooleanSupplier ready) {
            steps.add(label + suffix, action, ready, () -> capture.accept(label + suffix, source), 8);
        }

        void open(Runnable action) {
            if (version.startsWith("26.")) ArchitecturyScreens.observe(active, action, true);
            else action.run();
        }

        void use() {
            Runnable action = () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            if (mc.player.isCrouching()) action.run();
            else open(action);
        }
        ItemStack held() { return mc.player.getMainHandItem(); }
        boolean closed() { return active.get() == null && mc.player.containerMenu == mc.player.inventoryMenu; }
        boolean loaded() {
            return active.get() instanceof Screen screen && screen.getClass().getName().equals(screenType)
                    && list() != null && list().children().size() > 10 && editor().getValue().isEmpty();
        }
        boolean unchanged() { return located(held()) && found.equals(readLocation(held())); }
        Screen screen() { return (Screen) active.get(); }
        AbstractSelectionList<?> list() { return (AbstractSelectionList<?>) field("selectionList"); }
        EditBox editor() { return (EditBox) field(legacy ? "searchTextField" : "searchBox"); }
        Button button(String name) { return (Button) field(name); }
        String submit() {
            if (!biome) return "searchButton";
            return version.equals("1.20.1") && hasField("startSearchButton") ? "startSearchButton" : "searchForBiomeButton";
        }

        void press(String name) {
            var button = button(name);
            if (!button.active || !button.visible) throw new IllegalStateException(label + "disabled " + name);
            HostedInput.click(screen(), version, button.getX() + 6, button.getY() + 6);
        }

        int rowTop() {
            try {
                var top = AbstractSelectionList.class.getDeclaredMethod("getRowTop", int.class);
                top.setAccessible(true);
                return (int) top.invoke(list(), 0);
            } catch (ReflectiveOperationException e) { throw new IllegalStateException(label + "rows", e); }
        }

        boolean hasField(String name) {
            try { screen().getClass().getDeclaredField(name); return true; }
            catch (NoSuchFieldException absent) { return false; }
        }

        Object field(String name) {
            try {
                var f = screen().getClass().getDeclaredField(name);
                f.setAccessible(true);
                return f.get(screen());
            } catch (ReflectiveOperationException e) { throw new IllegalStateException(label + name, e); }
        }

        boolean idle(ItemStack stack) {
            if (!owns(stack)) return false;
            Object state = property(stack, "getCompassState", "getState");
            // Explorer's Compass removes the state component on modern releases.
            return state == null || state.toString().equals("INACTIVE");
        }

        boolean owns(ItemStack stack) {
            return stack.getCount() == 1 && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(source);
        }

        boolean located(ItemStack stack) {
            if (!owns(stack)) return false;
            String state = String.valueOf(property(stack, "getCompassState", "getState"));
            if (state.equals("NOT_FOUND")) throw new IllegalStateException(label + "no result for " + destination);
            return state.equals("FOUND");
        }

        Location readLocation(ItemStack stack) {
            if (legacy) {
                String kind = biome ? "Biome" : "Structure";
                return new Location(property(stack, "get" + kind + "Key", "get" + kind + "ID").toString(),
                        (int) property(stack, "getFound" + kind + "X"), (int) property(stack, "getFound" + kind + "Z"));
            }
            return new Location((String) component(stack, biome ? "BIOME_ID" : "STRUCTURE_ID"),
                    (int) component(stack, "FOUND_X"), (int) component(stack, "FOUND_Z"));
        }

        Object component(ItemStack stack, String name) {
            try {
                var key = Class.forName(publisher).getField(name);
                return ItemStack.class.getMethod("get", key.getType()).invoke(stack, key.get(null));
            } catch (ReflectiveOperationException e) { throw new IllegalStateException(label + name, e); }
        }

        Object property(ItemStack stack, String... names) {
            var item = stack.getItem();
            for (var name : names) {
                try { return item.getClass().getMethod(name, ItemStack.class).invoke(item, stack); }
                catch (NoSuchMethodException absent) { /* Publisher renamed the getter across loaders. */ }
                catch (ReflectiveOperationException e) { throw new IllegalStateException(label + name, e); }
            }
            throw new IllegalStateException(label + "unknown publisher getter " + names[0]);
        }
    }
}
