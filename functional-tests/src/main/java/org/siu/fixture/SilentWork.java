package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** One default recipe per machine. The grader chooses its grade randomly, so compare
 * the actual material component with the menu's reported attempt on both sides. */
public enum SilentWork {
    GRADE("silent-material_grader", "minecraft:iron_ingot", "silentgear:glowing_dust"),
    PRESS("silent-metal_press", "minecraft:iron_ingot"),
    CHARGE("silent-starlight_charger", "minecraft:flint", "silentgear:blaze_gold_dust"),
    SALVAGE("silent-salvager", "minecraft:clock");

    public static final String CAP = "silentgear:crimson_steel_block";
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

    private static int meter(AbstractContainerMenu menu, String name) {
        try {
            return (int) menu.getClass().getMethod(name).invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Silent Gear field " + name, failure);
        }
    }

    public boolean working(AbstractContainerMenu menu) {
        return meter(menu, "getProgressArrowScale") >= 4 && (this != CHARGE
                || (meter(menu, "getStructureLevel") == 1 && meter(menu, "getCharge") > 0));
    }

    public static boolean unformed(AbstractContainerMenu menu) {
        return meter(menu, "getStructureLevel") == 0 && meter(menu, "getCharge") == 0
                && meter(menu, "getWorkProgress") == 0 && CHARGE.inserted(menu, 0)
                && CHARGE.inserted(menu, 1) && !menu.getSlot(2).hasItem();
    }

    /** The publisher checks the four top blocks every 15 seconds. Leave the
     * clock rate, charge rate and structure timer alone. Both fixtures start at noon. */
    public static void pillars(ServerLevel level, BlockPos pos, Block cap) {
        boolean build = cap != Blocks.AIR;
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-3, 3}) {
            var foot = pos.offset(x, 0, z);
            var base = (build ? Blocks.STONE : Blocks.AIR).defaultBlockState();
            level.setBlockAndUpdate(foot, base);
            level.setBlockAndUpdate(foot.above(), base);
            level.setBlockAndUpdate(foot.above(2), cap.defaultBlockState());
        }
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                build ? "time set midnight" : "time set noon");
    }

    private static boolean charged(AbstractContainerMenu menu, ItemStack stack) {
        if (!matches(stack, "minecraft:flint", 1) || meter(menu, "getStructureLevel") != 1) return false;
        try {
            boolean legacy = menu.getClass().getSimpleName().equals("ChargerContainer");
            String prefix = legacy ? "gear.material" : "setup.gear";
            var modifiers = Class.forName("net.silentchaos512.gear." + prefix + ".MaterialModifiers");
            Object type = modifiers.getField("STARCHARGED").get(null);
            if (!legacy) type = ((java.util.function.Supplier<?>) type).get();
            return (int) type.getClass().getMethod("checkLevel", ItemStack.class).invoke(type, stack) == 1;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Starlight Charger output", failure);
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
            case CHARGE -> charged(menu, stack);
            case PRESS -> matches(stack, "silentgear:sheet_metal", 2);
            case SALVAGE -> matches(stack, "minecraft:gold_ingot", 4) || matches(stack, "minecraft:redstone", 1);
        };
    }

    public boolean complete(Player player, AbstractContainerMenu menu, boolean collected) {
        if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        // Exactly the two different clock products or one processed stack.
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
