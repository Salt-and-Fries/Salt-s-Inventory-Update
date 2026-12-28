package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Same real HUD, controls, command and screen transitions on the stock and SIU clients. */
public record JadeProbe(String version, Supplier<Object> screen, Consumer<Consumer<ServerPlayer>> server,
                        BooleanSupplier done, Consumer<String> capture, Consumer<String> verify, Steps steps) {
    public interface Steps {
        void add(String label, Runnable start, BooleanSupplier ready, Runnable check, int ticks);
    }

    private boolean modern() {
        return !version.equals("1.20.1") && !version.equals("1.21.1");
    }

    public void schedule(boolean withBat, Runnable openInventory, Runnable closeInventory, java.nio.file.Path output) {
        var mc = Minecraft.getInstance();
        class Target {
            BlockPos pos;

            void place(ServerPlayer player) {
                pos = player.blockPosition().above().south(2);
                var level = player.level();
                if (!level.getBlockState(pos).isAir()) throw new IllegalStateException("Occupied Jade target");
                level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
                var chest = (Container) level.getBlockEntity(pos);
                chest.setItem(0, new ItemStack(Items.DIAMOND, 17));
                chest.setItem(1, new ItemStack(Items.GOLD_INGOT, 3));
                chest.setChanged();
            }

            boolean ready() {
                return mc.level.getBlockState(pos).is(Blocks.CHEST);
            }

            boolean aimed() {
                return screen.get() == null && mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(pos);
            }

            void finish(ServerPlayer player) {
                var level = player.level();
                var chest = (Container) level.getBlockEntity(pos);
                if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                        || !chest.getItem(0).is(Items.DIAMOND) || chest.getItem(0).getCount() != 17
                        || !chest.getItem(1).is(Items.GOLD_INGOT) || chest.getItem(1).getCount() != 3)
                    throw new IllegalStateException("Inspecting the chest changed its contents or the player menu");
                chest.clearContent();
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
        var target = new Target();
        steps.add("jade-place", () -> server.accept(target::place), () -> done.getAsBoolean() && target.ready(), () -> {}, 4);
        steps.add("jade-chest", () -> HostedInput.aim(mc, Vec3.atCenterOf(target.pos)),
                () -> target.aimed() && JadeOverlay.shown(), () -> capture.accept("jade-chest"), 22);
        steps.add("jade-off", () -> press("showOverlay"),
                () -> target.aimed() && !JadeOverlay.shown(), () -> capture.accept("jade-off"), 8);
        steps.add("jade-on", () -> press("showOverlay"),
                () -> target.aimed() && JadeOverlay.shown(), () -> capture.accept("jade-on"), 15);
        steps.add("jade-expanded", () -> mc.options.keyShift.setDown(true),
                () -> target.aimed() && mc.player.isShiftKeyDown() && JadeOverlay.shown(),
                () -> capture.accept("jade-expanded"), 22);
        steps.add("jade-release", () -> mc.options.keyShift.setDown(false),
                () -> !mc.player.isShiftKeyDown() && target.aimed() && JadeOverlay.shown(), () -> {}, 8);
        if (modern()) {
            var pin = new PackChat(version, "jade-pin", "jade", "/jadec pin", (net.minecraft.network.chat.Component) null);
            steps.add("jade-chat", () -> PackChat.open(mc), () -> pin.ready(screen.get(), false), () -> {}, 5);
            steps.add("jade-command", () -> pin.type(screen.get()), () -> pin.ready(screen.get(), true), () -> {}, 5);
            steps.add("jade-pin", () -> pin.submit(mc, screen.get()), () -> showing("PinScreen") && pinned()
                    && JadeOverlay.shown(), () -> capture.accept("jade-pin"), 12);
            steps.add("jade-unpin", this::escape, () -> target.aimed() && !pinned() && JadeOverlay.shown(),
                    () -> verify.accept("jade-unpin"), 8);
        }
        steps.add("jade-config", () -> press("openConfig"), () -> showing("HomeConfigScreen"),
                () -> capture.accept("jade-config"), 15);
        steps.add("jade-back", this::escape, () -> target.aimed() && JadeOverlay.shown(),
                () -> verify.accept("jade-back"), 12);
        if (withBat && (version.equals("1.21.1") || version.equals("26.1.2"))) {
            class Display {
                boolean hidden;
                boolean vanilla;

                void open() {
                    hidden = JadeOverlay.hideFromScreens(null);
                    openInventory.run();
                }

                boolean displayed(boolean visible) {
                    return screen.get() instanceof Screen current && JadeOverlay.visibleWith(current, modern()) == visible
                            && (!visible || JadeOverlay.shown() && JadeOverlay.icon(modern()).is(Blocks.CHEST.asItem()));
                }
            }
            var display = new Display();
            steps.add("jade-inventory", display::open, () -> display.displayed(!display.hidden),
                    () -> {
                        display.vanilla = screen.get() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen;
                        capture.accept("jade-inventory");
                    }, 12);
            steps.add("jade-inventory-switched", () -> JadeOverlay.hideFromScreens(!display.hidden),
                    () -> display.displayed(display.hidden), () -> {
                        try { capture.accept("jade-inventory-switched"); }
                        finally { JadeOverlay.hideFromScreens(display.hidden); }
                    }, 12);
            steps.add("jade-inventory-return", closeInventory,
                    () -> target.aimed() && JadeOverlay.shown() && JadeOverlay.icon(modern()).is(Blocks.CHEST.asItem()),
                    () -> {
                        JadeOverlay.verifyInventory(output, display.hidden, display.vanilla);
                        verify.accept("jade-inventory-return");
                    }, 12);
        }
        steps.add("jade-server", () -> server.accept(target::finish), done, () -> verify.accept("jade-server"), 4);
        steps.add("jade-clear", () -> {}, () -> screen.get() == null && mc.level.getBlockState(target.pos).isAir()
                && !JadeOverlay.shown(), () -> capture.accept("jade-clear"), 6);
    }

    /** Same pad, hit and viewing distance. Only a naturally generated pad has a red no-drop line. */
    public void teleportPad(java.nio.file.Path output) {
        var mc = Minecraft.getInstance();
        class Target {
            BlockPos pos;
            net.minecraft.world.level.block.state.BlockState state;
            net.minecraft.world.level.block.state.properties.BooleanProperty spawned;

            void place(ServerPlayer player) {
                var blocks = net.minecraft.core.registries.BuiltInRegistries.BLOCK;
                var pad = blocks.stream().filter(block -> "allthemodium:teleport_pad".equals(blocks.getKey(block).toString()))
                        .findFirst().orElseThrow();
                pos = player.blockPosition().south(2);
                if (!player.level().getBlockState(pos).isAir()) throw new IllegalStateException("Occupied pad target");
                spawned = (net.minecraft.world.level.block.state.properties.BooleanProperty)
                        pad.getStateDefinition().getProperty("spawned");
                state = pad.defaultBlockState().setValue(spawned, false);
                player.level().setBlockAndUpdate(pos, state);
            }

            void generate(ServerPlayer player) {
                state = state.setValue(spawned, true);
                player.level().setBlockAndUpdate(pos, state);
            }

            boolean ready() {
                return done.getAsBoolean() && mc.level.getBlockState(pos) == state;
            }

            boolean visible() {
                return ready() && screen.get() == null && mc.hitResult instanceof BlockHitResult hit
                        && hit.getBlockPos().equals(pos) && JadeOverlay.shown()
                        && JadeOverlay.icon(modern()).is(state.getBlock().asItem());
            }
        }
        var target = new Target();
        steps.add("pad-place", () -> server.accept(target::place), target::ready, () -> {}, 6);
        steps.add("pad-crafted", () -> HostedInput.aim(mc, Vec3.atBottomCenterOf(target.pos).add(0, .08, 0)),
                target::visible, () -> capture.accept("pad-crafted"), 20);
        steps.add("pad-generated", () -> server.accept(target::generate), target::visible,
                () -> capture.accept("pad-generated"), 20);
        steps.add("pad-clean", () -> server.accept(player -> {
            if (player.level().getBlockState(target.pos) != target.state)
                throw new IllegalStateException("Inspecting the teleport pad changed its state");
            player.level().setBlockAndUpdate(target.pos, Blocks.AIR.defaultBlockState());
        }), () -> done.getAsBoolean() && mc.level.getBlockState(target.pos).isAir(), () -> {
            JadeOverlay.verifyPad(output);
            verify.accept("pad-clean");
        }, 8);
    }

    /** Gold is both a crafted output and an ingredient for unpacking. Use an ordinary
     * block so this test cannot silently query a cached quest barrier instead. */
    public void recipes() {
        var mc = Minecraft.getInstance();
        class Target {
            BlockPos pos;

            void place(ServerPlayer player) {
                pos = player.blockPosition().above().south(2);
                if (!player.level().getBlockState(pos).isAir()) throw new IllegalStateException("Occupied recipe target");
                player.level().setBlockAndUpdate(pos, Blocks.GOLD_BLOCK.defaultBlockState());
            }

            boolean aimed() {
                return screen.get() == null && mc.level.getBlockState(pos).is(Blocks.GOLD_BLOCK)
                        && mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(pos)
                        && JadeOverlay.shown() && JadeOverlay.icon(modern()).is(Blocks.GOLD_BLOCK.asItem());
            }

            void clear(ServerPlayer player) {
                if (!player.level().getBlockState(pos).is(Blocks.GOLD_BLOCK) || player.containerMenu != player.inventoryMenu
                        || !player.inventoryMenu.getCarried().isEmpty()) throw new IllegalStateException("Jade lookup changed world state");
                player.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
        var target = new Target();
        steps.add("jade-lookup-block", () -> server.accept(target::place), done, () -> {}, 4);
        steps.add("jade-lookup-aim", () -> HostedInput.aim(mc, Vec3.atCenterOf(target.pos)), target::aimed, () -> {}, 12);
        for (boolean uses : new boolean[] {false, true}) {
            String label = uses ? "jade-uses" : "jade-recipes";
            steps.add(label, () -> press(uses ? "showUses" : "showRecipes"),
                    () -> JeiLookup.focused(screen.get(), Blocks.GOLD_BLOCK.asItem(), uses),
                    () -> capture.accept(label), 12);
            steps.add(label + "-return", this::escape, target::aimed, () -> verify.accept(label + "-return"), 8);
        }
        steps.add("jade-lookup-server", () -> server.accept(target::clear),
                () -> done.getAsBoolean() && mc.level.getBlockState(target.pos).isAir() && !JadeOverlay.shown(),
                () -> verify.accept("jade-lookup-server"), 6);
    }

    private void press(String binding) {
        try {
            var client = Class.forName("snownee.jade.JadeClient");
            var mapping = (KeyMapping) (modern()
                    ? Class.forName("snownee.jade.api.JadeKeys").getMethod(binding).invoke(null)
                    : client.getField(binding).get(null));
            // Keep the normal keypad bindings, including the key shown in Jade's hint.
            // The physical event reaches the loader's own recipe dispatch or config handler.
            HostedInput.press(mapping);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot press Jade " + binding, failure);
        }
    }

    private boolean showing(String name) {
        var active = screen.get();
        return active != null && active.getClass().getName().equals("snownee.jade.gui." + name);
    }

    private static boolean pinned() {
        try {
            return (boolean) Class.forName("snownee.jade.api.ui.JadeUI").getMethod("isPinned").invoke(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Jade tooltip pin", failure);
        }
    }

    private void escape() {
        CreativeInput.tap((Screen) screen.get(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }
}
