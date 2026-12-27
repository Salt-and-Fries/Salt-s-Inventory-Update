package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.client.CreativeCatalog;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * A searchable category with publisher-specific ordering. Controls remain ordinary
 * built-in attachments. No callback runs on the global search or player tabs.
 */
public interface DesktopCreativeCategory {
    /** GUI pixels reserved before the category's search editor, including any gap. */
    int controlsWidth();

    /** A cheap client-side value which changes whenever the active order changes. */
    int orderState();

    /**
     * Reorder a private list of borrowed entries. Do not modify or retain any stack.
     * Invoked when the source, query or order changes, never to draw individual cells.
     */
    void reorder(List<ItemStack> items);

    /** Register one owner for a category on the client thread. Close to remove it. */
    static DesktopSubscription register(ResourceKey<CreativeModeTab> tab, DesktopCreativeCategory category) {
        return CreativeCatalog.registerCategory(tab, category);
    }
}
