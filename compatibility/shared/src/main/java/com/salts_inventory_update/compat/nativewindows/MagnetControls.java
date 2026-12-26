package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** SuperMartijn642's packets share a single channel. The magnet and the two
 * coil menus accept different actions and consult the active vanilla menu. */
enum MagnetControls {
    HELD("container", "MagnetContainer"),
    BASIC("demagnetization_coil_container", "DemagnetizationCoilContainer"),
    FILTERED("filtered_demagnetization_coil_container", "FilteredDemagnetizationCoilContainer");

    static final String MOD = "simplemagnets";
    private static final String ROOT = "com.supermartijn642.simplemagnets.";
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();
    private static final Set<String> ITEM_ACTIONS = Set.of("ToggleItems", "ToggleXp", "IncreaseItemRange",
            "DecreaseItemRange", "IncreaseXpRange", "DecreaseXpRange", "ToggleMagnetWhitelist", "ToggleMagnetDurability");
    private static final Set<String> COIL_ACTIONS = Set.of("IncreaseXRange", "IncreaseYRange", "IncreaseZRange",
            "DecreaseXRange", "DecreaseYRange", "DecreaseZRange", "ToggleShowRange");
    final String id;
    private final String menuClass;

    MagnetControls(String path, String menuClass) {
        this.id = "simplemagnets:" + path;
        this.menuClass = "com.supermartijn642.simplemagnets.gui." + menuClass;
    }

    static synchronized void bind(BiConsumer<MenuType<AbstractContainerMenu>,
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>> register) {
        try {
            var channel = new CoreLibChannel(ROOT + "SimpleMagnets");
            for (var panel : values()) {
                var type = NativeMenuSupport.type(panel.id);
                if (type == null || !REGISTERED.add(type)) continue;
                // The identical row of nine slots stores ghost filters. Neither
                // bulk transfer nor a storage sort may rearrange its contents.
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
                if (panel == HELD) bindItem(type);
                register.accept(type, panel.actions(channel));
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Simple Magnets controls", error);
        }
    }

    private static void bindItem(MenuType<AbstractContainerMenu> type) throws ReflectiveOperationException {
        var slot = Class.forName(HELD.menuClass).getField("slot");
        DesktopItemSources.register(type, (player, menu) -> {
            try {
                int index = slot.getInt(menu);
                var stack = player.getInventory().getItem(index);
                var item = stack.getItem();
                if (stack.isEmpty() || !item.getClass().getName().equals(ROOT + "AdvancedMagnet"))
                    throw new IllegalStateException("Missing advanced magnet");
                return new DesktopItemSources.Source(index, HELD.id + "/" + index, stack,
                        candidate -> player instanceof ServerPlayer ? candidate == stack : candidate.is(item));
            } catch (IllegalAccessException error) {
                throw new IllegalStateException("No magnet slot", error);
            }
        });
    }

    private DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> actions(CoreLibChannel channel)
            throws ReflectiveOperationException {
        var prefix = ROOT + "packets." + (this == HELD ? "magnet" : "demagnetization_coil") + ".Packet";
        var names = new java.util.HashSet<>(this == HELD ? ITEM_ACTIONS : COIL_ACTIONS);
        if (this == FILTERED) {
            names.add("ToggleWhitelist");
            names.add("ToggleDurability");
        }
        return channel.controls(menuClass, prefix, names, this == HELD ? null : "getBlockEntityPos");
    }
}
