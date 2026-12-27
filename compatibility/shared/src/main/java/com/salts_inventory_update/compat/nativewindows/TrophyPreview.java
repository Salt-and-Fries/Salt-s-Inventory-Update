package com.salts_inventory_update.compat.nativewindows;

/** A local editor on a client-side trophy. Saving and server synchronization remain publisher-owned. */
public interface TrophyPreview {
    void siu$beginTrophyPreview();
    void siu$finishTrophyPreview(boolean accept);

    /** The two releases put the same private field on the screen but use different entity classes. */
    static TrophyPreview subject(Object screen) {
        try {
            var field = screen.getClass().getDeclaredField("trophy");
            field.setAccessible(true);
            return (TrophyPreview) field.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot find the trophy being edited", failure);
        }
    }

    interface Rotation {
        Runnable siu$undoTrophyRotation();
    }
}
