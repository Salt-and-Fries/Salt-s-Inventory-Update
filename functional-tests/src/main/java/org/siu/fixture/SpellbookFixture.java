package org.siu.fixture;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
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

    private record Spell(String id, int level) {}

    private static Spell first(ItemStack stack) {
        try {
            var type = Class.forName(ROOT + "spells.ISpellContainer");
            var container = type.getMethod("get", ItemStack.class).invoke(null, stack);
            if (container == null || (boolean) type.getMethod("isEmpty").invoke(container)) return new Spell("", 0);
            var first = type.getMethod("getSpellAtIndex", int.class).invoke(container, 0);
            var spell = first.getClass().getMethod("getSpell").invoke(first);
            return new Spell((String) spell.getClass().getMethod("getSpellId").invoke(spell),
                    (int) first.getClass().getMethod("getLevel").invoke(first));
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static final class Cards {
        private ItemStack expected = ItemStack.EMPTY;
        private ItemStack initial = ItemStack.EMPTY;

        public boolean page(Object screen, int offset) {
            try {
                var list = (List<?>) field(screen, "availableSpells");
                int start = (int) field(screen, "scrollOffset");
                if (list.size() <= 4 || start != (offset < 0 ? list.size() - 3 : offset)
                        || (boolean) field(screen, "isScrollbarHeld")) return false;
                for (int i = 0; i < list.size(); i++) {
                    boolean disabled = ((Enum<?>) field(list.get(i), "activityState")).name().equals("DISABLED");
                    if (disabled == (i >= start && i < start + 3)) return false;
                }
                return true;
            } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
        }

        // The card's spellLevel stores a display index. Use the actual ink and
        // publisher rarity rule for the crafted result, then retain the full stack.
        public boolean selected(Object screen, AbstractContainerMenu menu, int offset) {
            if (!page(screen, offset)) return false;
            try {
                var card = ((List<?>) field(screen, "availableSpells")).get(offset);
                var spell = field(card, "spell");
                var stack = menu.getSlot(output(FORGE)).getItem();
                if (field(screen, "selectedSpell") != spell || !scroll(FORGE, stack)) return false;
                var ink = menu.getSlot(36).getItem().getItem();
                var rarity = (Enum<?>) ink.getClass().getMethod("getRarity").invoke(ink);
                var id = (String) spell.getClass().getMethod("getSpellId").invoke(spell);
                int level = (int) spell.getClass().getMethod("getMinLevelForRarity", rarity.getDeclaringClass())
                        .invoke(spell, rarity);
                if (!new Spell(id, level).equals(first(stack))) return false;
                expected = stack.copy();
                if (offset == 0) initial = expected.copy();
                return true;
            } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
        }

        public boolean matches(ItemStack stack) {
            return !expected.isEmpty() && ItemStack.matches(expected, stack);
        }

        /** A different server identity selecting a different recipe in the same physical station. */
        public boolean peer(ServerPlayer user, AbstractContainerMenu owner, Consumer<AbstractContainerMenu> release) {
            try {
                var guest = ServerPeer.at((ServerLevel) user.level(), user,
                        UUID.fromString("3ce7f238-4817-47d5-9731-1ba581ee9345"), "SiuForgePeer");
                var tile = (MenuProvider) owner.getClass().getField("blockEntity").get(owner);
                var other = tile.createMenu(owner.containerId + 1, guest.getInventory(), guest);
                if (other == null) return false;
                int slot = output(FORGE);
                boolean changed;
                try {
                    var recipe = Class.forName(ROOT + "registry.SpellRegistry").getMethod("getSpell", String.class)
                            .invoke(null, first(initial).id);
                    other.getClass().getMethod("setRecipeSpell", Class.forName(ROOT + "spells.AbstractSpell"))
                            .invoke(other, recipe);
                    release.accept(owner);
                    changed = other.stillValid(guest) && field(tile, "menu") == other && !matches(initial)
                            && ItemStack.matches(initial, other.getSlot(slot).getItem())
                            && ItemStack.matches(initial, owner.getSlot(slot).getItem());
                } finally {
                    release.accept(other);
                    other.removed(guest);
                }
                return changed && field(tile, "menu") == owner && matches(owner.getSlot(slot).getItem())
                        && guest.getInventory().isEmpty() && other.getCarried().isEmpty();
            } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
        }
    }

    public static boolean inscribed(AbstractContainerMenu menu) {
        return menu.getSlot(36).hasItem() && first(menu.getSlot(36).getItem()).equals(new Spell(MOD + "firebolt", 1))
                && !menu.getSlot(37).hasItem();
    }

    public static boolean scroll(String label, ItemStack stack) {
        if (stack.getCount() != 1 || !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(MOD + "scroll")) return false;
        var spell = first(stack);
        return FORGE.equals(label) ? spell.level > 0 : spell.equals(new Spell(MOD + "firebolt", ANVIL.equals(label) ? 2 : 1));
    }

    public static boolean complete(String label, Player player, AbstractContainerMenu menu) {
        if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        for (int slot : inputs(label)) if (menu.getSlot(slot).hasItem()) return false;
        if (menu.getSlot(output(label)).hasItem()) return false;
        if (BOOK.equals(label) && (!menu.getSlot(36).hasItem() || first(menu.getSlot(36).getItem()).level != 0)) return false;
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
            return book != null && book.getCount() == 1 && first(book).level == 0
                && (boolean) sources.getMethod("locked", Player.class, String.class, int.class)
                    .invoke(null, player, "spellbook", 0) == locked;
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }
}
