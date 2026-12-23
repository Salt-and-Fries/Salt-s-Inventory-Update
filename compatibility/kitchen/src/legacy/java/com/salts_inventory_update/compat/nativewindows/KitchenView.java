package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import net.blay09.mods.cookingforblockheads.client.gui.screen.RecipeBookScreen;
import net.blay09.mods.cookingforblockheads.menu.RecipeBookMenu;
import net.blay09.mods.cookingforblockheads.network.message.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class KitchenView implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private final SessionFragments stream = new SessionFragments();

    public static void initializeClient() {
        KitchenWindows.initializeClient();
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(
                KitchenAppliances.MOD, KitchenSessions::install));
        for (String menu : KitchenAppliances.BOOKS)
            NativeWindowPolish.installTemplate(KitchenAppliances.MOD, menu, KitchenView::new);
    }

    public static boolean send(Object message) {
        if (message instanceof RequestRecipesMessage select)
            return DesktopClientApi.sendNativePayload(RecipeBookMenu.class, KitchenSessions.ACTION, () ->
                    KitchenSessions.encode(KitchenSessions.SELECT, buf -> RequestRecipesMessage.encode(select, buf)));
        if (message instanceof CraftRecipeMessage craft)
            return DesktopClientApi.sendNativePayload(RecipeBookMenu.class, KitchenSessions.ACTION, () ->
                    KitchenSessions.encode(KitchenSessions.CRAFT, buf -> CraftRecipeMessage.encode(craft, buf)));
        return false;
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        // The 1.20.1 table provider uses a container key absent from the publisher's language file.
        var title = context.originalTitle();
        if (title.getContents() instanceof TranslatableContents translation
                && translation.getKey().equals("container.cookingforblockheads.cooking_table")
                && translation.getKey().equals(title.getString()))
            return Component.translatable("block.cookingforblockheads.cooking_table");
        return title;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return KitchenWindows.recipes(context.nativeView());
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        stream.clear();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] fragment) {
        var player = context.minecraft().player;
        if (!KitchenSessions.SNAPSHOT.equals(channel) || player == null || context.model().getClass() != RecipeBookMenu.class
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

    public static boolean scroll(AbstractContainerScreen<?> screen, double x, double y, double dx, double dy) {
        return screen.mouseScrolled(x, y, dy);
    }

    public static boolean click(AbstractContainerScreen<?> screen, double x, double y, int button, boolean alt) {
        return screen.mouseClicked(x, y, button);
    }
}
