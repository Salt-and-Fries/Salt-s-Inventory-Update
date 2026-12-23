package org.siu.fixture;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;

/** Change only the isolated client's live NeoForge config, then restore it before reload. */
public final class TooltipFixture {
    private TooltipFixture() {}

    public static final java.util.List<String> MODES = java.util.List.of(
        "category", "jade", "search", "hidden", "advanced", "jade-advanced");
    private static Boolean originalModName;

    public static void mode(Minecraft mc, String mode) {
        boolean hideTabs = mode.equals("hidden");
        boolean advanced = mode.endsWith("advanced");
        try {
            var config = Class.forName("dev.latvian.mods.betteradvancedtooltips.BATConfig");
            var value = config.getField("removeCreativeTabTooltip").get(config.getField("CONFIG").get(null));
            value.getClass().getMethod("set", Object.class).invoke(value, hideTabs);
            if (((BooleanSupplier) value).getAsBoolean() != hideTabs)
                throw new IllegalStateException("Creative tab option did not change");
            mc.options.advancedItemTooltips = advanced;

            var api = Class.forName("snownee.jade.api.config.IWailaConfig");
            var jade = api.getMethod("get").invoke(null);
            var general = api.getMethod(java.util.Arrays.stream(api.getMethods())
                .anyMatch(method -> method.getName().equals("general")) ? "general" : "getGeneral").invoke(jade);
            var read = general.getClass().getMethod("showItemModNameTooltip");
            if (originalModName == null) originalModName = (boolean) read.invoke(general);
            boolean enabled = mode.equals("reset") ? originalModName : mode.startsWith("jade");
            general.getClass().getMethod("setItemModNameTooltip", boolean.class).invoke(general, enabled);
            if ((boolean) read.invoke(general) != enabled)
                throw new IllegalStateException("Jade mod names unavailable under the selected configuration");
            if (mode.equals("reset")) originalModName = null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change Jade and Better Advanced Tooltips settings", failure);
        }
    }
}
