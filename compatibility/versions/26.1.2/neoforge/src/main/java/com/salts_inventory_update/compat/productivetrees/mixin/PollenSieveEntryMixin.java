package com.salts_inventory_update.compat.productivetrees.mixin;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.BookContentsBuilder", remap = false)
abstract class PollenSieveEntryMixin {
    // One stale spotlight breaks the entire guide. Keep the publisher's localization,
    // recipe ID and mod flag and leave corrected or customized entries alone.
    @ModifyExpressionValue(method = "loadEntry", at = @At(value = "INVOKE",
            target = "Lcom/google/gson/JsonElement;getAsJsonObject()Lcom/google/gson/JsonObject;"))
    private static JsonObject siu$pollenSieve(JsonObject entry,
            @Local(argsOnly = true, ordinal = 0) Identifier id) {
        if (!id.getNamespace().equals("productivetrees") || !id.getPath().equals("stuff/pollen_sieve")) return entry;
        String current = "productivelib:upgrade_pollen_sieve";
        if (!BuiltInRegistries.ITEM.containsKey(Identifier.parse(current))) return entry;
        JsonObject copy = entry.deepCopy();
        siu$replaceOldItem(copy, "icon", current);
        if (copy.get("pages") instanceof JsonArray pages) {
            for (JsonElement page : pages) {
                if (page instanceof JsonObject object) siu$replaceOldItem(object, "item", current);
            }
        }
        return copy;
    }

    private static void siu$replaceOldItem(JsonObject data, String key, String current) {
        JsonElement old = data.get(key);
        if (old != null && old.isJsonPrimitive() && "productivetrees:upgrade_pollen_sieve".equals(old.getAsString()))
            data.addProperty(key, current);
    }
}
