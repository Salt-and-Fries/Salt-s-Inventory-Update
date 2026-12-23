package org.siu.fixture;

import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Real input stacks generated against the live server's dynamic rarity and gem registries. */
public final class ApothFixture {
    private ApothFixture() {}

    public static int cell(String label) {
        return switch (label) {
            case "apoth-library", "apoth-ender_library" -> 2; // item filter
            case "apoth-gem_case", "apoth-ender_gem_case", "apoth-fletching" -> 1;
            default -> 0;
        };
    }

    public static boolean table(String label) {
        return label.equals("apoth-table") || label.equals("apoth-raven") || label.equals("apoth-vanilla");
    }

    public static void seed(String label, ServerPlayer player, AbstractContainerMenu menu, String version) {
        ItemStack stack = switch (label) {
            case "apoth-salvaging_table", "apoth-augmenting_table" -> affix(player, version);
            case "apoth-gem_cutting_table" -> gem(version);
            case "apoth-fletching" -> new ItemStack(Items.FEATHER);
            default -> new ItemStack(Items.DIAMOND_SWORD);
        };
        var slot = menu.getSlot(cell(label));
        if (slot.hasItem() || stack.isEmpty() || !slot.mayPlace(stack))
            throw new IllegalArgumentException("Expected accepted empty " + label + " input for " + stack);
        if (table(label)) player.giveExperienceLevels(40);
        slot.set(stack);
        menu.broadcastChanges();
    }

    public static boolean ready(String label, AbstractContainerMenu menu) {
        var stack = menu.getSlot(cell(label)).getItem();
        if (stack.isEmpty() || stack.getCount() != 1) return false;
        if (label.equals("apoth-fletching")) return stack.is(Items.FEATHER);
        if (label.equals("apoth-gem_cutting_table")) return stack.getItem().getClass().getName().endsWith(".GemItem");
        return stack.is(Items.DIAMOND_SWORD) && (!table(label) || menu instanceof EnchantmentMenu);
    }

    /** Empty before the first native selector click. Compare IDs across the two logical sides. */
    public static String selection(AbstractContainerMenu menu) {
        try {
            var field = menu.getClass().getDeclaredField("selectedGem");
            field.setAccessible(true);
            var gem = field.get(menu);
            return gem == null ? "" : gem.getClass().getMethod("getId").invoke(gem).toString();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to inspect the Gem Case selection", failure);
        }
    }

    public static boolean salvaged(AbstractContainerMenu menu) {
        for (int i = 0; i < 12; i++) if (menu.getSlot(i).hasItem()) return false;
        for (int i = 12; i < 18; i++) if (menu.getSlot(i).hasItem()) return true;
        return false;
    }

    public static boolean ravenAdjusted(AbstractContainerMenu menu) {
        try {
            var stats = menu.getClass().getMethod("getRavenStats").invoke(menu);
            int quanta = (int) stats.getClass().getMethod("quanta").invoke(stats);
            // Native bar covers [59, 169]. Allow the half-pixel offset of the pointer event.
            return quanta >= 77 && quanta <= 79;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to inspect Raven quanta", failure);
        }
    }

    public static boolean clues(Object screen, AbstractContainerMenu menu) {
        var table = (EnchantmentMenu) menu;
        try {
            var type = screen.getClass();
            if (type.getSimpleName().equals("RavenEnchantmentScreen")) type = type.getSuperclass();
            var field = type.getDeclaredField("clues");
            field.setAccessible(true);
            var offers = (java.util.Map<?, ?>) field.get(screen);
            boolean enabled = false;
            for (int i = 0; i < 3; i++) {
                if (table.enchantClue[i] < 0) continue;
                enabled = true;
                if (!(offers.get(i) instanceof java.util.List<?> clue) || clue.isEmpty()) return false;
            }
            return enabled;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to inspect native enchantment offers", failure);
        }
    }

    private static Object value(String registry, String id) throws ReflectiveOperationException {
        var type = Class.forName(registry);
        var owner = type.getField("INSTANCE").get(null);
        var keys = (Set<?>) type.getMethod("getKeys").invoke(owner);
        Object key = keys.stream().filter(k -> k.toString().equals(id)).findFirst().orElseThrow(() ->
            new IllegalStateException("Missing live Apotheosis entry " + id));
        return type.getMethod("getValue", key.getClass()).invoke(owner, key);
    }

    private static ItemStack affix(ServerPlayer player, String version) {
        boolean classic = version.equals("1.20.1");
        String root = "dev.shadowsoffire.apotheosis." + (classic ? "adventure." : "");
        try {
            Object rarity = value(root + "loot.RarityRegistry", "apotheosis:rare");
            Class<?> type = Class.forName(root + "loot.LootController");
            var sword = new ItemStack(Items.DIAMOND_SWORD);
            var random = RandomSource.create(78124L);
            if (classic) return (ItemStack) type.getMethod("createLootItem", ItemStack.class,
                rarity.getClass(), RandomSource.class).invoke(null, sword, rarity, random);
            Class<?> gen = Class.forName(root + "tiers.GenContext");
            Object context = gen.getMethod("forPlayer", RandomSource.class, Player.class).invoke(null, random, player);
            return (ItemStack) type.getMethod("createLootItem", ItemStack.class, rarity.getClass(), gen)
                .invoke(null, sword, rarity, context);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Unable to generate an affixed sword", error);
        }
    }

    private static ItemStack gem(String version) {
        boolean classic = version.equals("1.20.1");
        String root = "dev.shadowsoffire.apotheosis." + (classic ? "adventure." : "") + "socket.gem.";
        try {
            Object gem = value(root + "GemRegistry", "apotheosis:core/ballast");
            Object tier = gem.getClass().getMethod(classic ? "getMinRarity" : "getMinPurity").invoke(gem);
            return (ItemStack) Class.forName(root + "GemRegistry").getMethod("createGemStack", gem.getClass(),
                tier.getClass()).invoke(null, gem, tier);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Unable to generate the ballast gem", error);
        }
    }
}
