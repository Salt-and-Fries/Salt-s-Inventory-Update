package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The 1.x guide copies an enchanted book into a ghost slot and commits the selection on close. */
public final class EnchanterGuide {
    private final Minecraft mc = Minecraft.getInstance();
    private ItemStack original;

    public void edit(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                     Supplier<AbstractContainerMenu> menu, Runnable book, Runnable ghost, Supplier<Object> screen,
                     Runnable scroll, Consumer<String> capture) {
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
        steps.add("blaze-pick", book, () -> menu.get().getCarried().is(Items.ENCHANTED_BOOK), () -> {}, 6);
        steps.add("blaze-copy", ghost, () -> ItemStack.matches(original, menu.get().getSlot(36).getItem())
                && ItemStack.matches(original, menu.get().getCarried()), () -> {}, 8);
        steps.add("blaze-filled", book, () -> menu.get().getCarried().isEmpty()
                && ItemStack.matches(original, mc.player.getInventory().getItem(9)),
                () -> capture.accept("blaze-filled"), 10);
        steps.add("blaze-selected", scroll, () -> Integer.valueOf(1).equals(WorkshopFixture.member(screen.get(), "index")),
                () -> capture.accept("blaze-selected"), 10);
    }

    public static void scrollNative(Screen screen) {
        var widget = (AbstractWidget) WorkshopFixture.member(screen, "scrollInput");
        HostedInput.scroll(screen, "1.20.1", widget.getX() + 12, widget.getY() + 6, -1);
    }

    public void saved(ServerPlayer player) {
        var tag = WorkshopFixture.read(player.getMainHandItem(), "getTag");
        if (!ItemStack.matches(original, player.getInventory().getItem(9)) || tag == null
                || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty())
            throw new IllegalStateException("Book or guide changed unexpectedly");
        try {
            var index = tag.getClass().getMethod("getInt", String.class).invoke(tag, "index");
            var target = tag.getClass().getMethod("getCompound", String.class).invoke(tag, "target");
            var book = ItemStack.class.getMethod("of", tag.getClass()).invoke(null, target);
            if (!Integer.valueOf(1).equals(index) || !ItemStack.matches(original, (ItemStack) book))
                throw new IllegalStateException("Guide did not save the copied book and enchantment " + tag);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the 1.20.1 guide", failure);
        }
    }
}
