package com.salts_inventory_update.compat.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.AspectIndexAccess;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanTarget;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanningManager;
import com.leclowndu93150.thaumaturge.content.aspect.EntityAspects;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import com.leclowndu93150.thaumaturge.network.ServerboundScanSlotPayload;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.salts_inventory_update.api.server.desktop.DesktopItemInspector;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** The upstream packet assumes player.containerMenu. Detached slots need the session-authorized target. */
public final class Thaumometer {
    private Thaumometer() {}

    public static void initialize() {
        ThaumStation.bind();
        DesktopItemInspector.register(TTItems.THAUMOMETER.get(), (player, tool, target) -> {
            // Share the actual native timestamp, including its five-tick network allowance.
            long now = player.level().getGameTime();
            if (now - player.getData(TTAttachments.SLOT_SCAN_TIME) < ServerboundScanSlotPayload.CHANNEL_TICKS - 5L) return;
            if (studyHint(player, aspects(player, target)) != null) return;
            var scan = resolve(player, target);
            if (!ScanningManager.isStillScannable(player, scan)) return;
            player.setData(TTAttachments.SLOT_SCAN_TIME, now);
            ScanningManager.scan(player, scan);
        });
    }

    static ScanTarget resolve(Player player, ItemStack target) {
        return target.isEmpty() ? ScanTarget.entity(player) : ScanTarget.stack(target);
    }

    static AspectList aspects(Player player, ItemStack target) {
        return target.isEmpty() ? EntityAspects.of(player) : AspectIndexAccess.of(target);
    }

    static @Nullable Component studyHint(Player player, AspectList aspects) {
        for (var entry : aspects.entries()) {
            if (!AspectPools.hasDiscoveredComponents(player, entry.aspect()))
                return AspectPools.missingComponentHint(player, entry.aspect());
        }
        return null;
    }
}
