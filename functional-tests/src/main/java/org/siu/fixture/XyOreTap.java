package org.siu.fixture;

import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Use the publisher's Build Tool and switch recipes on the resulting multiblock. */
public final class XyOreTap {
    public static final String TOOL = "xycraft_machines:build_tool";
    public static final String BLOCK = "xycraft_core:multi_block";
    private Object selected;

    public static boolean enabled(Item item, Player player) {
        if (!TOOL.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(item))))
            throw new IllegalStateException("Missing XyCraft Build Tool");
        return item.isEnabled(player.level().enabledFeatures());
    }

    public static void equip(Player player, Item item) {
        if (!enabled(item, player)) throw new IllegalStateException("Build Tool is unavailable");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public static void aim(Minecraft mc, BlockPos origin) {
        // Tool placement requires 2.5 blocks of clearance. The template's
        // 3x3 footprint then puts the nearest face in survival reach.
        HostedInput.aim(mc, Vec3.atBottomCenterOf(origin.east(2)));
    }

    public static void build(Minecraft mc) {
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    public static boolean built(Minecraft mc, BlockPos origin) {
        return BLOCK.equals(String.valueOf(BuiltInRegistries.BLOCK.getKey(
                mc.level.getBlockState(origin.east(2)).getBlock())));
    }

    public static void clearTool(Player player) {
        var tool = player.getMainHandItem();
        if (!TOOL.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(tool.getItem()))))
            throw new IllegalStateException("Build Tool unexpectedly consumed");
        player.getInventory().setItem(9, tool);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
    }

    private static BlockHitResult hit(Minecraft mc, BlockPos origin) {
        var eye = mc.player.getEyePosition();
        var hit = mc.level.clip(new net.minecraft.world.level.ClipContext(eye, Vec3.atCenterOf(origin.east(2).above()),
                net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || !BLOCK.equals(String.valueOf(
                BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(hit.getBlockPos()).getBlock()))))
            throw new IllegalStateException("No visible XyCraft multiblock face at " + hit);
        return hit;
    }

    public static void open(Minecraft mc, BlockPos origin) {
        if (!mc.player.getMainHandItem().isEmpty()) throw new IllegalStateException("Build tool still equipped");
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit(mc, origin));
    }

    public enum Page {
        SELECT("xy-select", true, 0, 0),
        TAP("xy-tap", false, 94, 22),
        CHANGE("xy-change", true, -12, 34),
        CHANGED("xy-changed", false, 94, 54),
        REOPEN("xy-reopen", false, 0, 0);

        public final String label;
        public final String menu;
        public final boolean selection;
        public final int x, y;

        Page(String label, boolean selection, int x, int y) {
            this.label = label;
            this.menu = "xycraft_machines:ore_tap" + (selection ? "_recipe_selection" : "") + "_menu";
            this.selection = selection;
            this.x = x;
            this.y = y;
        }
    }

    /** The client-visible selection key must also be the persisted server choice. */
    public boolean verify(Page page, AbstractContainerMenu menu, Player player, boolean server) {
        if (!page.menu.equals(String.valueOf(BuiltInRegistries.MENU.getKey(menu.getType())))
                || menu.slots.size() != (page.selection ? 0 : 36) || !menu.getCarried().isEmpty()
                || !menu.stillValid(player)) return false;
        try {
            if (page.selection)
                return ((Collection<?>) menu.getClass().getMethod("recipes").invoke(menu)).size() == 3;
            var field = menu.getClass().getDeclaredField("selectedRecipe");
            field.setAccessible(true);
            var key = field.get(menu);
            if (key == null) return false;
            if (server) return key.equals(selected);
            var recipe = menu.getClass().getMethod("getRecipe").invoke(menu);
            if (recipe == null || !recipe.getClass().getMethod("id").invoke(recipe).equals(key)) return false;
            if (page == Page.REOPEN) return key.equals(selected);
            if (page == Page.CHANGED && key.equals(selected)) return false;
            selected = key;
            return true;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Ore Tap recipe", error);
        }
    }
}
