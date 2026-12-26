package com.salts_inventory_update.compat.create;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.zurrtum.create.api.registry.CreateRegistries;
import com.zurrtum.create.foundation.gui.menu.MenuBase;
import com.zurrtum.create.foundation.gui.menu.MenuProvider;
import io.netty.buffer.Unpooled;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Fly has its own registry, menu provider, packet and combined client factory.
 * Only the desktop transport needs a vanilla registry identity. */
public final class FlyMenus {
    static final Map<String, MenuType<AbstractContainerMenu>> TYPES = new LinkedHashMap<>();
    private static final Set<String> GHOSTS = Set.of("filter", "attribute_filter", "crafting_blueprint",
            "linked_controller", "schedule", "factory_panel_set_item", "redstone_requester");
    private FlyMenus() {}

    public static void initialize() {
        if (!TYPES.isEmpty()) return;
        for (String name : new String[]{"toolbox", "schematicannon", "schematic_table", "crafting_blueprint",
                "package_port", "redstone_requester", "stock_keeper_category", "stock_keeper_request",
                "factory_panel_set_item", "filter", "attribute_filter", "package_filter", "linked_controller", "schedule"}) {
            var id = Identifier.fromNamespaceAndPath("salts_inventory_compat", "create_fly/" + name);
            var type = new MenuType<AbstractContainerMenu>((index, inventory) -> {
                throw new IllegalStateException("Missing Create Fly opening data for " + name);
            }, FeatureFlags.DEFAULT_FLAGS);
            Registry.register(BuiltInRegistries.MENU, id, type);
            TYPES.put(name, type);
            bind(name, type);
        }
        FlyActions.initialize();
    }

    private static void bind(String name, MenuType<AbstractContainerMenu> type) {
        boolean ghost = GHOSTS.contains(name);
        DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                return ghost && !(slot.container instanceof Inventory);
            }
        }, true, (player, menu, bytes) -> {
            var owner = ((MenuBase<?>) menu).contentHolder;
            return owner instanceof BlockEntity block ? DesktopSessions.blockSourceKey(player, block.getBlockPos()) : null;
        }, null, new DesktopMenuBindings.GesturePolicy() {
            @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
            @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) { return false; }
            @Override public boolean canQuickCraft(AbstractContainerMenu menu, Slot slot, ItemStack carried) {
                return !DesktopMenuBindings.isVirtualSlot(menu, slot)
                        && AbstractContainerMenu.canItemQuickReplace(slot, carried, true);
            }
            @Override public boolean allowsPickupAll(AbstractContainerMenu menu, ItemStack stack, Slot slot) {
                return !DesktopMenuBindings.isVirtualSlot(menu, slot);
            }
        });
        DesktopMenuBindings.registerStorage(type, (menu, slot) ->
                name.equals("package_port") && !(slot.container instanceof Inventory));
        DesktopItemSources.register(type, FlyMenus::item);
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return menu instanceof MenuBase<?> base && name.equals(path(base));
            }
            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
        });
    }

    private static DesktopItemSources.Source item(Player player, AbstractContainerMenu menu) {
        if (!(((MenuBase<?>) menu).contentHolder instanceof ItemStack stack) || stack.isEmpty()) return null;
        var inventory = player.getInventory();
        int index = inventory.getSelectedSlot();
        if (!ItemStack.isSameItemSameComponents(inventory.getItem(index), stack)) {
            index = inventory.getContainerSize() - 1;
            while (index >= 0 && inventory.getItem(index) != stack) index--;
            if (index < 0) return null;
        }
        var item = stack.getItem();
        int count = stack.getCount();
        return new DesktopItemSources.Source(index, "create-fly:" + player.getUUID() + ":" + index,
                stack, current -> current.is(item) && current.getCount() == count);
    }

    static String path(MenuBase<?> menu) {
        var key = CreateRegistries.MENU_TYPE.getKey(menu.getMenuType());
        return key != null && key.getNamespace().equals("create") ? key.getPath() : "";
    }

    public static boolean open(ServerPlayer player, Object owner) {
        if (TYPES.isEmpty() || !DesktopSessions.shouldCapture(player)) return false;
        var provider = (MenuProvider) owner;
        var title = FlyProvider.title(provider);
        var payload = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
        try {
            var opening = new SimpleMenuProvider((id, inventory, viewer) -> {
                var menu = FlyProvider.create(provider, id, inventory, player, payload);
                if (menu == null) return null;
                var type = TYPES.get(path(menu));
                if (type == null) throw new IllegalStateException("Unknown Create Fly menu " + path(menu));
                ((FlyHost) menu).siu$attach(type, null);
                return menu;
            }, title);
            return DesktopSessions.openMenuSession(player, opening, buffer -> {
                ComponentSerialization.STREAM_CODEC.encode(buffer, title);
                buffer.writeBytes(payload, 0, payload.writerIndex());
            }) != null;
        } finally {
            payload.release();
        }
    }
}
