package com.salts_inventory_update.compat.engineering;

import blusunrize.immersiveengineering.common.blocks.wooden.ModWorkbenchBlockEntity;
import blusunrize.immersiveengineering.common.gui.IEContainerMenu;
import blusunrize.immersiveengineering.common.gui.MaintenanceKitContainer;
import blusunrize.immersiveengineering.common.network.MessageContainerData;
import blusunrize.immersiveengineering.common.network.MessageSetGhostSlots;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.compat.engineering.mixin.EngineeringSnapshotMixin;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;

public final class EngineeringWire {
    static final boolean EDITABLE_CRATES = false;
    static final net.minecraft.resources.ResourceLocation KIT = EngineeringMenus.UPDATE;
    private EngineeringWire() {}

    public static boolean detachedOpen(Object raw) {
        var event = (PlayerContainerEvent.Open) raw;
        return event.getEntity() instanceof ServerPlayer player && EngineeringMenus.detached(player, event.getContainer());
    }

    static byte[] encode(MessageContainerData data, ServerPlayer player) {
        return write(data::toBytes);
    }

    private static byte[] write(Consumer<FriendlyByteBuf> writer) {
        var output = new FriendlyByteBuf(Unpooled.buffer());
        try {
            writer.accept(output);
            var data = new byte[output.readableBytes()];
            output.readBytes(data);
            return data;
        } finally {
            output.release();
        }
    }

    static void receive(IEContainerMenu menu, RegistryAccess registries, byte[] data) {
        var input = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            var update = new MessageContainerData(input);
            if (input.isReadable()) throw new IllegalArgumentException("Trailing Immersive Engineering data");
            menu.receiveSync(((EngineeringSnapshotMixin) update).siu$fields());
        } finally {
            input.release();
        }
    }

    // The ordinary Forge message truncates vanilla IDs to a byte. Session
    // numbers are wider, so carry the full ID and the original editor tag.
    public static byte[] action(int id, net.minecraft.nbt.CompoundTag tag) {
        return write(output -> {
            output.writeInt(id);
            output.writeNbt(tag);
        });
    }

    public static byte[] samples(MessageSetGhostSlots message) {
        return write(message::toBytes);
    }

    static java.util.Map<Integer, net.minecraft.world.item.ItemStack> samples(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        // The publisher constructor preallocates from an unbounded int.
        // Decode the same pairs only after applying the pattern-size bound.
        var input = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        try {
            int size = input.readInt();
            if (size < 1 || size > 9) return java.util.Map.of();
            var values = new java.util.HashMap<Integer, net.minecraft.world.item.ItemStack>();
            for (int i = 0; i < size; i++)
                if (values.put(input.readInt(), input.readItem()) != null) return java.util.Map.of();
            return input.isReadable() ? java.util.Map.of() : values;
        } finally {
            input.release();
        }
    }

    static boolean update(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        var input = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        try {
            if (input.readInt() != menu.containerId) return false;
            var tag = input.readNbt();
            if (tag == null || input.isReadable()) return false;
            if (menu instanceof MaintenanceKitContainer)
                ModWorkbenchBlockEntity.applyConfigTo(menu.getSlot(0).getItem(), tag);
            else if (menu instanceof IEContainerMenu station) station.receiveMessageFromScreen(tag);
            else return false;
            return true;
        } finally {
            input.release();
        }
    }
}
