package com.salts_inventory_update.compat.curios;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.neural.mixin.DeepLearnerSourceAccessor;
import dev.shadowsoffire.hostilenetworks.gui.DeepLearnerMenu.DeepLearnerSource;

/** Only the Curios hotkey opens a learner outside the vanilla inventory. */
final class NeuralEquipment {
    private NeuralEquipment() {}

    static void register() {
        if (!DesktopEnvironment.isModLoaded("hostilenetworks")) return;
        DesktopEnvironment.registerIntegration("hostilenetworks", () -> {
            var type = NativeMenuSupport.type("hostilenetworks:deep_learner");
            if (type != null) DesktopExternalItemSources.register(type, (player, menu) -> {
                var learner = (DeepLearnerSourceAccessor) menu;
                if (learner.siu$source() != DeepLearnerSource.CURIOS) return null;
                return CuriosEquipment.acquire(player, learner.siu$deepLearner());
            });
        });
    }
}
