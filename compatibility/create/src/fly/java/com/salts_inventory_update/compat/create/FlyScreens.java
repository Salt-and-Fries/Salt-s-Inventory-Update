package com.salts_inventory_update.compat.create;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.zurrtum.create.api.registry.CreateRegistries;
import com.zurrtum.create.catnip.registry.RegisteredObjectsHelper;
import com.zurrtum.create.client.AllMenuScreens;
import com.zurrtum.create.client.foundation.gui.menu.ScreenFactory;
import com.zurrtum.create.client.ponder.enums.PonderKeybinds;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import com.zurrtum.create.client.ponder.foundation.PonderTooltipHandler;
import com.zurrtum.create.foundation.gui.menu.MenuBase;
import io.netty.buffer.Unpooled;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Use Fly's actual paired menu and screen without assigning either to the active player. */
public final class FlyScreens extends CreatePresentation {
    private FlyScreens(Kind kind) { super(kind); }

    public static void initialize() {
        DesktopClientApi.onClientStarted(mc -> FlyMenus.TYPES.forEach(FlyScreens::register));
        DesktopMouseFocus.register((code, mouse, item) -> {
            if (mouse || !PonderTooltipHandler.enable || PonderKeybinds.PONDER.isUnbound()) return false;
            // Create polls the configured key directly. Forwarding it to walking
            // as well can take the player out of reach of the open machine.
            var key = InputConstants.getKey(PonderKeybinds.PONDER.saveString());
            return key.getValue() == code && key.getType() != InputConstants.Type.MOUSE
                    && PonderIndex.getSceneAccess().doScenesExistForId(RegisteredObjectsHelper.getKeyOrThrow(item.getItem()));
        });
    }

    private static void register(String name, MenuType<AbstractContainerMenu> type) {
        Kind kind = switch (name) {
            case "toolbox" -> Kind.TOOLBOX;
            case "schematicannon" -> Kind.SCHEMATICANNON;
            case "schematic_table" -> Kind.SCHEMATIC_TABLE;
            case "crafting_blueprint" -> Kind.BLUEPRINT;
            case "package_port" -> Kind.FROGPORT;
            case "redstone_requester" -> Kind.REQUESTER;
            case "stock_keeper_category" -> Kind.CATEGORIES;
            case "stock_keeper_request" -> Kind.STOCK;
            case "factory_panel_set_item" -> Kind.GAUGE;
            case "filter" -> Kind.FILTER;
            case "attribute_filter" -> Kind.ATTRIBUTE;
            case "package_filter" -> Kind.PACKAGE_FILTER;
            case "linked_controller" -> Kind.CONTROLLER;
            case "schedule" -> Kind.SCHEDULE;
            default -> throw new IllegalArgumentException("Unknown Create Fly menu " + name);
        };
        DesktopMenuFactories.register(type, (mc, player, id, data) -> create(mc, player, id, name, type, data));
        DesktopClientApi.registerNativeScreen(type, (menu, inventory, title) ->
                (AbstractContainerScreen<?>) ((FlyHost) menu).siu$screen());
        DesktopClientApi.registerNativeMatcher(Identifier.fromNamespaceAndPath("salts_inventory_compat",
                "create_fly/" + name), 100, Set.of(type), lookup -> true, lookup -> new FlyScreens(kind));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static AbstractContainerMenu create(Minecraft mc, LocalPlayer player, int id, String name,
                                                 MenuType<?> type, byte[] bytes) {
        var key = Identifier.fromNamespaceAndPath("create", name);
        var nativeType = CreateRegistries.MENU_TYPE.getValue(key);
        ScreenFactory factory = AllMenuScreens.ALL.get(nativeType);
        if (factory == null) throw new IllegalStateException("Missing Create Fly factory for " + key);
        var data = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), player.registryAccess());
        try {
            var title = ComponentSerialization.STREAM_CODEC.decode(data);
            var result = factory.create(mc, nativeType, id, player.getInventory(), title, data);
            if (!(result instanceof AbstractContainerScreen<?> screen)
                    || !(screen.getMenu() instanceof MenuBase<?> menu)
                    || menu.getMenuType() != nativeType || menu.containerId != id) {
                throw new IllegalStateException("Unexpected Create Fly screen for " + key);
            }
            ((FlyHost) menu).siu$attach(type, screen);
            CreateNativeAccess.register(screen);
            return menu;
        } finally {
            data.release();
        }
    }

    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, State> c,
                                          MouseButtonEvent event, boolean twice) {
        if (kind != Kind.FROGPORT) return false;
        int bottom = c.windowY() + c.state().headerHeight;
        if (event.x() < c.windowX() + 124 || event.x() >= c.windowX() + 137
                || event.y() < bottom - 14 || event.y() >= bottom - 1) return false;
        var screen = CreateNativeAccess.screen(c.model());
        if (!(CreateNativeAccess.field(screen, "addressBox") instanceof EditBox box)) return false;
        boolean editing = !box.isFocused();
        screen.setFocused(editing ? box : null);
        box.setFocused(editing);
        return true;
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, State> c) {
        CreateNativeAccess.forget(c.model());
    }
}
