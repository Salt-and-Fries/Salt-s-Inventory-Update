package com.salts_inventory_update.platform;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.effect.MobEffectInstance;

/** Loader inventory visibility is distinct from HUD icons and particles. Filter before counting
 * overflow so a hidden effect cannot consume a visible row or leak through the extra count. */
public final class InventoryEffects {
    private InventoryEffects() {}

    static Predicate<MobEffectInstance> visible = effect -> true;

    public static List<MobEffectInstance> sorted(Collection<MobEffectInstance> active) {
        var effects = new ArrayList<MobEffectInstance>(active.size());
        for (var effect : active) if (visible.test(effect)) effects.add(effect);
        effects.sort(null);
        return effects;
    }
}
