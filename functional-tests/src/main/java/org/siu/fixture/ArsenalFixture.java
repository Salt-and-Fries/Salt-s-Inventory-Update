package org.siu.fixture;

import net.minecraft.client.Minecraft;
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

    public static final java.util.List<Choice> CHOICES = java.util.List.of(
            new Choice("ht-tool", 56, 60, 0, 1),
            new Choice("ht-modify", 192, 33, 1, -1),
            new Choice("ht-mastery", 250, 33, 2, -1),
            new Choice("ht-build", 132, 33, 0, -1));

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
