package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.api.storage.cache.IStorageCacheListener;
import com.refinedmods.refinedstorage.api.util.StackListResult;
import com.refinedmods.refinedstorage.container.GridContainerMenu;
import java.util.List;

/** The grid adds and removes this same listener when its network changes. */
public record ClassicObserver<T>(GridContainerMenu owner, IStorageCacheListener<T> delegate)
        implements IStorageCacheListener<T> {
    @Override public void onAttached() { ClassicWindows.observing(owner, delegate::onAttached); }
    @Override public void onInvalidated() { ClassicWindows.observing(owner, delegate::onInvalidated); }
    @Override public void onChanged(StackListResult<T> delta) {
        ClassicWindows.observing(owner, () -> delegate.onChanged(delta));
    }
    @Override public void onChangedBulk(List<StackListResult<T>> deltas) {
        ClassicWindows.observing(owner, () -> delegate.onChangedBulk(deltas));
    }
}
