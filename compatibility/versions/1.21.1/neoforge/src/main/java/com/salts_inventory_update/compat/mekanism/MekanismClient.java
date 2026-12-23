package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.ModuleTweakerContainer;
import mekanism.common.inventory.container.slot.VirtualInventoryContainerSlot;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.network.to_client.container.PacketUpdateContainer;
import mekanism.common.network.to_client.qio.PacketUpdateItemViewer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class MekanismClient {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "mekanism/tiles");

    private MekanismClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register("mekanism", () -> {
            var types = MekanismMachines.bind();
            for (var type : types) {
                DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
                    if (data.length == 0) return type.create(id, player.getInventory());
                    var buf = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), player.registryAccess());
                    try {
                        return type.create(id, player.getInventory(), buf);
                    } finally {
                        buf.release();
                    }
                });
            }
            DesktopClientApi.registerNativeMatcher(ID, 100, types, lookup -> MekanismMachines.isRegisteredMachine(lookup.menu()),
                    lookup -> new Machine(lookup.menu()));
        }));
    }

    private static final class Machine extends CompactNativeTemplate<Void> {
        private QioStream qioStream;

        Machine(AbstractContainerMenu menu) {
            super(view -> layout(view, menu, 0));
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return layout(context.nativeView(), context.model(),
                    context.fontWidth(context.originalTitle()) + 30);
        }

        @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
            // Armor and offhand are working cells on tanks, cubes and the modification station.
            // The module tweaker's read-only selectors are its only way to choose a tool.
            return context.model() instanceof ModuleTweakerContainer || context.model().getSlot(id).getContainerSlot() >= 36;
        }

        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                            ResourceLocation channel, byte[] data) {
            var player = context.minecraft().player;
            if (player == null) return;
            if (context.model() instanceof QIOItemViewerContainer dashboard && channel.equals(PacketUpdateItemViewer.TYPE.id())) {
                if (qioStream == null) qioStream = new QioStream();
                qioStream.receive(dashboard, player.registryAccess(), data);
                return;
            }
            if (!channel.equals(PacketUpdateContainer.TYPE.id()) || !(context.model() instanceof MekanismContainer menu)) return;
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), PacketUpdateContainer.STREAM_CODEC, data);
            if (packet.windowId() == menu.containerId)
                for (var field : packet.data()) field.handleWindowProperty(menu);
        }
    }

    // Use the real player row rather than a fixed machine height. Factories, miners
    // and personal storage all move it. Virtual cells belong to child windows.
    private static DesktopNativeLayout layout(DesktopNativeView view, AbstractContainerMenu menu, int titleWidth) {
        int width = view.imageBounds().width();
        int firstRow = view.imageBounds().height();
        int top = 15;
        int bottom = 0;
        var equipment = new ArrayList<DesktopWindowBounds>();
        for (var cell : view.slots()) {
            var slot = menu.getSlot(cell.menuSlotId());
            var b = cell.bounds();
            if (cell.player() && slot.getContainerSlot() >= 36 && (b.x() < 0 || b.x() >= width)) {
                equipment.add(b);
            } else if (cell.player() && slot.getContainerSlot() < 36 && !(menu instanceof ModuleTweakerContainer)) {
                firstRow = Math.min(firstRow, b.y());
            } else if (!(slot instanceof VirtualInventoryContainerSlot) && b.x() >= 0 && b.x() < width) {
                top = Math.min(top, b.y());
                bottom = Math.max(bottom, b.y() + b.height());
            }
        }
        // The QIO viewer changes its grid height in-place. Its detached player
        // slots retain their original coordinates and do not define the new crop.
        if (menu instanceof QIOItemViewerContainer) firstRow = view.imageBounds().height() - 82;
        // Keep the entire row above the inventory. Gas-mode buttons, owner
        // names, the current conversion mode and QIO's sort selector live here.
        for (var widget : view.widgets()) {
            var b = widget.bounds();
            if (widget.visible() && !widget.id().startsWith("mek-window-") && b.x() >= 4
                    && b.x() + b.width() <= width - 4 && b.y() >= 4 && b.y() < firstRow)
                top = Math.min(top, b.y());
        }
        bottom = Math.max(bottom, firstRow == view.imageBounds().height() ? firstRow - 4 : firstRow);
        var body = new DesktopWindowBounds(4, top, width - 8, bottom - top);
        var panels = view.widgets().stream().filter(w -> w.visible() && w.id().startsWith("mek-window-")).toList();
        int minX = body.x(), minY = body.y(), maxX = body.x() + body.width();
        for (var panel : panels) {
            var b = panel.bounds();
            minX = Math.min(minX, b.x());
            minY = Math.min(minY, b.y());
            maxX = Math.max(maxX, b.x() + b.width());
        }
        int contentWidth = Math.max(maxX - minX, titleWidth);
        int originX = (contentWidth - (maxX - minX)) / 2 - minX;
        int originY = -minY;
        var plan = DesktopNativeLayout.builder().keep("machine", body, body.x() + originX, body.y() + originY);
        var left = new ArrayList<DesktopWindowBounds>();
        var right = new ArrayList<DesktopWindowBounds>();
        for (var widget : view.widgets()) {
            if (!widget.visible() || widget.id().startsWith("mek-window-")) continue;
            var b = widget.bounds();
            if (equipment.stream().anyMatch(slot ->
                    com.salts_inventory_update.api.client.desktop.DesktopNativeRegion.contains(b, slot.x() + 9, slot.y() + 9))) continue;
            if (b.x() + b.width() <= 0) left.add(b);
            if (b.x() >= width) right.add(b);
        }
        // Keep the original armor artwork and menu IDs but fit the work cells
        // beneath the gauge instead of reserving a second inventory's height.
        equipment.sort(Comparator.comparingInt(DesktopWindowBounds::y));
        int x = (contentWidth - 18 * equipment.size()) / 2;
        int rows = bottom + originY;
        for (int i = 0; i < equipment.size(); i++)
            plan.keep("equipment-" + i, equipment.get(i), x + 18 * i, rows + 4);
        if (!equipment.isEmpty()) rows += 22;
        int height = Math.max(rows, Math.max(railHeight(left), railHeight(right)) - 14);
        // The surface has six pixels of horizontal inset on each side.
        attach(plan, left, 0);
        attach(plan, right, contentWidth + 12);
        // A native frame already contains these pixels. Move each panel
        // once, masking fragments from lower layers and the compact rails.
        for (var panel : panels) {
            var b = panel.bounds();
            plan.move(panel.id(), b, b.x() + originX, b.y() + originY);
        }
        return plan.canvas(contentWidth, height).build();
    }

    private static int railHeight(List<DesktopWindowBounds> widgets) {
        // A side holder can also expose its individual child slots as widgets.
        widgets.sort(Comparator.comparingInt(DesktopWindowBounds::y)
                .thenComparing(Comparator.comparingInt(DesktopWindowBounds::height).reversed()));
        int height = 0, edge = Integer.MIN_VALUE;
        for (int i = 0; i < widgets.size();) {
            var b = widgets.get(i);
            if (b.y() + b.height() <= edge) {
                widgets.remove(i);
                continue;
            }
            edge = b.y() + b.height();
            height += b.height() + 2;
            i++;
        }
        return height;
    }

    private static void attach(DesktopNativeLayout.Builder plan, List<DesktopWindowBounds> widgets, int x) {
        int y = 6;
        for (var b : widgets) {
            plan.exterior((x == 0 ? "left-" : "right-") + y, b, x == 0 ? -b.width() : x, y);
            y += b.height() + 2;
        }
    }
}
