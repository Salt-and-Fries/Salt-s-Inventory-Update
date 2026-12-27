package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Change only the isolated client's live config, then restore it before reload. */
public final class TooltipFixture {
    private TooltipFixture() {}

    public static java.util.List<String> modes(boolean withBat) {
        return withBat ? java.util.List.of("category", "jade", "search", "hidden", "advanced", "jade-advanced")
                : java.util.List.of("category", "jade", "search", "advanced", "jade-advanced");
    }
    private static Boolean originalModName;
    private static boolean originalAdvanced, originalTabs;

    private static Object option(String name) throws ReflectiveOperationException {
        var config = Class.forName("dev.latvian.mods.betteradvancedtooltips.BATConfig");
        return config.getField(name).get(config.getField("CONFIG").get(null));
    }

    private static void set(Object option, boolean value) throws ReflectiveOperationException {
        option.getClass().getMethod("set", Object.class).invoke(option, value);
        if (((BooleanSupplier) option).getAsBoolean() != value)
            throw new IllegalStateException("BAT option did not change");
    }

    public enum Detail {
        TAGS("tooltips-tags"), COMPONENTS("tooltips-components"), CAMERA("tooltips-camera");

        public final String label;

        Detail(String label) { this.label = label; }

        public void hold() {
            try {
                var components = option("componentTooltip");
                if (!((BooleanSupplier) components).getAsBoolean()
                        || !((BooleanSupplier) option("tagTooltip")).getAsBoolean())
                    throw new IllegalStateException("Expected publisher defaults for tag and component hints");
                if (this == CAMERA) set(components, false);
                HostedInput.hold(InputConstants.KEY_LSHIFT, true);
                if (this != TAGS) HostedInput.hold(InputConstants.KEY_LALT, true);
            } catch (ReflectiveOperationException failure) {
                release();
                throw new IllegalStateException("Cannot hold BAT tooltip modifiers", failure);
            }
        }

        public void verify(Minecraft mc, ItemStack stack, String version) {
            var lines = Screen.getTooltipFromItem(mc, stack).stream().map(Component::getString).toList();
            long tags = lines.stream().filter(line -> line.contains("minecraft:oak_logs")).count();
            long fuel = lines.stream().filter(line -> line.contains("Fuel:")).count();
            long components = lines.stream().filter(line -> line.contains("max_stack_size")).count();
            if (!lines.contains("minecraft:oak_log") || tags != (this == TAGS ? 1 : 0)
                    || fuel != (this == TAGS && !version.equals("26.3") ? 1 : 0)
                    || components != (this == COMPONENTS ? 1 : 0))
                throw new IllegalStateException(label + " " + lines);
        }

        public void release() {
            try {
                try {
                    if (this != TAGS) HostedInput.hold(InputConstants.KEY_LALT, false);
                } finally {
                    try { HostedInput.hold(InputConstants.KEY_LSHIFT, false); }
                    finally { if (this == CAMERA) set(option("componentTooltip"), true); }
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot release BAT tooltip modifiers", failure);
            }
        }
    }

    /** 26.3 NeoForge distinguishes absent patches, removals, and replacement values. */
    public static boolean patchedDefaults(Minecraft mc, ItemStack original) {
        var copy = original.copy();
        try {
            var type = Class.forName("net.minecraft.core.component.DataComponentType");
            var keys = Class.forName("net.minecraft.core.component.DataComponents");
            ItemStack.class.getMethod("set", type, Object.class)
                    .invoke(copy, keys.getField("MAX_STACK_SIZE").get(null), 32);
            ItemStack.class.getMethod("remove", type).invoke(copy, keys.getField("LORE").get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create component patch", failure);
        }
        var lines = Screen.getTooltipFromItem(mc, copy).stream().map(Component::getString).toList();
        if (lines.stream().filter(s -> s.contains("max_stack_size")).count() != 1
                || lines.stream().noneMatch(s -> s.contains("max_stack_size=32"))
                || lines.stream().filter(s -> s.contains("lore")).count() != 1
                || lines.stream().noneMatch(s -> s.contains("!lore"))
                || lines.stream().filter(s -> s.contains("break_sound=")).count() != 1)
            throw new IllegalStateException("Wrong patched BAT tooltip " + lines);
        return copy.getMaxStackSize() == 32 && original.getMaxStackSize() == 64;
    }

    static Object jadeSettings() throws ReflectiveOperationException {
        var api = Class.forName("snownee.jade.api.config.IWailaConfig");
        var jade = api.getMethod("get").invoke(null);
        return api.getMethod(java.util.Arrays.stream(api.getMethods())
                .anyMatch(method -> method.getName().equals("general")) ? "general" : "getGeneral").invoke(jade);
    }

    public static void mode(Minecraft mc, String mode, boolean withBat) {
        try {
            if (withBat) {
                var value = option("removeCreativeTabTooltip");
                if (originalModName == null) originalTabs = ((BooleanSupplier) value).getAsBoolean();
                set(value, mode.equals("reset") ? originalTabs : mode.equals("hidden"));
            }
            if (originalModName == null) originalAdvanced = mc.options.advancedItemTooltips;
            mc.options.advancedItemTooltips = mode.equals("reset") ? originalAdvanced : mode.endsWith("advanced");

            var general = jadeSettings();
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
