package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.compat.sophisticated.client.MountedBackpackWindow;
import net.minecraft.resources.ResourceLocation;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import io.netty.buffer.Unpooled;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.compat.sophisticated.client.SophisticatedHostedScreenDefinition;
import com.salts_inventory_update.compat.sophisticated.client.BackpackMenus;
import com.salts_inventory_update.compat.sophisticated.client.BackpackShortcuts;
import net.p3pp3rf1y.sophisticatedbackpacks.client.KeybindHandler;
import com.salts_inventory_update.compat.sophisticated.client.SophisticatedBackpackClientPackets;
import net.neoforged.neoforge.network.PacketDistributor;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackSettingsScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackOpenPayload;
import net.p3pp3rf1y.sophisticatedbackpacks.network.MobCatcherReleasePayload;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

public final class SophisticatedBackpacksCompat {
    public static final ResourceLocation MOUNTED_ACTION =
            ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "mounted_backpack_inventory");

    private SophisticatedBackpacksCompat() {
    }

    public static void initializeCommon() {
        MenuType<BackpackContainer> backpack = ModItems.BACKPACK_CONTAINER_TYPE.get();
        MenuType<BackpackSettingsContainerMenu> settings = ModItems.SETTINGS_CONTAINER_TYPE.get();

        SophisticatedBackpackItemLocks.register(backpack, settings);
        MountedBackpack.register();

        SophisticatedCoreCompat.registerMainMenu(backpack);
        SophisticatedCoreCompat.registerSettingsMenu(settings);
        DesktopMenuBindings.register(
            backpack,
            menu -> ((StorageContainerMenuBase<?>) menu).getTotalSlotsNumber(),
            true,
            (player, menu, openingData) -> backpackSource(openingData),
            SophisticatedCoreCompat::prepareMainMenuSnapshot,
            SophisticatedCoreCompat.mainMenuGesturePolicy()
        );
        DesktopMenuBindings.register(
            settings,
            menu -> ((SettingsContainerMenu<?>) menu).getNumberOfSlots(),
            true,
            (player, menu, openingData) -> backpackSource(openingData),
            null,
            SophisticatedCoreCompat.settingsMenuGesturePolicy()
        );

        register(backpack, BackpackOpenPayload.TYPE.id(), BackpackOpenPayload.STREAM_CODEC, (context, payload) ->
            SophisticatedCoreCompat.runSessionAction(context, () ->
                BackpackOpenPayload.handlePayload(payload, SophisticatedCoreCompat.officialPayloadContext(context.player()))
            )
        );
        register(settings, BackpackOpenPayload.TYPE.id(), BackpackOpenPayload.STREAM_CODEC, (context, payload) ->
            SophisticatedCoreCompat.runSessionAction(context, () ->
                BackpackOpenPayload.handlePayload(payload, SophisticatedCoreCompat.officialPayloadContext(context.player()))
            )
        );
        register(backpack, MobCatcherReleasePayload.TYPE.id(), MobCatcherReleasePayload.STREAM_CODEC, (context, payload) ->
            SophisticatedCoreCompat.runSessionAction(context, () ->
                MobCatcherReleasePayload.handlePayload(payload, SophisticatedCoreCompat.officialPayloadContext(context.player()))
            )
        );
    }

    public static void initializeClient() {
        ClientRegistration.initialize();
    }

    private static String backpackSource(byte[] openingData) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(openingData);
            return "sophisticatedbackpacks:" + HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 unavailable", exception);
        }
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
            MenuType<BackpackContainer> backpack = ModItems.BACKPACK_CONTAINER_TYPE.get();
            var mapping = KeybindHandler.BACKPACK_OPEN_KEYBIND;
            // SIU supplies the real hovered slot in place of the native AbstractContainerScreen.
            java.util.function.Predicate<com.mojang.blaze3d.platform.InputConstants.Key> binding =
                    key -> key.equals(mapping.getKey()) && mapping.getKeyModifier().isActive(mapping.getKeyConflictContext());
            BackpackShortcuts.register(backpack, binding,
                    (index, handler) -> PacketDistributor.sendToServer(new BackpackOpenPayload(index, "", handler)),
                    (context, index) -> SophisticatedBackpackClientPackets.send(context, new BackpackOpenPayload(index)));
            for (var route : MountedBackpack.values()) {
                var type = route.type();
                if (type == null) continue;
                if (route == MountedBackpack.MAIN) BackpackShortcuts.registerStorage(type, binding, MountedBackpackWindow::navigate);
                DesktopMenuFactories.register(type, (minecraft, player, containerId, data) ->
                    fromOpeningData(minecraft, data, buffer -> route.open(containerId, player.getInventory(), buffer)));
                var kind = route == MountedBackpack.SETTINGS ? SophisticatedHostedScreenDefinition.LayoutKind.SETTINGS
                        : SophisticatedHostedScreenDefinition.LayoutKind.STANDARD;
                DesktopClientApi.registerWindow(type, new SophisticatedHostedScreenDefinition<>(kind,
                    (menu, inventory, title) -> MountedBackpackWindow.create(route, menu, inventory, title)));
            }
            MenuType<BackpackSettingsContainerMenu> settings = ModItems.SETTINGS_CONTAINER_TYPE.get();
            BackpackMenus.register(backpack, (minecraft, player, containerId, data) ->
                fromOpeningData(minecraft, data, buffer -> BackpackContainer.fromBuffer(containerId, player.getInventory(), buffer))
            );
            BackpackMenus.register(settings, (minecraft, player, containerId, data) ->
                fromOpeningData(minecraft, data, buffer -> BackpackSettingsContainerMenu.fromBuffer(containerId, player.getInventory(), buffer))
            );
            DesktopClientApi.registerWindow(
                backpack,
                new SophisticatedHostedScreenDefinition<>(SophisticatedHostedScreenDefinition.LayoutKind.STANDARD, BackpackScreen::constructScreen)
            );
            DesktopClientApi.registerWindow(
                settings,
                new SophisticatedHostedScreenDefinition<>(
                    SophisticatedHostedScreenDefinition.LayoutKind.SETTINGS,
                    (menu, inventory, title) -> BackpackSettingsScreen.constructScreen(menu, inventory, title)
                )
            );
        }

        private static AbstractContainerMenu fromOpeningData(
            net.minecraft.client.Minecraft minecraft,
            byte[] data,
            java.util.function.Function<RegistryFriendlyByteBuf, AbstractContainerMenu> factory
        ) {
            RegistryFriendlyByteBuf buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), minecraft.player.registryAccess());
            try {
                AbstractContainerMenu menu = factory.apply(buffer);
                if (buffer.isReadable()) {
                    throw new IllegalArgumentException("Trailing backpack opening data: " + buffer.readableBytes());
                }
                return menu;
            } finally {
                buffer.release();
            }
        }
    }
}
