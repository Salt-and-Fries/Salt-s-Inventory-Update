package com.salts_inventory_update.compat.sophisticated;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.salts_inventory_update.compat.sophisticated.client.SophisticatedMobileScreen;
import net.minecraft.resources.ResourceLocation;
import com.salts_inventory_update.compat.sophisticated.client.SophisticatedTankScreen;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;

import io.netty.buffer.Unpooled;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.compat.sophisticated.client.SophisticatedHostedScreenDefinition;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.LimitedBarrelScreen;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.LimitedBarrelSettingsScreen;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.StorageScreen;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.StorageSettingsScreen;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.LimitedBarrelContainerMenu;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.LimitedBarrelSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.StorageContainerMenu;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.StorageSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedstorage.init.ModBlocks;
import net.p3pp3rf1y.sophisticatedstorage.network.OpenStorageInventoryPayload;

public final class SophisticatedStorageCompat {
    public static final ResourceLocation MOBILE_ACTION = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "mobile_storage_inventory");
    public static final ResourceLocation TANK_ACTION = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", SophisticatedTank.CHANNEL);

    private SophisticatedStorageCompat() {
    }

    public static void initializeCommon() {
        MenuType<StorageContainerMenu> storage = ModBlocks.STORAGE_CONTAINER_TYPE.get();
        MenuType<LimitedBarrelContainerMenu> limited = ModBlocks.LIMITED_BARREL_CONTAINER_TYPE.get();
        MenuType<StorageSettingsContainerMenu> settings = ModBlocks.SETTINGS_CONTAINER_TYPE.get();
        MenuType<LimitedBarrelSettingsContainerMenu> limitedSettings = ModBlocks.LIMITED_BARREL_SETTINGS_CONTAINER_TYPE.get();

        registerMain(storage);
        DecorationSync.register(ModBlocks.DECORATION_TABLE_CONTAINER_TYPE.get(), true,
            (menu, slot) -> menu.isInheritanceSlotActive(slot));
        registerMain(limited);
        for (var route : SophisticatedTank.values()) {
            var tank = route.type();
            if (tank == null) continue;
            registerMain(tank);
            // Bucket inputs and outputs have fixed roles. Never reorder them as a sortable inventory.
            DesktopMenuBindings.registerStorage(tank, (menu, slot) -> false);
            DesktopServerApi.registerPayload(tank, TANK_ACTION, route::interact);
        }
        registerSettings(settings);
        registerSettings(limitedSettings);
        SophisticatedMobileStorage.forEach((route, type) -> {
            if (route.settings()) {
                registerSettings(type);
                DesktopServerApi.registerPayload(type, MOBILE_ACTION, context ->
                    SophisticatedMobileStorage.returnFromSettings(route, context,
                        IPayloadContext.class, SophisticatedCoreCompat.officialPayloadContext(context.player())));
            } else {
                registerMain(type);
            }
        });
        registerOpenStorage(settings);
        registerOpenStorage(limitedSettings);
    }

    public static void initializeClient() {
        ClientRegistration.initialize();
    }

    private static void registerMain(MenuType<?> menuType) {
        SophisticatedCoreCompat.registerMainMenu(menuType);
        DesktopMenuBindings.register(
            menuType,
            menu -> ((StorageContainerMenuBase<?>) menu).getTotalSlotsNumber(),
            true,
            SophisticatedStorageCompat::storageSource,
            SophisticatedCoreCompat::prepareMainMenuSnapshot,
            SophisticatedCoreCompat.mainMenuGesturePolicy()
        );
    }

    private static void registerSettings(MenuType<?> menuType) {
        SophisticatedCoreCompat.registerSettingsMenu(menuType);
        DesktopMenuBindings.register(
            menuType,
            menu -> ((SettingsContainerMenu<?>) menu).getNumberOfSlots(),
            true,
            SophisticatedStorageCompat::storageSource,
            null,
            SophisticatedCoreCompat.settingsMenuGesturePolicy()
        );
    }

    static String dimension(net.minecraft.world.entity.Entity entity) {
        return entity.level().dimension().location().toString();
    }

    private static String storageSource(net.minecraft.server.level.ServerPlayer player, AbstractContainerMenu menu, byte[] openingData) {
        // Source identity comes from the authenticated native server menu. Keep the native
        // opening bytes intact: newer releases append linked-storage state after the position.
        BlockPos pos;
        if (menu instanceof StorageContainerMenu storage) {
            pos = storage.getBlockPosition().orElseThrow(() -> new IllegalArgumentException("Storage has no block position"));
        } else if (menu instanceof StorageSettingsContainerMenu settings) {
            pos = settings.getBlockPosition();
        } else if (menu instanceof StorageContainerMenuBase<?> mobile && SophisticatedTank.mobile(menu)) {
            return SophisticatedTank.entitySource(mobile, openingData);
        } else {
            return SophisticatedMobileStorage.source(player, menu, openingData);
        }
        return DesktopSessions.blockSourceKey(player, pos);
    }

    private static void registerOpenStorage(MenuType<?> menuType) {
        register(menuType, OpenStorageInventoryPayload.TYPE.id(), OpenStorageInventoryPayload.STREAM_CODEC, (context, payload) -> {
            if (!(context.menu() instanceof StorageSettingsContainerMenu settings)
                || !settings.getBlockPosition().equals(payload.pos())) {
                return;
            }
            SophisticatedCoreCompat.runSessionAction(context, () ->
                OpenStorageInventoryPayload.handlePayload(payload, SophisticatedCoreCompat.officialPayloadContext(context.player()))
            );
        });
    }



    private static <P> void register(
        MenuType<?> menuType,
        net.minecraft.resources.ResourceLocation channel,
        net.minecraft.network.codec.StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
        com.salts_inventory_update.api.server.desktop.DesktopTypedServerPayloadHandler<AbstractContainerMenu, P> handler
    ) {
        SophisticatedPayloadRegistration.register(menuType, channel, codec, handler);
    }

    /** Keep screen types out of common-side reflective method resolution. */
    private static final class ClientRegistration {
        private static void initialize() {
            MenuType<StorageContainerMenu> storage = ModBlocks.STORAGE_CONTAINER_TYPE.get();
            MenuType<LimitedBarrelContainerMenu> limited = ModBlocks.LIMITED_BARREL_CONTAINER_TYPE.get();
            MenuType<StorageSettingsContainerMenu> settings = ModBlocks.SETTINGS_CONTAINER_TYPE.get();
            MenuType<LimitedBarrelSettingsContainerMenu> limitedSettings = ModBlocks.LIMITED_BARREL_SETTINGS_CONTAINER_TYPE.get();

            for (var route : SophisticatedTank.values()) {
                var tank = route.type();
                if (tank == null) continue;
                DesktopMenuFactories.register(tank, (minecraft, player, id, data) ->
                    fromOpeningData(minecraft, data, buffer -> route.open(id, player.getInventory(), buffer))
                );
                DesktopClientApi.registerWindow(tank, new SophisticatedHostedScreenDefinition<>(
                    SophisticatedHostedScreenDefinition.LayoutKind.TANK,
                    (menu, inventory, title) -> SophisticatedTankScreen.create(route, menu, inventory, title)));
            }

            SophisticatedMobileStorage.forEach((route, type) -> {
                DesktopMenuFactories.register(type, (minecraft, player, id, data) ->
                    fromOpeningData(minecraft, data, buffer -> SophisticatedMobileStorage.open(route, id, player.getInventory(), buffer)));
                var layout = route.limited()
                    ? (route.settings() ? SophisticatedHostedScreenDefinition.LayoutKind.LIMITED_BARREL_SETTINGS
                                        : SophisticatedHostedScreenDefinition.LayoutKind.LIMITED_BARREL)
                    : (route.settings() ? SophisticatedHostedScreenDefinition.LayoutKind.SETTINGS
                                        : SophisticatedHostedScreenDefinition.LayoutKind.STANDARD);
                DesktopClientApi.registerWindow(type, new SophisticatedHostedScreenDefinition<>(layout,
                    (menu, inventory, title) -> SophisticatedMobileScreen.create(route, menu, inventory, title)));
            });

            DesktopMenuFactories.register(storage, (minecraft, player, id, data) ->
                fromOpeningData(minecraft, data, buffer -> StorageContainerMenu.fromBuffer(id, player.getInventory(), buffer))
            );
            DesktopMenuFactories.register(limited, (minecraft, player, id, data) ->
                fromOpeningData(minecraft, data, buffer -> LimitedBarrelContainerMenu.fromBuffer(id, player.getInventory(), buffer))
            );
            DesktopMenuFactories.register(settings, (minecraft, player, id, data) ->
                fromOpeningData(minecraft, data, buffer -> StorageSettingsContainerMenu.fromBuffer(id, player.getInventory(), buffer))
            );
            DesktopMenuFactories.register(limitedSettings, (minecraft, player, id, data) ->
                fromOpeningData(minecraft, data, buffer -> LimitedBarrelSettingsContainerMenu.fromBuffer(id, player.getInventory(), buffer))
            );

            DesktopClientApi.registerWindow(
                storage,
                new SophisticatedHostedScreenDefinition<>(SophisticatedHostedScreenDefinition.LayoutKind.STANDARD, StorageScreen::constructScreen)
            );
            DesktopClientApi.registerWindow(
                limited,
                new SophisticatedHostedScreenDefinition<>(SophisticatedHostedScreenDefinition.LayoutKind.LIMITED_BARREL, LimitedBarrelScreen::new)
            );
            DesktopClientApi.registerWindow(
                settings,
                new SophisticatedHostedScreenDefinition<>(SophisticatedHostedScreenDefinition.LayoutKind.SETTINGS, StorageSettingsScreen::constructScreen)
            );
            DesktopClientApi.registerWindow(
                limitedSettings,
                new SophisticatedHostedScreenDefinition<>(SophisticatedHostedScreenDefinition.LayoutKind.LIMITED_BARREL_SETTINGS, LimitedBarrelSettingsScreen::new)
            );
        }

        private static AbstractContainerMenu fromOpeningData(
            net.minecraft.client.Minecraft minecraft,
            byte[] data,
            java.util.function.Function<RegistryFriendlyByteBuf, AbstractContainerMenu> factory
        ) {
            RegistryFriendlyByteBuf buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), minecraft.player.registryAccess());
            try {
                // Match the native factory contract. Limited barrels intentionally leave
                // optional storage fields unread; the authenticated payload remains intact.
                return factory.apply(buffer);
            } finally {
                buffer.release();
            }
        }
    }
}
