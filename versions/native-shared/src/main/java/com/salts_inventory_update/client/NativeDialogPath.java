package com.salts_inventory_update.client;

import java.util.ArrayList;

/** Identity-based ancestry for nested, local-only pages of a live menu. */
final class NativeDialogPath<S> {
    enum Change { SHOW, RESTORE_DESKTOP, DETACH }

    private final ArrayList<S> pages = new ArrayList<>();
    private final boolean fromDesktop;

    private NativeDialogPath(S owner, S first, boolean fromDesktop) {
        pages.add(owner);
        pages.add(first);
        this.fromDesktop = fromDesktop;
    }

    static <S> NativeDialogPath<S> begin(S owner, Object menu, Object liveMenu,
                                         S first, S parent, boolean fromDesktop) {
        if (owner == null || parent != owner || first == null || owner == first || menu == null || menu != liveMenu)
            return null;
        return new NativeDialogPath<>(owner, first, fromDesktop);
    }

    Change change(S next, S parent) {
        if (next == null) return Change.DETACH;
        for (int i = pages.size() - 1; i >= 0; --i) {
            if (pages.get(i) != next) continue;
            pages.subList(i + 1, pages.size()).clear();
            return i == 0 && fromDesktop ? Change.RESTORE_DESKTOP : Change.SHOW;
        }
        if (pages.get(pages.size() - 1) != parent) return Change.DETACH;
        pages.add(next);
        return Change.SHOW;
    }
}
