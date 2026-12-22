package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.StorageCell;
import appeng.me.storage.NullInventory;

/**
 * A client menu host needs no second copy of a server-only cell. The ME storage
 * screen reads its repository and balance updates from AE2's regular packets.
 */
public final class PortableCellClientView extends NullInventory implements StorageCell {
    public static final PortableCellClientView INSTANCE = new PortableCellClientView();

    private PortableCellClientView() {}

    @Override public CellState getStatus() { return CellState.ABSENT; }
    @Override public double getIdleDrain() { return 0; }
    @Override public void persist() { /* No client-owned storage. */ }
}
