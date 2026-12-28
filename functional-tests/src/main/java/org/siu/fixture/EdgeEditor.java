package org.siu.fixture;

import static org.siu.fixture.ConfiguredMenu.field;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** The publisher added an empty-hand crouch interaction in 1.21.1. Each switch sends its own update. */
public final class EdgeEditor {
    private static final String ID = "simplylight:edge_light";
    private static final String[] SIDES = {"north", "east", "south", "west"};
    private final Minecraft mc = Minecraft.getInstance();
    private final Supplier<?> screen;
    private BlockPos pos;
    private ItemStack held;

    public EdgeEditor(Supplier<?> screen) {
        this.screen = screen;
    }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Consumer<String> capture) {
        steps.add("edge-place", () -> server.accept(p -> {
            held = p.getMainHandItem();
            if (!ID.equals(BuiltInRegistries.ITEM.getKey(held.getItem()).toString()))
                throw new IllegalStateException("Edge light not in the first hotbar slot");
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            pos = p.blockPosition().south(2);
            var blocks = BuiltInRegistries.BLOCK;
            var block = blocks.stream().filter(b -> ID.equals(blocks.getKey(b).toString())).findFirst().orElseThrow();
            var state = block.defaultBlockState();
            for (var side : SIDES) {
                var prop = (BooleanProperty) block.getStateDefinition().getProperty(side);
                state = state.setValue(prop, side.equals("north"));
            }
            p.level().setBlockAndUpdate(pos, state);
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().isEmpty() && mask(mc.level) == 1, () -> {}, 8);
        open(steps, "edge-open", 1, capture);
        toggle(steps, "edge-change", 3, capture);
        steps.add("edge-done", () -> click((Button) view().children().stream()
                .filter(w -> w.getClass() == Button.class).findFirst().orElseThrow()), this::closed, () -> {}, 8);
        steps.add("edge-server", () -> server.accept(p -> verify(p, 3)), done, () -> {}, 6);
        open(steps, "edge-reopen", 3, capture);
        toggle(steps, "edge-restore", 1, capture);
        steps.add("edge-dismiss", () -> CreativeInput.tap(view(), InputConstants.KEY_ESCAPE, true), this::closed, () -> {}, 7);
        steps.add("edge-clean", () -> server.accept(p -> {
            verify(p, 1);
            p.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            p.setItemInHand(InteractionHand.MAIN_HAND, held);
        }), () -> done.getAsBoolean() && mc.level.isEmptyBlock(pos)
                && ItemStack.matches(held, mc.player.getMainHandItem()), () -> {}, 7);
    }

    private void open(HostedSteps steps, String label, int expected, Consumer<String> capture) {
        steps.add(label + "-sneak", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), () -> {}, 6);
        steps.add(label, () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.outlineHit(mc, pos)),
                () -> screen.get() instanceof Screen owner && owner.getClass().getName().equals("com.flanks255.simplylight.gui.EdgeEditorGUI")
                        && mc.player.containerMenu == mc.player.inventoryMenu && pos.equals(field(owner, "target"))
                        && (byte) field(owner, "state") == expected, () -> {
                    mc.options.keyShift.setDown(false);
                    capture.accept(label);
                }, 10);
    }

    private void toggle(HostedSteps steps, String label, int expected, Consumer<String> capture) {
        steps.add(label, () -> click((Button) field(view(), "east")),
                () -> (byte) field(view(), "state") == expected && mask(mc.level) == expected,
                () -> capture.accept(label), 9);
    }

    private void click(Button button) {
        HostedInput.click(view(), "1.21.1", button.getX() + button.getWidth() / 2., button.getY() + button.getHeight() / 2.);
    }

    private Screen view() { return (Screen) screen.get(); }

    private boolean closed() {
        return screen.get() == null && !mc.player.isCrouching() && mc.player.containerMenu == mc.player.inventoryMenu;
    }

    private void verify(ServerPlayer player, int expected) {
        if (mask(player.level()) != expected || player.containerMenu != player.inventoryMenu
                || !player.inventoryMenu.getCarried().isEmpty() || !player.getMainHandItem().isEmpty())
            throw new IllegalStateException("Server edge light or inventory state changed unexpectedly");
    }

    private int mask(Level level) {
        var state = level.getBlockState(pos);
        if (!ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) return -1;
        int value = 0;
        for (int i = 0; i < SIDES.length; i++) {
            var prop = (BooleanProperty) state.getBlock().getStateDefinition().getProperty(SIDES[i]);
            if (state.getValue(prop)) value |= 1 << i;
        }
        return value;
    }
}
