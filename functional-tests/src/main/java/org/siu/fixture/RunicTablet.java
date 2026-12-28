package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Follow the publisher's six-column index and two-way page navigation at the live GUI scale. */
public record RunicTablet(String version, Supplier<?> current) {
    public static final String ITEM = "rootsclassic:runic_tablet";
    private static final String ROOT = "elucent.rootsclassic.client.screen.";

    public static void give(ServerPlayer player, Item item) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean intact(ServerPlayer player, Item item) {
        return player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty()
                && player.getMainHandItem().is(item) && player.getInventory().countItem(item) == 1;
    }

    private Screen screen() { return (Screen) current.get(); }

    private boolean at(boolean page, int index) {
        var view = screen();
        return view != null && view.getClass().getName().equals(ROOT + (page ? "TabletPageScreen" : "TabletScreen"))
                && (int) ConfiguredMenu.field(view, page ? "currentPage" : "currentGroup") == index;
    }

    private void open() {
        var mc = Minecraft.getInstance();
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    private void back() {
        CreativeInput.tap(screen(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    private void click(double x, double y) { HostedInput.click(screen(), version, x, y); }

    public void schedule(HostedSteps steps, Consumer<String> capture) {
        steps.add("roots-index", this::open, () -> at(false, 0), () -> capture.accept("roots-index"), 10);
        steps.add("roots-group", () -> click(screen().width - 48, screen().height - 40),
                () -> at(false, 1), () -> capture.accept("roots-group"), 8);
        steps.add("roots-return", () -> click(48, screen().height - 40), () -> at(false, 0), () -> {}, 6);
        // Magical Materials is the second entry of Natural Arts, with five pages.
        steps.add("roots-materials", () -> click(screen().width / 2.0 - 48, 44),
                () -> at(true, 0), () -> capture.accept("roots-materials"), 9);
        steps.add("roots-next", () -> click(screen().width / 2.0 + 64, screen().height / 2.0 + 104),
                () -> at(true, 1), () -> capture.accept("roots-next"), 8);
        steps.add("roots-previous", () -> click(screen().width / 2.0 - 64, screen().height / 2.0 + 104),
                () -> at(true, 0), () -> capture.accept("roots-previous"), 8);
        steps.add("roots-back", this::back, () -> at(false, 0), () -> capture.accept("roots-back"), 7);
        steps.add("roots-dismiss", this::back, () -> screen() == null, () -> {}, 6);
        steps.add("roots-reopen", this::open, () -> at(false, 0), () -> capture.accept("roots-reopen"), 7);
        steps.add("roots-closed", this::back, () -> screen() == null, () -> {}, 6);
    }
}
