package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Use the actual areas emitted by the guide as its pages render at the chosen GUI scale. */
public enum HerbsGuide {
    COVER("cover", "COVER", 0),
    CONTENTS("contents", "TABLE_OF_CONTENTS", 0),
    INTRO("intro", "CHAPTER", 0),
    MARK("bookmark", "CHAPTER", 1),
    RETURN("back", "TABLE_OF_CONTENTS", 1),
    REVISIT("revisit", "CHAPTER", 1),
    CLEAR("unmark", "CHAPTER", 0);

    public static final String ITEM = "herbsandharvest:guide_book";
    public final String label;
    private final String view;
    private final int bookmarks;

    HerbsGuide(String step, String view, int bookmarks) {
        this.label = "host-guide-" + step;
        this.view = view;
        this.bookmarks = bookmarks;
    }

    public static void seed(Player player, Item book) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(book));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean retained(Player player, Item book) {
        var stack = player.getMainHandItem();
        return stack.is(book) && stack.getCount() == 1 && player.containerMenu == player.inventoryMenu
            && player.inventoryMenu.getCarried().isEmpty();
    }

    private static Object read(Object object, String field) {
        try {
            var member = object.getClass().getDeclaredField(field);
            member.setAccessible(true);
            return member.get(object);
        } catch (ReflectiveOperationException cause) {
            throw new IllegalStateException("Cannot inspect guide " + field, cause);
        }
    }

    public boolean visible(Object screen) {
        return screen != null && screen.getClass().getName().equals("com.mamailes.herbsandharvest.book.HHGuideBookScreen")
            && view.equals(read(screen, "currentView").toString())
            && ((List<?>) read(screen, "bookmarks")).size() == bookmarks
            && (!view.equals("CHAPTER") || ((int) read(screen, "currentChapterIndex") == 0
                && (int) read(screen, "currentPageIndex") == 0));
    }

    public int[] target(Screen screen) {
        if (this == CONTENTS) return new int[]{screen.width / 2, screen.height / 2};
        var area = switch (this) {
            case INTRO -> ((List<?>) read(screen, "clickablePageAreas")).get(0);
            case MARK, CLEAR -> read(screen, "bookmarkButtonArea");
            case RETURN -> read(screen, "tocTabClickableArea");
            case REVISIT -> ((List<?>) read(screen, "clickableBookmarkAreas")).get(0);
            default -> throw new IllegalStateException("No click for " + this);
        };
        return new int[]{((int) read(area, "x1") + (int) read(area, "x2")) / 2,
                ((int) read(area, "y1") + (int) read(area, "y2")) / 2};
    }
}
