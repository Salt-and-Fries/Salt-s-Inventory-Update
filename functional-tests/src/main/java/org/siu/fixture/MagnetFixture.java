package org.siu.fixture;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Click the publisher's own controls and read the backing object on each side. */
public final class MagnetFixture {
    public static final String ITEM = "simplemagnets:advancedmagnet";
    private final boolean held;
    private final List<Button> controls;
    private final Map<Button, Object> expected = new EnumMap<>(Button.class);
    private Map<Button, Object> initial;

    public enum Button {
        X("getRangeX", 28, 68), Y("getRangeY", 65, 68), Z("getRangeZ", 102, 68),
        AREA("getShowRange", 140, 56), WHITELIST("getFilterWhitelist", 185, 98),
        DURABILITY("getFilterDurability", 207, 98),
        ITEMS("collectItems", 19, 46), XP("collectXp", 127, 46),
        ITEM_RANGE("itemRange", 61, 46), XP_RANGE("xpRange", 169, 46),
        HELD_WHITELIST("isWhitelist", 185, 88), HELD_DURABILITY("isFilterDurability", 207, 88);

        final String getter;
        private final int x, y;
        Button(String getter, int x, int y) { this.getter = getter; this.x = x; this.y = y; }
        public int x(boolean restore) { return restore && (this == ITEM_RANGE || this == XP_RANGE) ? x + 34 : x; }
        public int y(boolean restore) { return restore && (this == X || this == Y || this == Z) ? y - 26 : y; }

        Object legacy(Object item, Object tag) throws ReflectiveOperationException {
            if (this == HELD_WHITELIST || this == HELD_DURABILITY)
                return tag.getClass().getMethod("getBoolean", String.class).invoke(tag,
                        this == HELD_WHITELIST ? "whitelist" : "filterDurability");
            String method = switch (this) {
                case ITEMS -> "canPickupItems";
                case XP -> "canPickupXp";
                case ITEM_RANGE -> "getRangeItems";
                case XP_RANGE -> "getRangeXp";
                default -> throw new IllegalStateException("Unknown legacy magnet setting " + this);
            };
            var reader = item.getClass().getDeclaredMethod(method, tag.getClass());
            reader.setAccessible(true);
            return reader.invoke(item, tag);
        }
    }

    public MagnetFixture(boolean held, boolean filtered) {
        this.held = held;
        controls = held ? List.of(Button.ITEM_RANGE, Button.XP_RANGE, Button.HELD_WHITELIST, Button.HELD_DURABILITY,
                Button.ITEMS, Button.XP) : filtered ? List.of(Button.X, Button.Y, Button.Z, Button.AREA,
                Button.WHITELIST, Button.DURABILITY) : List.of(Button.X, Button.Y, Button.Z, Button.AREA);
    }

    public List<Button> buttons(boolean restore) {
        // The two range controls are disabled when the corresponding toggle is off.
        if (held && restore) return List.of(Button.ITEMS, Button.XP, Button.ITEM_RANGE, Button.XP_RANGE,
                Button.HELD_WHITELIST, Button.HELD_DURABILITY);
        return controls;
    }

    public void start(Level level, BlockPos pos, Player player) {
        initial = read(level, pos, player);
        expected.putAll(initial);
    }

    public void expect(Button button, boolean restore) {
        Object previous = expected.get(button);
        expected.put(button, previous instanceof Boolean enabled ? !enabled : (int) previous + (restore ? 1 : -1));
    }

    public boolean matches(Level level, BlockPos pos, Player player) {
        return expected.equals(read(level, pos, player));
    }

    public boolean confirmed(Level level, BlockPos pos, Player player, boolean restore) {
        return matches(level, pos, player) && initial.equals(expected) == restore;
    }

    private Map<Button, Object> read(Level level, BlockPos pos, Player player) {
        var values = new EnumMap<Button, Object>(Button.class);
        try {
            Object source;
            if (!held) {
                source = level.getBlockEntity(pos);
                if (source == null) throw new IllegalStateException("Missing coil at " + pos);
            } else {
                var stack = player.getMainHandItem();
                var magnet = stack.getItem();
                if (java.util.Arrays.stream(magnet.getClass().getFields()).noneMatch(field -> field.getName().equals("SETTINGS"))) {
                    // Before data components, let the publisher read the range defaults from an empty tag.
                    var getter = stack.getClass().getMethod("getTag");
                    var tag = getter.invoke(stack);
                    if (tag == null) tag = getter.getReturnType().getConstructor().newInstance();
                    for (var button : controls) values.put(button, button.legacy(magnet, tag));
                    return values;
                }
                var type = magnet.getClass().getField("SETTINGS").get(null);
                source = stack.getClass().getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                        .invoke(stack, type);
                if (source == null) source = Class.forName("com.supermartijn642.simplemagnets.AdvancedMagnet$Settings")
                        .getMethod("defaultSettings").invoke(null);
            }
            for (var button : controls) values.put(button, source.getClass().getMethod(button.getter).invoke(source));
            return values;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing magnet state", error);
        }
    }
}
