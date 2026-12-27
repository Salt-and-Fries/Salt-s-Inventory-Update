package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

/** In 1.21.1 Jade skips its ordinary owner line when viewing Creative search. */
final class JadeContext {
    private static final Method HIDE = findSuppression();

    private static Method findSuppression() {
        if (!DesktopEnvironment.isModLoaded("jade")) return null;
        try {
            return Class.forName("snownee.jade.JadeClient").getMethod("hideModNameIn", Item.TooltipContext.class);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Jade tooltip context hook", failure);
        }
    }

    static Item.TooltipContext create(Minecraft mc, CreativeModeTab tab) {
        var context = Item.TooltipContext.of(mc.level);
        if (HIDE != null && tab.getType() != CreativeModeTab.Type.CATEGORY) {
            try { HIDE.invoke(null, context); }
            catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot set Jade tooltip context", failure);
            }
        }
        return context;
    }
}
