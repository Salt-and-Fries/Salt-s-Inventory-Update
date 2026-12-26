package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import net.blay09.mods.cookingforblockheads.client.gui.screen.RecipeBookScreen;
import net.blay09.mods.cookingforblockheads.menu.RecipeBookMenu;
import net.blay09.mods.cookingforblockheads.network.message.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class KitchenView implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    // Backspace belongs to the screen. It edits a focused search field or follows recipe history.
    @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, KeyEvent event) {
        return event.key() == InputConstants.KEY_BACKSPACE && context.model() instanceof RecipeBookMenu
                && context instanceof DesktopNativeContext<?, ?> owner
                && owner.runNativeAction(screen -> screen.keyPressed(event.key(), event.scancode(), event.modifiers()));
    }

    private final SessionFragments stream = new SessionFragments();

    public static void initializeClient() {
        KitchenWindows.installStorage();
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(
                KitchenAppliances.MOD, KitchenSessions::install));
        NativeWindowPolish.installTemplate(KitchenAppliances.MOD, KitchenAppliances.OVEN.menu, KitchenView::new);
        for (String menu : KitchenAppliances.BOOKS)
            NativeWindowPolish.installTemplate(KitchenAppliances.MOD, menu, KitchenView::new);
    }

    public static boolean send(Object message) {
        if (message instanceof RequestRecipesMessage select)
            return DesktopClientApi.sendNativePayload(RecipeBookMenu.class, KitchenCodecs.ACTION, () ->
                    KitchenSessions.encode(KitchenSessions.SELECT, buf -> RequestRecipesMessage.encode(select, buf)));
        if (message instanceof CraftRecipeMessage craft)
            return DesktopClientApi.sendNativePayload(RecipeBookMenu.class, KitchenCodecs.ACTION, () ->
                    KitchenSessions.encode(KitchenSessions.CRAFT, buf -> CraftRecipeMessage.encode(craft, buf)));
        return false;
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return KitchenWindows.recipeTitle(context.originalTitle());
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return context.model() instanceof RecipeBookMenu ? KitchenWindows.recipes(context.nativeView())
                : KitchenWindows.compose(KitchenAppliances.OVEN, context.nativeView());
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        stream.clear();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] fragment) {
        if (KitchenCodecs.ENERGY.equals(channel)) {
            OvenPower.receive(context.model(), context.sessionId(), fragment);
            return;
        }
        var player = context.minecraft().player;
        if (!KitchenCodecs.SNAPSHOT.equals(channel) || player == null || context.model().getClass() != RecipeBookMenu.class
                || context.sessionId() != context.model().containerId) return;
        var bytes = stream.receive(fragment);
        if (bytes == null) return;
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        var previous = player.containerMenu;
        player.containerMenu = context.model();
        try {
            switch (data.readUnsignedByte()) {
                case KitchenSessions.LIST -> ItemListMessage.handle(player, ItemListMessage.decode(data));
                case KitchenSessions.RECIPES -> RecipesMessage.handle(player, RecipesMessage.decode(data));
                case KitchenSessions.OVEN -> {
                    if (context instanceof DesktopNativeContext<?, ?> nativeContext)
                        nativeContext.runNativeAction(screen -> ((RecipeBookScreen) screen).displayMovedToOvenHint());
                }
                default -> throw new IllegalArgumentException("Unknown cooking snapshot");
            }
            if (data.isReadable()) throw new IllegalArgumentException("Trailing cooking snapshot bytes");
        } finally {
            player.containerMenu = previous;
            data.release();
        }
    }
}
