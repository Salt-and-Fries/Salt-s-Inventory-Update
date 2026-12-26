package com.salts_inventory_update.compat.create;

/** Fly's GPU cache must see the original state even when the desktop splits it into regions. */
public interface FlyPartial {
    Object siu$textureOwner();
}
