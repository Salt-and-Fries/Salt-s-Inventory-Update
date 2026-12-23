package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class FramedMenus {
    static final boolean LEGACY = DesktopEnvironment.isModLoaded("forge");
    static final String MOD = "framedblocks";
    static final String CHEST = MOD + ":framed_chest";
    static final String DOUBLE = MOD + ":framed_double_chest";
    static final String SAW = MOD + ":framing_saw";
    static final String POWERED = MOD + ":powered_framing_saw";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private FramedMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            for (String id : List.of(CHEST, DOUBLE, SAW, POWERED)) {
                var type = NativeMenuSupport.type(id);
                if (type == null || !BOUND.add(type)) continue;
                // Both chest variants put the player's 36 slots last. The
                // ordinary chest type is also used by framed secret storage.
                if (id.equals(CHEST) || id.equals(DOUBLE)) {
                    // 9.x resolves a block entity from a position in the opening buffer.
                    if (LEGACY) NativeMenuSupport.bindNative(type, true);
                    DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index < menu.slots.size() - 36);
                    continue;
                }
                NativeMenuSupport.bindNative(type, id.equals(POWERED));
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
                DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                    @Override public boolean usesNativeOpening() { return true; }
                    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
                        return true;
                    }
                });
                FramedPackets.register(type, id.equals(SAW));
            }
        });
    }

    static boolean active(DesktopServerPayloadContext<AbstractContainerMenu> context, int owner) {
        return context.visible() && context.menu().containerId == owner
                && !context.player().isSpectator() && context.menu().stillValid(context.player());
    }
}
