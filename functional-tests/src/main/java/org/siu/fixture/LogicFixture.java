package org.siu.fixture;

/** Exercise the original Little Big Redstone menu state without linking its optional classes at launch. */
public final class LogicFixture {
    public static final String GATE = "little_big_redstone:not_gate";
    public static final String NOTES = "little_big_redstone:note_board";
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

    private static Object read(Object owner, String name) {
        try {
            return owner.getClass().getMethod(name).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read circuit " + name, failure);
        }
    }
}
