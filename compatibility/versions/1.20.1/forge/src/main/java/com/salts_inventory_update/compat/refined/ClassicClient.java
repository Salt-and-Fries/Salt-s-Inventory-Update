package com.salts_inventory_update.compat.refined;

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
    private static final ClassicScope<ClassicView> RECEIVING = new ClassicScope<>();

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

    public static ClassicView receiving() { return RECEIVING.current(); }

    public static ClassicView current() {
        var receiving = RECEIVING.current();
        if (receiving != null) return receiving;
        return DesktopClientApi.currentNativeMenu() instanceof ClassicView owner ? owner : null;
    }

    public static <T> boolean apply(Class<T> type, Consumer<T> callback) {
        var owner = RECEIVING.current();
        if (owner == null) return false;
        callback.accept(type.cast(owner.siu$classicScreen()));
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
            var owner = (ClassicView) context.model();
            var screen = owner.siu$classicScreen();
            if (screen == null || screen.getMenu() != context.model()) throw new IllegalStateException("Missing RS screen");
            var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
            try {
                var update = ClassicPackets.UPDATES.get(buffer.readUnsignedByte());
                if (!update.owner().isInstance(context.model()))
                    throw new IllegalArgumentException("RS update for another menu");
                RECEIVING.with(owner, () -> update.receive(buffer, context.minecraft().getConnection().getConnection(),
                        NetworkDirection.PLAY_TO_CLIENT));
            } finally {
                buffer.release();
            }
        }
    }
}
