package com.salts_inventory_update.compat.enderio;

import com.enderio.core.common.menu.BaseEnderMenu;
import com.enderio.core.common.network.menu.ClientboundSyncSlotDataPacket;
import com.enderio.enderio.api.attachment.CoordinateSelection;
import com.enderio.enderio.content.conduits.menu.ConduitMenu;
import com.enderio.enderio.content.tools.coordinate_selector.CoordinateMenu;
import com.enderio.enderio.init.EIOItems;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.enderio.mixin.CoordinateAccess;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopPopup;
import java.util.List;
import java.util.function.Function;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.nativewindows.EnderStationLayout;
import com.salts_inventory_update.compat.nativewindows.MockupNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.netty.buffer.Unpooled;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class EnderClient {
    private EnderClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register("enderio", () -> {
            EnderMachines.bind();
            Set<MenuType<?>> types = new HashSet<>();
            for (var path : EnderMachines.STATIONS) {
                var type = NativeMenuSupport.type("enderio:" + path);
                if (type == null) continue;
                types.add(type);
                // EnderCore's menu factory reads the owning block position. The two-argument
                // vanilla factory passes null, even when the server supplied that position.
                DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
                    var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), player.registryAccess());
                    try {
                        return type.create(id, player.getInventory(), buffer);
                    } finally {
                        buffer.release();
                    }
                });
            }
            for (var path : EnderMachines.FILTERS) {
                var type = NativeMenuSupport.type("enderio:" + path);
                if (type != null) types.add(type);
            }
            var coordinates = NativeMenuSupport.type(CoordinateBinding.MENU);
            if (coordinates != null) {
                types.add(coordinates);
                DesktopMenuFactories.register(coordinates, (minecraft, player, id, data) -> {
                    var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), player.registryAccess());
                    try {
                        var selection = CoordinateSelection.STREAM_CODEC.decode(buffer);
                        // The selector writes an empty name, and both callers can write false.
                        // Existing printouts are opened with their displayed item name.
                        boolean creating = buffer.readBoolean();
                        String name = buffer.readUtf(50);
                        return new HostedCoordinates(id, selection, creating || name.isEmpty() ? null : name);
                    } finally {
                        buffer.release();
                    }
                });
            }
            DesktopClientApi.registerNativeMatcher(EnderTemplate.ID, 100, types, lookup -> true,
                    lookup -> lookup.menu() instanceof MachineLayer layer
                            ? new EnderTemplate(layer)
                            : lookup.menu() instanceof CoordinateMenu ? new Coordinates() : new RedstoneFilter(lookup.menu()));
        }));
    }

    abstract static class PickerTemplate extends MockupNativeTemplate<PickerPopup> {
        PickerTemplate(Function<DesktopNativeView, DesktopNativeLayout> layout) { super(layout); }

        @Override public PickerPopup createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
            return new PickerPopup();
        }

        @Override public List<DesktopPopup> popups(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            return context.state().popups();
        }

        @Override public boolean dismissPopup(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context,
                                               String id, DesktopPopup.Dismissal why) {
            return context.state().dismiss(id);
        }

        @Override public void renderOverlay(DesktopRenderContext<AbstractContainerMenu, PickerPopup> context) {
            context.state().paint(context);
        }

        @Override public void resized(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            context.state().dismiss(PickerPopup.ID);
        }
    }

    public static final class HostedCoordinates extends CoordinateMenu {
        HostedCoordinates(int id, CoordinateSelection selection, String name) {
            super(id, selection, name);
        }
    }

    private static final class Coordinates extends PickerTemplate {
        Coordinates() {
            super(view -> DesktopNativeLayout.builder()
                    .keep("sheet", new DesktopWindowBounds(4, 4, 168, 108), 0, 0)
                    .move("confirm", new DesktopWindowBounds(146, 86, 20, 20), 142, 82).build());
        }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            return (((CoordinateAccess) context.model()).siu$printout()
                    ? EIOItems.LOCATION_PRINTOUT.get() : EIOItems.COORDINATE_SELECTOR.get()).getDefaultInstance().getHoverName();
        }
    }

    private static final class RedstoneFilter extends PickerTemplate {
        RedstoneFilter(AbstractContainerMenu menu) {
            super(view -> EnderStationLayout.redstone(
                    net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(menu.getType()).getPath()));
        }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            var player = context.minecraft().player;
            return player != null && context.originalTitle().getString().isBlank()
                    ? player.getMainHandItem().getHoverName() : context.originalTitle();
        }
    }

    abstract static class MachineTemplate extends PickerTemplate {
        MachineTemplate(MachineLayer layer) {
            super(view -> layout(view, layer));
            layer.siu$host();
        }

        @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, PickerPopup> context, int id) {
            return context.model().getSlot(id).getContainerSlot() >= 36;
        }

        @Override public String layoutRevision(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            if (context.model() instanceof ConduitMenu conduit)
                return "conduits-" + conduit.getConnectedConduits().size();
            return ((MachineLayer) context.model()).siu$panelBounds() == null ? "machine" : "io";
        }

        final void sync(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context, byte[] data) {
            var player = context.minecraft().player;
            if (player == null || !(context.model() instanceof BaseEnderMenu menu)) return;
            var update = DesktopPayloadCodecs.decode(player.registryAccess(), ClientboundSyncSlotDataPacket.STREAM_CODEC, data);
            if (update.containerId() != menu.containerId) return;
            for (var pair : update.payloads()) menu.clientHandleIncomingPayload(pair.index(), pair.payload());
        }
    }

    private static DesktopNativeLayout layout(DesktopNativeView view, MachineLayer layer) {
        var menu = (AbstractContainerMenu) layer;
        if (menu instanceof ConduitMenu conduit)
            return EnderStationLayout.conduit(conduit.getConnectedConduits().size());
        if (EnderMachines.isFilter(menu)) return EnderStationLayout.filter(view);
        return EnderStationLayout.build(view, layer.siu$labels(),
                id -> menu.getSlot(id).getContainerSlot() >= 36, layer.siu$panelBounds());
    }
}
