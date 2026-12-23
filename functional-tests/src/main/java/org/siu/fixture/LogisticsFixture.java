package org.siu.fixture;

import java.util.List;
import net.minecraft.world.item.ItemStack;

/** A normal right-click opens either workbench according to the wrench's stored mode. */
public final class LogisticsFixture {
    public static final String PREFIX = "logisticsnetworks:";
    public static final List<String> HELD = List.of("small_filter", "medium_filter", "big_filter",
            "mod_filter", "name_filter", "pattern_setter", "recipe_card", "clipboard", "mass_placement");

    private LogisticsFixture() {}

    public static String menu(String name) {
        return PREFIX + (name.endsWith("_filter") ? "filter" : name) + "_menu";
    }

    public static String item(String name) {
        return PREFIX + (name.equals("clipboard") || name.equals("mass_placement") ? "wrench" : name);
    }

    public static void configure(String label, ItemStack tool) {
        if (!label.equals("ln-clipboard") && !label.equals("ln-mass_placement")) return;
        try {
            var wrench = tool.getItem().getClass();
            var mode = Class.forName(wrench.getName() + "$Mode");
            var choice = mode.getField(label.equals("ln-clipboard") ? "COPY_PASTE" : "MASS_PLACEMENT").get(null);
            wrench.getMethod("setMode", ItemStack.class, mode).invoke(null, tool, choice);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot configure the Logistics Networks wrench", failure);
        }
    }
}
