package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Keep recipe positions, relay addresses and research entries out of bulk storage actions. */
final class AstralMenus {
    static final String MOD = "astralsorcery";
    static final String PAPERS = MOD + ":tome_papers";
    static final List<String> ALTARS = List.of(MOD + ":altar_illumination", MOD + ":altar_resonance",
            MOD + ":altar_luminance", MOD + ":altar_radiance");

    private AstralMenus() {}

    static void register() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            for (String altar : ALTARS) {
                var type = NativeMenuSupport.type(altar);
                if (type == null) continue;
                NativeMenuSupport.bindNative(type, true);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            }
            var papers = NativeMenuSupport.type(PAPERS);
            if (papers == null) return;
            NativeMenuSupport.bindNative(papers, true, new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                    // The publisher regenerates learned papers on demand from an EndlessContainer.
                    return slot.getClass().getName().equals(
                            "hellfirepvp.astralsorcery.common.container.slot.ConstellationPaperSlot");
                }
            }, null);
            DesktopMenuBindings.registerStorage(papers, (menu, slot) -> false);
        });
    }
}
