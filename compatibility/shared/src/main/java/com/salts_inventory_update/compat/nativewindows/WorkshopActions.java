package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import static com.salts_inventory_update.compat.nativewindows.FurnitureAppliance.ROOT;

/** The native Framework C2S messages consult player.containerMenu. Keep the upstream menus,
 * delivery rules and package representation, addressing each action to its desktop owner. */
public final class WorkshopActions {
    static final String TABLE = FurnitureAppliance.MOD + ":workbench";
    static final String POST = FurnitureAppliance.MOD + ":post_box";
    static final int MAX_NOTE = 1024;
    static final int FIRST = 1, LAST = 2;
    private static final int CHUNK = (DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES - 1) / 8;
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();
    private static volatile CountSender counts;

    private WorkshopActions() {}

    @FunctionalInterface
    interface CountSender {
        boolean send(ServerPlayer player, int sessionId, byte[] data);
    }

    static synchronized void bind(BiConsumer<MenuType<AbstractContainerMenu>,
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>> register, CountSender relay) {
        var bench = NativeMenuSupport.type(TABLE);
        if (bench != null && REGISTERED.add(bench)) {
            counts = relay;
            register.accept(bench, WorkshopActions::neighbors);
        }
        var post = NativeMenuSupport.type(POST);
        if (post != null && REGISTERED.add(post)) register.accept(post, WorkshopActions::post);
    }

    public static boolean owns(AbstractContainerMenu menu, Object workbench) {
        return menu.getClass().getName().equals(ROOT + "inventory.WorkbenchMenu")
            && !menu.slots.isEmpty() && menu.getSlot(0).container == workbench;
    }

    private static boolean valid(DesktopServerPayloadContext<?> context, String name) {
        var menu = context.menu();
        var player = context.player();
        return context.visible() && !player.isSpectator() && menu.containerId == context.sessionId()
            && menu.getClass().getName().equals(ROOT + "inventory." + name + "Menu")
            && menu.stillValid(player) && !menu.slots.isEmpty()
            && menu.getSlot(0).container instanceof BlockEntity block
            && block.getClass().getName().equals(ROOT + "blockentity." + name + "BlockEntity")
            && player.level().getBlockEntity(block.getBlockPos()) == block;
    }

    private static void neighbors(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (context.data().length != 1 || context.data()[0] != 1 || !valid(context, "Workbench")) return;
        ForeignMenuAccess.invoke(context.menu(), "toggleSearchNeighbours");
        context.broadcastChanges();
    }

    /** Keep the native supply scan, change detection and four-tick throttle. Large networks
     * can contain more distinct items than a single desktop packet can represent. */
    public static void publish(ServerPlayer player, AbstractContainerMenu menu, Object message) {
        var relay = counts;
        if (relay == null) return;
        Map<?, ?> entries;
        try {
            var field = message.getClass().getDeclaredField("counts");
            field.setAccessible(true);
            entries = (Map<?, ?>) field.get(message);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing furniture supply counts", failure);
        }
        var iterator = entries.entrySet().iterator();
        int remaining = entries.size();
        do {
            int batch = Math.min(CHUNK, remaining);
            var data = ByteBuffer.allocate(1 + batch * 8);
            data.put((byte) ((remaining == entries.size() ? FIRST : 0) | (remaining == batch ? LAST : 0)));
            for (int i = 0; i < batch; i++) {
                var item = iterator.next();
                data.putInt((Integer) item.getKey()).putInt((Integer) item.getValue());
            }
            if (!relay.send(player, menu.containerId, data.array())) return;
            remaining -= batch;
        } while (remaining > 0);
    }

    private static void post(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var bytes = context.data();
        if (bytes.length < 16 || bytes.length > 16 + MAX_NOTE * 3 || !valid(context, "PostBox")) return;
        var data = ByteBuffer.wrap(bytes);
        var destination = new UUID(data.getLong(), data.getLong());
        var note = new String(bytes, 16, data.remaining(), StandardCharsets.UTF_8);
        if (note.length() > MAX_NOTE) return;
        var box = context.menu().getSlot(0).container;
        if (box.isEmpty()) return;
        var player = context.player();
        try {
            var delivery = Class.forName(ROOT + "mail.DeliveryService");
            var banned = delivery.getMethod("isBannedItem", ItemStack.class);
            for (int i = 0; i < box.getContainerSize(); i++) {
                var item = box.getItem(i);
                if (!item.isEmpty() && (boolean) banned.invoke(null, item)) return;
            }
            var service = (Optional<?>) delivery.getMethod("get", MinecraftServer.class)
                .invoke(null, player.level().getServer());
            if (service.isEmpty()) return;
            var parcel = Class.forName(ROOT + "item.PackageItem")
                .getMethod("create", Container.class, String.class, String.class)
                .invoke(null, box, note.isBlank() ? null : note, player.getName().getString());
            var result = delivery.getMethod("sendMail", UUID.class, ItemStack.class).invoke(service.get(), destination, parcel);
            boolean success = (boolean) ForeignMenuAccess.invoke(result, "success");
            if (success) {
                box.clearContent();
                box.setChanged();
                context.broadcastChanges();
            }
            var message = (Optional<?>) ForeignMenuAccess.invoke(result, "message");
            if (!success && message.isEmpty()) return;
            var text = message.isPresent() ? message.get().toString().getBytes(StandardCharsets.UTF_8) : new byte[0];
            context.sendToClient(context.channel(), ByteBuffer.allocate(1 + text.length)
                .put((byte) (success ? 1 : 0)).put(text).array());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to deliver a furniture package", failure);
        }
    }
}
