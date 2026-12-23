package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.List;
import java.util.function.BiConsumer;
import net.blay09.mods.cookingforblockheads.menu.KitchenMenu;
import net.blay09.mods.cookingforblockheads.network.message.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** A recipe listing and its preview are virtual. The publisher owns ingredient
 * choices, recipe checks, consumption, the returned stack and kitchen feedback. */
public final class KitchenSessions {
    static final List<String> MENUS = List.of("cookingforblockheads:cooking_table", "cookingforblockheads:recipe_book",
            "cookingforblockheads:crafting_book", "cookingforblockheads:no_filter_book");

    public interface Book {
        void siu$source(ItemStack item);
    }

    private KitchenSessions() {}

    public static void initializeCommon() {
        KitchenAppliances.initializeCommon();
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(KitchenAppliances.MOD, KitchenSessions::install));
    }

    static synchronized void install() {
        for (String name : MENUS) {
            var type = NativeMenuSupport.type(name);
            if (type == null || !KitchenAppliances.INSTALLED.add(type)) continue;
            boolean openingData = !name.endsWith(":cooking_table") || KitchenClick.TABLE_POSITION;
            NativeMenuSupport.bindNative(type, openingData, new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                    return slot.index >= 0 && slot.index < 21;
                }
            }, null);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            bind(type, RequestAvailableCraftablesMessage.TYPE, KitchenCodecs.AVAILABLE, RequestAvailableCraftablesMessage::handle);
            bind(type, RequestSelectionRecipesMessage.TYPE, KitchenCodecs.SELECT, RequestSelectionRecipesMessage::handle);
            bind(type, CraftRecipeMessage.TYPE, KitchenCodecs.CRAFT, CraftRecipeMessage::handle);
        }
    }

    private static <P extends CustomPacketPayload> void bind(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<RegistryFriendlyByteBuf, P> codec, BiConsumer<ServerPlayer, P> action) {
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
            var player = context.player();
            var menu = context.menu();
            if (menu.getClass() != KitchenMenu.class || menu.getType() != type) {
                context.reject("Wrong kitchen menu");
                return;
            }
            P packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            if (!KitchenCodecs.valid(packet)) {
                context.reject("Too many locked ingredients");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
                menu.setCarried(context.carriedStack());
                try {
                    action.accept(player, packet);
                } finally {
                    if (DesktopSessions.hasOpenSessionMatching(player, open -> open == menu))
                        context.setCarriedStack(menu.getCarried());
                }
            });
            context.broadcastChanges();
        };
        DesktopServerApi.registerNativePayload(type, channel.id(), handler);
    }
}
