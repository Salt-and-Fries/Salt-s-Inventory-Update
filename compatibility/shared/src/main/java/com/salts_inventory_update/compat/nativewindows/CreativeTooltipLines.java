package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

/** Creative catalog labels added after the upstream ItemTooltipEvent has run. */
final class CreativeTooltipLines {
    record Banner(Component label, CreativeModeTab source) {}

    private CreativeTooltipLines() {}

    static java.util.function.BooleanSupplier hideTabs() {
        try {
            var config = Class.forName("dev.latvian.mods.betteradvancedtooltips.BATConfig");
            var current = config.getField("CONFIG").get(null);
            return (java.util.function.BooleanSupplier) config.getField("removeCreativeTabTooltip").get(current);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Better Advanced Tooltips config", failure);
        }
    }

    static List<Component> decorate(CreativeItem hit, List<Component> nativeLines,
                                    Predicate<CreativeModeTab> searchable, boolean hideTabs,
                                    Banner banner, Stream<TagKey<Item>> itemTags) {
        if (nativeLines.isEmpty() || hit.tab().getType() == CreativeModeTab.Type.CATEGORY) return nativeLines;
        var lines = new ArrayList<>(nativeLines);
        var search = hit.query().strip().toLowerCase(Locale.ROOT);
        if (search.startsWith("#") && searchable.test(hit.tab())) {
            String filter = search.substring(1);
            int separator = filter.indexOf(':');
            String namespace = separator < 0 ? "" : filter.substring(0, separator).strip();
            String path = filter.substring(separator + 1).strip();
            itemTags.forEach(tag -> {
                var id = tag.location();
                if (id.getNamespace().contains(namespace) && id.getPath().contains(path))
                    lines.add(1, Component.literal("#" + id).withStyle(ChatFormatting.DARK_PURPLE));
            });
        }
        // Witchery inserts its group label before vanilla inserts matching tabs.
        if (banner != null) lines.add(1, banner.label().copy().withStyle(ChatFormatting.DARK_PURPLE));
        if (!hideTabs) {
            int position = 1;
            for (var tab : CreativeModeTabs.tabs()) {
                if (!searchable.test(tab) && (tab.contains(hit.stack()) || (banner != null && tab == banner.source())))
                    lines.add(position++, tab.getDisplayName().copy().withStyle(ChatFormatting.BLUE));
            }
        }
        return lines;
    }
}
