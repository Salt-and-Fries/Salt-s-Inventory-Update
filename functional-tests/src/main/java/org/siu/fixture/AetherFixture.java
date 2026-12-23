package org.siu.fixture;

/** The shipped English Zanite Shovel entry exceeds the first six lines in both releases. */
public final class AetherFixture {
    public static final String BOOK = "aether:book_of_lore";
    public static final String SAMPLE = "aether:zanite_shovel";

    private AetherFixture() {}

    public static int page(Object screen) {
        try {
            var page = screen.getClass().getDeclaredField("currentPageNumber");
            page.setAccessible(true);
            return page.getInt(screen);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot inspect the open Book of Lore", ex);
        }
    }
}
