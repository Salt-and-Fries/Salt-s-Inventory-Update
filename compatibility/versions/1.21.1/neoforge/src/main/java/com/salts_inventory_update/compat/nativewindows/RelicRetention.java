package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.RelicComponent;
import it.hurts.sskirillss.relics.api.relics.RelicMetricComponent;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** Relics 0.12.14 increments this single statistic every 20 ticks on carried relics. */
public final class RelicRetention {
    private static final String TIME = "retention_time";

    private RelicRetention() {}

    public static void bind() {
        for (var item : BuiltInRegistries.ITEM) {
            // Reliquified Artifacts registers actual relics under the original artifacts namespace.
            if (item instanceof IRelicItem)
                DesktopMenuBindings.registerPassiveMetadata(item, RelicRetention::advanced);
        }
    }

    static boolean advanced(ItemStack published, ItemStack current) {
        var type = RelicsDataComponents.RELIC.get();
        var old = published.getOrDefault(type, RelicComponent.EMPTY);
        var stats = old.getStatistic();
        var previous = stats.getMetrics().getOrDefault(TIME, RelicMetricComponent.EMPTY);
        double value = previous.getValue();
        if (!Double.isFinite(value) || value < 0 || value + 1 <= value) return false;
        var next = previous.toBuilder().value(value + 1).build();
        // Apply the publisher's exact operation to the isolated copy. This keeps
        // every other stat, ability, bag entry, withdrawal and component in the comparison.
        published.set(type, old.toBuilder().statistic(stats.toBuilder().metric(TIME, next).build()).build());
        return ItemStack.matches(published, current);
    }
}
