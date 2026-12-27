package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import dev.technici4n.moderndynamics.gui.menu.FluidAttachedIoMenu;
import com.salts_inventory_update.compat.RegistrationSet;
import dev.technici4n.moderndynamics.attachment.Setting;
import dev.technici4n.moderndynamics.attachment.settings.*;
import dev.technici4n.moderndynamics.gui.menu.AttachedIoMenu;
import dev.technici4n.moderndynamics.gui.menu.ConfigSlot;
import dev.technici4n.moderndynamics.gui.menu.ItemAttachedIoMenu;
import java.util.function.BiConsumer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The stock handlers look only at player.containerMenu. Use their wire format and
 * original server setters on the authenticated menu, including its live pipe face. */
public final class FlowMenus {
    static final String MOD = "moderndynamics";
    static final String ITEM = MOD + ":item_io";
    static final String FLUID = MOD + ":fluid_io";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private FlowMenus() {}

    public interface Tab {
        int siu$width();
        int siu$height();
        void siu$size(int width, int height);
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            bind(ITEM);
            bind(FLUID);
        });
    }

    private static void bind(String id) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, true, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot) {
                return slot instanceof ConfigSlot<?>;
            }
        }, null);
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Object[]>() {
            // Ghost slots read from the attachment, not the container. A slot
            // snapshot cannot set a filter and fluid samples have no item at all.
            // The native opener sends the initial attachment. Mirror only changes.
            @Override public Object[] createState(DesktopServerSessionContext<AbstractContainerMenu, Object[]> context) {
                Object[] filters = new Object[15];
                for (int i = 0; i < filters.length; ++i) filters[i] = sample(context.menu(), i);
                return filters;
            }

            @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, Object[]> context) {
                if (!context.visible()) return;
                Object[] filters = context.state();
                for (int i = 0; i < filters.length; ++i) {
                    var next = sample(context.menu(), i);
                    if (!next.equals(filters[i])) {
                        FlowSamples.send(context, i);
                        filters[i] = next;
                    }
                }
            }

            private Object sample(AbstractContainerMenu menu, int index) {
                if (menu instanceof ItemAttachedIoMenu items) return items.attachment.getFilter(index);
                return ((FluidAttachedIoMenu) menu).attachment.getFilter(index);
            }

            @Override public boolean usesNativeOpening() { return true; }

            @Override public boolean supports(net.minecraft.server.level.ServerPlayer player, AbstractContainerMenu menu) {
                return menu instanceof AttachedIoMenu<?> pipe && pipe.getPlayer() == player && pipe.stillValid(player);
            }

            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
                // Shift first installs upgrades, then tries a non-consuming sample.
                return true;
            }
        });
        // Four specific upgrades and fifteen ghost samples, no general storage.
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        FlowSamples.register(type, id.equals(ITEM));
        choice(type, "set_redstone_mode", RedstoneMode.class, null,
                (menu, mode) -> menu.setRedstoneMode(mode, false));
        choice(type, "set_filter_mode", FilterInversionMode.class, Setting.FILTER_INVERSION,
                (menu, mode) -> menu.setFilterMode(mode, false));
        if (!id.equals(ITEM)) return;
        choice(type, "set_filter_damage", FilterDamageMode.class, Setting.FILTER_DAMAGE,
                (menu, mode) -> ((ItemAttachedIoMenu) menu).setFilterDamage(mode, false));
        choice(type, "set_filter_nbt", FilterNbtMode.class, Setting.FILTER_NBT,
                (menu, mode) -> ((ItemAttachedIoMenu) menu).setFilterNbt(mode, false));
        choice(type, "set_filter_mod", FilterModMode.class, Setting.FILTER_MOD,
                (menu, mode) -> ((ItemAttachedIoMenu) menu).setFilterMod(mode, false));
        choice(type, "set_filter_similar", FilterSimilarMode.class, Setting.FILTER_SIMILAR,
                (menu, mode) -> ((ItemAttachedIoMenu) menu).setFilterSimilar(mode, false));
        choice(type, "set_routing_mode", RoutingMode.class, Setting.ROUTING_MODE,
                (menu, mode) -> ((ItemAttachedIoMenu) menu).setRoutingMode(mode, false));
        choice(type, "set_oversending_mode", OversendingMode.class, Setting.OVERSENDING_MODE,
                (menu, mode) -> ((ItemAttachedIoMenu) menu).setOversendingMode(mode, false));
        limit(type, "set_max_items_in_inventory", Setting.MAX_ITEMS_IN_INVENTORY);
        limit(type, "set_max_items_extracted", Setting.MAX_ITEMS_EXTRACTED);
    }

    private static <E extends Enum<E>> void choice(MenuType<AbstractContainerMenu> type, String path,
            Class<E> values, Setting required, BiConsumer<AttachedIoMenu<?>, E> apply) {
        E[] modes = values.getEnumConstants();
        boolean advanced = required == Setting.FILTER_NBT || required == Setting.ROUTING_MODE
                || required == Setting.OVERSENDING_MODE;
        FlowPackets.setting(type, path, true, (menu, selected) -> {
            if (selected < 0 || selected >= modes.length || required != null && !menu.isSettingSupported(required)) return;
            // The attachment masks disabled advanced values on read but still stores writes.
            if (!advanced || menu.isAdvancedBehaviorAllowed()) apply.accept(menu, modes[selected]);
        });
    }

    private static void limit(MenuType<AbstractContainerMenu> type, String path, Setting required) {
        FlowPackets.setting(type, path, false, (menu, value) -> {
            if (!(menu instanceof ItemAttachedIoMenu items) || !items.isSettingSupported(required)) return;
            // The attachment clamps to its upgrade-dependent maximum.
            if (required == Setting.MAX_ITEMS_EXTRACTED) items.setMaxItemsExtracted(value, false);
            else items.setMaxItemsInInventory(value, false);
        });
    }

    static boolean accepts(DesktopServerPayloadContext<AbstractContainerMenu> context, int syncId) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !(context.menu() instanceof AttachedIoMenu<?> menu)
                || menu.getPlayer() != player || !menu.stillValid(player)) return false;
        if (syncId == menu.containerId) return true;
        context.reject("Attachment menu changed");
        return false;
    }
}
