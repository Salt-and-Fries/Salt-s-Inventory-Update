package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.laserio.common.containers.CardItemContainer;
import com.direwolf20.laserio.common.containers.LaserNodeContainer;
import com.direwolf20.laserio.common.containers.customslot.FilterBasicSlot;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The mod filter and basic filter share an editor. The chemical card is optional. */
public final class LaserMenus {
    static final String MOD = "laserio";
    static final List<String> EDITORS = List.of("laser_node", "card_item", "card_fluid", "card_chemical",
            "card_energy", "card_redstone", "filter_basic", "filter_count", "filter_nbt", "filter_tag", "card_holder");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private LaserMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static String id(String name) { return MOD + ":" + name.replace("_", ""); }

    static void install() { CompatibilityRegistrations.register(MOD, LaserMenus::bind); }

    private static synchronized void bind() {
        var slots = new Slots(LaserMessages.inventory());
        for (String name : EDITORS) {
            var type = NativeMenuSupport.type(id(name));
            if (type == null || !INSTALLED.add(type)) continue;
            DesktopMenuBindings.register(type, slots, true, null, null, slots.owners());
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            if (name.equals("laser_node") || LaserActions.filters(name))
                DesktopItemSources.register(type, LaserMenus::lockHolder);
            LaserMessages.bind(name, type);
        }
    }

    public static ItemStack holder(AbstractContainerMenu menu) {
        if (menu instanceof LaserNodeContainer node) return node.cardHolder;
        if (menu instanceof CardItemContainer card) return card.cardHolder;
        return ItemStack.EMPTY;
    }

    private static DesktopItemSources.Source lockHolder(Player player, AbstractContainerMenu menu) {
        var holder = holder(menu);
        if (holder.isEmpty()) return null;
        var id = menu instanceof LaserNodeContainer node ? node.cardHolderUUID : ((CardItemContainer) menu).cardHolderUUID;
        var inventory = player.getInventory();
        boolean server = player instanceof ServerPlayer;
        // The node opening buffer contains a copy. Follow LaserIO's first-holder
        // lookup on the client and require the exact physical stack on the server.
        var item = holder.getItem();
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            var stack = inventory.getItem(i);
            if (server ? stack == holder : stack.is(item))
                return new DesktopItemSources.Source(i, "laserio:holder/" + id, stack,
                        current -> server ? current == holder : current.is(item));
        }
        if (server) throw new IllegalStateException("LaserIO card holder is no longer in the owner's inventory");
        return null;
    }

    private record Slots(WrappedInventorySlots owners) implements DesktopMenuBindings.SlotAccess {
        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
        @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory player) {
            return owners.isPlayerInventorySlot(menu, slot, player);
        }
        @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
            return slot instanceof FilterBasicSlot;
        }
    }
}
