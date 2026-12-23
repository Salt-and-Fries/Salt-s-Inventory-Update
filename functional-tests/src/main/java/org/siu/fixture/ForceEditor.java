package org.siu.fixture;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The two standalone editors open through crouch-use, independent of a container. */
public final class ForceEditor {
    private static final String NAME = "Amber";
    private final boolean rod;
    private final String version;
    private Object selected;

    public ForceEditor(String item, String version) {
        this.rod = ForceCraftFixture.ROD.equals(item);
        this.version = version;
    }

    public static boolean supports(String item) {
        return ForceCraftFixture.storageItem(item) != null || ForceCraftFixture.ROD.equals(item);
    }

    private static Class<?> type() throws ClassNotFoundException {
        return Class.forName("net.minecraft.core.component.DataComponentType");
    }

    private Object component(String property) throws ReflectiveOperationException {
        String folder = version.startsWith("26.") ? "registry" : "components";
        var field = Class.forName("com.mrbysco.forcecraft." + folder + ".ForceComponents").getField(property);
        return ((Supplier<?>) field.get(null)).get();
    }

    public void upgrade(Player player) {
        if (!rod) return;
        try {
            ItemStack.class.getMethod("set", type(), Object.class)
                    .invoke(player.getMainHandItem(), component("ENDER"), true);
            player.getInventory().setChanged();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot apply the Ender upgrade", failure);
        }
    }

    private Object read(Player player, String key) {
        var stack = player.getMainHandItem();
        try {
            if (version.equals("1.20.1")) {
                Object tag = ItemStack.class.getMethod("getTag").invoke(stack);
                return tag == null ? null : tag.getClass().getMethod("getInt", String.class).invoke(tag, "Color");
            }
            return ItemStack.class.getMethod("get", type()).invoke(stack, component(key));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read ForceCraft " + key, failure);
        }
    }

    public boolean ready(Player player) { return !rod || Boolean.TRUE.equals(read(player, "ENDER")); }

    public boolean shown(Object screen) {
        String suffix = rod ? ".ChangeEnderPosScreen" : ".pack.RenameAndRecolorScreen";
        return screen != null && screen.getClass().getName().endsWith(suffix);
    }

    private static EditBox name(Screen screen) {
        return screen.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast)
                .findFirst().orElseThrow();
    }

    private static Object color(Screen screen) {
        try {
            var field = screen.getClass().getDeclaredField("selectedColor");
            field.setAccessible(true);
            return field.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read ForceCraft color", failure);
        }
    }

    public void edit(Screen screen, BiConsumer<Integer, Integer> click, boolean cancel) {
        if (cancel) {
            if (!NAME.equals(name(screen).getValue())) throw new IllegalStateException("Saved name missing on reopen");
            name(screen).setValue("Discard me");
            return;
        }
        var previous = rod ? null : color(screen);
        click.accept(name(screen).getX() + (rod ? 29 : 10), name(screen).getY() + 36);
        if (!rod) {
            selected = color(screen);
            if (selected.equals(previous)) throw new IllegalStateException("Color did not change");
        }
        name(screen).setValue(NAME);
    }

    public void finish(Screen screen, BiConsumer<Integer, Integer> click, boolean cancel) {
        click.accept(name(screen).getX() + (cancel ? 90 : 151), name(screen).getY() + 36);
    }

    public boolean saved(Player player) {
        if (!rod) return NAME.equals(player.getMainHandItem().getHoverName().getString())
                && selected != null && selected.equals(read(player, "PACK_COLOR"));
        var data = read(player, "ENDER_DATA");
        if (data == null) return false;
        try {
            var pos = (GlobalPos) data.getClass().getMethod("globalPos").invoke(data);
            return pos.pos().equals(player.blockPosition()) && NAME.equals(data.getClass().getMethod("name").invoke(data));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read saved Ender position", failure);
        }
    }
}
