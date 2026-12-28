package org.siu.fixture;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/** Use the same JEI lookup on either side of a real client player replacement. */
public final class LeakCycle {
    private final Minecraft mc = Minecraft.getInstance();
    private final FtbRecipe.Sample sample = new FtbRecipe.Sample(Items.CRAFTING_TABLE);
    private final String version;
    private WeakReference<Player> previous;
    private boolean summary;

    public LeakCycle(String version) { this.version = version; }

    public void schedule(HostedSteps steps, Supplier<Screen> screen, Consumer<Consumer<ServerPlayer>> server,
                         BooleanSupplier done, Runnable open, BooleanSupplier inventory, Runnable hover,
                         BooleanSupplier recipe, Runnable close, BooleanSupplier idle, Consumer<String> capture) {
        steps.add("atl-debug", () -> debug(true), idle, () -> {
            verifyDebug();
            capture.accept("atl-debug");
        }, 12);
        steps.add("atl-hide", () -> debug(false), idle, () -> {}, 7);
        steps.add("atl-seed", () -> server.accept(sample::seed),
                () -> done.getAsBoolean() && sample.retained(mc.player), () -> {}, 8);
        lookup("before", steps, open, inventory, hover, recipe, capture);
        steps.add("atl-death", () -> {
            previous = new WeakReference<>(mc.player);
            server.accept(player -> {
                var integrated = mc.getSingleplayerServer();
                var source = integrated.createCommandSourceStack().withEntity(player).withSuppressedOutput();
                integrated.getCommands().performPrefixedCommand(source, "gamerule keepInventory true");
                integrated.getCommands().performPrefixedCommand(source, "kill @s");
            });
        }, () -> done.getAsBoolean() && HostedInput.respawn(screen.get()) != null, () -> capture.accept("atl-death"), 8);
        steps.add("atl-respawned", () -> HostedInput.revive(screen.get(), version), () -> idle.getAsBoolean()
                && mc.player != null && mc.player != previous.get() && mc.player.isAlive() && sample.retained(mc.player),
                () -> capture.accept("atl-respawned"), 16);
        lookup("after", steps, open, inventory, hover, recipe, capture);
        steps.add("atl-closed", close, () -> idle.getAsBoolean() && sample.retained(mc.player), () -> {}, 8);
        steps.add("atl-restored", () -> server.accept(player -> {
            if (!sample.restore(player)) throw new IllegalStateException("Server lost the original crafting table");
            var integrated = mc.getSingleplayerServer();
            integrated.getCommands().performPrefixedCommand(
                    integrated.createCommandSourceStack().withSuppressedOutput(), "gamerule keepInventory false");
        }), () -> done.getAsBoolean() && !sample.retained(mc.player) && idle.getAsBoolean(), () -> {}, 7);
    }

    private void lookup(String phase, HostedSteps steps, Runnable open, BooleanSupplier inventory,
                        Runnable hover, BooleanSupplier recipe, Consumer<String> capture) {
        steps.add("atl-inventory-" + phase, open, inventory, () -> {}, 8);
        steps.add("atl-hover-" + phase, hover, inventory, () -> {}, 5);
        steps.add("atl-" + phase, JeiTabs.CRAFT::lookup, () -> recipe.getAsBoolean() && sample.retained(mc.player),
                () -> capture.accept("atl-" + phase), 12);
    }

    private void debug(boolean enabled) {
        try {
            var type = Class.forName("dev.uncandango.alltheleaks.config.ATLProperties");
            var settings = type.getMethod("get").invoke(null);
            var field = type.getField("showSummaryOnDebugScreen");
            if (enabled) summary = field.getBoolean(settings);
            field.setBoolean(settings, enabled || summary);
            if (version.equals("1.20.1")) mc.options.getClass().getField("renderDebug").setBoolean(mc.options, enabled);
            else PackOverlays.debug(mc, enabled);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot select ATL debug view", e); }
    }

    private void verifyDebug() {
        try {
            Object overlay;
            if (version.equals("1.20.1")) {
                var field = Gui.class.getDeclaredField("debugScreen");
                field.setAccessible(true);
                overlay = field.get(mc.gui);
            } else overlay = WorkshopFixture.read(mc, "getDebugOverlay");
            var method = DebugScreenOverlay.class.getDeclaredMethod("getGameInformation");
            method.setAccessible(true);
            var lines = (List<?>) method.invoke(overlay);
            String prefix = (String) Class.forName("dev.uncandango.alltheleaks.feature.common.mods.minecraft.MemoryMonitor")
                    .getField("DEBUG_MOD_PREFIX").get(null);
            if (prefix.isEmpty() || lines.stream().noneMatch(line -> line.toString().contains(prefix)))
                throw new IllegalStateException("No AllTheLeaks contribution in the debug view");
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read ATL debug text", e); }
    }
}
