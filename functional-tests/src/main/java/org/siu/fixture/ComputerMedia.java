package org.siu.fixture;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** CC's hidden terminal and printed media have active menus even on screens without slots. */
public enum ComputerMedia {
    POCKET("pocket", "pocket_computer_normal", "ComputerScreen"),
    ADVANCED("pocket-advanced", "pocket_computer_advanced", "ComputerScreen"),
    OFFHAND("offhand", "pocket_computer_normal", "NoTermComputerScreen"),
    PAGE("page", "printed_page", "PrintoutScreen"),
    PAGES("pages", "printed_pages", "PrintoutScreen"),
    BOOK("book", "printed_book", "PrintoutScreen"),
    READER("reader", "printed_book", "PrintoutScreen"),
    LECTERN("lectern", "pocket_computer_advanced", "PocketComputerLecternScreen");

    public final String label;
    public final String id;
    private final String screen;

    ComputerMedia(String label, String item, String screen) {
        this.label = "cc-" + label;
        this.id = "computercraft:" + item;
        this.screen = "dan200.computercraft.client.gui." + screen;
    }

    /** The file-name rejection belongs to the live computer, including when its screen is covered. */
    public static final class UploadAlert {
        private Screen terminal;
        private AbstractContainerMenu owner;

        public boolean powered(AbstractContainerMenu menu) {
            try {
                return (boolean) menu.getClass().getMethod("isOn").invoke(menu);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot read computer power", e);
            }
        }

        public void drop(Screen screen, AbstractContainerMenu menu) {
            terminal = screen;
            owner = menu;
            try {
                var directory = Files.createTempDirectory("siu-cc-");
                var file = directory.resolve("a".repeat(129));
                try {
                    Files.writeString(file, "rejected");
                    screen.onFilesDrop(List.of(file));
                } finally {
                    Files.deleteIfExists(file);
                    Files.delete(directory);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Cannot prepare the long-name upload", e);
            }
        }

        public boolean shown(Screen screen, AbstractContainerMenu menu) {
            if (screen == null || owner != menu || !screen.getClass().getName().equals("dan200.computercraft.client.gui.OptionScreen"))
                return false;
            try {
                var message = screen.getClass().getDeclaredField("message");
                message.setAccessible(true);
                return screen.getClass().getMethod("getOriginalScreen").invoke(screen) == terminal
                        && Component.translatable("gui.computercraft.upload.failed.name_too_long").getString()
                                .equals(((Component) message.get(screen)).getString());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot inspect CC upload warning", e);
            }
        }

        public boolean resumed(Screen screen, AbstractContainerMenu menu) {
            return screen == terminal && owner == menu && menu.getCarried().isEmpty() && powered(menu);
        }
    }

    public static void beginPage(ServerLevel level, BlockPos origin) {
        try {
            var printer = level.getBlockEntity(origin);
            var begin = printer.getClass().getDeclaredMethod("startNewPage");
            begin.setAccessible(true);
            if (!(boolean)begin.invoke(printer)) throw new IllegalStateException("Printer rejected ink and paper");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing CC printer operation", e);
        }
    }

    public static boolean startedPage(net.minecraft.world.inventory.AbstractContainerMenu menu, int remaining) {
        var paper = menu.getSlot(1).getItem();
        return printing(menu) && !menu.getSlot(0).hasItem()
                && (remaining == 0 ? paper.isEmpty() : paper.is(Items.PAPER) && paper.getCount() == remaining);
    }

    public static boolean printing(net.minecraft.world.inventory.AbstractContainerMenu menu) {
        try {
            return (boolean)menu.getClass().getMethod("isPrinting").invoke(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing CC printer indicator", e);
        }
    }

    public static String codeSource() {
        try {
            return Class.forName("dan200.computercraft.client.gui.ComputerScreen")
                    .getProtectionDomain().getCodeSource().getLocation().toString();
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Missing CC computer screen", e);
        }
    }

    public boolean lectern() {
        return this == LECTERN || this == READER;
    }

    // 1.20.1's vanilla lectern consumes clicks with items outside the
    // lectern_books tag. CC adds its printouts but not its pocket computers.
    public boolean sneakInsert(String version) {
        return this == LECTERN && version.equals("1.20.1");
    }

    // Replacing the first lectern drops its computer into pickup range.
    private BlockPos stand(BlockPos origin) {
        return this == READER ? origin.south() : origin;
    }

    public boolean printed() {
        return id.startsWith("computercraft:printed_");
    }

    private InteractionHand hand() {
        return this == OFFHAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public void supply(ServerPlayer player, ServerLevel level, BlockPos origin, Item item, String version) {
        player.getInventory().clearContent();
        var stack = printed() ? print(item, version) : new ItemStack(item);
        if (stack.isEmpty() || player.containerMenu != player.inventoryMenu)
            throw new IllegalStateException("Cannot equip " + id + " on " + player.containerMenu);
        player.setItemInHand(hand(), stack);
        if (lectern()) level.setBlockAndUpdate(stand(origin), Blocks.LECTERN.defaultBlockState()
                .setValue(LecternBlock.FACING, Direction.WEST));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean supplied(Minecraft mc, BlockPos origin, Item item) {
        return mc.player.getItemInHand(hand()).is(item)
                && (!lectern() || mc.level.getBlockState(stand(origin)).is(Blocks.LECTERN));
    }

    public void face(Minecraft mc, BlockPos origin) {
        if (!lectern()) return;
        // Aim at the center of the west-facing terminal, just above the
        // sloped lectern. CC projects the live player look ray onto its model.
        var delta = Vec3.atCenterOf(stand(origin)).add(-0.11, 0.58, 0).subtract(mc.player.getEyePosition());
        mc.player.setYRot((float)Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90);
        mc.player.setXRot((float)-Math.toDegrees(Math.atan2(delta.y, delta.horizontalDistance())));
    }

    public void interact(Minecraft mc, BlockPos origin) {
        var held = mc.player.getItemInHand(hand());
        var action = lectern() ? mc.gameMode.useItemOn(mc.player, hand(),
                new BlockHitResult(Vec3.atCenterOf(stand(origin)), Direction.WEST, stand(origin), false))
                : mc.gameMode.useItem(mc.player, hand());
        if (!action.consumesAction())
            throw new IllegalStateException(label + " rejected " + held + " in " + hand() + " with result " + action);
    }

    public boolean inserted(Minecraft mc, BlockPos origin) {
        return mc.player.getMainHandItem().isEmpty()
                && mc.level.getBlockState(stand(origin)).getBlock().getClass().getSimpleName().equals("CustomLecternBlock");
    }

    public boolean opened(Minecraft mc, Object current) {
        return current != null && screen.equals(current.getClass().getName())
                && mc.player.containerMenu != mc.player.inventoryMenu
                && (!printed() || mc.player.containerMenu.getSlot(0).hasItem());
    }

    // Use the publisher's printout encoding. Older CC uses NBT and later releases
    // need a valid component with exactly 25 characters in each of 21 lines.
    private ItemStack print(Item item, String version) {
        try {
            int count = this == PAGE ? 21 : 42;
            var text = new String[count];
            var colour = new String[count];
            for (int i = 0; i < count; i++) {
                String line = i % 21 == 0 ? "SIU  Page " + (1 + i / 21) : "";
                text[i] = line + " ".repeat(25 - line.length());
                colour[i] = "f".repeat(25);
            }
            if (version.equals("1.20.1")) {
                String kind = this == PAGE ? "Single" : this == PAGES ? "Multiple" : "Book";
                return (ItemStack) item.getClass().getMethod("create" + kind + "FromTitleAndText",
                        String.class, String[].class, String[].class).invoke(null, "SIU", text, colour);
            }

            var type = Class.forName("dan200.computercraft.shared.media.items.PrintoutData");
            var line = Class.forName(type.getName() + "$Line").getConstructor(String.class, String.class);
            var lines = new ArrayList<>();
            for (int i = 0; i < count; i++) lines.add(line.newInstance(text[i], colour[i]));
            var printout = type.getConstructor(String.class, List.class).newInstance("SIU", lines);
            var registry = Class.forName("dan200.computercraft.shared.ModRegistry$DataComponents");
            var component = ((Supplier<?>) registry.getField("PRINTOUT").get(null)).get();
            var stack = new ItemStack(item);
            ItemStack.class.getMethod("set", Class.forName("net.minecraft.core.component.DataComponentType"), Object.class)
                    .invoke(stack, component, printout);
            return stack;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not prepare " + id, e);
        }
    }
}
