package com.salts_inventory_update.compat.enderio;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.enderio.mixin.CoordinateAccess;
import com.salts_inventory_update.compat.enderio.mixin.FilterSourceAccess;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.nativewindows.EnderStationLayout;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class ForgeEnderClient {
    private ForgeEnderClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register("enderio", () -> {
            var types = ForgeMachines.bind();
            for (var type : types) {
                // Filter factories read the held stack and have no opening payload.
                if (ForgeMachines.FILTERS.contains(BuiltInRegistries.MENU.getKey(type).getPath())) continue;
                DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
                    var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
                    try {
                        var menu = type.create(id, player.getInventory(), buffer);
                        // Both 6.x callers write false. Printouts supply their visible item name.
                        if (menu instanceof CoordinateAccess editor) editor.siu$setPrintout(!editor.siu$name().isEmpty());
                        return menu;
                    } finally {
                        buffer.release();
                    }
                });
            }
            DesktopClientApi.registerNativeMatcher(ResourceIds.of("salts_inventory_compat", "enderio/machines"),
                    100, types, lookup -> true, lookup -> {
                        var menu = lookup.menu();
                        String path = BuiltInRegistries.MENU.getKey(menu.getType()).getPath();
                        if (menu instanceof CoordinateAccess) return new Coordinates();
                        if (path.equals("conduit")) return new Conduit(menu);
                        return ForgeMachines.FILTERS.contains(path) ? new Filter(path) : new Station(menu);
                    });
        }));
    }

    private static final class Conduit extends PickerTemplate {
        Conduit(AbstractContainerMenu menu) {
            super(view -> EnderStationLayout.conduit(ForgeConduit.tabs(menu)));
        }

        @Override public String layoutRevision(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            return "conduits-" + ForgeConduit.tabs(context.model());
        }
    }

    private static final class Coordinates extends PickerTemplate {
        Coordinates() { super(view -> EnderStationLayout.coordinates()); }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            return ForgeCoordinates.sourceItem((CoordinateAccess) context.model()).getDefaultInstance().getHoverName();
        }
    }

    private static final class Filter extends PickerTemplate {
        private int sourceSlot;
        private ItemStack lastSource = ItemStack.EMPTY;

        Filter(String path) {
            super(view -> switch (path) {
                case "redstone_timer_filter" -> DesktopNativeLayout.builder().canvas(162, 42)
                        .keep("timer", new DesktopWindowBounds(65, 40, 60, 42), 51, 0)
                        .keep("back", new DesktopWindowBounds(3, 3, 16, 16), 146, 13).build();
                case "redstone_count_filter", "redstone_and_filter" -> EnderStationLayout.redstone(path);
                // Five samples per row, then the NBT and deny controls in the publisher's order.
                default -> DesktopNativeLayout.builder().canvas(162, 38)
                        .keep("samples", new DesktopWindowBounds(13, 34, 90, path.equals("item_filter")
                                && view.slots().stream().filter(slot -> !slot.player()).count() == 10 ? 38 : 18), 0, 0)
                        .keep("options", new DesktopWindowBounds(110, 36, 16, 36), 99, 1)
                        .keep("back", new DesktopWindowBounds(3, 3, 16, 16), 146, 11).build();
            });
        }

        @Override public void opened(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            sourceSlot = context.minecraft().player.getInventory().selected;
            tick(context);
        }

        @Override public void tick(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            if (!(context.model() instanceof FilterSourceAccess editor)) return;
            var player = context.minecraft().player;
            if (player == null) return;
            var incoming = player.getInventory().getItem(sourceSlot);
            if (lastSource == incoming) return;
            lastSource = incoming;
            // The 6.x sample slots ignore set(). Each capability reads the stack captured
            // by its constructor, even after vanilla replaces the hotbar stack on sync.
            var source = editor.siu$filterSource();
            if (source != incoming && incoming.is(source.getItem())) {
                var tag = incoming.getTag();
                source.setTag(tag == null ? null : tag.copy());
            }
        }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
            var player = context.minecraft().player;
            return player != null && context.originalTitle().getString().isBlank()
                    ? player.getMainHandItem().getHoverName() : context.originalTitle();
        }
    }

    private static final class Station extends PickerTemplate {
        Station(AbstractContainerMenu menu) {
            super(view -> EnderStationLayout.build(view, view.screenType().endsWith("VacuumChestScreen"),
                    id -> menu.getSlot(id).getContainerSlot() >= 36,
                    view.widgets().stream().filter(DesktopNativeView.Widget::visible)
                            .filter(widget -> widget.type().endsWith(".IOConfigWidget"))
                            .map(DesktopNativeView.Widget::bounds).findFirst().orElse(null)));
        }

        @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, PickerPopup> context, int id) {
            return context.model().getSlot(id).getContainerSlot() >= 36;
        }
    }
}
