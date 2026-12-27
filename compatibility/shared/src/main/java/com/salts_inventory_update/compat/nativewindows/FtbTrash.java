package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.MenuType;

/** Essentials opens a disposable four-row vanilla chest from its command and sidebar. */
final class FtbTrash {
    private static final java.util.function.Predicate<MenuProvider> OWNER = FtbTrash::disposable;
    private FtbTrash() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded("ftbessentials")) {
            DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register("ftbessentials",
                    () -> DesktopMenuBindings.excludeChestStorage(MenuType.GENERIC_9x4, OWNER)));
        }
    }

    private static boolean disposable(MenuProvider provider) {
        // Check the actual command that created this provider. Its generated suffix and
        // the legacy literal or translated display name are not provider identities.
        var type = provider.getClass();
        return switch (type.getNestHost().getName()) {
            case "dev.ftb.mods.ftbessentials.command.MiscCommands",
                 "dev.ftb.mods.ftbessentials.commands.groups.MiscCommands" -> {
                var origin = type.getEnclosingMethod();
                yield origin != null && origin.getName().equals("trashcan");
            }
            default -> false;
        };
    }
}
