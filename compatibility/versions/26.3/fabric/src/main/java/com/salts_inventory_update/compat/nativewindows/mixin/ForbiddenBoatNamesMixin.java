package com.salts_inventory_update.compat.nativewindows.mixin;

import java.util.Map;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Forbidden & Arcanus 2.8.0 registers these entities in 26.3 but only names their items. */
@Mixin(ClientLanguage.class)
abstract class ForbiddenBoatNamesMixin {
    // Resolve once after the selected language and all resource overrides, before freezing the map.
    @ModifyArg(method = "loadFrom", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;copyOf(Ljava/util/Map;)Ljava/util/Map;", remap = false), index = 0)
    private static Map<String, String> siu$boatNames(Map<String, String> translations) {
        for (String name : new String[]{"aurum_boat", "aurum_chest_boat", "edelwood_boat", "edelwood_chest_boat"}) {
            String item = translations.get("item.forbidden_arcanus." + name);
            if (item != null && !item.isBlank()) translations.putIfAbsent("entity.forbidden_arcanus." + name, item);
        }
        return translations;
    }
}
