package com.salts_inventory_update.compat.modelfix;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionFlag;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.gui.controllers.string.number.DoubleFieldController;
import java.text.NumberFormat;
import net.mehvahdjukaar.modelfix.ModelFix;
import net.mehvahdjukaar.modelfix.moonlight_configs.fabric.ConfigSubCategory;
import net.mehvahdjukaar.modelfix.moonlight_configs.fabric.FabricConfigSpec;
import net.mehvahdjukaar.modelfix.moonlight_configs.fabric.values.DoubleConfigValue;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ModelFixEditor {
    private ModelFixEditor() {}

    public static Screen open(Screen parent) {
        var spec = (FabricConfigSpec) ModelFix.config;
        // YACL's default label uses two decimals and the focused editor uses three.
        // Both would silently round the publisher's 0.0001 and 0.0099 defaults.
        var precision = NumberFormat.getNumberInstance();
        precision.setGroupingUsed(false);
        precision.setMaximumFractionDigits(340);
        var editor = YetAnotherConfigLib.createBuilder().title(spec.getName()).save(spec::saveConfig);
        for (var entry : spec.getMainEntry().getEntries()) {
            var group = (ConfigSubCategory) entry;
            var tab = ConfigCategory.createBuilder().name(label(group.getName()));
            for (var child : group.getEntries()) {
                var value = (DoubleConfigValue) child;
                tab.option(Option.<Double>createBuilder().name(label(value.getName()))
                        .description(OptionDescription.of(label(value.getName() + ".description")))
                        .binding(value.getDefaultValue(), value, value::set)
                        .controller(option -> () -> new DoubleFieldController(option, value.getMin(), value.getMax(),
                                number -> Component.literal(precision.format(number))) {
                            @Override public String getString() { return precision.format(option().pendingValue()); }
                        })
                        .flag(OptionFlag.ASSET_RELOAD).build());
            }
            editor.category(tab.build());
        }
        return editor.build().generateScreen(parent);
    }

    private static Component label(String key) {
        return Component.translatable("salts_inventory_compat.modelfix." + key);
    }
}
