package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Check the publisher's button text independently of the stack received from the server. */
public record PipeConnector(String version, Supplier<?> current, Item tool) {
    public static final String ITEM = "pipe_connector:pipe_connector";
    private static final String ROOT = "com.heaser.pipeconnector.";

    private static boolean path(ItemStack stack, boolean star) {
        try {
            var tags = Class.forName(ROOT + "utils.TagUtils");
            var type = (Enum<?>) tags.getMethod("getBridgeType", ItemStack.class).invoke(null, stack.copy());
            return type.name().equals(star ? "A_STAR" : "DEFAULT");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read pipe pathfinder", failure);
        }
    }

    private Screen screen() { return (Screen) current.get(); }

    private Button button() {
        var model = ConfiguredMenu.field(screen(), "bridgeTypeButton");
        return (Button) ConfiguredMenu.field(model, "button");
    }

    private boolean showing(boolean star) {
        var screen = screen();
        if (screen == null || !screen.getClass().getName().equals(ROOT + "client.gui.PipeConnectorGui")) return false;
        var control = button();
        String key = "item.pipe_connector.gui.button." + (star ? "aStar" : "default") + "Pathfinding";
        return control.active && control.visible && screen.children().contains(control)
                && control.getMessage().getString().equals(Component.translatable(key).getString())
                && path(Minecraft.getInstance().player.getMainHandItem(), star);
    }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Consumer<String> capture) {
        Minecraft mc = Minecraft.getInstance();
        steps.add("connector-stock", () -> server.accept(player -> {
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
            player.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(tool), () -> {}, 10);
        for (boolean star : new boolean[]{true, false}) {
            String open = star ? "connector-open" : "connector-reopen";
            String change = star ? "connector-astar" : "connector-restored";
            steps.add(open + "-sneak", () -> {
                HostedInput.aim(mc, mc.player.getEyePosition().add(2, 3, 0));
                mc.options.keyShift.setDown(true);
            }, () -> mc.player.isShiftKeyDown(), () -> {}, 5);
            steps.add(open, () -> {
                try {
                    mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                } finally {
                    mc.options.keyShift.setDown(false);
                }
            }, () -> showing(!star), () -> capture.accept(open), 9);
            steps.add(change, () -> {
                var b = button();
                HostedInput.click(screen(), version, b.getX() + b.getWidth() / 2, b.getY() + b.getHeight() / 2);
            }, () -> showing(star), () -> capture.accept(change), 9);
            steps.add(star ? "connector-close" : "connector-exit",
                    () -> CreativeInput.tap(screen(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version)),
                    () -> screen() == null && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 6);
            steps.add(change + "-server", () -> server.accept(player -> {
                if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                        || !player.getMainHandItem().is(tool) || player.getInventory().countItem(tool) != 1
                        || !path(player.getMainHandItem(), star))
                    throw new IllegalStateException("Unexpected connector state after " + change);
            }), done, () -> {}, 6);
        }
    }
}
