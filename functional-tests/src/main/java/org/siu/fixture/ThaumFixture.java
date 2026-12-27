package org.siu.fixture;

import net.minecraft.client.Minecraft;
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

    private ThaumFixture() {}

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos at, Block sprayer) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        level.setBlock(at, sprayer.defaultBlockState(), 3);
        sprayer.setPlacedBy(level, at, level.getBlockState(at), player, new ItemStack(sprayer.asItem()));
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
