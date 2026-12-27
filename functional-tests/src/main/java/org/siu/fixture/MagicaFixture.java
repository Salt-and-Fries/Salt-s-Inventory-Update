package org.siu.fixture;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The fixture unlocks magic on the logical server through each release's own API. */
public final class MagicaFixture {
    public static final String BAG = "arsmagicalegacy:rune_bag";
    public static final String BOOK = "arsmagicalegacy:spell_book";
    public static final String ARCANE = "arsmagicalegacy:arcane_spell_book";
    public static final String TABLE = "arsmagicalegacy:inscription_table";
    public static final String OBELISK = "arsmagicalegacy:obelisk";
    public static final String FUEL = "arsmagicalegacy:vinteum_dust";

    public static final String RIFT = "arsmagicalegacy:rift";
    public static final String SPELL = "arsmagicalegacy:spell";
    private static final String LEGACY = "com.github.minecraftschurlimods.arsmagicalegacy.";
    private static final String MODERN = "at.minecraftschurli.mods.arsmagicalegacy.";

    private MagicaFixture() {}

    public static String insert(String version, String id) {
        return id.equals(BAG) ? version.equals("1.20.1") ? "arsmagicalegacy:white_rune" : "arsmagicalegacy:black_rune"
                : SPELL;
    }

    public static boolean book(String id) { return BOOK.equals(id) || ARCANE.equals(id); }

    public static void held(ServerPlayer player, String version, String id, Function<String, Item> items) {
        unlock(player, version);
        player.getInventory().setItem(9, book(id) ? scroll(version, items.apply(SPELL))
                : new ItemStack(items.apply(insert(version, id))));
    }

    /** Build Self + Rift using the registered shapes and component. The book and cast
     * exercise the same data through the publisher's own spell decoder. */
    private static ItemStack scroll(String version, Item item) {
        var stack = new ItemStack(item);
        boolean legacy = version.equals("1.20.1");
        String root = legacy ? LEGACY : MODERN;
        String api = root + "api.spell.";
        try {
            var parts = Class.forName(root + (legacy ? "common.init.AMSpellParts" : "init.AMSpells"));
            Object self = ((Supplier<?>)parts.getField("SELF").get(null)).get();
            Object rift = ((Supplier<?>)parts.getField("RIFT").get(null)).get();
            var group = Class.forName(api + (legacy ? "ShapeGroup" : "SpellShapeGroup"));
            var grammar = Class.forName(api + (legacy ? "SpellStack" : "SpellGrammar"));
            Object shape = group.getMethod("of", List.class).invoke(null, List.of(self));
            Object component = grammar.getMethod("of", List.class).invoke(null, List.of(rift));
            var spell = Class.forName(legacy ? root + "common.spell.Spell" : api + "Spell");
            if (legacy) {
                var helper = Class.forName(root + "common.spell.SpellHelper");
                var access = helper.getMethod("instance").invoke(null);
                var value = spell.getConstructor(List.class, grammar, CompoundTag.class)
                        .newInstance(List.of(shape), component, new CompoundTag());
                helper.getMethod("setSpell", ItemStack.class, Class.forName(api + "ISpell")).invoke(access, stack, value);
                helper.getMethod("setSpellName", ItemStack.class, String.class).invoke(access, stack, "Rift");
                var key = Class.forName("net.minecraft.resources.ResourceLocation");
                var icon = key.getConstructor(String.class, String.class).newInstance("arsmagicalegacy", "heart_royal_3");
                helper.getMethod("setSpellIcon", ItemStack.class, key).invoke(access, stack, icon);
            } else {
                var data = Class.forName(api + "SpellDataComponentMap");
                var key = Class.forName("net.minecraft.resources.Identifier");
                var icon = key.getMethod("fromNamespaceAndPath", String.class, String.class)
                        .invoke(null, "arsmagicalegacy", "heart_royal_3");
                var value = spell.getConstructor(Optional.class, Optional.class, List.class, int.class, grammar, data)
                        .newInstance(Optional.of(Component.literal("Rift")), Optional.of(icon), List.of(shape), 0,
                                component, data.getField("EMPTY").get(null));
                var type = ((Supplier<?>) Class.forName(root + "init.AMDataComponents").getField("SPELL").get(null)).get();
                ItemStack.class.getMethod("set", Class.forName("net.minecraft.core.component.DataComponentType"), Object.class)
                        .invoke(stack, type, value);
            }
            return stack;
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot create Self + Rift", ex);
        }
    }

    public static void rift(ServerPlayer player, String version, Item spell) {
        unlock(player, version);
        try {
            boolean legacy = version.equals("1.20.1");
            var mana = legacy ? Class.forName(LEGACY + "common.magic.ManaHelper").getMethod("instance")
                    : Class.forName(MODERN + "api.ArsMagicaApi").getMethod("manaHelper");
            var helper = mana.invoke(null);
            var limit = mana.getReturnType().getMethod("getMaxMana", LivingEntity.class);
            mana.getReturnType().getMethod("setMana", LivingEntity.class, limit.getReturnType())
                    .invoke(helper, player, limit.invoke(helper, player));
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot fill mana", ex);
        }
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, scroll(version, spell));
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 3));
        player.inventoryMenu.broadcastFullState();
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, Block block,
                             String id, String version) {
        unlock(player, version);
        player.getInventory().clearContent();
        if (TABLE.equals(id)) learn(player, version);
        player.inventoryMenu.broadcastFullState();
        var state = block.defaultBlockState();
        // Face the player west of the controller. Facing north puts the
        // left half directly in the ray to the right half when reopening.
        if (TABLE.equals(id)) state = block.getStateDefinition().getPossibleStates().stream()
                .filter(s -> s.getProperties().stream().anyMatch(p -> p.getName().equals("half")
                        && s.getValue(p).toString().equalsIgnoreCase("right"))).findFirst().orElseThrow()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST);
        level.setBlock(pos, state, 3);
        block.setPlacedBy(level, pos, state, player, new ItemStack(block.asItem()));
    }

    private static void learn(ServerPlayer player, String version) {
        try {
            if (version.equals("1.20.1")) {
                var type = Class.forName(LEGACY + "common.skill.SkillHelper");
                type.getMethod("learnAll", Player.class, RegistryAccess.class)
                        .invoke(type.getMethod("instance").invoke(null), player, player.level().registryAccess());
            } else {
                var helper = Class.forName(MODERN + "api.ArsMagicaApi").getMethod("magicHelper");
                helper.getReturnType().getMethod("learnAll", Player.class).invoke(helper.invoke(null), player);
            }
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot grant the inscription skills", ex);
        }
    }

    private static Object read(Object owner, String method) {
        try {
            return owner.getClass().getMethod(method).invoke(owner);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Missing " + method + " on " + owner, ex);
        }
    }

    private static Object field(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Missing inscription area " + name, ex);
        }
    }

    public static void filter(Screen target, Object table, String version, String term) {
        try {
            CreativeInput.replace(target, (EditBox) field(table, "searchBar"), term, version.equals("1.20.1"));
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot filter inscription skills", ex);
        }
    }

    public static void drag(Screen target, String version, int left, int top, boolean self) {
        HostedInput.dragFromItem(target, version, left + 50, top + 14, left + (self ? 28 : 50), top + (self ? 115 : 152));
    }

    private static boolean id(Object part, boolean legacy, String expected) {
        Object key = legacy ? read(part, "getId") : read(read(part, "getKey"), "identifier");
        return key.toString().equals("arsmagicalegacy:" + expected);
    }

    private static boolean piece(Object area, boolean legacy, String expected) {
        var entries = (List<?>) read(area, "getVisible");
        return entries.size() == 1 && id(read(entries.get(0), legacy ? "getPart" : "getSkill"), legacy, expected);
    }

    public static boolean found(Object table, String version, String term) {
        return piece(field(table, "sourceArea"), version.equals("1.20.1"), term);
    }

    public static boolean arranged(Object table, String version, boolean complete) {
        boolean legacy = version.equals("1.20.1");
        var groups = legacy ? read(field(table, "shapeGroupArea"), "getShapeGroups") : read(table, "getShapeGroupAreas");
        var grammar = field(table, legacy ? "spellGrammarArea" : "grammarArea");
        return field(table, "dragged") == null && piece(((List<?>) groups).get(0), legacy, "self")
                && (complete ? piece(grammar, legacy, "rift") : ((List<?>) read(grammar, "getVisible")).isEmpty())
                && ((EditBox) field(table, "nameBar")).getValue().equals("Arcana");
    }

    public static boolean saved(ServerLevel level, BlockPos pos, String version) {
        var table = level.getBlockEntity(pos);
        if (table == null || !named(level, pos, version)) return false;
        boolean legacy = version.equals("1.20.1");
        var recipe = read(table, legacy ? "getSpellRecipe" : "getMenuData");
        if (recipe == null) return false;
        var groups = (List<?>) read(recipe, "shapeGroups");
        if (groups.isEmpty()) return false;
        for (int i = 0; i < groups.size(); i++) {
            var entries = (List<?>) (legacy ? read(groups.get(i), "parts") : groups.get(i));
            if (i == 0 ? entries.size() != 1 || !id(entries.get(0), legacy, "self") : !entries.isEmpty()) return false;
        }
        var grammar = (List<?>) (legacy ? read(read(recipe, "spellStack"), "parts") : read(recipe, "grammar"));
        return grammar.size() == 1 && id(grammar.get(0), legacy, "rift");
    }

    public static void fuel(ServerPlayer player, AbstractContainerMenu menu, Item fuel) {
        player.getInventory().setItem(9, new ItemStack(Items.STONE));
        player.getInventory().setItem(10, new ItemStack(fuel, 2));
        player.inventoryMenu.broadcastFullState();
        menu.broadcastChanges();
    }

    public static boolean burning(Player player, AbstractContainerMenu menu, Item fuel, ItemStack cursor) {
        var slot = menu.getSlot(0);
        return cursor.isEmpty() && slot.getItem().is(fuel) && slot.getItem().getCount() == 1
                && !slot.mayPlace(new ItemStack(Items.STONE)) && player.getInventory().countItem(Items.STONE) == 1
                && player.getInventory().countItem(fuel) == 0 && (boolean) read(menu, "isLit")
                && (int) read(menu, "getLitProgress") > 0;
    }

    public static boolean named(ServerLevel level, BlockPos pos, String version) {
        var table = level.getBlockEntity(pos);
        if (table == null) return false;
        try {
            Object value;
            if (version.equals("1.20.1")) {
                value = table.getClass().getMethod("getSpellName").invoke(table);
            } else {
                var data = table.getClass().getMethod("getMenuData").invoke(table);
                value = ((java.util.Optional<?>) data.getClass().getMethod("name").invoke(data)).orElse(null);
            }
            return value instanceof net.minecraft.network.chat.Component name && name.getString().equals("Arcana");
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot inspect native inscription", ex);
        }
    }

    private static void unlock(ServerPlayer player, String version) {
        try {
            if (version.equals("1.20.1")) {
                Class<?> api = Class.forName(LEGACY + "common.magic.MagicHelper");
                Object helper = api.getMethod("instance").invoke(null);
                if (!(boolean) api.getMethod("knowsMagic", Player.class).invoke(helper, player))
                    api.getMethod("setLevel", Player.class, int.class).invoke(helper, player, 30);
            } else {
                var api = Class.forName(MODERN + "api.ArsMagicaApi");
                var access = api.getMethod("magicHelper");
                Object helper = access.invoke(null);
                Class<?> type = access.getReturnType();
                if (!(boolean) type.getMethod("knowsMagic", Player.class).invoke(helper, player)) {
                    type.getMethod("initiateMagic", Player.class).invoke(helper, player);
                    type.getMethod("setLevel", Player.class, int.class).invoke(helper, player, 30);
                }
            }
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Failed to initiate magic", ex);
        }
    }
}
