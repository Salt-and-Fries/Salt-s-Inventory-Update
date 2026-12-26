package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.SessionFragments;
import net.minecraft.network.chat.Component;
import net.blay09.mods.cookingforblockheads.menu.KitchenMenu;
import net.blay09.mods.cookingforblockheads.network.message.*;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class KitchenClient {
    private KitchenClient() {}

    public static void initializeClient() {
        KitchenWindows.installStorage();
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(
                KitchenAppliances.MOD, KitchenSessions::install));
        NativeWindowPolish.installTemplate(KitchenAppliances.MOD, KitchenAppliances.OVEN.menu, KitchenView::new);
        for (String menu : KitchenAppliances.BOOKS)
            NativeWindowPolish.installTemplate(KitchenAppliances.MOD, menu, KitchenView::new);
    }

    abstract static class Template implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        private final SessionFragments stream = new SessionFragments();

        private Component feedback;
        private int repetitions, ticks;

        // Publisher feedback sits on top of the original player inventory at y=114.
        // Move the same stacked translation into the hosted cooking window.
        @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (ticks > 0 && --ticks == 0) feedback = null;
        }

        @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> context) {
            if (feedback == null) return;
            var text = repetitions == 1 ? feedback
                    : Component.translatable("gui.cookingforblockheads.feedback_stacked", feedback, repetitions);
            int width = context.fontWidth(text);
            int middle = context.contentX() + context.contentWidth() / 2;
            int y = context.contentY() + context.contentHeight() - 12;
            int available = context.contentWidth() - 4;
            int x = middle - Math.min(available, width) / 2;
            context.fill(x - 2, y - 2, x + Math.min(available, width) + 2, y + 11, 0xFF000000);
            if (width <= available) context.text(text, x, y, 0xFFFFFFFF, true);
            else context.scaledText(text.getString(), x, y, 0xFFFFFFFF, true, (float) available / width);
        }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            return KitchenWindows.recipeTitle(context.originalTitle());
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof KitchenMenu) return KitchenWindows.recipes(context.nativeView());
            return KitchenWindows.compose(KitchenAppliances.OVEN, context.nativeView());
        }

        @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            stream.clear();
        }

        final void receive(DesktopWindowContext<AbstractContainerMenu, Void> context, String channel, byte[] fragment) {
            var player = context.minecraft().player;
            if (player == null || context.sessionId() != context.model().containerId) return;
            if (OvenPower.CHANNEL.equals(channel)) {
                OvenPower.receive(context.model(), context.sessionId(), fragment);
                return;
            }
            var message = KitchenReplies.decode(player.registryAccess(), context.model(), stream, channel, fragment);
            if (message == null) return;
            if (message instanceof KitchenFeedbackMessage hint) {
                repetitions = feedback != null && feedback.getString().equals(hint.component().getString()) ? repetitions + 1 : 1;
                feedback = hint.component();
                ticks = 40;
                return;
            }
            var previous = player.containerMenu;
            player.containerMenu = context.model();
            try {
                if (message instanceof AvailableCraftablesListMessage list) AvailableCraftablesListMessage.handle(player, list);
                else if (message instanceof SelectionRecipesListMessage recipes) SelectionRecipesListMessage.handle(player, recipes);
                else if (message instanceof ClientboundOvenResultsPacket oven) ClientboundOvenResultsPacket.handle(player, oven);
            } finally {
                player.containerMenu = previous;
            }
        }
    }
}
