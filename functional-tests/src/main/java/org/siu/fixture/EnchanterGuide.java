package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The 1.x guide copies an enchanted book into a ghost slot and commits the selection on close. */
public final class EnchanterGuide {
    private final Minecraft mc = Minecraft.getInstance();
    private ItemStack original;
    private BlockPos burner;

    public void seed(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done) {
        steps.add("blaze-book", () -> server.accept(player -> {
            var host = player.level().getServer();
            String item = "minecraft:enchanted_book{StoredEnchantments:[{id:\"minecraft:sharpness\",lvl:2s},"
                    + "{id:\"minecraft:unbreaking\",lvl:3s}]}";
            host.getCommands().performPrefixedCommand(host.createCommandSourceStack().withSuppressedOutput(),
                    "item replace entity @p inventory.0 with " + item);
            original = player.getInventory().getItem(9).copy();
            if (!original.is(Items.ENCHANTED_BOOK)) throw new IllegalStateException("No sample book");
            player.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && ItemStack.matches(original, mc.player.getInventory().getItem(9)), () -> {}, 6);
    }

    public void edit(HostedSteps steps, Supplier<AbstractContainerMenu> menu, Runnable book, Runnable ghost,
                     Supplier<Object> screen, Runnable scroll, Consumer<String> capture) {
        steps.add("blaze-pick", book, () -> menu.get().getCarried().is(Items.ENCHANTED_BOOK), () -> {}, 6);
        steps.add("blaze-copy", ghost, () -> ItemStack.matches(original, menu.get().getSlot(36).getItem())
                && ItemStack.matches(original, menu.get().getCarried()), () -> {}, 8);
        steps.add("blaze-filled", book, () -> menu.get().getCarried().isEmpty()
                && ItemStack.matches(original, mc.player.getInventory().getItem(9)),
                () -> capture.accept("blaze-filled"), 10);
        steps.add("blaze-selected", scroll, () -> Integer.valueOf(1).equals(WorkshopFixture.member(screen.get(), "index")),
                () -> capture.accept("blaze-selected"), 10);
    }

    public static void scrollNative(Screen screen, int direction) {
        var widget = (AbstractWidget) WorkshopFixture.member(screen, "scrollInput");
        HostedInput.scroll(screen, "1.20.1", widget.getX() + 12, widget.getY() + 6, direction);
    }

    public void place(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                      java.util.function.Function<String, Block> blocks, BooleanSupplier opened, Supplier<Object> screen,
                      Runnable scroll, Runnable close, BooleanSupplier closed, Consumer<String> capture) {
        steps.add("blaze-burner", () -> server.accept(player -> {
            burner = player.blockPosition().south(2);
            if (!player.level().getBlockState(burner).isAir()) throw new IllegalStateException("Blocked burner site");
            // An empty burner has no block entity. Installing a guide requires a captured Blaze.
            var host = player.level().getServer();
            host.getCommands().performPrefixedCommand(host.createCommandSourceStack().withSuppressedOutput(),
                    "setblock " + burner.getX() + " " + burner.getY() + " " + burner.getZ()
                            + " create:blaze_burner[blaze=smouldering]");
            if (player.level().getBlockEntity(burner) == null)
                throw new IllegalStateException("Missing captured Blaze in the burner");
        }), () -> done.getAsBoolean() && mc.level.getBlockEntity(burner) != null, () -> {}, 20);
        steps.add("blaze-sneak", () -> HostedInput.shift(true), () -> mc.player.isShiftKeyDown(), () -> {}, 5);
        aim(steps, "burner");
        steps.add("blaze-install", this::use, () -> mc.player.getMainHandItem().isEmpty()
                && mc.level.getBlockState(burner).is(blocks.apply("create_enchantment_industry:blaze_enchanter")),
                () -> {}, 8);
        aim(steps, "enchanter");
        steps.add("blaze-placed", this::use, opened, () -> {
            HostedInput.shift(false);
            var view = screen.get();
            if (!Integer.valueOf(1).equals(WorkshopFixture.member(view, "index")))
                throw new IllegalStateException("Installed guide lost its selected enchantment");
            capture.accept("blaze-placed");
        }, 16);
        steps.add("blaze-changed", scroll, () -> Integer.valueOf(0).equals(WorkshopFixture.member(screen.get(), "index")),
                () -> capture.accept("blaze-changed"), 9);
        steps.add("blaze-done", close, closed, () -> {}, 10);
        steps.add("blaze-machine", () -> server.accept(player -> {
            var tile = player.level().getBlockEntity(burner);
            verify(player, (ItemStack) WorkshopFixture.member(tile, "targetItem"), 0);
            if (!player.getMainHandItem().isEmpty()) throw new IllegalStateException("Duplicated guide");
            player.level().setBlockAndUpdate(burner, Blocks.AIR.defaultBlockState());
        }), done, () -> {}, 5);
    }

    private void aim(HostedSteps steps, String phase) {
        steps.add("blaze-aim-" + phase, () -> HostedInput.aim(mc, HostedInput.outlineHit(mc, burner).getLocation()),
                () -> mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                        && hit.getBlockPos().equals(burner), () -> {}, 6);
    }

    private void use() {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, (BlockHitResult) mc.hitResult);
    }

    public void saved(ServerPlayer player) {
        verify(player, player.getMainHandItem(), 1);
    }

    private void verify(ServerPlayer player, ItemStack guide, int expected) {
        var tag = WorkshopFixture.read(guide, "getTag");
        if (!ItemStack.matches(original, player.getInventory().getItem(9)) || tag == null
                || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty())
            throw new IllegalStateException("Book or guide changed unexpectedly");
        try {
            var index = tag.getClass().getMethod("getInt", String.class).invoke(tag, "index");
            var target = tag.getClass().getMethod("getCompound", String.class).invoke(tag, "target");
            var book = ItemStack.class.getMethod("of", tag.getClass()).invoke(null, target);
            if (!Integer.valueOf(expected).equals(index) || !ItemStack.matches(original, (ItemStack) book))
                throw new IllegalStateException("Guide did not save the copied book and enchantment " + tag);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the 1.20.1 guide", failure);
        }
    }
}
