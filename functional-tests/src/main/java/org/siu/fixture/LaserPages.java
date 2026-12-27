package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/** Exercise the transition from eleven rows to two pages in both LaserIO filters. */
public final class LaserPages {
    private final List<String> first;
    private final String added;

    public static LaserPages forLabel(String label) {
        return switch (label) {
            case "laser-filter_tag" -> new LaserPages(List.of("minecraft:banners", "minecraft:beds", "minecraft:boats",
                    "minecraft:buttons", "minecraft:coals", "minecraft:doors", "minecraft:fences", "minecraft:fishes",
                    "minecraft:logs", "minecraft:planks", "minecraft:slabs"), "minecraft:wool");
            case "laser-filter_nbt" -> new LaserPages(List.of("attributes", "color", "custom_model_data", "damage",
                    "display", "enchantments", "hideflags", "lore", "name", "repaircost", "trim"), "unbreakable");
            default -> null;
        };
    }

    private LaserPages(List<String> first, String added) {
        this.first = first;
        this.added = added;
    }

    public void seed(ItemStack held) {
        try {
            held.getItem().getClass().getMethod("setTags", ItemStack.class, List.class)
                    .invoke(null, held, new ArrayList<>(first));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot load the LaserIO filter", error);
        }
    }

    public boolean saved(ItemStack held) {
        try {
            var tags = held.getItem().getClass().getMethod("getTags", ItemStack.class).invoke(null, held);
            return held.getCount() == 1 && result().equals(tags);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read the saved LaserIO filter", error);
        }
    }

    private List<String> result() {
        var result = new ArrayList<>(first);
        result.remove(9);
        result.add(added);
        return result;
    }

    public enum Action {
        FOCUS(30, 31), ENTER(30, 31), POINT(65, 139), SELECT(65, 139, "selected"),
        LEAVE(106, 163), NEXT(106, 163, "next"), STALE_REMOVE(143, 13), BACK(64, 163),
        DOWN(82, 119), UP(82, 119), DOWN_AGAIN(82, 119), UP_AGAIN(82, 119),
        REPOINT(65, 139), RESELECT(65, 139), TO_REMOVE(143, 13), REMOVE(143, 13, "removed");

        public final int x, y;
        public final String frame;

        Action(int x, int y) { this(x, y, null); }

        Action(int x, int y, String frame) {
            this.x = x;
            this.y = y;
            this.frame = frame;
        }

        public boolean pointer() { return this == POINT || this == LEAVE || this == REPOINT || this == TO_REMOVE; }
        public boolean wheel() { return this == DOWN || this == UP || this == DOWN_AGAIN || this == UP_AGAIN; }
        public double delta() { return this == DOWN || this == DOWN_AGAIN ? -1 : 1; }
    }

    public void type(Screen screen, String version) {
        boolean classic = CreativeInput.classic(version);
        CreativeInput.type(screen, added, classic);
        CreativeInput.tap(screen, 257, classic);
    }

    public boolean draft(Object screen, String expected) {
        return first.equals(value(screen, "tags")) && expected.equals(((EditBox) value(screen, "tagField")).getValue());
    }

    private static Object value(Object screen, String field) {
        try {
            var f = screen.getClass().getDeclaredField(field);
            f.setAccessible(true);
            return f.get(screen);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read LaserIO " + field, error);
        }
    }

    public boolean ready(Action action, Object screen, boolean hosted) {
        var tags = (List<?>) value(screen, "tags");
        var visible = (List<?>) value(screen, "displayTags");
        int page = (int) value(screen, "page"), selected = (int) value(screen, "selectedSlot");
        int hovered = (int) value(screen, "overSlot");
        return switch (action) {
            case FOCUS -> ((EditBox) value(screen, "tagField")).isFocused() && first.equals(tags);
            case ENTER -> tags.size() == 12 && tags.contains(added) && (int) value(screen, "maxPages") == 1;
            case POINT, REPOINT -> hovered == 9;
            case SELECT, RESELECT -> selected == 9 && visible.get(9).equals(first.get(9));
            case LEAVE, TO_REMOVE -> hovered == -1;
            case NEXT, DOWN, DOWN_AGAIN, STALE_REMOVE -> {
                boolean last = page == 1 && tags.size() == 12 && List.of(added).equals(visible);
                if (last && action == Action.NEXT && !hosted)
                    System.out.println("LASER_FILTER_PAGE visible=" + visible.size() + " selected=" + selected);
                yield last && (!hosted || selected == -1);
            }
            case BACK, UP, UP_AGAIN -> page == 0 && first.equals(visible) && tags.size() == 12;
            case REMOVE -> page == 0 && selected == -1 && result().equals(tags) && tags.equals(visible);
        };
    }
}
