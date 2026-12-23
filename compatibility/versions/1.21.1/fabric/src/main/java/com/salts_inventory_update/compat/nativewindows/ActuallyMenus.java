package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.mixin.ActuallySackButtons;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** The Firework Box is a standalone controls screen. The Crafter on a
 * Stick opens the built-in crafting menu. Neither needs a second owner. */
public final class ActuallyMenus {
    static final String MOD = "actuallyadditions";
    static final List<String> PATHS = List.of("bioreactor", "breaker", "canola_press", "coal_generator",
            "coffee_machine", "directional_breaker", "dropper", "enervator", "energizer", "farmer", "feeder",
            "fermenting_barrel", "fluid_collector", "furnace_double", "grinder", "laser_relay_item_whitelist",
            "miner", "oil_generator", "phantom_placer", "ranged_collector", "xpsolidifier",
            "drill", "filter", "sack", "void_sack");
    public static final ResourceLocation SACK_BUTTON =
            ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "actuallyadditions/sack");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final String FILTER = "de.ellpeck.actuallyadditions.mod.inventory.slot.SlotFilter";

    private ActuallyMenus() { }

    static String id(String path) { return MOD + ":" + path + "_container"; }

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD))
            DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(MOD, ActuallyMenus::bind));
    }

    static synchronized void bind() {
        for (String path : PATHS) {
            var type = NativeMenuSupport.type(id(path));
            if (type == null || !BOUND.add(type)) continue;
            boolean data = !path.equals("drill") && !path.equals("filter");
            NativeMenuSupport.bindNative(type, data, new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                    // A sample may be a *real* nested filter. Only the mod's
                    // slotClick can distinguish returning that from erasing a ghost.
                    return slot.getClass().getName().equals(FILTER);
                }
            }, null);
            DesktopMenuBindings.registerStorage(type, (menu, slot) ->
                    path.equals("sack") && slot.index >= 4 && slot.index < 32);
            if (path.equals("sack") || path.equals("void_sack"))
                DesktopServerApi.registerNativePayload(type, SACK_BUTTON,
                        (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
                    var player = context.player();
                    var menu = context.menu();
                    int button = button(context.data());
                    if (button < 0 || !context.visible() || player.isSpectator() || !menu.stillValid(player)
                            || !(menu instanceof ActuallySackButtons sack)
                            || !(menu instanceof Held source) || !source.siu$owns(player)) {
                        context.reject("Invalid Actually Additions sack button");
                        return;
                    }
                    sack.siu$press(button, player);
                    context.broadcastChanges();
                });
        }
    }

    // Zero toggles automatic insert. One through four are the native filter flags.
    static int button(byte[] data) {
        return data.length == 1 && data[0] >= 0 && data[0] <= 4 ? data[0] : -1;
    }

    public interface Held {
        boolean siu$owns(net.minecraft.server.level.ServerPlayer player);
    }
}
