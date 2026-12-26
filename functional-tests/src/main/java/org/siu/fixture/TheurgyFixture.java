package org.siu.fixture;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Exercise both generations through the published filter UI and inspect the recreated menu. */
public record TheurgyFixture(boolean list, boolean modern) {
    public static TheurgyFixture of(String name, String version) {
        return new TheurgyFixture(name.equals("theurgy-list_filter"), !version.equals("1.21.1"));
    }

    public int modeX() { return list ? 27 : 74; }
    public int modeY() { return list ? 83 : 70; }
    public int addX() { return modern ? 198 : 191; }
    public int confirmX() { return list ? 190 : 217; }

    public static List<String> tabItems(String version) {
        // The 26.x tab emits the book after the repeated filter pair.
        return version.equals("1.21.1") ? List.of("list_filter", "attribute_filter")
            : List.of("list_filter", "attribute_filter", "the_hermetica");
    }

    public static boolean singleEntry(String path) {
        var tab = CreativeSectionsFixture.tab("theurgy");
        return tab.getDisplayItems().stream().filter(stack -> stack.getCount() == 1
            && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("theurgy:" + path)).count() == 1;
    }

    public static void prepare(Player player) {
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
    }

    public static Slot source(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.container instanceof Inventory && slot.getContainerSlot() == 9)
                .findFirst().orElseThrow();
    }

    public static Slot reference(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> !(slot.container instanceof Inventory)).findFirst().orElseThrow();
    }

    public static boolean sampled(AbstractContainerMenu menu) {
        ItemStack sample = reference(menu).getItem();
        return sample.is(Items.COAL) && sample.getCount() == 1;
    }

    private Object read(Object owner, String property) {
        try {
            return modern ? owner.getClass().getMethod(property).invoke(owner)
                          : owner.getClass().getField(property).get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing filter control " + property, failure);
        }
    }

    public boolean switched(AbstractContainerMenu menu) {
        if (list) return Boolean.TRUE.equals(read(menu, "isDenyList"));
        return ((Enum<?>) read(menu, modern ? "mode" : "filterMode")).name()
                .equals(modern ? "MATCH_ALL" : "ACCEPT_LIST_AND");
    }

    public boolean hasRule(AbstractContainerMenu menu) {
        List<?> rules = (List<?>) (modern ? read(read(menu, "state"), "rules") : read(menu, "selectedAttributes"));
        return rules.size() == 1;
    }

    public boolean saved(AbstractContainerMenu menu, Player player) {
        var stack = player.getInventory().getItem(9);
        return stack.is(Items.COAL) && stack.getCount() == 3 && menu.getCarried().isEmpty()
                && switched(menu) && (list ? sampled(menu) : hasRule(menu));
    }
}
