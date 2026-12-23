package com.salts_inventory_update.compat.curios;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Core conveys real inventory slot indices to both endpoints. For equipped bags the
 * native client receives no equipment index, so only the server can authenticate it. */
final class OccultismEquipment {
    private OccultismEquipment() {}

    static void register() {
        if (!DesktopEnvironment.isModLoaded("occultism")) return;
        DesktopEnvironment.registerIntegration("occultism", () -> {
            for (var id : List.of("satchel", "ritual_satchel_t1", "ritual_satchel_t2", "storage_remote")) {
                var type = NativeMenuSupport.type("occultism:" + id);
                if (type != null) DesktopExternalItemSources.register(type, OccultismEquipment::lease);
            }
        });
    }

    private static DesktopExternalItemSources.Lease lease(Player player, AbstractContainerMenu menu) {
        if (!(player instanceof ServerPlayer owner) || DesktopMenuBindings.itemSourceSlot(menu) >= 0) return null;
        var source = ((DesktopNativeItemSource) menu).desktopSourceItem(owner);
        return CuriosEquipment.acquire(player, source);
    }
}
