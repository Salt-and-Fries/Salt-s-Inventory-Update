package com.salts_inventory_update.compat.restrictions.mixin;

import java.util.Map;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Both published tooltips request an absent gold line. Keep user language packs in control. */
@Mixin(ClientLanguage.class)
abstract class GlassBootsTextMixin {
    // First copy is the plain language table. NeoForge also freezes a separate rich Component table.
    @ModifyArg(method = "loadFrom", at = @At(value = "INVOKE",
            target = "Lcom/google/common/collect/ImmutableMap;copyOf(Ljava/util/Map;)Lcom/google/common/collect/ImmutableMap;",
            ordinal = 0, remap = false), index = 0)
    private static Map<String, String> siu$glassBoots(Map<String, String> translations) {
        translations.replace("message.restrictions.glassboots.header",
                "If you were these boots the Attractor, Pusher and One Way will have no effect on you",
                "Glass Boots protect you from the Attractor, Pusher and One Way blocks.");
        translations.putIfAbsent("message.restrictions.glassboots.gold", "Equip in the feet slot.");
        return translations;
    }
}
