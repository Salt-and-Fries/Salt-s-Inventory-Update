package org.siu.fixture;

/** Shared equipment and Book of Lore samples for both Aether releases. */
public final class AetherFixture {
    public static final String RING = "aether:iron_ring";
    public static final String BOOK = "aether:book_of_lore";
    // The shipped English entry exceeds the first six lines in both releases.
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
