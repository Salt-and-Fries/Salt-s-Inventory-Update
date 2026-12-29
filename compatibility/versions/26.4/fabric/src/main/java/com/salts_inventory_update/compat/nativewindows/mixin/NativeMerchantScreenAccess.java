package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The merchant screen owns both its selected offer and its pixel scroll position. */
@Mixin(MerchantScreen.class)
public interface NativeMerchantScreenAccess {
    @Accessor("selectedOfferIndex") int salts_inventory_compat$selectedOffer();
    @Accessor("selectedOfferIndex") void salts_inventory_compat$selectedOffer(int index);
    @Accessor("hasSelectedTrade") void salts_inventory_compat$hasSelectedTrade(boolean selected);
    @Accessor("tradeArea") ScrollableLayout salts_inventory_compat$tradeArea();
}
