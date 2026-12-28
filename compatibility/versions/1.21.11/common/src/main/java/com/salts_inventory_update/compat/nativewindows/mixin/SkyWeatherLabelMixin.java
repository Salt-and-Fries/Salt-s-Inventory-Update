package com.salts_inventory_update.compat.nativewindows.mixin;

import java.util.Map;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ClientLanguage.class)
abstract class SkyWeatherLabelMixin {
    // 2.0.16-alpha labels two different toggles "Disable Custom Skies". Match
    // only the duplicate English pair after all resource packs have loaded.
    @ModifyArg(method = "loadFrom", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;copyOf(Ljava/util/Map;)Ljava/util/Map;", remap = false), index = 0)
    private static Map<String, String> siu$weatherLabel(Map<String, String> translations) {
        if ("Disable Custom Skies".equals(translations.get("config.sky_aesthetics.disableCustomSkies"))) {
            translations.replace("config.sky_aesthetics.disableCustomWeather", "Disable Custom Skies", "Disable Custom Weather");
        }
        return translations;
    }
}
