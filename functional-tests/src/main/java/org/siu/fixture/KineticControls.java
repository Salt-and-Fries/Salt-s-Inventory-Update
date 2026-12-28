package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Create's config browser owns the Copycats+ entry. Hypertube mode changes belong to the world. */
public final class KineticControls {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final Supplier<Screen> active;
    private BlockPos target;

    public KineticControls(String version, Supplier<Screen> active) {
        this.version = version;
        this.active = active;
    }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Consumer<Screen> show, Function<String, Item> items, Function<String, Block> blocks,
                         boolean tubes, Consumer<String> capture) {
        var parent = new PauseScreen(true);
        steps.add("kinetic-pause", () -> show.accept(parent), () -> active.get() == parent, () -> {}, 6);
        steps.add("kinetic-mods", () -> show.accept(browser(parent)), () -> displaying("ConfigModListScreen"),
                () -> {
                    key("fill_copycat");
                    if (tubes) key("tube_escape");
                }, 8);
        steps.add("kinetic-query", () -> ((EditBox) field("search")).setValue("copycats"),
                () -> entry().getY() > 0 && entry().getY() < active.get().height,
                () -> capture.accept("kinetic-query"), 12);
        steps.add("kinetic-settings", () -> click(entry()), () -> displaying("BaseConfigScreen")
                && "copycats".equals(field("modID")), () -> capture.accept("kinetic-settings"), 12);
        steps.add("kinetic-common", () -> click((AbstractWidget) field("commonConfigWidget")),
                () -> displaying("SubMenuConfigScreen"), () -> capture.accept("kinetic-common"), 12);
        steps.add("kinetic-up", () -> click((AbstractWidget) field("goBack")),
                () -> displaying("BaseConfigScreen"), () -> {}, 8);
        steps.add("kinetic-back", () -> click((AbstractWidget) field("goBack")),
                () -> displaying("ConfigModListScreen"), () -> {}, 8);
        steps.add("kinetic-return", () -> click((AbstractWidget) field("goBack")),
                () -> active.get() == parent, () -> {}, 8);
        steps.add("kinetic-resume", parent::onClose, () -> active.get() == null, () -> {}, 6);
        if (!tubes) return;

        var entrance = blocks.apply("create_hypertube:hypertube_entrance");
        var wrench = items.apply("create:wrench");
        steps.add("tube-prepare", () -> server.accept(player -> {
            target = player.blockPosition().south(2);
            if (!player.level().getBlockState(target).isAir()) throw new IllegalStateException("Blocked entrance");
            player.level().setBlockAndUpdate(target, entrance.defaultBlockState());
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(wrench));
            player.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(wrench)
                && mc.level.getBlockState(target).is(entrance), () -> {}, 10);
        steps.add("tube-aim", () -> HostedInput.aim(mc, HostedInput.outlineHit(mc, target).getLocation()),
                () -> mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                        && hit.getBlockPos().equals(target), () -> {}, 9);
        for (String mode : List.of("automatic", "manual")) {
            String label = "tube-" + mode;
            steps.add(label, () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, (BlockHitResult) mc.hitResult),
                    () -> message(mode), () -> capture.accept(label), 15);
            steps.add(label + "-server", () -> server.accept(player -> {
                var state = player.level().getBlockState(target);
                var locked = state.getProperties().stream().filter(p -> p.getName().equals("locked"))
                        .findFirst().orElseThrow();
                if (!state.is(entrance) || !state.getValue(locked).equals(mode.equals("manual"))
                        || !player.getMainHandItem().is(wrench) || player.containerMenu != player.inventoryMenu)
                    throw new IllegalStateException("Wrong entrance mode " + state);
                if (mode.equals("manual")) player.level().setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
            }), done, () -> {}, 8);
        }
    }

    private void key(String action) {
        var mapping = java.util.Arrays.stream(mc.options.keyMappings)
                .filter(k -> k.getName().endsWith("." + action)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing control " + action));
        if (mapping.isUnbound() || Component.translatable(mapping.getName()).getString().equals(mapping.getName()))
            throw new IllegalStateException("Missing binding or label " + action);
    }

    private boolean message(String mode) {
        try {
            var overlay = Gui.class.getDeclaredField("overlayMessageString");
            overlay.setAccessible(true);
            return overlay.get(mc.gui) instanceof Component text && text.getString().contains(
                    Component.translatable("block.hypertube.hyper_entrance." + mode + "_lock").getString());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing entrance action bar", failure);
        }
    }

    private static Screen browser(Screen parent) {
        try {
            return (Screen) Class.forName("net.createmod.catnip.config.ui.ConfigModListScreen")
                    .getConstructor(Screen.class).newInstance(parent);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("No Create mod list", failure);
        }
    }

    private AbstractWidget entry() {
        for (var candidate : (List<?>) field("allEntries"))
            if ("copycats".equals(WorkshopFixture.member(candidate, "id")))
                return (AbstractWidget) WorkshopFixture.member(candidate, "button");
        throw new IllegalStateException("No Copycats configuration button");
    }

    private void click(AbstractWidget widget) {
        HostedInput.click(active.get(), version, widget.getX() + widget.getWidth() / 2, widget.getY() + 6);
    }

    private boolean displaying(String name) {
        return active.get() != null && active.get().getClass().getSimpleName().equals(name);
    }

    private Object field(String name) { return WorkshopFixture.member(active.get(), name); }
}
