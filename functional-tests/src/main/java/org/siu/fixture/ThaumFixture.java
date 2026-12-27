package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Exercise the publisher's research gate before visiting the unlocked devices. */
public final class ThaumFixture {
    public static final String SPRAYER = "thaumaturge:potion_sprayer";
    public static final String BENCH = "thaum-arcane_workbench";
    public static final String FOCAL = "thaum-focal_manipulator";
    private static final String DRAFT = "Ember";

    private ThaumFixture() {}

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos at, Block block) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        level.setBlock(at, block.defaultBlockState(), 3);
        block.setPlacedBy(level, at, level.getBlockState(at), player, new ItemStack(block.asItem()));
    }

    public static void use(Minecraft mc, BlockPos at) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, at));
    }

    public static void unlock(ServerPlayer player) {
        if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty())
            throw new IllegalStateException("Unresearched Potion Sprayer opened");
        var server = player.level().getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "thaumaturge research @p everything");
    }

    public static boolean mixing(AbstractContainerMenu menu) {
        try {
            var spa = menu.getClass().getMethod("blockEntity").invoke(menu);
            return (boolean) spa.getClass().getMethod("getMix").invoke(spa);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException("Missing Spa control", error); }
    }

    private static EditBox name(Object editor) {
        try {
            var field = editor.getClass().getDeclaredField("nameBox");
            field.setAccessible(true);
            return (EditBox) field.get(editor);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException("Missing spell name", error); }
    }

    public static boolean focal(Object editor, boolean restored) {
        return editor != null && editor.getClass().getName().equals(
                "com.leclowndu93150.thaumaturge.client.screen.casters.focal.FocalManipulatorScreen")
                && name(editor).getValue().equals(restored ? DRAFT : "");
    }

    public static void edit(Object editor, String version) {
        var box = name(editor);
        var screen = (Screen) editor;
        CreativeInput.clickSearch(screen, version, box, false);
        if (!box.isFocused()) throw new IllegalStateException("Spell name did not receive focus");
        CreativeInput.type(screen, DRAFT, CreativeInput.classic(version));
    }

    public static void escape(Object editor, String version) {
        CreativeInput.tap((Screen) editor, InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    public static void requireDraft(ServerPlayer player, ServerLevel level, BlockPos at) {
        try {
            var table = level.getBlockEntity(at);
            if (table == null || !DRAFT.equals(table.getClass().getMethod("name").invoke(table))
                    || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("Server did not keep the named spell draft after closing");
        } catch (ReflectiveOperationException error) { throw new IllegalStateException("Missing server draft", error); }
    }

    public static void wood(ServerPlayer player, AbstractContainerMenu menu) {
        if (menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem() || player.getInventory().countItem(Items.OAK_PLANKS) != 0)
            throw new IllegalStateException("Expected an empty Arcane Workbench");
        menu.getSlot(1).set(new ItemStack(Items.OAK_LOG));
        menu.broadcastChanges();
    }

    public static boolean preview(AbstractContainerMenu menu) {
        var result = menu.getSlot(0).getItem();
        return result.is(Items.OAK_PLANKS) && result.getCount() == 4
                && menu.getSlot(1).getItem().is(Items.OAK_LOG) && menu.getCarried().isEmpty();
    }

    public static boolean consumed(AbstractContainerMenu menu) {
        return !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem();
    }

    public static boolean crafted(ServerPlayer player, AbstractContainerMenu menu) {
        return consumed(menu) && player.getInventory().countItem(Items.OAK_LOG) == 0
                && player.getInventory().countItem(Items.OAK_PLANKS) == 4
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }
}
