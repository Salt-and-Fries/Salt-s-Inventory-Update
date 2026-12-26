package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The publisher's 7 by 4 Crystaltine recipe and a reversible Compressor deposit. */
public enum ExtendedCraftingCase {
    ELITE("ec-elite_table", "ec-crystaltine", 7, 0),
    ULTIMATE("ec-ultimate_auto_table", "ec-powered", 9, 82),
    COMPRESSOR("ec-compressor", "ec-material", 0, 0);

    private static final String[] RECIPE = {"DLLLLLD", "DGINIGD", "DGINIGD", "DLLLLLD"};
    private static final int CHARGE = 250_000;
    public final String owner, label;
    private final int side;
    public final int output;

    ExtendedCraftingCase(String owner, String label, int side, int output) {
        this.owner = owner;
        this.label = label;
        this.side = side;
        this.output = output;
    }

    public static ExtendedCraftingCase find(String name) {
        for (var sample : values()) if (name.equals(sample.owner)) return sample;
        return null;
    }

    public Item result(Function<String, Item> item) {
        return this == COMPRESSOR ? Items.DIAMOND : item.apply("extendedcrafting:crystaltine_ingot");
    }

    private static Object read(Object object, String method) {
        try {
            return object.getClass().getMethod(method).invoke(object);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Extended Crafting " + method, failure);
        }
    }

    private static int energy(Object tile, String version) {
        return (int) read(read(tile, "getEnergy"), version.equals("26.1.2") ? "getAmountAsInt" : "getEnergyStored");
    }

    public static boolean stopped(Object tile) {
        return !(boolean) read(tile, "isRunning");
    }

    public static boolean unlimited(Object tile) {
        return !(boolean) read(tile, "isLimitingInput");
    }

    public void load(AbstractContainerMenu menu, Object tile, String version, Function<String, Item> item) {
        if (this == COMPRESSOR) {
            if (!unlimited(tile)) throw new IllegalStateException("Compressor input limit still on");
            menu.getSlot(1).set(new ItemStack(Items.DIAMOND, 7));
        } else {
            if (this == ULTIMATE) {
                if (!stopped(tile)) throw new IllegalStateException("Auto Table still running");
                var storage = read(tile, "getEnergy");
                try {
                    storage.getClass().getMethod(version.equals("26.1.2") ? "set" : "setEnergyStored", int.class)
                            .invoke(storage, CHARGE);
                    read(tile, "setChangedAndDispatch");
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Auto Table FE supply", failure);
                }
            }
            // Fill the bottom right so a wrong stride or an inaccessible edge cannot pass.
            for (int row = 0; row < RECIPE.length; row++) {
                String pattern = RECIPE[row];
                int first = (side - RECIPE.length + row) * side + side - pattern.length() + 1;
                for (int x = 0; x < pattern.length(); x++) {
                    var ingredient = switch (pattern.charAt(x)) {
                        case 'D' -> Items.DIAMOND;
                        case 'L' -> item.apply("minecraft:lapis_lazuli");
                        case 'I' -> Items.IRON_INGOT;
                        case 'G' -> Items.GOLD_INGOT;
                        case 'N' -> item.apply("minecraft:nether_star");
                        default -> throw new IllegalArgumentException(pattern);
                    };
                    menu.getSlot(first + x).set(new ItemStack(ingredient));
                }
            }
        }
        menu.broadcastFullState();
    }

    public boolean prepared(AbstractContainerMenu menu, Object tile, String version, Item result) {
        if (this == COMPRESSOR) return (int) read(tile, "getMaterialCount") == 7 && !menu.getSlot(1).hasItem()
                && !menu.getSlot(0).hasItem() && !((boolean) read(tile, "isEjecting"));
        var preview = menu.getSlot(0).getItem();
        return preview.is(result) && preview.getCount() == 4 && menu.getSlot(side * side).getItem().is(Items.DIAMOND)
                && (this != ULTIMATE || stopped(tile) && energy(tile, version) == CHARGE && !menu.getSlot(output).hasItem());
    }

    public static boolean processing(Object tile, String version) {
        return !stopped(tile) && (int) read(tile, "getProgress") > 0 && energy(tile, version) < CHARGE;
    }

    public boolean complete(AbstractContainerMenu menu, Object tile, String version, Item result) {
        var stack = menu.getSlot(output).getItem();
        return stack.is(result) && stack.getCount() == count() && (this == ELITE || consumed(menu, tile, version));
    }

    private int count() { return this == COMPRESSOR ? 7 : 4; }

    private boolean consumed(AbstractContainerMenu menu, Object tile, String version) {
        if (this == COMPRESSOR) return (int) read(tile, "getMaterialCount") == 0
                && !(boolean) read(tile, "isEjecting") && !menu.getSlot(1).hasItem();
        for (int i = 0; i <= side * side; i++) if (menu.getSlot(i).hasItem()) return false;
        return this != ULTIMATE || !stopped(tile) && energy(tile, version) < CHARGE;
    }

    public boolean claimed(AbstractContainerMenu menu, Player player, Object tile, String version, Item result, int before) {
        return player.getInventory().countItem(result) == before + count() && !menu.getSlot(output).hasItem()
                && consumed(menu, tile, version) && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }
}
