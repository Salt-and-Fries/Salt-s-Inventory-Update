package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.blay09.mods.cookingforblockheads.menu.RecipeBookMenu;
import net.blay09.mods.cookingforblockheads.network.message.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** The 1.20.1 Balm API predates typed payloads. Keep the publisher's original
 * codec and handlers behind two menu-local channels on both loaders. */
public final class KitchenSessions {
    static final ResourceLocation ACTION = new ResourceLocation("salts_inventory_compat", "kitchen/action");
    static final ResourceLocation SNAPSHOT = new ResourceLocation("salts_inventory_compat", "kitchen/snapshot");
    static final int SELECT = 0, CRAFT = 1;
    static final int LIST = 0, RECIPES = 1, OVEN = 2;

    private record Held(Player player, ItemStack stack) {}
    private static final ThreadLocal<Held> OPENING = new ThreadLocal<>();

    private KitchenSessions() {}

    public static void initializeCommon() {
        KitchenAppliances.initializeCommon();
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(
                KitchenAppliances.MOD, KitchenSessions::install));
    }

    static void install() {
        KitchenAppliances.installBooks(true, false, type -> {
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = KitchenSessions::handle;
            DesktopServerApi.registerNativePayload(type, ACTION, handler);
        });
    }

    // The original 1.20.1 provider carries neither the stack nor the hand.
    // Keep its exact identity only for this synchronous open, including offhand.
    public static <T> T opening(Player player, ItemStack book, Supplier<T> action) {
        var previous = OPENING.get();
        OPENING.set(new Held(player, book));
        try {
            return action.get();
        } finally {
            if (previous == null) OPENING.remove();
            else OPENING.set(previous);
        }
    }

    public static ItemStack source(ServerPlayer player) {
        var held = OPENING.get();
        return held == null || held.player() != player ? ItemStack.EMPTY : held.stack();
    }

    private static void handle(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (context.menu().getClass() != RecipeBookMenu.class) {
            context.reject("Wrong kitchen menu");
            return;
        }
        var player = context.player();
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        try {
            Runnable apply;
            int command = data.isReadable() ? data.readUnsignedByte() : -1;
            if (command == SELECT) {
                var selection = RequestRecipesMessage.decode(data);
                apply = () -> RequestRecipesMessage.handle(player, selection);
            } else if (command == CRAFT && validMatrix(new FriendlyByteBuf(data.duplicate()))) {
                var craft = CraftRecipeMessage.decode(data);
                apply = () -> CraftRecipeMessage.handle(player, craft);
            } else {
                context.reject("Invalid kitchen action");
                return;
            }
            if (data.isReadable()) {
                context.reject("Trailing kitchen action bytes");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(), apply);
            context.broadcastChanges();
        } finally {
            data.release();
        }
    }

    private static boolean validMatrix(FriendlyByteBuf data) {
        if (data.readItem().isEmpty()) return false;
        int recipe = data.readUnsignedByte(), count = data.readUnsignedByte();
        return recipe == 0 && count == 9 || recipe == 1 && count == 1;
    }

    static byte[] encode(int id, Consumer<FriendlyByteBuf> write) {
        var data = new FriendlyByteBuf(Unpooled.buffer(256, 16 * 1024 * 1024));
        try {
            data.writeByte(id);
            write.accept(data);
            byte[] bytes = new byte[data.readableBytes()];
            data.readBytes(bytes);
            return bytes;
        } finally {
            data.release();
        }
    }

    public static boolean route(ServerPlayer player, Object message) {
        var menu = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (menu == null || menu.getClass() != RecipeBookMenu.class) return false;
        int session = DesktopSessions.activeNetworkSessionId(player);
        if (session != menu.containerId || !DesktopSessions.hasOpenSessionMatching(player, open -> open == menu)) return false;
        byte[] data;
        if (message instanceof ItemListMessage list)
            data = encode(LIST, buf -> ItemListMessage.encode(list, buf));
        else if (message instanceof RecipesMessage recipes)
            data = encode(RECIPES, buf -> RecipesMessage.encode(recipes, buf));
        else if (message instanceof MovedToOvenMessage oven)
            data = encode(OVEN, buf -> MovedToOvenMessage.encode(oven, buf));
        else return false;
        SessionFragments.send(data, fragment -> DesktopSessions.sendSessionPayload(player, session, SNAPSHOT, fragment));
        return true;
    }
}
