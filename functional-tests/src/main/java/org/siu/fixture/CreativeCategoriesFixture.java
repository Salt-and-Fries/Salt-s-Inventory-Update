package org.siu.fixture;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Read the native selections, tags and catalogue independently in both clients. */
public final class CreativeCategoriesFixture {
    public static final String FURNITURE = "refurbished_furniture:creative_tab";
    public static final String STARLIGHT = "eternal_starlight:main";

    private CreativeCategoriesFixture() {}

    public static CreativeModeTab tab(String id) {
        var registry = BuiltInRegistries.CREATIVE_MODE_TAB;
        return registry.stream().filter(tab -> id.equals(String.valueOf(registry.getKey(tab)))).findFirst().orElseThrow();
    }

    private static List<?> filters() throws ReflectiveOperationException {
        var type = Class.forName("com.mrcrayfish.furniture.refurbished.client.CreativeFilters");
        var categories = type.getDeclaredField("categories");
        categories.setAccessible(true);
        return (List<?>) categories.get(type.getMethod("get").invoke(null));
    }

    public static Set<Integer> enabled() {
        try {
            var result = new HashSet<Integer>();
            var filters = filters();
            for (int i = 0; i < filters.size(); i++) {
                var category = filters.get(i);
                if ((boolean) category.getClass().getMethod("isEnabled").invoke(category)) result.add(i);
            }
            return result;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Item> expected() {
        try {
            var categories = filters();
            var tags = new HashSet<TagKey<Item>>();
            for (var index : enabled()) {
                var category = categories.get(index);
                tags.add((TagKey<Item>) category.getClass().getMethod("getTag").invoke(category));
            }
            return tab(FURNITURE).getDisplayItems().stream().filter(stack -> tags.stream().anyMatch(stack::is))
                .map(ItemStack::getItem).distinct().toList();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    @SuppressWarnings("unchecked")
    public static Set<Integer> sections() {
        try {
            var type = Class.forName("cn.leolezury.eternalstarlight.common.item.tab.ESCreativeModeTab");
            var group = type.getMethod("byTab", CreativeModeTab.class).invoke(null, tab(STARLIGHT));
            return Set.copyOf((Set<Integer>) type.getMethod("activeSections").invoke(group));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
