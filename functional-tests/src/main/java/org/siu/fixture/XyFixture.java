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
