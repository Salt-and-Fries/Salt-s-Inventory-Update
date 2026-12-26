package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The filtered collector verifies the active menu in CollectorPacket.
 * Unfiltered collectors open a standalone widget and keep native networking. */
final class CollectorControls {
    static final String MOD = "itemcollectors";
    static final String MENU = MOD + ":filter_collector_container";
    static final String POSITION = "getCollectorPosition";
    private static final String ROOT = "com.supermartijn642.itemcollectors.";
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();
    private static final Set<String> ACTIONS = Set.of("IncreaseXRange", "IncreaseYRange", "IncreaseZRange",
            "DecreaseXRange", "DecreaseYRange", "DecreaseZRange", "ToggleShowArea", "ToggleWhitelist", "ToggleDurability");

    private CollectorControls() {}

    static synchronized void bind(BiConsumer<MenuType<AbstractContainerMenu>,
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>> register) {
        var type = NativeMenuSupport.type(MENU);
        if (type == null || !REGISTERED.add(type)) return;
        try {
            var channel = new CoreLibChannel(ROOT + "ItemCollectors");
            var handler = channel.controls(ROOT + "screen.AdvancedCollectorContainer",
                    ROOT + "packet.Packet", ACTIONS, POSITION);
            // All nine ghost cells copy the cursor. None can store, sort or transfer a real stack.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            register.accept(type, handler);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot resolve Item Collectors controls", error);
        }
    }
}
