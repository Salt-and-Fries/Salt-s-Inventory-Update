package com.salts_inventory_update.compat.nativewindows;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/** The holder and final requester edit belong to one native Create or Create Fly menu. */
public interface CreateMenuHost {
    Object salts$createHolder();

    boolean salts$finishRequester(BlockPos target, Consumer<ServerPlayer> action);
}
