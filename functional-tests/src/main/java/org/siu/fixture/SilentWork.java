package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** One default recipe per machine. The grader chooses its grade randomly, so compare
 * the actual material component with the menu's reported attempt on both sides. */
public enum SilentWork {
    GRADE("silent-material_grader", "minecraft:iron_ingot", "silentgear:glowing_dust"),
    PRESS("silent-metal_press", "minecraft:iron_ingot"),
    SALVAGE("silent-salvager", "minecraft:clock");

    public final String label;
    private final String[] materials;

    SilentWork(String label, String... materials) {
        this.label = label;
        this.materials = materials;
    }

    public int inputs() { return materials.length; }
    public int outputs() { return this == SALVAGE ? 2 : 1; }

    /** These machines need an empty input before the real ingredients are clicked in. */
    public static boolean needsEmptyInput(String block) {
        if (block.startsWith("silentgear:")) {
            String label = "silent-" + block.substring("silentgear:".length());
            for (var work : values()) if (work.label.equals(label)) return true;
        }
        return false;
    }

    public void seed(ServerPlayer player, Function<String, Item> items) {
        var inventory = player.getInventory();
        inventory.clearContent();
        for (int slot = 0; slot < inputs(); slot++)
            inventory.setItem(9 + slot, new ItemStack(items.apply(materials[slot])));
        player.inventoryMenu.broadcastFullState();
        if (player.containerMenu != player.inventoryMenu) player.containerMenu.broadcastChanges();
    }

    private static boolean matches(ItemStack stack, String item, int count) {
        return stack.getCount() == count && item.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    public boolean ready(Player player) {
        for (int i = 0; i < inputs(); i++)
            if (!matches(player.getInventory().getItem(9 + i), materials[i], 1)) return false;
        return true;
    }

    public boolean inserted(AbstractContainerMenu menu, int slot) {
        return menu.getCarried().isEmpty() && matches(menu.getSlot(slot).getItem(), materials[slot], 1);
    }

    public boolean working(AbstractContainerMenu menu) {
        try {
            return (int) menu.getClass().getMethod("getProgressArrowScale").invoke(menu) >= 4;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Silent Gear progress", failure);
        }
    }

    private static boolean graded(AbstractContainerMenu menu, ItemStack stack) {
        if (!matches(stack, "minecraft:iron_ingot", 1)) return false;
        try {
            var grade = Class.forName("net.silentchaos512.gear.api.part.MaterialGrade");
            var actual = (Enum<?>) grade.getMethod("fromStack", ItemStack.class).invoke(null, stack);
            return !actual.name().equals("NONE") && actual == menu.getClass().getMethod("getLastGradeAttempt").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Silent Gear grade", failure);
        }
    }

    private boolean result(AbstractContainerMenu menu, ItemStack stack) {
        return switch (this) {
            case GRADE -> graded(menu, stack);
            case PRESS -> matches(stack, "silentgear:sheet_metal", 2);
            case SALVAGE -> matches(stack, "minecraft:gold_ingot", 4) || matches(stack, "minecraft:redstone", 1);
        };
    }

    public boolean complete(Player player, AbstractContainerMenu menu, boolean collected) {
        if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        // Exactly the two different clock products or one press/grade stack.
        // Player slots on a detached server menu still point at the owning inventory.
        int found = 0;
        Item first = null;
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            var item = slot.getItem();
            if (item.isEmpty()) continue;
            if (collected != (slot.container == player.getInventory())) return false;
            if (!collected && (i < inputs() || i >= inputs() + outputs())) return false;
            if (!result(menu, item) || item.getItem() == first) return false;
            first = item.getItem();
            found++;
        }
        return found == outputs();
    }
}
