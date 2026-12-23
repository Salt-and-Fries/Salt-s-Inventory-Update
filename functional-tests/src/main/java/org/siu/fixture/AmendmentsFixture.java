package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;

public final class AmendmentsFixture {
    public static final String EDITOR = "net.mehvahdjukaar.amendments.client.gui.LecternBookEditScreen";
    public static final String MENU = "amendments:lectern_edit";
    private static final String TEXT = "Emerald exchange";

    private AmendmentsFixture() {}

    public static void prepare(ServerPlayer player, ServerLevel world, BlockPos origin) {
        world.setBlock(origin, Blocks.LECTERN.defaultBlockState(), 3);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WRITABLE_BOOK));
        player.inventoryMenu.broadcastFullState();
    }

    public static void use(Minecraft mc, BlockPos origin) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(origin), Direction.UP, origin, false));
    }

    public static boolean editor(Object screen, Minecraft mc) {
        return screen != null && screen.getClass().getName().equals(EDITOR)
                && mc.player.containerMenu.getClass().getName().equals("net.mehvahdjukaar.amendments.common.LecternEditMenu")
                && mc.player.containerMenu.slots.size() == 1;
    }

    public static void type(Screen screen, String version) {
        CreativeInput.type(screen, TEXT, version.startsWith("1."));
    }

    public static void save(Screen screen, BiConsumer<Integer, Integer> click) {
        var label = Component.translatable("gui.done").getString();
        var widget = screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(button -> button.active && button.visible && button.getMessage().getString().equals(label))
                .findFirst().orElseThrow();
        click.accept(widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2);
    }

    public static boolean saved(ServerPlayer player, ServerLevel level, BlockPos origin, String version) {
        var book = ((LecternBlockEntity) level.getBlockEntity(origin)).getBook();
        if (!book.is(Items.WRITABLE_BOOK) || !player.getMainHandItem().isEmpty()
                || !player.inventoryMenu.getCarried().isEmpty() || player.containerMenu != player.inventoryMenu) return false;
        try {
            var data = ItemStack.class.getMethod(version.equals("1.20.1") ? "getTag" : "getComponents").invoke(book);
            return data != null && data.toString().contains(TEXT);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the stored lectern page", failure);
        }
    }

    public static void hold(ServerPlayer player) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Blocks.SHULKER_BOX));
        player.inventoryMenu.broadcastFullState();
    }

    /** Exercise the upstream ItemEntity pickup hook with and without a
     * held-source lock. A rejected container should leave the normal player
     * pickup path available. */
    public static boolean pickup(ServerPlayer player, ServerLevel level, boolean locked) {
        var before = player.getOffhandItem().copy();
        if (!before.is(Blocks.SHULKER_BOX.asItem())) return false;
        int old = player.getInventory().countItem(Items.EMERALD);
        var entity = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), new ItemStack(Items.EMERALD, 3));
        level.addFreshEntity(entity);
        entity.playerTouch(player);
        int count = player.getInventory().countItem(Items.EMERALD);
        return entity.isRemoved() && count == old + (locked ? 3 : 0)
                && ItemStack.matches(before, player.getOffhandItem()) == locked;
    }
}
