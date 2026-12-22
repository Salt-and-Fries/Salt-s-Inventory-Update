package org.siu.fixture;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;

/** Change only the isolated client's live NeoForge config, then restore it before reload. */
public final class TooltipFixture {
    private TooltipFixture() {}

    public static void mode(Minecraft mc, boolean hideTabs, boolean advanced) {
        try {
            var config = Class.forName("dev.latvian.mods.betteradvancedtooltips.BATConfig");
            var value = config.getField("removeCreativeTabTooltip").get(config.getField("CONFIG").get(null));
            value.getClass().getMethod("set", Object.class).invoke(value, hideTabs);
            if (((BooleanSupplier) value).getAsBoolean() != hideTabs)
                throw new IllegalStateException("Creative tab option did not change");
            mc.options.advancedItemTooltips = advanced;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot update Better Advanced Tooltips config", failure);
        }
    }
}
