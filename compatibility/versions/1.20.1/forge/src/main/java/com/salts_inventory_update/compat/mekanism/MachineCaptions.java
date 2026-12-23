package com.salts_inventory_update.compat.mekanism;

import net.minecraft.network.chat.Component;

/** Only labels from the owning screen are suppressed. Controls may reuse the same translated text. */
public interface MachineCaptions {
    boolean siu$repeatedLabel(Component label);
}
