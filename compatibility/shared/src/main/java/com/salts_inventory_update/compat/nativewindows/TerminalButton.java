package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.compat.nativewindows.CraftingGridActions.Action;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** AE2 lays out its embedded screen without the ordinary screen-init event.
 * Snapshot the provider's artwork and offsets on open, then move the hit
 * targets with the matrix when rows are added, removed or repositioned. */
record TerminalButton(int row, boolean relative, int x, int y, int width, int height, Icons normal, Icons shifted) {
    record Icon(int u, int v) {}

    record Icons(Icon idle, Icon hover, Icon disabled) {
        Icon at(boolean enabled, boolean over) { return !enabled ? disabled : over ? hover : idle; }
    }

    static List<TerminalButton> read(Object grid) {
        try {
            String api = CraftingGridActions.ROOT + "api.";
            Class<?> settings = Class.forName(api + "GridGuiSettings");
            if (!settings.isInstance(grid)) return List.of();
            Class<?> type = Class.forName(api + "TweakType");
            var style = settings.getMethod("getButtonStyle").invoke(grid);
            var properties = style.getClass().getMethod("getTweak", type);
            var alignment = ((Enum<?>) settings.getMethod("getButtonAlignment").invoke(grid)).name();
            int sx = read(style, "getSpacingX"), sy = read(style, "getSpacingY");
            int mx = read(style, "getMarginX"), my = read(style, "getMarginY");
            int dx = read(grid, "getButtonAlignmentOffsetX"), dy = read(grid, "getButtonAlignmentOffsetY");
            var buttons = new ArrayList<TerminalButton>(3);
            for (int row = 0; row < 3; row++) {
                Object tweak = type.getField(Action.ALL[row].name).get(null);
                if (!(boolean) settings.getMethod("isButtonVisible", type).invoke(grid, tweak)) continue;
                var position = (Optional<?>) settings.getMethod("getButtonPosition", type).invoke(grid, tweak);
                int x = dx, y = dy, index = buttons.size();
                if (position.isPresent()) {
                    x = read(position.get(), "getX");
                    y = read(position.get(), "getY");
                } else switch (alignment) {
                    case "LEFT" -> { x -= sx + mx; y += sy * index; }
                    case "RIGHT" -> { x += 54 + mx; y += sy * index; }
                    case "TOP" -> { x += sx * index; y -= sy + my; }
                    case "BOTTOM" -> { x += sx * index; y += 54 + my; }
                    default -> throw new IllegalStateException("Unknown crafting button alignment " + alignment);
                }
                var art = properties.invoke(style, tweak);
                var alternate = properties.invoke(style, type.getField(Action.ALL[row + 3].name).get(null));
                buttons.add(new TerminalButton(row, position.isEmpty(), x, y, read(art, "getWidth"), read(art, "getHeight"),
                        icons(art), icons(alternate)));
            }
            return List.copyOf(buttons);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Crafting Tweaks terminal controls", error);
        }
    }

    private static int read(Object object, String name) throws ReflectiveOperationException {
        return (int) object.getClass().getMethod(name).invoke(object);
    }

    private static Icons icons(Object properties) throws ReflectiveOperationException {
        return new Icons(icon(properties, "NORMAL"), icon(properties, "HOVER"), icon(properties, "DISABLED"));
    }

    private static Icon icon(Object properties, String name) throws ReflectiveOperationException {
        Class<?> state = Class.forName(CraftingGridActions.ROOT + "api.ButtonState");
        var icon = properties.getClass().getMethod("getState", state).invoke(properties, state.getField(name).get(null));
        return new Icon(read(icon, "getTextureX"), read(icon, "getTextureY"));
    }
}
