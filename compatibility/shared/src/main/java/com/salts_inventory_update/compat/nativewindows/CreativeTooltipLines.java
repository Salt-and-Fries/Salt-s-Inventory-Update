package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import com.mojang.datafixers.util.Either;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

/** Creative catalog labels added after the upstream ItemTooltipEvent has run. */
public final class CreativeTooltipLines {
    private static final ThreadLocal<Labels> CATALOG = new ThreadLocal<>();
    private static final boolean JADE = DesktopEnvironment.isModLoaded("jade");

    record Labels(List<Component> lines, int afterTabs) {
        // Jade only shows the owner when there are more details after the search
        // labels and the tabs themselves don't already identify that mod.
        boolean needsOwner(Component label) {
            if (afterTabs == 0 || afterTabs >= lines.size() || label == null) return false;
            String name = label.getString().toLowerCase(Locale.ROOT);
            for (int tab = 1; tab < afterTabs; tab++) {
                if (lines.get(tab).getString().toLowerCase(Locale.ROOT).startsWith(name)) return false;
            }
            return true;
        }

        void render(java.util.function.Consumer<List<Component>> sink) {
            if (!JADE || afterTabs == 0) {
                sink.accept(lines);
                return;
            }
            var previous = CATALOG.get();
            CATALOG.set(this);
            try {
                sink.accept(lines);
            } finally {
                if (previous == null) CATALOG.remove();
                else CATALOG.set(previous);
            }
        }
    }

    /** NeoForge preserves the original Component references when gathering tooltip elements.
     * Match the exact title and last tab, so another mod's nested tooltip is never rearranged. */
    public static boolean insertJadeName(List<Object> elements, Object entry) {
        var current = CATALOG.get();
        if (current == null || !(entry instanceof Either<?, ?> insert)
                || !(insert.left().orElse(null) instanceof Component label)) return false;
        var lines = current.lines();
        boolean title = false;
        for (int i = 0; i < elements.size(); i++) {
            if (!(elements.get(i) instanceof Either<?, ?> line)) continue;
            Object text = line.left().orElse(null);
            if (text == lines.get(0)) title = true;
            if (!title || text != lines.get(current.afterTabs() - 1)) continue;
            if (current.needsOwner(label)) elements.add(i + 1, entry);
            return true;
        }
        return false;
    }

    record Banner(Component label, CreativeModeTab source) {}

    private CreativeTooltipLines() {}

    static java.util.function.BooleanSupplier hideTabs() {
        return batOption("removeCreativeTabTooltip");
    }

    static java.util.function.BooleanSupplier batOption(String key) {
        try {
            var config = Class.forName("dev.latvian.mods.betteradvancedtooltips.BATConfig");
            var current = config.getField("CONFIG").get(null);
            return (java.util.function.BooleanSupplier) config.getField(key).get(current);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Better Advanced Tooltips config", failure);
        }
    }

    static Labels decorate(CreativeItem hit, List<Component> nativeLines,
                           Predicate<CreativeModeTab> searchable, boolean hideTabs, Banner banner) {
        if (nativeLines.isEmpty() || hit.tab().getType() == CreativeModeTab.Type.CATEGORY) return new Labels(nativeLines, 0);
        var lines = new ArrayList<>(nativeLines);
        var search = hit.query().strip().toLowerCase(Locale.ROOT);
        if (search.startsWith("#") && searchable.test(hit.tab())) {
            String filter = search.substring(1);
            int separator = filter.indexOf(':');
            String namespace = separator < 0 ? "" : filter.substring(0, separator).strip();
            String path = filter.substring(separator + 1).strip();
            BuiltInRegistries.ITEM.wrapAsHolder(hit.stack().getItem()).tags().forEach(tag -> {
                var id = tag.location();
                if (id.getNamespace().contains(namespace) && id.getPath().contains(path))
                    lines.add(1, Component.literal("#" + id).withStyle(ChatFormatting.DARK_PURPLE));
            });
        }
        // Witchery inserts its group label before vanilla inserts matching tabs.
        if (banner != null) lines.add(1, banner.label().copy().withStyle(ChatFormatting.DARK_PURPLE));
        int position = 1;
        if (!hideTabs) {
            for (var tab : CreativeModeTabs.tabs()) {
                if (!searchable.test(tab) && (tab.contains(hit.stack()) || (banner != null && tab == banner.source())))
                    lines.add(position++, tab.getDisplayName().copy().withStyle(ChatFormatting.BLUE));
            }
        }
        return new Labels(lines, position);
    }
}
