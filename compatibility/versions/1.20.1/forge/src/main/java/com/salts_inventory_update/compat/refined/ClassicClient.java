package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.screen.BaseScreen;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkDirection;

public final class ClassicClient {
    private static final ThreadLocal<BaseScreen<?>> RECEIVING = new ThreadLocal<>();

    private ClassicClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(mc -> CompatibilityRegistrations.register("refinedstorage", () ->
                DesktopClientApi.registerNativeMatcher(ResourceIds.of("salts_inventory_compat", "refined_classic"),
                        95, ClassicWindows.install(), lookup -> true, lookup -> new View())));
    }

    public static boolean send(Object message) {
        int id = ClassicPackets.find(ClassicPackets.ACTIONS, message);
        if (id < 0) return false;
        var action = ClassicPackets.ACTIONS.get(id);
        return DesktopClientApi.sendNativePayload(action.owner(), ClassicWindows.ACTION, () -> action.encode(id, message));
    }

    public static <T> boolean apply(Class<T> type, Consumer<T> callback) {
        var screen = RECEIVING.get();
        if (screen == null) return false;
        callback.accept(type.cast(screen));
        return true;
    }

    private static final class View implements DesktopNativeTemplate<AbstractContainerMenu, ClassicChunks> {
        @Override public ClassicChunks createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
            return new ClassicChunks();
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, ClassicChunks> context) {
            return ClassicLayout.compose(context.nativeView());
        }

        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, ClassicChunks> context,
                                            ResourceLocation channel, byte[] fragment) {
            if (!channel.equals(ClassicWindows.UPDATE)) return;
            var data = context.state().receive(fragment);
            if (data == null) return;
            var screen = ((ClassicView) context.model()).siu$classicScreen();
            if (screen == null || screen.getMenu() != context.model()) throw new IllegalStateException("Missing RS screen");
            var previous = RECEIVING.get();
            RECEIVING.set(screen);
            var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
            try {
                var update = ClassicPackets.UPDATES.get(buffer.readUnsignedByte());
                if (!update.owner().isInstance(context.model()))
                    throw new IllegalArgumentException("RS update for another menu");
                update.receive(buffer, context.minecraft().getConnection().getConnection(), NetworkDirection.PLAY_TO_CLIENT);
            } finally {
                buffer.release();
                if (previous == null) RECEIVING.remove();
                else RECEIVING.set(previous);
            }
        }
    }
}
