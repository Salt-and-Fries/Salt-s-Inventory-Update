package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.nbt.CompoundTag;

/** ClientSyncMessage identifies a location, not the kind of machine that produced it.
 * Use the mandatory keys of the publisher's own snapshot before applying a replacement. */
public final class QuarryUpdates {
    private QuarryUpdates() {}

    public static boolean matches(String block, CompoundTag tag) {
        return switch (block) {
            case "remote_placer" -> tag.contains("mode") && tag.contains("targetPos");
            case "placer_plus" -> tag.contains("mode") && !tag.contains("targetPos");
            case "chunk_marker" -> tag.contains("xDirection") && tag.contains("zDirection");
            case "flexible_marker" -> tag.contains("direction") && tag.contains("min") && tag.contains("max");
            case "marker" -> tag.contains("status");
            case "quarry", "solid_fuel_quarry" -> tag.contains("state") && tag.contains("head");
            case "adv_quarry" -> tag.contains("state") && !tag.contains("head");
            case "adv_pump" -> tag.contains("placeFrame") && tag.contains("deleteFluid");
            case "debug_storage" -> tag.contains("storage");
            case "mover" -> tag.contains("enchantments") || tag.isEmpty();
            default -> true;
        };
    }
}
