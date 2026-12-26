package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public final class AmendmentsFixture {
    public static final String EDITOR = "net.mehvahdjukaar.amendments.client.gui.LecternBookEditScreen";
    public static final String MENU = "amendments:lectern_edit";
    public static final String SIGNER = "net.mehvahdjukaar.amendments.client.gui.LecternBookSignScreen";
    private static final String TEXT = "Emerald exchange";
    private static final String SECOND = "Seven emeralds";
    private static final String TITLE = "Ledger";

    private AmendmentsFixture() {}

    public static void prepare(ServerPlayer player, ServerLevel world, BlockPos origin) {
        // Replacing the pack's stocked drawer drops its sample into the newly emptied book hand.
        if (world.getBlockEntity(origin) instanceof Container previous) previous.clearContent();
        world.setBlock(origin, Blocks.LECTERN.defaultBlockState(), 3);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WRITABLE_BOOK));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean placed(Minecraft mc, BlockPos origin) {
        var state = mc.level.getBlockState(origin);
        return state.is(Blocks.LECTERN) && state.getValue(LecternBlock.HAS_BOOK)
                && mc.player.getMainHandItem().isEmpty();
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

    public enum Book {
        REOPENED("amendments-", List.of(Edit.values())),
        FRESH("amendments-fresh-", List.of(Edit.OPEN, Edit.FIRST, Edit.NEXT, Edit.SECOND_PAGE, Edit.BACK,
                Edit.SIGN, Edit.TITLE_ENTRY, Edit.FINALIZE));

        public final String prefix;
        public final List<Edit> steps;

        Book(String prefix, List<Edit> steps) {
            this.prefix = prefix;
            this.steps = steps;
        }

        public static List<Book> cases(String version) {
            return version.equals("26.1.2") ? List.of(REOPENED, FRESH) : List.of(REOPENED);
        }

        public BlockPos position(BlockPos origin) { return this == REOPENED ? origin : origin.south(); }

        public boolean capture(Edit step) { return this == REOPENED && step.capture(); }
    }

    public enum Edit {
        OPEN("edit-open"), FIRST("edit"), NEXT("next"), SECOND_PAGE("second"), BACK("back"), SAVE("edit-done"),
        REOPEN("reopen"), CLOSE("reopen-done"), READ("sign-open"), SIGN("sign"), TITLE_ENTRY("title"), FINALIZE("finalize");

        public final String label;
        Edit(String label) { this.label = label; }

        public boolean capture() {
            return this == FIRST || this == SECOND_PAGE || this == REOPEN || this == TITLE_ENTRY;
        }

        public boolean closed() { return this == SAVE || this == CLOSE || this == FINALIZE; }

        public void run(Minecraft mc, BlockPos origin, Screen screen, String version) {
            switch (this) {
                case OPEN, REOPEN, READ -> use(mc, origin);
                case FIRST -> CreativeInput.type(screen, TEXT, CreativeInput.classic(version));
                case NEXT, BACK -> turn(screen, this == NEXT, version);
                case SECOND_PAGE -> CreativeInput.type(screen, SECOND, CreativeInput.classic(version));
                case SAVE, CLOSE -> press(screen, "gui.done", version);
                case SIGN -> press(screen, "book.signButton", version);
                case TITLE_ENTRY -> CreativeInput.type(screen, TITLE, CreativeInput.classic(version));
                case FINALIZE -> press(screen, "book.finalizeButton", version);
            }
        }

        public boolean ready(Screen screen, Minecraft mc) {
            if (closed()) return screen == null && mc.player.containerMenu == mc.player.inventoryMenu;
            if (this == SIGN || this == TITLE_ENTRY) return signing(screen, this == TITLE_ENTRY);
            return editor(screen, mc) && mc.player.containerMenu instanceof LecternMenu menu
                    && menu.getPage() == (this == NEXT || this == SECOND_PAGE ? 1 : 0);
        }
    }

    private static AbstractWidget button(Screen screen, String key) {
        String label = Component.translatable(key).getString();
        return screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(button -> button.visible && button.getMessage().getString().equals(label))
                .findFirst().orElse(null);
    }

    private static void click(Screen screen, AbstractWidget widget, String version) {
        if (widget == null || !widget.active) throw new IllegalStateException("Missing active lectern control");
        HostedInput.click(screen, version, widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2);
    }

    private static void press(Screen screen, String key, String version) {
        click(screen, button(screen, key), version);
    }

    private static void turn(Screen screen, boolean forward, String version) {
        var order = Comparator.comparingInt(AbstractWidget::getX);
        var arrow = screen.children().stream().filter(PageButton.class::isInstance).map(PageButton.class::cast)
                .filter(button -> button.visible && button.active).max(forward ? order : order.reversed()).orElseThrow();
        click(screen, arrow, version);
    }

    private static boolean signing(Screen screen, boolean entered) {
        if (screen == null || !(screen.getClass().getName().equals(SIGNER) || screen.getClass().getName().equals(EDITOR)))
            return false;
        var button = button(screen, "book.finalizeButton");
        return button != null && button.active == entered;
    }

    private static Object component(ItemStack stack, String key) throws ReflectiveOperationException {
        var type = Class.forName("net.minecraft.core.component.DataComponents").getField(key);
        return ItemStack.class.getMethod("get", type.getType()).invoke(stack, type.get(null));
    }

    private static String raw(Object filtered) throws ReflectiveOperationException {
        var value = filtered.getClass().getMethod("raw").invoke(filtered);
        return value instanceof Component text ? text.getString() : (String) value;
    }

    // The publisher's default ink writes a literal black formatting prefix into each page.
    private static String ink(String text) {
        return net.minecraft.ChatFormatting.BLACK + text;
    }

    private static boolean legacySaved(ItemStack book, String author, boolean signed) throws ReflectiveOperationException {
        var tag = ItemStack.class.getMethod("getTag").invoke(book);
        if (tag == null) throw new IllegalStateException("Missing legacy lectern pages");
        var pages = (List<?>) tag.getClass().getMethod("getList", String.class, int.class).invoke(tag, "pages", 8);
        var string = pages.getClass().getMethod("getString", int.class);
        var parse = signed ? Class.forName("net.minecraft.network.chat.Component$Serializer")
                .getMethod("fromJson", String.class) : null;
        var text = new java.util.ArrayList<String>();
        for (int index = 0; index < pages.size(); index++) {
            String encoded = (String) string.invoke(pages, index);
            text.add(signed ? ((Component) parse.invoke(null, encoded)).getString() : encoded);
        }
        if (!text.equals(List.of(ink(TEXT), ink(SECOND))))
            throw new IllegalStateException("Unexpected legacy lectern pages " + text);
        var get = tag.getClass().getMethod("getString", String.class);
        if (!(signed ? TITLE : "").equals(get.invoke(tag, "title"))
                || !(signed ? author : "").equals(get.invoke(tag, "author")))
            throw new IllegalStateException("Incorrect legacy title or author");
        return true;
    }

    public static boolean saved(ServerPlayer player, ServerLevel level, BlockPos origin, String version, boolean signed) {
        var book = ((LecternBlockEntity) level.getBlockEntity(origin)).getBook();
        if (!book.is(signed ? Items.WRITTEN_BOOK : Items.WRITABLE_BOOK) || book.getCount() != 1
                || !player.getMainHandItem().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()
                || player.containerMenu != player.inventoryMenu) {
            throw new IllegalStateException("Unexpected lectern result signed=" + signed + " stack=" + book
                    + " hand=" + player.getMainHandItem() + " cursor=" + player.inventoryMenu.getCarried()
                    + " menu=" + player.containerMenu.getClass().getSimpleName());
        }
        try {
            String author = player.getName().getString();
            if (version.equals("1.20.1")) return legacySaved(book, author, signed);
            var data = component(book, signed ? "WRITTEN_BOOK_CONTENT" : "WRITABLE_BOOK_CONTENT");
            Object other = component(book, signed ? "WRITABLE_BOOK_CONTENT" : "WRITTEN_BOOK_CONTENT");
            if (data == null || other != null)
                throw new IllegalStateException("Unexpected book components signed=" + signed + " data=" + data + " other=" + other);
            var pages = (List<?>) data.getClass().getMethod("pages").invoke(data);
            if (pages.size() != 2 || !ink(TEXT).equals(raw(pages.get(0))) || !ink(SECOND).equals(raw(pages.get(1)))) {
                var lengths = new java.util.ArrayList<Integer>();
                for (var page : pages) lengths.add(raw(page).length());
                throw new IllegalStateException("Unexpected lectern pages " + pages + " lengths=" + lengths);
            }
            if (signed && (!TITLE.equals(raw(data.getClass().getMethod("title").invoke(data)))
                    || !author.equals(data.getClass().getMethod("author").invoke(data))))
                throw new IllegalStateException("Incorrect title or author on the signed book");
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the stored lectern page", failure);
        }
    }

    public enum Held {
        SHULKER, BUNDLE, BOTH;

        public void equip(ServerPlayer player) {
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.OFF_HAND,
                    this == BUNDLE ? new ItemStack(Items.BUNDLE) : new ItemStack(Blocks.SHULKER_BOX));
            if (this == BOTH) player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.SHULKER_BOX));
            player.inventoryMenu.broadcastFullState();
        }
    }

    private static int stored(ItemStack held, String version) {
        boolean bundle = held.is(Items.BUNDLE);
        if (!bundle && !held.is(Blocks.SHULKER_BOX.asItem())) return 0;
        try {
            Object data = component(held, bundle ? "BUNDLE_CONTENTS" : "CONTAINER");
            if (data == null) return 0;
            String method = bundle ? "itemCopyStream" : version.equals("26.1.2") ? "nonEmptyItemCopyStream" : "nonEmptyStream";
            var stacks = (java.util.stream.Stream<?>) data.getClass().getMethod(method).invoke(data);
            return stacks.map(ItemStack.class::cast).filter(s -> s.is(Items.EMERALD)).mapToInt(ItemStack::getCount).sum();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect held container contents", failure);
        }
    }

    public enum Destination { INVENTORY, OFFHAND, MAIN }

    /** Exercise the ItemEntity pickup callback, counting the exact contents on all three routes. */
    public static boolean pickup(ServerPlayer player, ServerLevel level, Destination destination, String version) {
        var offhand = player.getOffhandItem().copy();
        var main = player.getMainHandItem().copy();
        int old = player.getInventory().countItem(Items.EMERALD);
        var entity = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), new ItemStack(Items.EMERALD, 3));
        level.addFreshEntity(entity);
        entity.playerTouch(player);
        boolean off = destination == Destination.OFFHAND;
        boolean primary = destination == Destination.MAIN;
        return entity.isRemoved() && player.getInventory().countItem(Items.EMERALD) == old + (off || primary ? 0 : 3)
                && (off || ItemStack.matches(offhand, player.getOffhandItem()))
                && (primary || main.isEmpty() || ItemStack.matches(main, player.getMainHandItem()))
                && stored(player.getOffhandItem(), version) == stored(offhand, version) + (off ? 3 : 0)
                && stored(player.getMainHandItem(), version) == stored(main, version) + (primary ? 3 : 0);
    }
}
