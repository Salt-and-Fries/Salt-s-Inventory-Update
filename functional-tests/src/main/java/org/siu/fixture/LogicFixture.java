package org.siu.fixture;

import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Exercise the original Little Big Redstone menu state without linking its optional classes at launch. */
public final class LogicFixture {
    public static final String GATE = "little_big_redstone:not_gate";
    public static final String NOTES = "little_big_redstone:note_board";
    public static final String NOTE = "little_big_redstone:yellow_sticky_note";
    public static final int BOARD_X = 127, BOARD_Y = 71;
    public static final int MODE_X = 87, MODE_Y = 16, SAVE_X = 45, SAVE_Y = 177;

    private LogicFixture() {}

    /** Same singleton sent by the publisher's note board key binding. */
    public static void openNotes() {
        try {
            var packet = Class.forName("net.swedz.little_big_redstone.network.packet.OpenNoteBoardPacket");
            packet.getMethod("sendToServer").invoke(packet.getField("INSTANCE").get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open the note board", failure);
        }
    }

    public static boolean oneComponent(Object menu) {
        return Integer.valueOf(1).equals(read(read(read(menu, "microchip"), "components"), "size"));
    }

    public static boolean strong(Object menu) {
        return "STRONG".equals(((Enum<?>) read(read(menu, "logicConfig"), "mode")).name());
    }

    public static boolean note(ItemStack stack) {
        return stack.getCount() == 1 && NOTE.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    public static void seedNote(Player player, ItemStack stack) {
        player.getInventory().setItem(9, stack);
        player.inventoryMenu.broadcastChanges();
    }

    /** The note board uses screen coordinates, with a 176 x 90 inventory anchored 24px above the bottom. */
    public enum Note {
        GRAB, PLACE, ENLARGE, LIFT, MOVE, REOPEN, TAKE, RETURN;

        public String label() { return "logic-note-" + name().toLowerCase(java.util.Locale.ROOT); }

        public void apply(Screen screen, String version) {
            switch (this) {
                case GRAB, RETURN -> HostedInput.click(screen, version, (screen.width - 176) / 2 + 16, screen.height - 114 + 16);
                case PLACE, LIFT -> HostedInput.click(screen, version, 160, 155);
                case ENLARGE -> HostedInput.scroll(screen, version, 160, 155, 1);
                case MOVE, TAKE -> HostedInput.click(screen, version, 480, 155);
                case REOPEN -> openNotes();
            }
        }

        public boolean ready(Object screen, Player player) {
            return screen instanceof Screen board && board.getClass().getName().endsWith(".NoteBoardScreen")
                    && board.width == 640 && board.height == 450 && matches(read(board, "contents"), player);
        }

        public boolean installed(Player player) {
            try {
                var key = Class.forName("net.swedz.little_big_redstone.LBRAttachments").getField("NOTE_BOARD").get(null);
                var contents = player.getClass().getMethod("getData", Supplier.class).invoke(player, key);
                return matches(contents, player);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read server note board", failure);
            }
        }

        private boolean matches(Object contents, Player player) {
            var source = player.getInventory().getItem(9);
            var cursor = player.containerMenu.getCarried();
            if (player.containerMenu == player.inventoryMenu || (this == RETURN ? !note(source) : !source.isEmpty()))
                return false;
            boolean held = this == GRAB || this == LIFT || this == TAKE;
            if (held ? !note(cursor) : !cursor.isEmpty()) return false;
            int count = (int) read(contents, "size");
            if (held || this == RETURN) return count == 0;
            if (count != 1) return false;
            var entry = ((Iterable<?>) contents).iterator().next();
            int size = this == PLACE ? 90 : 135;
            int x = this == PLACE || this == ENLARGE ? 160 : 480;
            return note((ItemStack) read(entry, "stack")) && (int) read(entry, "size") == size
                    && coordinate(entry, "x", 640) == x - size / 2
                    && coordinate(entry, "y", 450) == 155 - size / 2;
        }

        private static int coordinate(Object entry, String axis, int extent) {
            try {
                return (int) entry.getClass().getMethod(axis, int.class).invoke(entry, extent);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read sticky note " + axis, failure);
            }
        }
    }

    private static Object read(Object owner, String name) {
        try {
            return owner.getClass().getMethod(name).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read circuit " + name, failure);
        }
    }
}
