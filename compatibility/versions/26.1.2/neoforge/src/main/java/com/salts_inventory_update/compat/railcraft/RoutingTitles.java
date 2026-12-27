package com.salts_inventory_update.compat.railcraft;

import java.util.Optional;
import mods.railcraft.world.item.component.RailcraftDataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public final class RoutingTitles {
    private RoutingTitles() {}

    public static Optional<String> saved(ItemStack book) {
        if (!ModList.get().getModContainerById("railcraft").orElseThrow().getModInfo()
                .getVersion().toString().equals("1.4.15")) return Optional.empty();
        var content = book.get(RailcraftDataComponents.ROUTING_TABLE_BOOK.get());
        return content == null ? Optional.empty() : content.title();
    }
}
