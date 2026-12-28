package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Actual JEI processing recipes. Ethene is a fluid in one recipe and a chemical in another. */
public enum AePatternFixture {
    CRYSTAL("ae2-crystal", "crystal_osmium", "processing/osmium/crystal/from_slurry",
            List.of(chemical("clean_osmium", 200)), List.of(item("crystal_osmium", 1))),
    PELLET("ae2-pellet", "hdpe_pellet", "reaction/substrate/ethene_oxygen",
            List.of(item("substrate", 1), fluid("mekanism:ethene", 50), chemical("oxygen", 10)),
            List.of(item("hdpe_pellet", 1))),
    SUBSTRATE("ae2-substrate", "substrate", "reaction/substrate/water_hydrogen",
            List.of(item("bio_fuel", 2), fluid("minecraft:water", 10), chemical("hydrogen", 100)),
            List.of(item("substrate", 1), chemical("ethene", 100)));

    public static final String TERMINAL = "ae2:pattern_encoding_terminal";
    public static final String MENU = "ae2:patternterm";
    public final String label;
    public final String focus;
    public final String recipeId;
    public final int slot;
    private final List<Key> inputs;
    private final List<Key> outputs;

    AePatternFixture(String label, String focus, String id, List<Key> inputs, List<Key> outputs) {
        this.label = label;
        this.focus = "mekanism:" + focus;
        recipeId = "mekanism:" + id;
        slot = 9 + ordinal();
        this.inputs = inputs;
        this.outputs = outputs;
    }

    private record Key(String type, String id, long amount) {}
    private static Key item(String id, long n) { return new Key("AEItemKey", "mekanism:" + id, n); }
    private static Key fluid(String id, long n) { return new Key("AEFluidKey", id, n); }
    private static Key chemical(String id, long n) { return new Key("MekanismKey", "mekanism:" + id, n); }

    public String category(String version) {
        return (version.equals("1.20.1") ? "mekanism.client.jei" : "mekanism.client.recipe_viewer.jei")
                + ".machine." + (this == CRYSTAL ? "ChemicalCrystallizer" : "PressurizedReaction") + "RecipeCategory";
    }

    public static void prepare(MinecraftServer server, ServerPlayer player, BlockPos pos, Function<String, Item> items) {
        var power = pos.south();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "setblock " + power.getX() + " " + power.getY() + " " + power.getZ() + " ae2:creative_energy_cell");
        for (var test : values()) player.getInventory().setItem(test.slot, new ItemStack(items.apply(test.focus)));
        AePartFixture.mount(server, player, pos, TERMINAL, items);
    }

    private static boolean matches(AbstractContainerMenu menu, String side, List<Key> expected)
            throws ReflectiveOperationException {
        var slots = (Slot[]) menu.getClass().getMethod("getProcessing" + side + "Slots").invoke(menu);
        var type = Class.forName("appeng.api.stacks.GenericStack");
        var remaining = new ArrayList<>(expected);
        for (int i = 0; i < slots.length; i++) {
            if (i >= expected.size()) {
                if (slots[i].hasItem()) return false;
                continue;
            }
            Object stack = type.getMethod("fromItemStack", ItemStack.class).invoke(null, slots[i].getItem());
            if (stack == null) return false;
            var key = type.getMethod("what").invoke(stack);
            var id = key.getClass().getMethod("getId").invoke(key).toString();
            if (!remaining.remove(new Key(key.getClass().getSimpleName(), id,
                    (long) type.getMethod("amount").invoke(stack)))) return false;
        }
        return remaining.isEmpty();
    }

    public boolean encoded(AbstractContainerMenu menu) {
        try {
            return ((Enum<?>) menu.getClass().getMethod("getMode").invoke(menu)).name().equals("PROCESSING")
                    && matches(menu, "Input", inputs) && matches(menu, "Output", outputs);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect processing keys on " + menu, error);
        }
    }

    public boolean unchanged(AbstractContainerMenu menu) {
        if (this != CRYSTAL) return values()[ordinal() - 1].encoded(menu);
        try {
            return matches(menu, "Input", List.of()) && matches(menu, "Output", List.of());
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot verify empty encoder on " + menu, error);
        }
    }

    public boolean intact(ServerPlayer player, AbstractContainerMenu menu, Function<String, Item> items) {
        for (var test : values()) {
            var item = items.apply(test.focus);
            if (!player.getInventory().getItem(test.slot).is(item) || player.getInventory().countItem(item) != 1)
                return false;
        }
        return encoded(menu) && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    private static Object read(Object owner, String name) throws ReflectiveOperationException {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException inherited) {
                // JEI 15 stores the actual button on the toggle superclass.
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object transferButton(Object card) throws ReflectiveOperationException {
        Object transfer = read(card, "transferButton");
        if (transfer.getClass().getSimpleName().equals("RecipeTransferButton")) return read(transfer, "button");
        for (var button : (List<?>) read(card, "buttons")) {
            if (read(button, "controller") == transfer) return button;
        }
        throw new IllegalStateException("JEI has no visible button for its transfer controller");
    }

    /** JEI 15 and 19 use different controllers around the visible plus button. */
    public int[] transferPoint(Object viewer) {
        try {
            var cards = (List<?>) read(read(viewer, "layouts"), "recipeLayoutsWithButtons");
            var api = Class.forName("mezz.jei.api.gui.IRecipeLayoutDrawable");
            var registry = Class.forName("mezz.jei.api.recipe.category.IRecipeCategory")
                    .getMethod("getRegistryName", Object.class);
            Object button = null;
            var visible = new java.util.ArrayList<String>();
            for (Object card : cards) {
                Object layout = read(card, "recipeLayout");
                Object category = api.getMethod("getRecipeCategory").invoke(layout);
                Object recipe = api.getMethod("getRecipe").invoke(layout);
                String key = String.valueOf(registry.invoke(category, recipe));
                visible.add(category.getClass().getSimpleName() + "/" + key);
                if (key.equals(recipeId)) {
                    button = transferButton(card);
                    break;
                }
            }
            if (button == null) throw new IllegalStateException("Missing " + recipeId + " among " + visible);
            var method = button.getClass().getMethod("getArea");
            method.setAccessible(true);
            Object bounds = method.invoke(button);
            int x = (int) ObserverNames.method(bounds.getClass(), "getX").invoke(bounds);
            int y = (int) ObserverNames.method(bounds.getClass(), "getY").invoke(bounds);
            return new int[] {x + 5, y + 5};
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot locate JEI transfer button", error);
        }
    }
}
