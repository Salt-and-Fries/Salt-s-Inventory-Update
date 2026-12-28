package org.siu.fixture;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Use both publisher UI styles and unlock the drawer with the actual Forge Key. */
public final class ArsenalFixture {
    private static final String ROOT = "com.titammods.hephaestus_tools.";
    public static final String KEY = "hephaestus_tools:forge_key";
    public static final String STORAGE = "ht-storage";
    public static final String MODERN = "ht-modern";

    private ArsenalFixture() {}

    public static void chooseStyle(boolean modern) {
        try {
            var config = Class.forName(ROOT + "config.HephaestusConfig");
            config.getMethod("setModernInterface", boolean.class).invoke(null, modern);
            if ((boolean) config.getMethod("modernInterface").invoke(null) != modern)
                throw new IllegalStateException("Arsenal style was not saved");
            Class.forName(ROOT + "client.TableStyleClient").getMethod("send").invoke(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to select the arsenal interface", failure);
        }
    }

    public static void unlock(Minecraft mc, BlockPos pos) {
        // Aim at the top of the main half. A centre ray can hit the adjoining half first.
        var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }

    public record Choice(String name, int x, int y, int tab, int tool) {
        public boolean selected(AbstractContainerMenu menu) {
            try {
                var type = menu.getClass();
                return (int) type.getMethod("getActiveTab").invoke(menu) == tab
                        && (tool < 0 || (int) type.getMethod("getSelectedTool").invoke(menu) == tool);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing classic selection", failure);
            }
        }
    }

    public static final List<Choice> CHOICES = List.of(
            new Choice("ht-tool", 56, 60, 0, 1),
            new Choice("ht-modify", 192, 33, 1, -1),
            new Choice("ht-mastery", 250, 33, 2, -1),
            new Choice("ht-build", 132, 33, 0, -1));

    /** Build from the actual selected recipe. Slot 5 stays empty until the publisher handles the click. */
    public static final class Build {
        private volatile List<ItemStack> inputs = List.of();
        private JsonElement expected;

        public void supply(ServerPlayer player, AbstractContainerMenu menu) {
            if (!CHOICES.get(0).selected(menu)) throw new IllegalStateException("Wrong server assembly");
            try {
                var id = Class.forName(ROOT + "materials.MaterialId");
                var iron = id.getMethod("of", String.class).invoke(null, "hephaestus_tools:iron");
                var parts = (List<?>) menu.getClass().getMethod("parts").invoke(menu);
                if (parts.isEmpty() || parts.size() > 4) throw new IllegalStateException("Unexpected recipe " + parts);
                var stacks = new ArrayList<ItemStack>();
                for (var part : parts) {
                    var stack = (ItemStack) part.getClass().getMethod("withMaterial", id).invoke(part, iron);
                    if (stack.getCount() != 1) throw new IllegalStateException("Expected a single part " + stack);
                    player.getInventory().setItem(9 + stacks.size(), stack);
                    stacks.add(stack.copy());
                }
                inputs = List.copyOf(stacks);
                menu.broadcastChanges();
                player.inventoryMenu.broadcastChanges();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot supply the selected tool parts", failure);
            }
        }

        public boolean supplied(Player player) {
            var parts = inputs;
            if (parts.isEmpty()) return false;
            for (int i = 0; i < parts.size(); i++)
                if (!ItemStack.matches(parts.get(i), player.getInventory().getItem(9 + i))) return false;
            return true;
        }

        public void insert(HostedSteps steps, Supplier<AbstractContainerMenu> menu, Supplier<ItemStack> carried,
                           IntConsumer pickPlayer, IntConsumer pickTable) {
            for (int i = 0; i < 4; i++) {
                int index = i;
                steps.add("ht-part-" + i, () -> {
                    if (index < inputs.size()) pickPlayer.accept(9 + index);
                }, () -> index >= inputs.size() || ItemStack.matches(carried.get(), inputs.get(index)), () -> {}, 5);
                steps.add("ht-insert-" + i, () -> {
                    if (index < inputs.size()) pickTable.accept(1 + index);
                }, () -> carried.get().isEmpty() && (index >= inputs.size()
                        || ItemStack.matches(menu.get().getSlot(1 + index).getItem(), inputs.get(index))), () -> {}, 5);
            }
        }

        private static JsonElement encode(Player owner, ItemStack stack) {
            var ops = RegistryOps.create(JsonOps.INSTANCE, owner.level().registryAccess());
            return ItemStack.CODEC.encodeStart(ops, stack).result().orElseThrow(
                    () -> new IllegalStateException("Cannot encode the crafted tool " + stack));
        }

        public void preview(Player owner, AbstractContainerMenu menu) {
            try {
                var type = menu.getClass();
                var recipe = type.getMethod("assembly").invoke(menu);
                var result = (Item) recipe.getClass().getMethod("result").invoke(recipe);
                var preview = (ItemStack) type.getMethod("preview").invoke(menu);
                if (!(boolean) type.getMethod("canAssemble").invoke(menu) || menu.getSlot(5).hasItem()
                        || preview.getCount() != 1 || !preview.is(result))
                    throw new IllegalStateException("Invalid virtual result " + preview + " for " + result);
                // Compare all persisted components across the two registries, including material and tool stats.
                expected = encode(owner, preview);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the arsenal preview", failure);
            }
        }

        public boolean crafted(Player owner, AbstractContainerMenu menu, ItemStack stack) {
            if (stack.isEmpty()) return false;
            for (int i = 0; i <= 5; i++) if (menu.getSlot(i).hasItem()) return false;
            var actual = encode(owner, stack);
            if (!actual.equals(expected))
                throw new IllegalStateException("Arsenal preview " + expected + " differs from crafted tool " + actual);
            return true;
        }

        public boolean stored(Player player, AbstractContainerMenu menu, ItemStack cursor) {
            var inventory = player.getInventory();
            if (!cursor.isEmpty() || !crafted(player, menu, inventory.getItem(9))
                    || inventory.countItem(inventory.getItem(9).getItem()) != 1) return false;
            for (var part : inputs) if (inventory.countItem(part.getItem()) != 0) return false;
            return true;
        }
    }

    public static final String[] PARTS = {"pick_head", "hammer_head", "small_axe_head", "broad_axe_head",
            "small_blade", "large_blade", "tool_handle", "tough_handle", "tool_binding"};

    public static void supply(net.minecraft.server.level.ServerPlayer player,
                              java.util.function.Function<String, net.minecraft.world.item.Item> item) {
        for (int i = 0; i < PARTS.length; i++)
            player.getInventory().setItem(9 + i, new net.minecraft.world.item.ItemStack(item.apply("hephaestus_tools:" + PARTS[i])));
    }

    public static boolean stored(AbstractContainerMenu menu, int count, int first) {
        for (int i = 0; i < 54; i++) {
            var slot = menu.getSlot(i);
            if (slot.isActive() != (i <= count)) return false;
            if (i >= count) {
                if (slot.hasItem()) return false;
            } else {
                var stack = slot.getItem();
                if (stack.getCount() != 1 || !net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())
                        .toString().equals("hephaestus_tools:" + PARTS[i + first])) return false;
            }
        }
        return menu.getCarried().isEmpty();
    }

    public static boolean unlocked(Minecraft mc, BlockPos pos) {
        return mc.level.getBlockState(pos).getValue(BlockStateProperties.OPEN);
    }
}
