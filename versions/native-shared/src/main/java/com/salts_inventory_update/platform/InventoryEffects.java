package com.salts_inventory_update.platform;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;

/** Loader inventory visibility is distinct from HUD icons and particles. Filter before counting
 * overflow so a hidden effect cannot consume a visible row or leak through the extra count. */
public final class InventoryEffects {
    private InventoryEffects() {}

    static Predicate<MobEffectInstance> visible = effect -> true;

    /** Reserve space for the localized level even when a mod supplies a long name. */
    public static Component name(Font font, Component base, int amplifier, int width) {
        boolean numbered = amplifier >= 1 && amplifier <= 9;
        String level = numbered ? " " + Component.translatable("enchantment.level." + (amplifier + 1)).getString() : "";
        int available = numbered ? width - font.width(level) : width;
        if (font.width(base) > available) {
            String prefix = font.plainSubstrByWidth(base.getString(), Math.max(0, available - font.width("...")));
            return Component.literal(prefix).append("...").append(level);
        }
        return numbered ? base.copy().append(level) : base;
    }

    public static List<MobEffectInstance> sorted(Collection<MobEffectInstance> active) {
        var effects = new ArrayList<MobEffectInstance>(active.size());
        for (var effect : active) if (visible.test(effect)) effects.add(effect);
        effects.sort(null);
        return effects;
    }
}
