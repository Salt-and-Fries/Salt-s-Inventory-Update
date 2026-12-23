package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.compat.mekanism.mixin.UpdateAccess;
import io.netty.buffer.Unpooled;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.to_client.PacketQIOItemViewerGuiSync;
import mekanism.common.network.to_client.container.PacketUpdateContainer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class MachinePayloads {
    static final ResourceLocation ID = com.salts_inventory_update.compat.ResourceIds.of("salts_inventory_compat", "mekanism/tiles");
    private QioStream qioStream;

    static void registerFactories(Iterable<MenuType<?>> types) {
        // In 10.4 the first findType consumes allKnownTypes. A later registration
        // then reads the record's lazyUid before its constructor has assigned it.
        // JEI normally loads these holders when each plugin registers categories.
        // Without JEI, bring up the same installed categories before any menu.
        if (!DesktopEnvironment.isModLoaded("jei")) {
            loadCategories("mekanismgenerators", "mekanism.generators.client.jei.GeneratorsJEIRecipeType");
            loadCategories("mekmm", "com.jerry.mekmm.client.jei.MoreMachineJEIRecipeType");
        }
        for (var type : types) registerFactory(type);
    }

    private static void loadCategories(String mod, String holder) {
        if (!DesktopEnvironment.isModLoaded(mod)) return;
        try {
            Class.forName(holder);
        } catch (ClassNotFoundException failure) {
            throw new IllegalStateException("Missing Mekanism recipe categories for " + mod, failure);
        }
    }

    private static void registerFactory(MenuType<?> type) {
        if (!MekanismMachines.requiresOpeningData(type)) return;
        DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
            var buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
            try {
                return type.create(id, player.getInventory(), buf);
            } finally {
                buf.release();
            }
        });
    }

    public static boolean send(Object message) {
        if (!(message instanceof IMekanismPacket packet)) return false;
        var menu = DesktopClientApi.currentNativeMenu();
        if (!MekanismMachines.isRegisteredMachine(menu)) return false;
        var channel = MachinePackets.channel(packet.getClass());
        return DesktopServerApi.findPayloadHandler(menu.getType(), channel) != null
                && DesktopClientApi.sendNativePayload(menu.getClass(), channel, () -> MachinePackets.encode(packet));
    }

    void receive(DesktopWindowContext<AbstractContainerMenu, Void> context, ResourceLocation channel, byte[] data) {
        if (context.model() instanceof QIOItemViewerContainer dashboard
                && channel.equals(MachinePackets.channel(PacketQIOItemViewerGuiSync.class))) {
            if (qioStream == null) qioStream = new QioStream();
            qioStream.receive(dashboard, data);
            return;
        }
        if (!(context.model() instanceof MekanismContainer menu)
                || !channel.equals(MachinePackets.channel(PacketUpdateContainer.class))) return;
        var update = (UpdateAccess) MachinePackets.decode(data, PacketUpdateContainer::decode);
        if (update.siu$id() == menu.containerId)
            for (var field : update.siu$data()) field.handleWindowProperty(menu);
    }
}
