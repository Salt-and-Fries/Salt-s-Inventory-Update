package com.salts_inventory_update.compat.ae2.nativeview;

/** Check the lookup contract that render, layout and the server use for optional native classes. */
public final class AddonFieldsProbe {
    private static class Screen {
        private int visibleRows;
        private Object control;
    }
    private static final class Wireless extends Screen {
        private final String name = "wireless";
    }
    private static final class Other extends Screen {
        private final String name = "other";
    }

    public static void main(String[] args) {
        var first = new Wireless();
        var second = new Wireless();
        var other = new Other();
        AddonFields.setField(first, "visibleRows", AdvancedAeLayout.rows(97));
        AddonFields.setField(second, "visibleRows", 3);
        if (!AddonFields.field(first, "visibleRows").equals(4)
                || !AddonFields.field(second, "visibleRows").equals(3)
                || !AddonFields.field(other, "visibleRows").equals(0))
            throw new AssertionError("Cached field lost ownership of the live screen");
        if (AddonFields.optionalField(new Screen(), "name") != null
                || !AddonFields.field(first, "name").equals("wireless")
                || !AddonFields.field(other, "name").equals("other"))
            throw new AssertionError("Optional lookup escaped its declaring class");
        if (AddonFields.optionalField(first, "control") != null)
            throw new AssertionError("Unexpected initial control");
        var button = new Object();
        AddonFields.setField(first, "control", button);
        if (AddonFields.field(first, "control") != button || AdvancedAeLayout.rows(95) != 4)
            throw new AssertionError("Screen refresh lost live widget or catalog row");
    }
}
