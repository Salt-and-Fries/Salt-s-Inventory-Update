package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Theurgy shipped its own editors on 1.21.1, then delegated both to CodeDefinedGUI. */
enum TheurgyMenus implements DesktopMenuBindings.SlotAccess {
    LIST("list_filter", "List"),
    ATTRIBUTE("attribute_filter", "Attribute");

    static final String LEGACY = "theurgy";
    static final String MODERN = "codedefinedgui";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final String SAMPLE_MESSAGE = "com.klikli_dev.codedefinedgui.internal.network.SetFilterGhostSlotMessage";
    private final String path;
    private final String editor;

    TheurgyMenus(String path, String editor) {
        this.path = path;
        this.editor = editor;
    }

    String id(String owner) { return owner + ":" + path; }

    // 26.2 and 26.1.2 both advertise 1.13.0, but only 26.1.2 ships
    // the JEI sample handler and its message. Do not gate ordinary ghost clicks.
    static boolean hasBrowserMessage() {
        try {
            Class.forName(SAMPLE_MESSAGE, false, TheurgyMenus.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException absent) {
            return false;
        }
    }

    static void initialize(String owner) {
        if (DesktopEnvironment.isModLoaded(owner)) DesktopEnvironment.onServerStarting(server -> bind(owner));
    }

    static void bind(String owner) {
        CompatibilityRegistrations.register(owner, () -> {
            for (var editor : values()) {
                var type = NativeMenuSupport.type(editor.id(owner));
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, true, editor, null);
                boolean modern = MODERN.equals(owner);
                DesktopItemSources.register(type, (player, menu) -> editor.source(player, menu, modern));
                if (modern) {
                    String network = "com.klikli_dev.codedefinedgui.internal.network.";
                    if (hasBrowserMessage()) editor.message(type, SAMPLE_MESSAGE, true);
                    if (editor == ATTRIBUTE) editor.message(type, network + "AddAttributeFilterRuleMessage", true);
                } else {
                    String network = "com.klikli_dev.theurgy.network.messages.";
                    editor.message(type, network + "MessageClearMenu", false);
                    editor.message(type, network + "MessageSetListFilterScreenOption", false);
                }
            }
        });
    }

    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
        return !(slot.container instanceof Inventory);
    }

    private String menuClass(boolean modern) {
        return (modern ? "com.klikli_dev.codedefinedgui.premade.filter." + (this == LIST ? "list." : "attribute.")
                : "com.klikli_dev.theurgy.content.item.filter.") + editor + "FilterMenu";
    }

    private DesktopItemSources.Source source(Player player, AbstractContainerMenu menu, boolean modern) {
        if (!menu.getClass().getName().equals(menuClass(modern)))
            throw new IllegalStateException("Unexpected filter owner " + menu.getClass().getName());
        // filterStack() resolves the original hand, even after hotbar selection changes.
        // Legacy menus instead decode a copy and always require the selected slot.
        ItemStack stack = modern ? (ItemStack) ForeignMenuAccess.invoke(menu, "filterStack") : player.getMainHandItem();
        var inventory = player.getInventory();
        if (!stack.isEmpty()) {
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                if (inventory.getItem(slot) == stack)
                    return new DesktopItemSources.Source(slot, id(modern ? MODERN : LEGACY), stack);
            }
        }
        throw new IllegalStateException("Missing held filter for " + path);
    }

    // The modern editors are delivered inside another JAR. Resolve each public
    // publisher codec once, then run its normal validated action synchronously.
    @SuppressWarnings("unchecked")
    private void message(MenuType<AbstractContainerMenu> type, String name, boolean modern) {
        try {
            var message = Class.forName(name);
            var channel = (CustomPacketPayload.Type<?>) message.getField("TYPE").get(null);
            var codec = (StreamCodec<RegistryFriendlyByteBuf, ?>) message.getField("STREAM_CODEC").get(null);
            var receive = message.getMethod("onServerReceived", MinecraftServer.class, ServerPlayer.class);
            String expected = menuClass(modern);
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
                var player = context.player();
                var menu = context.menu();
                if (!context.visible() || player.isSpectator() || !menu.stillValid(player)
                        || !menu.getClass().getName().equals(expected)
                        || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu) return;
                var packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
                try {
                    receive.invoke(packet, player.level().getServer(), player);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Could not apply " + name, failure);
                }
                context.broadcastChanges();
            };
            DesktopServerApi.registerNativePayload(type, channel.id(), handler);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing filter message " + name, failure);
        }
    }
}
