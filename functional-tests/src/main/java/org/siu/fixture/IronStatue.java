package org.siu.fixture;

import static org.siu.fixture.ConfiguredMenu.field;

import java.util.List;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Exercise the publisher's standalone pose screen and real SelectStatuePosePacket. */
public final class IronStatue {
    public static final String ID = "irons_lib:player_statue";
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final Supplier<?> screen;
    private BlockPos pos;
    private Object pose;

    public IronStatue(String version, Supplier<?> screen) {
        this.version = version;
        this.screen = screen;
    }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Consumer<String> capture) {
        steps.add("statue-place", () -> server.accept(this::place), () -> done.getAsBoolean()
                && mc.level.getBlockEntity(pos) != null && field(mc.level.getBlockEntity(pos), "statueData") != null
                && mc.player.getMainHandItem().isEmpty(), () -> {}, 8);
        open(steps, "statue-open", capture);
        steps.add("statue-pose", () -> {
            var owner = view();
            var original = field(field(owner, "statueData"), "pose");
            for (Object entry : (List<?>) field(owner, "poseOptions")) {
                var button = (Button) entry;
                int y = button.getY() - (int) field(owner, "topPos");
                if (!button.visible || !button.active || y < 24 || y + button.getHeight() > 186
                        || field(entry, "pose") == original) continue;
                pose = field(entry, "pose");
                click(button);
                return;
            }
            throw new IllegalStateException("No alternate visible statue pose");
        }, () -> selected(view(), false), () -> capture.accept("statue-pose"), 10);
        steps.add("statue-flip", () -> click((Button) field(view(), "flipPoseButton")),
                () -> selected(view(), true), () -> capture.accept("statue-flip"), 10);
        close(steps, "statue-save");
        steps.add("statue-server", () -> server.accept(p -> {
            if (!selected(p.level().getBlockEntity(pos), true) || p.containerMenu != p.inventoryMenu)
                throw new IllegalStateException("Server did not preserve the pose and mirror state");
        }), done, () -> {}, 6);
        open(steps, "statue-reopen", capture);
        close(steps, "statue-dismiss");
        steps.add("statue-clean", () -> server.accept(p -> {
            p.level().setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
            p.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }), () -> done.getAsBoolean() && mc.level.isEmptyBlock(pos) && mc.level.isEmptyBlock(pos.above()), () -> {}, 6);
    }

    private void place(ServerPlayer p) {
        var blocks = BuiltInRegistries.BLOCK;
        var block = blocks.stream().filter(b -> ID.equals(blocks.getKey(b).toString())).findFirst().orElseThrow();
        var y = (IntegerProperty) block.getStateDefinition().getProperty("y_offset");
        // The transmog table remains on the eastern station after the menu closes.
        pos = p.blockPosition().south(2);
        var level = p.level();
        if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())) throw new IllegalStateException("Occupied statue");
        var bottom = block.defaultBlockState().setValue(y, 0);
        level.setBlockAndUpdate(pos, bottom);
        level.setBlockAndUpdate(pos.above(), bottom.setValue(y, 1));
        // Seed an existing statue of the test player. This does not change any permission.
        var statue = level.getBlockEntity(pos);
        try {
            statue.getClass().getMethod("setPlayerUuid", java.util.UUID.class).invoke(statue, p.getUUID());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot seed statue", failure);
        }
        level.sendBlockUpdated(pos, bottom, bottom, 3);
    }

    private void open(HostedSteps steps, String label, Consumer<String> capture) {
        steps.add(label + "-sneak", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), () -> {}, 6);
        steps.add(label, () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos)),
                () -> screen.get() instanceof Screen owner && owner.getClass().getName()
                        .equals("io.redspace.ironslib.statue.block.statue_block.StatuePoseScreen")
                        && mc.player.containerMenu == mc.player.inventoryMenu
                        && (pose == null ? !((List<?>) field(owner, "poseOptions")).isEmpty() : selected(owner, true)),
                () -> {
                    mc.options.keyShift.setDown(false);
                    capture.accept(label);
                }, 12);
    }

    private void close(HostedSteps steps, String label) {
        steps.add(label, () -> CreativeInput.tap(view(), com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE,
                        CreativeInput.classic(version)),
                () -> screen.get() == null && !mc.player.isCrouching() && mc.player.containerMenu == mc.player.inventoryMenu,
                () -> {}, 7);
    }

    private Screen view() { return (Screen) screen.get(); }

    private void click(Button button) {
        HostedInput.click(view(), version, button.getX() + button.getWidth() / 2., button.getY() + button.getHeight() / 2.);
    }

    private boolean selected(Object owner, boolean flipped) {
        var data = field(owner, "statueData");
        return data != null && pose != null && field(data, "pose") == pose && (boolean) field(data, "flipped") == flipped;
    }
}
