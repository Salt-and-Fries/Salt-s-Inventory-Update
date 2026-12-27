package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;

/** The publisher registers menus even when the world feature set forbids their blocks. */
public final class XyFixture {
    private XyFixture() {}

    public static boolean experimental(String label) {
        return label.equals("xy-engineering_table") || label.equals("xy-proto")
                || label.equals("xy-charger");
    }

    /** 0.7.53 displays a standalone list with a live hover preview. */
    public enum Preview {
        ALUMINUM("xy-aluminum", 24, 0),
        COPPER("xy-copper", 96, 0),
        DOWN("xy-scrolled", 96, -8),
        UP("xy-returned", 96, 12);

        public final String label;
        public final int y, delta;

        Preview(String label, int y, int delta) {
            this.label = label;
            this.y = y;
            this.delta = delta;
        }

        public boolean matches(Object page) {
            try {
                var field = page.getClass().getDeclaredField("_context");
                field.setAccessible(true);
                var context = field.get(page);
                var recipe = context.getClass().getField("Recipe");
                recipe.setAccessible(true);
                var value = recipe.get(context);
                if (value == null) return false;
                String id = value.getClass().getMethod("id").invoke(value).toString();
                return switch (this) {
                    case ALUMINUM -> id.equals("xycraft:refinery/ore_slurry/aluminum");
                    case COPPER, UP -> id.equals("xycraft:refinery/ore_slurry/copper");
                    case DOWN -> id.startsWith("xycraft:refinery/") && !id.equals("xycraft:refinery/ore_slurry/copper");
                };
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect XyCraft Proto recipe preview", error);
            }
        }
    }

    public static int mode(AbstractContainerMenu menu) {
        try {
            return ((ContainerData) menu.getClass().getField("menuData").get(menu)).get(1);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing XyCraft fabricator data", failure);
        }
    }

    public static Slot recipe(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(s -> s.x == 13 && s.y == 16
                && s.getClass().getSimpleName().equals("GhostSlot")).findFirst().orElseThrow();
    }

    public static boolean copied(AbstractContainerMenu menu) {
        var item = recipe(menu).getItem();
        return item.is(Items.IRON_INGOT) && item.getCount() == 1;
    }

    public static int modeX(String version) { return version.equals("1.20.1") ? -22 : -19; }

    public static int modeY(String version, int mode) {
        return 42 + (mode - 1) * (version.equals("1.20.1") ? 28 : 24);
    }

    public static boolean disabled(Minecraft mc, Block block) {
        return block != null && !block.defaultBlockState().isAir() && !block.isEnabled(mc.player.connection.enabledFeatures());
    }

    public static void use(Minecraft mc, BlockHitResult hit, boolean experimental) {
        var state = mc.level.getBlockState(hit.getBlockPos());
        if (disabled(mc, state.getBlock()) != experimental)
            throw new IllegalStateException("Unexpected feature set for " + state);
        var action = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        if (action.consumesAction() == experimental)
            throw new IllegalStateException("Unexpected click on " + state + " returned " + action);
    }
}
