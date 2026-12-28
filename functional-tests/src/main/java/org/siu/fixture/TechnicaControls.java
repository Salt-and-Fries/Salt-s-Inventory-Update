package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** The motor and the two cooldown editors send their value on removal. Verify it after a second block use. */
public final class TechnicaControls {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final boolean classic;
    private final Supplier<Screen> current;
    private final List<CatalogProbe> samples;
    private final String motor;
    private BlockPos target;
    private int before, changed;

    public TechnicaControls(String version, Supplier<Screen> current) {
        this.version = version;
        classic = version.equals("1.20.1");
        this.current = current;
        motor = "ars_technica:source_" + (classic ? "engine" : "motor");
        samples = List.of(new CatalogProbe("technica-wheel", "ars_creo", "ars_creo:general",
                        "ars_creo:starbuncle_wheel", "starbuncle wheel", false),
                new CatalogProbe("technica-motor", "ars_technica", "ars_technica:general", motor, "source motor", false));
    }

    public List<CatalogProbe> items() { return samples; }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Function<String, Block> blocks, Runnable open, BooleanSupplier ready, IntConsumer hover,
                         Runnable close, Consumer<String> capture) {
        steps.add("technica-inventory", open, ready, () -> {}, 8);
        for (int index = 0; index < samples.size(); index++) {
            int slot = index;
            var sample = samples.get(slot);
            String label = sample.label + "-tip";
            steps.add(label, () -> hover.accept(slot), () -> ready.getAsBoolean() &&
                    sample.matches(mc.player.inventoryMenu.getSlot(36 + slot).getItem()), () -> capture.accept(label), 10);
        }
        steps.add("technica-closed", close, () -> current.get() == null, () -> {}, 8);
        steps.add("technica-prepare", () -> server.accept(player -> {
            target = player.blockPosition().south(2);
            var menu = player.inventoryMenu;
            if (!samples.get(0).matches(player.getMainHandItem()) || menu.getSlot(38).hasItem()
                    || !player.level().getBlockState(target).isAir()) throw new IllegalStateException("Unexpected motor site");
            menu.getSlot(38).set(player.getMainHandItem());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            menu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().isEmpty(), () -> {}, 6);
        editor(steps, server, done, blocks, "ratio", motor, classic ? "SourceEngineScreen" : "SourceMotorScreen", capture);
        editor(steps, server, done, blocks, "relay", "ars_technica:precise_relay", "RelayTileScreen", capture);
        editor(steps, server, done, blocks, "rune", "ars_nouveau:rune", "RuneTileScreen", capture);
        steps.add("technica-server", () -> server.accept(player -> {
            var menu = player.inventoryMenu;
            if (player.containerMenu != menu || !menu.getCarried().isEmpty() || !samples.get(0).matches(menu.getSlot(38).getItem())
                    || !samples.get(1).matches(menu.getSlot(37).getItem())) throw new IllegalStateException("Lost inventory samples");
            player.level().setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
        }), () -> done.getAsBoolean() && mc.level.getBlockState(target).isAir(), () -> {}, 6);
    }

    private void editor(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                        Function<String, Block> blocks, String key, String id, String type, Consumer<String> capture) {
        String label = "technica-" + key;
        steps.add(label + "-setup", () -> server.accept(player -> {
            var level = player.level();
            level.setBlockAndUpdate(target, blocks.apply(id).defaultBlockState());
            if (key.equals("relay")) {
                // The newer recipe returns a Create wrench with a component, the older one returns a separate item.
                var host = level.getServer();
                host.getCommands().performPrefixedCommand(host.createCommandSourceStack().withSuppressedOutput(),
                        "item replace entity @p weapon.mainhand with " + (classic ? "ars_technica:runic_spanner"
                                : "create:wrench[ars_technica:runic_wrench=true]"));
                if (player.getMainHandItem().isEmpty()) throw new IllegalStateException("No runic wrench");
            }
        }), () -> done.getAsBoolean() && mc.level.getBlockState(target).is(blocks.apply(id))
                && mc.level.getBlockEntity(target) != null && mc.player.getMainHandItem().isEmpty() == key.equals("ratio"),
                () -> {}, 9);
        aim(steps, label);
        steps.add(label + "-open", this::use, () -> visible(type), () -> {
            before = value();
            capture.accept(label + "-open");
        }, 12);
        steps.add(label + "-point", () -> {
            var slider = widget("RenderableScrollInput");
            HostedInput.moveWindow(mc, version, slider.getX() + 8, slider.getY() + 4);
        }, () -> visible(type), () -> {}, 6);
        steps.add(label + "-adjusted", () -> {
            var slider = widget("RenderableScrollInput");
            int x = slider.getX() + 8, y = slider.getY() + 4;
            HostedInput.scroll(current.get(), version, x, y, 1);
            if (value() == before) HostedInput.scroll(current.get(), version, x, y, -1);
        }, () -> visible(type) && value() != before, () -> {
            changed = value();
            capture.accept(label + "-adjusted");
        }, 10);
        steps.add(label + "-confirm", () -> {
            var button = widget("IconButton");
            HostedInput.click(current.get(), version, button.getX() + 7, button.getY() + 7);
        }, () -> current.get() == null, () -> {}, 10);
        steps.add(label + "-saved", () -> server.accept(player -> {
            Object tile = player.level().getBlockEntity(target);
            int observed = switch (key) {
                case "ratio" -> (int) WorkshopFixture.member(tile, "generatedStressUnitsRatio");
                case "relay" -> (int) WorkshopFixture.read(tile, "getCooldownTicks");
                case "rune" -> (int) WorkshopFixture.read(tile, "getTicksUntilChargeCount");
                default -> throw new IllegalArgumentException(key);
            };
            if (observed != changed) throw new IllegalStateException(label + " expected " + changed + " got " + observed);
        }), done, () -> {}, 6);
        aim(steps, label + "-return");
        steps.add(label + "-reopened", this::use, () -> visible(type) && value() == changed,
                () -> capture.accept(label + "-reopened"), 11);
        steps.add(label + "-done", () -> current.get().onClose(), () -> current.get() == null
                && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 8);
    }

    private void aim(HostedSteps steps, String label) {
        steps.add(label + "-aim", () -> HostedInput.aim(mc, HostedInput.outlineHit(mc, target).getLocation()),
                () -> mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                        && hit.getBlockPos().equals(target), () -> {}, 7);
    }

    private void use() {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, (BlockHitResult) mc.hitResult);
    }

    private boolean visible(String type) {
        return current.get() != null && current.get().getClass().getSimpleName().equals(type);
    }

    private int value() { return (int) WorkshopFixture.read(widget("RenderableScrollInput"), "getState"); }

    private AbstractWidget widget(String type) {
        return BuildingSettings.widgets(current.get()).stream().filter(w -> w.getClass().getSimpleName().equals(type))
                .findFirst().orElseThrow(() -> new IllegalStateException("No " + type + " on " + current.get()));
    }
}
