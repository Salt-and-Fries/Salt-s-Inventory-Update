package org.siu.fixture;

import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Real spell data, an equipped Curio and native station inputs on both supported releases. */
public final class SpellbookFixture {
    private static final String ROOT = "io.redspace.ironsspellbooks.api.";
    private static final String MOD = "irons_spellbooks:";
    public static final String BOOK = "spells-inscription";
    public static final String FORGE = "spells-forge";
    private static final String ANVIL = "spells-anvil";

    public static final String PAGE = MOD + "eldritch_manuscript";
    public static final String RESEARCH = "io.redspace.ironsspellbooks.gui.EldritchResearchScreen";

    private SpellbookFixture() {}

    public static void manuscript(ServerPlayer player, Item page) {
        player.getInventory().clearContent();
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(page));
        player.inventoryMenu.broadcastFullState();
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        var field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    /** Click the center of the first visible node at the original unpanned offset.
     * Releasing before 16 ticks must cancel learning and keep the manuscript. */
    public static void cancel(Object screen, BiConsumer<Integer, Integer> tap) {
        try {
            var node = ((List<?>) field(screen, "nodes")).get(0);
            tap.accept((int) field(node, "x") + 8, (int) field(node, "y") + 8);
            if ((int) field(screen, "heldSpellIndex") != 0 || (boolean) field(screen, "isMouseHoldingSpell")
                    || (boolean) field(screen, "isMouseDragging"))
                throw new IllegalStateException("Eldritch node did not receive press and release");
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static void seed(ServerPlayer player, String label, Function<String, Item> item) {
        var inventory = player.getInventory();
        inventory.clearContent();
        try {
            if (FORGE.equals(label)) {
                inventory.setItem(9, new ItemStack(item.apply(MOD + "legendary_ink")));
                inventory.setItem(10, new ItemStack(Items.PAPER));
                inventory.setItem(11, new ItemStack(Items.BLAZE_ROD));
            } else {
                var scroll = new ItemStack(item.apply(MOD + "scroll"));
                var spell = Class.forName(ROOT + "registry.SpellRegistry").getMethod("getSpell", String.class)
                    .invoke(null, MOD + "firebolt");
                Class.forName(ROOT + "spells.ISpellContainer").getMethod("createScrollContainer",
                    Class.forName(ROOT + "spells.AbstractSpell"), int.class, ItemStack.class).invoke(null, spell, 1, scroll);
                inventory.setItem(9, scroll);
                if (ANVIL.equals(label)) {
                    var rarity = (Enum<?>) spell.getClass().getMethod("getRarity", int.class).invoke(spell, 2);
                    inventory.setItem(10, new ItemStack(item.apply(MOD + rarity.name().toLowerCase(Locale.ROOT) + "_ink")));
                } else {
                    var book = new ItemStack(item.apply(MOD + "copper_spell_book"));
                    book.getItem().getClass().getMethod("initializeSpellContainer", ItemStack.class)
                        .invoke(book.getItem(), book);
                    Class.forName(ROOT + "util.Utils").getMethod("setPlayerSpellbookStack", Player.class, ItemStack.class)
                        .invoke(null, player, book);
                }
            }
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
        player.inventoryMenu.broadcastFullState();
    }

    public static int[] inputs(String label) {
        return switch (label) {
            case ANVIL -> new int[]{0, 1};
            case BOOK -> new int[]{37};
            case FORGE -> new int[]{36, 37, 38};
            default -> throw new IllegalArgumentException(label);
        };
    }

    public static int output(String label) {
        return switch (label) {
            case ANVIL -> 2;
            case BOOK -> 38;
            case FORGE -> 39;
            default -> throw new IllegalArgumentException(label);
        };
    }

    private static int firstLevel(ItemStack stack) {
        try {
            var type = Class.forName(ROOT + "spells.ISpellContainer");
            var container = type.getMethod("get", ItemStack.class).invoke(null, stack);
            if (container == null || (boolean) type.getMethod("isEmpty").invoke(container)) return 0;
            var first = type.getMethod("getSpellAtIndex", int.class).invoke(container, 0);
            return (int) first.getClass().getMethod("getLevel").invoke(first);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static boolean inscribed(AbstractContainerMenu menu) {
        return menu.getSlot(36).hasItem() && firstLevel(menu.getSlot(36).getItem()) == 1 && !menu.getSlot(37).hasItem();
    }

    public static boolean scroll(String label, ItemStack stack) {
        if (stack.getCount() != 1 || !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(MOD + "scroll")) return false;
        int level = firstLevel(stack);
        return FORGE.equals(label) ? level > 0 : level == (ANVIL.equals(label) ? 2 : 1);
    }

    public static boolean complete(String label, Player player, AbstractContainerMenu menu) {
        if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        for (int slot : inputs(label)) if (menu.getSlot(slot).hasItem()) return false;
        if (menu.getSlot(output(label)).hasItem()) return false;
        if (BOOK.equals(label) && (!menu.getSlot(36).hasItem() || firstLevel(menu.getSlot(36).getItem()) != 0)) return false;
        for (int i = 0; i < 36; ++i) {
            var stack = player.getInventory().getItem(i);
            if (i == 9 ? !scroll(label, stack) : !stack.isEmpty()) return false;
        }
        return true;
    }

    public static boolean equipped(ServerPlayer player, boolean locked) {
        try {
            var book = (ItemStack) Class.forName(ROOT + "util.Utils").getMethod("getPlayerSpellbookStack", Player.class)
                .invoke(null, player);
            var sources = Class.forName("com.salts_inventory_update.compat.curios.CurioItemSources");
            return book != null && book.getCount() == 1 && firstLevel(book) == 0
                && (boolean) sources.getMethod("locked", Player.class, String.class, int.class)
                    .invoke(null, player, "spellbook", 0) == locked;
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }
}
