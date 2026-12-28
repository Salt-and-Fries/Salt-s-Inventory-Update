package com.salts_inventory_update.compat.modelfix;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionFlag;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.DoubleFieldControllerBuilder;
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
        var editor = YetAnotherConfigLib.createBuilder().title(spec.getName()).save(spec::saveConfig);
        for (var entry : spec.getMainEntry().getEntries()) {
            var group = (ConfigSubCategory) entry;
            var tab = ConfigCategory.createBuilder().name(label(group.getName()));
            for (var child : group.getEntries()) {
                var value = (DoubleConfigValue) child;
                tab.option(Option.<Double>createBuilder().name(label(value.getName()))
                        .description(OptionDescription.of(label(value.getName() + ".description")))
                        .binding(value.getDefaultValue(), value, value::set)
                        .controller(option -> DoubleFieldControllerBuilder.create(option)
                                .range(value.getMin(), value.getMax()))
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
