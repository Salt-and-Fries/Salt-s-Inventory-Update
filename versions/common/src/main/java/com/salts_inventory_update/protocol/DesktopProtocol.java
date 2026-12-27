package com.salts_inventory_update.protocol;

/** Mapping-independent desktop protocol contract shared by every game version. */
public final class DesktopProtocol {
    // Version 7 carries the server's storage restriction independently of visibility.
    // A v6 reader would interpret the hidden, manual-only value 2 as visible.
    public static final int VERSION = 7;

    /** The display byte in the opening snapshot. Keep the original visibility bit. */
    public enum Display {
        HIDDEN(0), VISIBLE(1), HIDDEN_MANUAL(2), VISIBLE_MANUAL(3);

        private final int flags;
        Display(int flags) { this.flags = flags; }
        public int flags() { return flags; }
        public boolean visible() { return (flags & 1) != 0; }
        public boolean manualStorage() { return (flags & 2) != 0; }
        public static Display of(boolean visible, boolean manual) {
            return decode((visible ? 1 : 0) | (manual ? 2 : 0));
        }
        public static Display decode(int flags) {
            return switch (flags) {
                case 0 -> HIDDEN;
                case 1 -> VISIBLE;
                case 2 -> HIDDEN_MANUAL;
                case 3 -> VISIBLE_MANUAL;
                default -> throw new IllegalArgumentException("Invalid desktop display flags " + flags);
            };
        }
    }
    public static final int HELLO_TIMEOUT_TICKS = 100;

    public static final long CAP_INVENTORY_TOPOLOGY = 1L;
    public static final long CAP_LINK_GRAPH = 1L << 1;
    public static final long CAP_RECIPE_TRANSFER = 1L << 2;
    public static final long CAP_CUSTOM_WINDOWS = 1L << 3;
    public static final long KNOWN_CAPABILITIES = CAP_INVENTORY_TOPOLOGY
        | CAP_LINK_GRAPH
        | CAP_RECIPE_TRANSFER
        | CAP_CUSTOM_WINDOWS;

    public static final int MAX_ENVELOPE_BYTES = 1024 * 1024;
    public static final int MAX_CUSTOM_DATA_BYTES = 32 * 1024;
    public static final int MAX_SOURCE_TEXT_LENGTH = 512;
    public static final int MAX_EXPANSION_SLOTS = 4_096;
    public static final int MAX_DESKTOP_SESSIONS = 16;
    public static final int MAX_OPEN_SESSION_ITEMS = 8_192;
    public static final int MAX_MENU_DATA_VALUES = 4_096;
    public static final int MAX_MOUNT_COLUMNS = 5;
    public static final int MAX_FORCED_MENU_IDS = 256;
    // ATM10 8.8 advertises 1,112 distinct menus with Compatibility installed.
    // Bound all three declarations before allocation, independently of forced overrides.
    public static final int MAX_SUPPORTED_MENU_IDS = 2_048;
    public static final int MAX_IDENTIFIER_LENGTH = 256;

    public static final int MAX_RECIPE_SLOTS = 128;
    public static final int MAX_TRANSFER_REQUIREMENTS = 128;
    public static final int MAX_ALTERNATIVES_PER_REQUIREMENT = 32;
    public static final int MAX_TRANSFER_ALTERNATIVES = 512;
    public static final int MAX_TRANSFER_CRAFTS = 64;
    public static final int MAX_TRANSFER_ATTEMPTS = 100_000;

    public static final int MAX_DORMANT_SOURCES = 16;
    public static final int DORMANT_SOURCE_TTL_TICKS = 6_000;
    public static final int DORMANT_PROBE_INTERVAL_TICKS = 10;
    public static final int MAX_LINK_NODES = 128;
    public static final int MAX_LINK_EDGES = 512;


    private DesktopProtocol() {
    }

    public static int requireCount(String field, int value, int maximum) {
        if (value < 0 || value > maximum) {
            throw new IllegalArgumentException(field + " must be between 0 and " + maximum + ", got " + value);
        }
        return value;
    }

    public static long sanitizeCapabilities(long capabilities) {
        return capabilities & KNOWN_CAPABILITIES;
    }
}
