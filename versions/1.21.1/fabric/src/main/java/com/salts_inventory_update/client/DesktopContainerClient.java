package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.internal.desktop.PhysicalSlotKey;

import com.salts_inventory_update.platform.fabric.api.client.networking.v1.ClientPlayNetworking;
import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import com.salts_inventory_update.SaltsInventoryUpdate;
import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.debug.DesktopDebug;
import com.salts_inventory_update.inventory.InventoryExpansion;
import com.salts_inventory_update.network.DesktopPackets;
import com.salts_inventory_update.network.DesktopMenuOpenDataPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopButtonPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopCarriedPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopClickPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopCloseSessionPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopFinishWorkspacePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopCustomPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopDataPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopGhostRecipePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopJeiTransferPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopMerchantOffersPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopOpenLinkedSourcesPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopOpenSessionPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopPlaceRecipePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopPickupAllPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopQuickMoveAllPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSortWindowsPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopQuickMovePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopDragSlotsPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopHelloPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopReadyPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopHelloAckPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopModePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopMutationAckPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopPlayerSessionPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopLinkPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopRenamePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSessionClosedPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSessionVisibilityPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSlotPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSlotReference;
import com.salts_inventory_update.network.DesktopPackets.DesktopBundleSelectPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSessionReference;
import com.salts_inventory_update.network.DesktopPackets.InventoryExpansionSyncPayload;
import com.salts_inventory_update.network.DesktopPackets.InventorySlotPurchasePayload;
import com.salts_inventory_update.protocol.DesktopConnectionState;
import com.salts_inventory_update.protocol.DesktopProtocol;

public final class DesktopContainerClient {
    private static final MenuAdvertisement MENUS = new MenuAdvertisement(
        DesktopContainerClient::forcedMenuIds,
        () -> com.salts_inventory_update.client.automatic.AutomaticNativeWindow.advertisedMenuIds(
            com.salts_inventory_update.api.client.desktop.DesktopClientApi.supportedMenuIds()));
    private static MenuAdvertisement.Snapshot requestedMenus;
    private static Object lastDesktopLevel;
    private static final int MODE_RESEND_INTERVAL_TICKS = 100;
    private static final int MAX_QUEUED_MUTATIONS = 256;
    private static final int MAX_ANVIL_NAME_LENGTH = 50;
    private static final long MUTATION_TIMEOUT_NANOS = 90_000_000_000L;
    private static final long SUPPORTED_CAPABILITIES = DesktopProtocol.KNOWN_CAPABILITIES
        | DesktopPackets.CAP_MULTI_MENU_GESTURES | DesktopPackets.CAP_SORT_WINDOWS;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final DesktopConnectionState CONNECTION = new DesktopConnectionState();
    private static final Map<Integer, Long> SESSION_TOKENS = new HashMap<>();
    private static final Map<Integer, SessionSnapshotIdentity> SESSION_SNAPSHOTS = new HashMap<>();
    private static final Map<Integer, MenuOpenData> PENDING_MENU_OPEN_DATA = new HashMap<>();
    private static final ArrayDeque<QueuedMutation> MUTATION_QUEUE = new ArrayDeque<>();
    private static final Map<Integer, DesktopPackets.DesktopRecipeHoverStatePayload> RECIPE_HOVER_STATES = new HashMap<>();
    private static int recipeHoverSession = -1;
    private static long recipeHoverEpoch;
    private static ResourceLocation recipeHoverIndex;
    private static int recipeHoverHeartbeat;
    private static @Nullable Object connectionIdentity;
    private static boolean helloSent;
    private static boolean incompatibilityShown;
    private static boolean requestedUiEnabled;
    private static long playerSessionToken;
    private static long modeSequence;
    private static int modeResendTicks;
    private static long nextMutationId = 1L;
    private static @Nullable InFlightMutation inFlightMutation;
    private static boolean mutationQueueBlocked;

    private static boolean automaticNativeReady;
    private static int nativeReadyRetry;
    public static void declineAutomaticWindow(int sessionId) {
        if(!automaticNativeReady||!ClientPlayNetworking.canSend(com.salts_inventory_update.network.AutomaticNativeFallback.TYPE))return;
        long token=SESSION_TOKENS.getOrDefault(sessionId,0L);
        if(token!=0)ClientPlayNetworking.send(new com.salts_inventory_update.network.AutomaticNativeFallback(CONNECTION.connectionNonce(),sessionId,token));
    }
    public static void refreshNativeTemplates() {
        MENUS.invalidate();
        if(!CONNECTION.isNegotiated()||!ClientPlayNetworking.canSend(com.salts_inventory_update.network.NativeTemplateCapabilities.TYPE))return;
        var ids=new java.util.LinkedHashSet<>(com.salts_inventory_update.api.client.desktop.DesktopClientApi.nativeTemplateMenuIds());
        ids.addAll(com.salts_inventory_update.client.automatic.NativeProfileFiles.menuIds());
        ClientPlayNetworking.send(new com.salts_inventory_update.network.NativeTemplateCapabilities(CONNECTION.connectionNonce(),java.util.List.copyOf(ids)));
    }
    private DesktopContainerClient() {
    }

    public static void initializeNetworking() {
        ClientPlayNetworking.registerGlobalReceiver(com.salts_inventory_update.network.AutomaticNativeReady.TYPE, (payload, context) -> {
            if (payload.acknowledged() && payload.nonce() == CONNECTION.connectionNonce()) {
                automaticNativeReady = true;
                refreshNativeTemplates();
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopMenuOpenDataPayload.TYPE, (payload, context) ->
            acceptMenuOpenData(payload, context.client()));
        ClientPlayNetworking.registerGlobalReceiver(DesktopHelloAckPayload.TYPE, (payload, context) -> {
            if (payload.playerSessionToken() == 0L
                || (payload.capabilities() & DesktopPackets.CAP_MULTI_MENU_GESTURES) == 0L
                || !CONNECTION.acknowledge(
                payload.protocolVersion(),
                payload.clientNonce(),
                payload.connectionNonce(),
                payload.capabilities(),
                payload.uiEnabled(),
                SUPPORTED_CAPABILITIES
            )) {
                rejectIncompatible(context.client(), "The server returned an invalid desktop protocol handshake.");
                return;
            }
            playerSessionToken = payload.playerSessionToken();
            requestedUiEnabled = payload.uiEnabled();
            modeSequence = -1L;
            modeResendTicks = 0;
            SaltsInventoryRuntime.setServerDesktopAvailable(true);
            // Inventory topology must be installed before expanded vanilla packets arrive.
            SaltsInventoryRuntime.setServerDesktopCapabilities(payload.capabilities());
            if (context.client().player != null) {
                InventoryExpansion.appendMissingMenuSlots(context.client().player.inventoryMenu, context.client().player);
            }
            DesktopDebug.log("client desktop handshake accepted protocol={} capabilities={} ui={}", payload.protocolVersion(), payload.capabilities(), payload.uiEnabled());
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopPlayerSessionPayload.TYPE, (payload, context) -> {
            if (payload.playerSessionToken() != 0L
                && CONNECTION.authorizes(payload.connectionNonce(), DesktopProtocol.CAP_INVENTORY_TOPOLOGY, false)) {
                clearRecipeHover();
                playerSessionToken = payload.playerSessionToken();
                SESSION_TOKENS.clear();
                SESSION_SNAPSHOTS.clear();
                PENDING_MENU_OPEN_DATA.clear();
                resetMutationQueue("player-session-rotated");
                boolean desktopVisible = isDesktopVisible(context.client());
                InventoryDesktopScreen.reset(context.client());
                if (desktopVisible) {
                    context.client().setScreen(null);
                }
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopPackets.DesktopLinkDetachedPayload.TYPE, (payload, context) -> {
            if (CONNECTION.authorizes(payload.connectionNonce(), DesktopProtocol.CAP_LINK_GRAPH, false)) {
                InventoryDesktopScreen.detachLinkedSource(context.client(), payload.sourceKey());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopOpenSessionPayload.TYPE, (payload, context) -> {
            if (!CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopProtocol.CAP_CUSTOM_WINDOWS, true)
                || payload.sessionToken() == 0L) {
                DesktopDebug.trace("client payload open ignored session={} reason=inactive-or-invalid", payload.sessionId());
                return;
            }
            Long previousToken = SESSION_TOKENS.get(payload.sessionId());
            if (previousToken != null && previousToken.longValue() != payload.sessionToken()) {
                rejectIncompatible(context.client(), "The server reused an active desktop session identifier.");
                return;
            }
            MenuOpenData menuOpenData = PENDING_MENU_OPEN_DATA.remove(payload.sessionId());
            if (menuOpenData != null
                && (menuOpenData.sessionToken != payload.sessionToken() || menuOpenData.menuTypeId != payload.menuTypeId())) {
                rejectIncompatible(context.client(), "The server sent mismatched desktop menu opening data.");
                return;
            }
            MenuType<?> incomingMenuType = (payload.specialKind() == DesktopPackets.SPECIAL_GENERIC || payload.specialKind() == DesktopPackets.SPECIAL_AUTOMATIC_NATIVE)
                ? DesktopPackets.menuTypeById(payload.menuTypeId())
                : null;
            if (incomingMenuType != null && DesktopMenuFactories.hasFactory(incomingMenuType) && menuOpenData == null) {
                rejectIncompatible(context.client(), "The server omitted required desktop menu opening data.");
                return;
            }
            boolean replacesKnownSession = menuOpenData != null
                && menuOpenData.replacesSessionId > DesktopPackets.PLAYER_MENU_SESSION
                && SESSION_TOKENS.containsKey(menuOpenData.replacesSessionId);
            if (previousToken == null
                && !replacesKnownSession
                && SESSION_TOKENS.size() >= DesktopProtocol.MAX_DESKTOP_SESSIONS) {
                rejectIncompatible(context.client(), "The server exceeded the desktop session limit.");
                return;
            }
            SESSION_TOKENS.put(payload.sessionId(), payload.sessionToken());
            boolean diagnostic = isCamelOrLlamaSpecial(payload.specialKind());
            if (diagnostic) {
                mountDiag(
                    "client_payload_open_start session={} special={} entityId={} columns={} visible={} title={} source={} items={} data={} playerPresent={} levelPresent={}",
                    payload.sessionId(),
                    payload.specialKind(),
                    payload.entityId(),
                    payload.columns(),
                    payload.display().visible(),
                    payload.title().getString(),
                    payload.sourceKey(),
                    payload.items().size(),
                    payload.data().length,
                    context.client().player != null,
                    context.client().level != null
                );
            }
            DesktopDebug.log("client payload open session={} title={} type={} special={}", payload.sessionId(), payload.title().getString(), payload.menuTypeId(), payload.specialKind());
            DesktopContainerSession session = null;
            boolean sessionHandedOff = false;
            try {
                if (previousToken != null && resynchronizeSession(context.client(), payload, menuOpenData)) {
                    return;
                }
                try {
                    session = DesktopContainerSession.create(
                    context.client(),
                    payload,
                    menuOpenData == null ? new byte[0] : menuOpenData.data,
                    menuOpenData == null ? -1 : menuOpenData.replacesSessionId
                );
                } catch(RuntimeException failure) {
                    if(payload.specialKind()!=DesktopPackets.SPECIAL_AUTOMATIC_NATIVE)throw failure;
                    DesktopDebug.warn("native menu reconstruction declined session={} reason={}",payload.sessionId(),failure.toString());
                    declineAutomaticWindow(payload.sessionId());return;
                }
                if (diagnostic) {
                    mountDiag(
                        "client_payload_open_created session={} special={} menu={} slots={} containerSlots={}",
                        payload.sessionId(),
                        payload.specialKind(),
                        session.menu().getClass().getName(),
                        session.menu().slots.size(),
                        session.containerSlots().size()
                    );
                }
                if (menuOpenData != null) session.setCompanionOwners(menuOpenData.companionOwnerIds);
                InventoryDesktopScreen.openOrAddSession(context.client(), session, payload.display().visible());
                sessionHandedOff = true;
                if (InventoryDesktopScreen.sessionForNetworking(context.client(), payload.sessionId()) == session) {
                    SESSION_SNAPSHOTS.put(payload.sessionId(), SessionSnapshotIdentity.capture(
                        session.menu(), payload, menuOpenData == null ? new byte[0] : menuOpenData.data
                    ));
                }
                if (diagnostic) {
                    mountDiag("client_payload_open_added session={} special={}", payload.sessionId(), payload.specialKind());
                }
            } catch (RuntimeException exception) {
                if (!sessionHandedOff && session != null) {
                    session.close();
                }
                SaltsInventoryUpdate.LOGGER.error(
                    "[desktop] Failed to reconstruct desktop session {} ({})",
                    payload.sessionId(),
                    payload.title().getString(),
                    exception
                );
                if (previousToken == null) {
                    SESSION_TOKENS.remove(payload.sessionId());
                    SESSION_SNAPSHOTS.remove(payload.sessionId());
                }
                if (diagnostic) {
                    mountDiag("client_payload_open_failed session={} special={} reason={}", payload.sessionId(), payload.specialKind(), exception.toString());
                }
                rejectIncompatible(context.client(), "The server sent an invalid desktop session snapshot.");
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopSlotPayload.TYPE, (payload, context) -> {
            InventoryDesktopScreen screen = InventoryDesktopScreen.current(context.client());
            if (screen != null) {
                screen.updateSessionSlot(payload.sessionId(), payload.slotIndex(), payload.stateId(), payload.stack());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopDataPayload.TYPE, (payload, context) -> {
            InventoryDesktopScreen screen = InventoryDesktopScreen.current(context.client());
            if (screen != null) {
                screen.updateSessionData(payload.sessionId(), payload.dataSlot(), payload.value());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopCarriedPayload.TYPE, (payload, context) -> {
            if (!CONNECTION.authorizes(payload.connectionNonce(), 0L, false)
                || payload.playerSessionToken() != playerSessionToken) {
                return;
            }
            DesktopDebug.trace("client payload carried stack={}", payload.carried());
            applyCarriedUpdate(context.client(), payload.stateId(), payload.carried());
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopMutationAckPayload.TYPE, (payload, context) ->
            acceptMutationAck(payload)
        );
        ClientPlayNetworking.registerGlobalReceiver(DesktopSessionClosedPayload.TYPE, (payload, context) -> {
            if (recipeHoverSession == payload.sessionId()) clearRecipeHover();
            SESSION_TOKENS.remove(payload.sessionId());
            SESSION_SNAPSHOTS.remove(payload.sessionId());
            PENDING_MENU_OPEN_DATA.remove(payload.sessionId());
            discardQueuedMutationsForSession(payload.sessionId(), "session-closed");
            InventoryDesktopScreen screen = InventoryDesktopScreen.current(context.client());
            if (screen != null) {
                screen.removeSession(payload.sessionId());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopSessionVisibilityPayload.TYPE, (payload, context) -> {
            if (!validInboundSession(payload.connectionNonce(), payload.sessionId(), payload.sessionToken())) {
                return;
            }
            InventoryDesktopScreen screen = InventoryDesktopScreen.current(context.client());
            if (screen != null) {
                screen.setSessionVisible(payload.sessionId(), payload.visible());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopMerchantOffersPayload.TYPE, (payload, context) -> {
            InventoryDesktopScreen screen = InventoryDesktopScreen.current(context.client());
            if (screen != null) {
                screen.applyMerchantOffers(payload);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopCustomPayload.TYPE, (payload, context) -> {
            if (payload.playerSessionToken() != playerSessionToken
                || !validInboundSession(payload.connectionNonce(), payload.sessionId(), payload.sessionToken())) {
                return;
            }
            InventoryDesktopScreen screen = InventoryDesktopScreen.current(context.client());
            if (screen != null) {
                screen.applyCustomPayload(payload);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopGhostRecipePayload.TYPE, (payload, context) -> {
            InventoryDesktopScreen screen = InventoryDesktopScreen.current(context.client());
            if (screen != null) {
                screen.applyGhostRecipe(payload);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopPackets.DesktopRecipeHoverStatePayload.TYPE, (payload, context) -> {
            if (payload.connectionNonce() != CONNECTION.connectionNonce() || payload.epoch() != recipeHoverEpoch
                || payload.sessionId() != recipeHoverSession) return;
            RECIPE_HOVER_STATES.put(payload.sessionId(), payload);
        });
        ClientPlayNetworking.registerGlobalReceiver(DesktopPackets.DesktopPlayerSlotPayload.TYPE, (payload, context) -> {
            if (context.client().player == null) return;
            var menu = context.client().player.inventoryMenu;
            // Apply in receive order, before a newer inventory snapshot or player replacement.
            // Trinkets' own sync supplies any identities that have not materialized yet.
            for (int i = 46; i < menu.slots.size(); i++) {
                if (payload.key().equals(com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.slotKey(menu.slots.get(i)))) {
                    menu.setItem(i, payload.stateId(), payload.stack());
                    break;
                }
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(InventoryExpansionSyncPayload.TYPE, (payload, context) -> {
            if (!isTopologyNegotiated()) {
                DesktopDebug.trace("client payload inventory expansion ignored reason=topology-unnegotiated");
                return;
            }
            DesktopDebug.trace("client payload inventory expansion slots={} stacks={}", payload.slotCount(), payload.items().size());
            if (context.client().player != null) {
                var expansion = InventoryExpansion.access(context.client().player);
                expansion.salts_inventory_update$setExtraSlotCount(payload.slotCount());
                expansion.salts_inventory_update$getExtraInventory().loadSnapshot(payload.items());
                InventoryDesktopScreen screen = InventoryDesktopScreen.current(context.client());
                if (screen != null) {
                    screen.refreshInventoryWindowLayout();
                }
            }
        });
    }

    public static void tick(Minecraft minecraft) {
        if (lastDesktopLevel != null && lastDesktopLevel != minecraft.level) {
            clearRecipeHover();
            InventoryDesktopScreen.reset(minecraft);
            // Dimension travel ends window lifetimes, not the authenticated connection.
            // Keep the player token and monotonic mutation sequence, including any sent acknowledgement.
            discardPendingMutations("world-change");
            SESSION_TOKENS.clear();
            SESSION_SNAPSHOTS.clear();
            PENDING_MENU_OPEN_DATA.clear();
        }
        lastDesktopLevel = minecraft.level;
        Object currentConnection = minecraft.getConnection();
        if (connectionIdentity != currentConnection) {
            resetConnection();
            connectionIdentity = currentConnection;
        }
        if (currentConnection == null || minecraft.player == null || minecraft.level == null) {
            SaltsInventoryRuntime.setServerDesktopAvailable(true);
            return;
        }

        boolean remoteServer = minecraft.getCurrentServer() != null && minecraft.getSingleplayerServer() == null;
        boolean helloChannel = canSendType(DesktopHelloPayload.TYPE);
        boolean legacyReadyChannel = canSendType(DesktopReadyPayload.TYPE);
        boolean saltChannel = helloChannel || legacyReadyChannel || canSendType(DesktopClickPayload.TYPE);
        if (!helloChannel) {
            SaltsInventoryRuntime.setServerDesktopAvailable(!remoteServer);
            if (remoteServer && saltChannel) {
                rejectIncompatible(
                    minecraft,
                    legacyReadyChannel
                        ? "Salt's Inventory Update is incompatible. Update the mod on both client and server."
                        : "Salt's Inventory Update versions do not match. Update the mod on both client and server."
                );
            }
            return;
        }

        if (!helloSent) {
            long clientNonce = nextToken();
            CONNECTION.beginClientHandshake(clientNonce);
            requestedUiEnabled = SaltsInventoryRuntime.isConfiguredEnabled();
            requestedMenus = MENUS.sample(SaltsInventoryConfig.get().forcedContainerWindows, false);
            helloSent = send(
                new DesktopHelloPayload(DesktopProtocol.VERSION, clientNonce, SUPPORTED_CAPABILITIES, requestedUiEnabled, requestedMenus.forced(), requestedMenus.supported()),
                "hello"
            );
            if (helloSent) {
                DesktopDebug.log("client desktop hello sent protocol={} capabilities={} ui={}", DesktopProtocol.VERSION, SUPPORTED_CAPABILITIES, requestedUiEnabled);
            }
        }

        if (!CONNECTION.isNegotiated()
                && CONNECTION.tickClientHandshake(true, minecraft.level.isLoaded(minecraft.player.blockPosition()))) {
            rejectIncompatible(minecraft, "The server did not complete the Salt's Inventory Update handshake. Update the mod on both sides.");
        }

        boolean negotiated = CONNECTION.isNegotiated();
        SaltsInventoryRuntime.setServerDesktopAvailable(!remoteServer || negotiated);
        if (!negotiated) {
            return;
        }

        if (!automaticNativeReady && ++nativeReadyRetry % 20 == 1
            && ClientPlayNetworking.canSend(com.salts_inventory_update.network.AutomaticNativeReady.TYPE)) {
            send(new com.salts_inventory_update.network.AutomaticNativeReady(CONNECTION.connectionNonce(), false),
                "automatic-native-ready");
        }
        tickMutationQueue();
        boolean desiredUi = SaltsInventoryRuntime.isConfiguredEnabled();
        if (desiredUi) tickRecipeHover();
        boolean periodicResend = ++modeResendTicks >= MODE_RESEND_INTERVAL_TICKS;
        var menus = MENUS.sample(SaltsInventoryConfig.get().forcedContainerWindows, periodicResend);
        if (desiredUi != requestedUiEnabled || !menus.equals(requestedMenus) || periodicResend) {
            long nextSequence = ++modeSequence;
            long nonce = CONNECTION.connectionNonce();
            if (send(new DesktopModePayload(nonce, nextSequence, desiredUi, menus.forced(), menus.supported()), "mode")) {
                CONNECTION.updateMode(nonce, nextSequence, desiredUi);
                requestedUiEnabled = desiredUi;
                requestedMenus = menus;
                if (!desiredUi) {
                    clearRecipeHover();
                    discardPendingMutations("desktop-disabled");
                }
                modeResendTicks = 0;
            }
        }
        if (!desiredUi && minecraft.screen instanceof InventoryDesktopScreen) {
            minecraft.setScreen(null);
        }
    }

    private static boolean resynchronizeSession(Minecraft minecraft, DesktopOpenSessionPayload payload,
        @Nullable MenuOpenData opening) {
        InventoryDesktopScreen screen = InventoryDesktopScreen.current(minecraft);
        DesktopContainerSession existing = InventoryDesktopScreen.sessionForNetworking(minecraft, payload.sessionId());
        SessionSnapshotIdentity identity = SESSION_SNAPSHOTS.get(payload.sessionId());
        if (screen == null || minecraft.screen == null || existing == null || identity == null
            || !identity.matches(existing.menu(), payload, opening == null ? new byte[0] : opening.data,
                opening == null ? -1 : opening.replacesSessionId)) {
            return false;
        }

        // A stale-state rejection sends another initial snapshot for the same lifetime. Reopening
        // it would dispose the window and interrupt the recipe preview that the server retained.
        identity.apply(payload);
        if (!identity.matches(existing.menu(), payload, opening == null ? new byte[0] : opening.data,
            opening == null ? -1 : opening.replacesSessionId)) {
            return false;
        }
        if (opening != null && existing.isCompanion()) {
            screen.updateCompanionOwners(payload.sessionId(), opening.companionOwnerIds);
        }
        screen.setSharedCarried(payload.carried());
        DesktopDebug.trace("client session resynchronized in place session={} state={}", payload.sessionId(), payload.stateId());
        return true;
    }

    /** Receiver entry used by the NeoForge-only Sophisticated packet registration. */
    public static void acceptMenuOpenData(DesktopMenuOpenDataPayload payload, Minecraft minecraft) {
        if (!CONNECTION.authorizes(payload.connectionNonce(), DesktopProtocol.CAP_CUSTOM_WINDOWS, true)
            || payload.sessionToken() == 0L) {
            DesktopDebug.trace("client opening data ignored session={} reason=inactive-or-invalid", payload.sessionId());
            return;
        }
        if (payload.metadataOnly()) {
            Long token = SESSION_TOKENS.get(payload.sessionId());
            if (token == null || token.longValue() != payload.sessionToken()) return;
            InventoryDesktopScreen screen = InventoryDesktopScreen.current(minecraft);
            if (screen != null) screen.updateCompanionOwners(payload.sessionId(), payload.companionOwnerIds());
            return;
        }
        if (PENDING_MENU_OPEN_DATA.size() >= DesktopProtocol.MAX_DESKTOP_SESSIONS
            && !PENDING_MENU_OPEN_DATA.containsKey(payload.sessionId())) {
            rejectIncompatible(minecraft, "The server exceeded the pending desktop opening-data limit.");
            return;
        }
        PENDING_MENU_OPEN_DATA.put(
            payload.sessionId(),
            new MenuOpenData(payload.sessionToken(), payload.menuTypeId(), payload.replacesSessionId(), payload.data(), payload.companionOwnerIds())
        );
        DesktopDebug.trace(
            "client opening data accepted session={} menuType={} replaces={} bytes={}",
            payload.sessionId(),
            payload.menuTypeId(),
            payload.replacesSessionId(),
            payload.data().length
        );
    }

    static void applyCarriedUpdate(Minecraft minecraft, int stateId, ItemStack carried) {
        if (minecraft.player == null) {
            return;
        }
        var menu = minecraft.player.inventoryMenu;
        if (!menu.slots.isEmpty()) {
            // 1.21.1 increments the player-menu revision for vanilla cursor packets, but
            // vanilla's cursor receiver does not apply it. Acknowledge the revision with
            // an unchanged slot before the cursor can start another desktop mutation.
            int slotIndex = Math.min(9, menu.slots.size() - 1);
            menu.setItem(slotIndex, stateId, menu.getSlot(slotIndex).getItem().copy());
        }
        InventoryDesktopScreen screen = InventoryDesktopScreen.current(minecraft);
        if (screen != null) {
            screen.setSharedCarried(carried);
        } else {
            menu.setCarried(carried.copy());
        }
    }

    static boolean mouseHand(boolean active) {
        return playerSessionToken != 0L && canSendType(DesktopPackets.DesktopMouseHandPayload.TYPE)
            && (!active || canSendDesktopPackets())
            && send(new DesktopPackets.DesktopMouseHandPayload(CONNECTION.connectionNonce(), playerSessionToken, active), "mouse-hand");
    }

    public static boolean canSendDesktopPackets() {
        return isGameplayActive() && canSendType(DesktopClickPayload.TYPE);
    }

    public static boolean canUseServerSessions() {
        return CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopProtocol.CAP_CUSTOM_WINDOWS, true)
            && canUseServerSessionsRaw();
    }

    private static boolean canUseServerSessionsRaw() {
        try {
            return ClientPlayNetworking.canSend(DesktopHelloPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopModePayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopClickPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopDragSlotsPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopPickupAllPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopQuickMoveAllPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopQuickMovePayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopButtonPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopPlaceRecipePayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopJeiTransferPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopRenamePayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopCloseSessionPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopFinishWorkspacePayload.TYPE)

                && ClientPlayNetworking.canSend(DesktopSessionVisibilityPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopOpenLinkedSourcesPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopLinkPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopCustomPayload.TYPE)
                && ClientPlayNetworking.canSend(DesktopCarriedPayload.TYPE)
                && ClientPlayNetworking.canSend(InventorySlotPurchasePayload.TYPE);
        } catch (IllegalStateException | IllegalArgumentException ignored) {
            return false;
        }
    }

    public static boolean isGameplayActive() {
        return SaltsInventoryRuntime.isConfiguredEnabled()
            && CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopPackets.CAP_MULTI_MENU_GESTURES, true);
    }

    public static boolean isTopologyNegotiated() {
        return CONNECTION.authorizes(
            CONNECTION.connectionNonce(),
            DesktopProtocol.CAP_INVENTORY_TOPOLOGY,
            false
        );
    }

    public static boolean clickSlot(int debugId, int sessionId, int slotIndex, int button, ClickType input, ItemStack clientCarried) {
        if (input == null || clientCarried == null || sessionAuth(sessionId) == null) {
            return false;
        }
        return queueMutation("click", Set.of(sessionId), mutationId -> {
            SessionAuth auth = sessionAuth(sessionId);
            ItemStack carried = currentClientCarried();
            if (auth == null || carried == null) {
                return null;
            }
            if (input == ClickType.PICKUP && slotIndex == AbstractContainerMenu.SLOT_CLICKED_OUTSIDE
                    && carried.isEmpty()) return null;
            DesktopDebug.trace(
                "client dispatch mutation={} click id={} session={} slot={} button={} input={} clientCarried={}",
                mutationId, debugId, sessionId, slotIndex, button, input, carried
            );
            return new DesktopClickPayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken, sessionId, auth.token(), auth.stateId(),
                debugId, slotIndex, button, input.name(), carried
            );
        });
    }

    public static boolean dragSlots(int quickCraftType, List<SlotTarget> slots) {
        return dragSlots(quickCraftType, slots, null);
    }

    static boolean dragSlots(int quickCraftType, List<SlotTarget> slots, InventoryDesktopScreen.@Nullable PendingSlotClick deferred) {
        List<SlotTarget> targets = validatedSlotTargets(slots, 1, DesktopPackets.MAX_GESTURE_SLOTS);
        if (targets == null || quickCraftType < 0 || quickCraftType > 2) {
            return false;
        }
        boolean queued = deferred != null || awaitingMutationAck();
        return queueMutation("drag-slots", sessionIds(targets), mutationId -> {
            // A pickup and the entire following drag can occur before a single server reply.
            // Resolve the visited slots in pointer order against the confirmed cursor.
            List<SlotTarget> resolved = targets;
            if (queued) {
                var player = Minecraft.getInstance().player;
                if (player == null) return null;
                ItemStack cursor = player.inventoryMenu.getCarried();
                if (cursor.isEmpty()) {
                    // A preceding deposit can leave no item to distribute. Honor the original
                    // pickup only if that exact stack still occupies the pressed slot.
                    if (deferred == null || deferred.queueEpoch() != slotMutationDiscardEpoch) return null;
                    var first = targets.getFirst();
                    int session = first.sessionId();
                    if (session != deferred.hit().sessionId() || first.slotIndex() != deferred.hit().slotId()) return null;
                    var menu = session == DesktopPackets.PLAYER_MENU_SESSION ? player.inventoryMenu : hostedMenu(session);
                    SessionAuth auth = sessionAuth(session);
                    if (auth == null || menu == null || !deferred.stillPickable(menu, player)) return null;
                    return new DesktopClickPayload(CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                        session, auth.token(), auth.stateId(), 0, first.slotIndex(), deferred.button(), ClickType.PICKUP.name(), ItemStack.EMPTY);
                }
                resolved = new ArrayList<>(targets.size());
                // A mod can rebind a slot while an earlier mutation is in flight.
                Set<PhysicalSlotKey> visited = new HashSet<>();
                for (SlotTarget target : targets) {
                    var menu = target.sessionId() == DesktopPackets.PLAYER_MENU_SESSION
                        ? player.inventoryMenu : hostedMenu(target.sessionId());
                    Slot slot = menu == null ? null : DesktopMenuBindings.slot(menu, target.slotIndex());
                    if (slot == null) return null;
                    if (!InventoryDesktopScreen.canDragDistributeTo(player, menu, slot, cursor)
                            || !visited.add(PhysicalSlotKey.of(menu, slot))) continue;
                    resolved.add(target);
                    if (quickCraftType != AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE
                            && resolved.size() >= cursor.getCount()) break;
                }
            }
            List<DesktopSlotReference> references = authenticatedSlotReferences(resolved, 1, DesktopPackets.MAX_GESTURE_SLOTS);
            if (references == null) {
                return null;
            }
            DesktopDebug.trace("client dispatch mutation={} drag type={} slots={}", mutationId, quickCraftType, references.size());
            return new DesktopDragSlotsPayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken, quickCraftType, references
            );
        });
    }

    public static boolean pickupAll(int anchorSessionId, int anchorSlotIndex, int button, List<Integer> sourceSessions) {
        return pickupAll(anchorSessionId, anchorSlotIndex, button, sourceSessions, false);
    }

    static boolean pickupAll(int anchorSessionId, int anchorSlotIndex, int button, List<Integer> sourceSessions,
                             boolean fromDoubleClick) {
        if (anchorSessionId < DesktopPackets.PLAYER_MENU_SESSION
            || anchorSlotIndex < 0
            || anchorSlotIndex >= DesktopProtocol.MAX_OPEN_SESSION_ITEMS
            || (button != 0 && button != 1)
            || sourceSessions == null
            || sourceSessions.isEmpty()
            || sourceSessions.size() > DesktopProtocol.MAX_DESKTOP_SESSIONS + 1) {
            return false;
        }
        LinkedHashSet<Integer> uniqueSessions = new LinkedHashSet<>();
        for (Integer sessionId : sourceSessions) {
            if (sessionId == null || sessionId < DesktopPackets.PLAYER_MENU_SESSION || !uniqueSessions.add(sessionId)) {
                return false;
            }
            if (sessionAuth(sessionId) == null) {
                return false;
            }
        }
        if (!uniqueSessions.contains(anchorSessionId)) {
            return false;
        }
        List<Integer> logicalSources = List.copyOf(uniqueSessions);
        return queueMutation("pickup-all", Set.copyOf(uniqueSessions), mutationId -> {
            // Resolve against the preceding click's reply. A full cursor or an occupied swap
            // destination needs an ordinary click even if the original preview looked collectible.
            if (fromDoubleClick) {
                var player = Minecraft.getInstance().player;
                if (player == null) return null;
                var menu = anchorSessionId == DesktopPackets.PLAYER_MENU_SESSION
                    ? player.inventoryMenu : hostedMenu(anchorSessionId);
                Slot anchor = menu == null ? null : DesktopMenuBindings.slot(menu, anchorSlotIndex);
                SessionAuth auth = sessionAuth(anchorSessionId);
                if (anchor == null || auth == null || DesktopMenuBindings.isVirtualSlot(menu, anchor)) return null;
                ItemStack cursor = player.inventoryMenu.getCarried();
                // A second click on a newly empty slot is a deposit when there is
                // nothing to collect. Decide after the preceding pickup is confirmed.
                var desktop = InventoryDesktopScreen.current(Minecraft.getInstance());
                if (!InventoryDesktopScreen.canCollectFrom(menu, anchor, cursor)
                        || !cursor.isEmpty() && desktop != null && logicalSources.stream().noneMatch(source ->
                            desktop.hasPickupAllCandidate(source == DesktopPackets.PLAYER_MENU_SESSION
                                ? player.inventoryMenu : hostedMenu(source), cursor, source != DesktopPackets.PLAYER_MENU_SESSION))) {
                    return new DesktopClickPayload(CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                        anchorSessionId, auth.token(), auth.stateId(), 0, anchorSlotIndex, button, ClickType.PICKUP.name(), cursor.copy());
                }
            }
            List<DesktopSessionReference> sources = authenticatedSessionReferences(logicalSources);
            if (sources == null) {
                return null;
            }
            DesktopDebug.trace(
                "client dispatch mutation={} pickup all anchorSession={} anchorSlot={} button={} sessions={}",
                mutationId, anchorSessionId, anchorSlotIndex, button, sources.size()
            );
            return new DesktopPickupAllPayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                anchorSessionId, anchorSlotIndex, button, sources
            );
        });
    }

    public static boolean canSortWindows() {
        return CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopPackets.CAP_SORT_WINDOWS, true);
    }

    public static boolean sortWindows(int sourceId, List<Integer> destinations, int focusedId, boolean shift) {
        if (!canSortWindows() || destinations.isEmpty()) return false;
        List<Integer> ids = List.copyOf(new LinkedHashSet<>(destinations));
        LinkedHashSet<Integer> involved = new LinkedHashSet<>(ids);
        involved.add(sourceId);
        return queueMutation("sort-windows", Set.copyOf(involved), mutationId -> {
            List<DesktopSessionReference> targets = authenticatedSessionReferences(ids);
            List<DesktopSessionReference> source = authenticatedSessionReferences(List.of(sourceId));
            if (targets == null || source == null) return null;
            return new DesktopSortWindowsPayload(CONNECTION.connectionNonce(), mutationId,
                playerSessionToken, source.get(0), targets, focusedId, shift);
        });
    }

    static boolean canFavorite() {
        return canSendType(DesktopPackets.DesktopFavoritePayload.TYPE);
    }

    static boolean toggleFavorite(int sessionId, int index, ItemStack stack) {
        if (stack.isEmpty() || sessionId < DesktopPackets.PLAYER_MENU_SESSION || !canFavorite()) return false;
        var expected = stack.copy();
        return queueMutation("favorite", Set.of(sessionId), id -> {
            var player = Minecraft.getInstance().player;
            if (player == null) return null;
            var menu = sessionId == DesktopPackets.PLAYER_MENU_SESSION ? player.inventoryMenu : hostedMenu(sessionId);
            Slot slot = menu == null ? null : DesktopMenuBindings.slot(menu, index);
            SessionAuth auth = sessionAuth(sessionId);
            if (slot == null || auth == null) return null;
            // Two clicks can be queued against the same pre-acknowledgement stack.
            // Only the marker itself may have changed between them.
            var actual = slot.getItem();
            if (!ItemStack.matches(expected, actual)
                    && !ItemStack.matches(com.salts_inventory_update.internal.desktop.DesktopFavorites.toggled(expected), actual)) return null;
            return new DesktopPackets.DesktopFavoritePayload(CONNECTION.connectionNonce(), id, playerSessionToken,
                new DesktopSlotReference(sessionId, auth.token(), auth.stateId(), index));
        });
    }

    public static boolean canSortInventory() {
        // The server advertises this optional channel independently of protocol version.
        return canSortWindows() && canSendType(DesktopPackets.DesktopSortInventoryPayload.TYPE);
    }

    public static boolean sortInventory(int sessionId) {
        if (!canSortInventory()) return false;
        return queueMutation("sort-inventory", Set.of(sessionId), mutationId -> {
            List<DesktopSessionReference> target = authenticatedSessionReferences(List.of(sessionId));
            return target == null ? null : new DesktopPackets.DesktopSortInventoryPayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken, target.get(0));
        });
    }

    static boolean selectItem(int sessionId, int slotId, int index, ItemStack stack) {
        if (slotId < 0 || slotId >= DesktopProtocol.MAX_OPEN_SESSION_ITEMS || index < -1
                || index > DesktopPackets.MAX_BUNDLE_SELECTION_INDEX || sessionAuth(sessionId) == null) return false;
        boolean defer = index == -1 && hasPendingSlotMutations();
        if (defer ? !canAcceptMutationIntent() : !canDispatchOptimisticMutationNow()) return false;
        var expected = defer ? stack.copy() : ItemStack.EMPTY;
        boolean queued = queueMutation("bundle-select", Set.of(sessionId), id -> {
            var auth = sessionAuth(sessionId);
            if (auth == null) return null;
            if (defer) {
                var menu = sessionId == DesktopPackets.PLAYER_MENU_SESSION
                    ? Minecraft.getInstance().player.inventoryMenu : hostedMenu(sessionId);
                if (menu == null) return null;
                var slot = com.salts_inventory_update.api.desktop.DesktopMenuBindings.slot(menu, slotId);
                if (slot == null || !ItemStack.matches(expected, slot.getItem())) return null;
            }
            return new DesktopBundleSelectPayload(CONNECTION.connectionNonce(), id, playerSessionToken,
                new DesktopSlotReference(sessionId, auth.token(), auth.stateId(), slotId), index);
        });
        // A queued clear must wait for the preceding scroll's authoritative stack.
        return !defer && immediateMutationDispatched("bundle-select", queued);
    }

    public static boolean quickMoveSlots(List<SlotTarget> sources, int targetKind, int targetSessionId) {
        if (targetKind < DesktopPackets.QUICK_TARGET_DEFAULT || targetKind > DesktopPackets.QUICK_TARGET_PLAYER_STORAGE) {
            return false;
        }
        List<SlotTarget> logicalSources = validatedSlotTargets(sources, 1, DesktopPackets.MAX_GESTURE_SLOTS);
        int resolvedTargetSessionId = targetKind == DesktopPackets.QUICK_TARGET_SESSION
            ? targetSessionId
            : DesktopPackets.PLAYER_MENU_SESSION;
        if (logicalSources == null || sessionAuth(resolvedTargetSessionId) == null) {
            return false;
        }
        LinkedHashSet<Integer> involvedSessions = new LinkedHashSet<>(sessionIds(logicalSources));
        involvedSessions.add(resolvedTargetSessionId);
        return queueMutation("quick-move-all", Set.copyOf(involvedSessions), mutationId -> {
            List<DesktopSlotReference> references = authenticatedSlotReferences(
                logicalSources, 1, DesktopPackets.MAX_GESTURE_SLOTS
            );
            SessionAuth target = sessionAuth(resolvedTargetSessionId);
            if (references == null || target == null) {
                return null;
            }
            DesktopDebug.trace(
                "client dispatch mutation={} quick move all sources={} targetKind={} targetSession={}",
                mutationId, references.size(), targetKind, resolvedTargetSessionId
            );
            return new DesktopQuickMoveAllPayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken, references, targetKind,
                new DesktopSessionReference(resolvedTargetSessionId, target.token(), target.stateId())
            );
        });
    }

    public static boolean quickMoveSlot(int sourceSessionId, int sourceSlotIndex, int targetKind, int targetSessionId) {
        if (targetKind < DesktopPackets.QUICK_TARGET_DEFAULT || targetKind > DesktopPackets.QUICK_TARGET_PLAYER_STORAGE) {
            return false;
        }
        int resolvedTargetSessionId = targetKind == DesktopPackets.QUICK_TARGET_SESSION
            ? targetSessionId
            : DesktopPackets.PLAYER_MENU_SESSION;
        if (sessionAuth(sourceSessionId) == null || sessionAuth(resolvedTargetSessionId) == null) {
            return false;
        }
        LinkedHashSet<Integer> involvedSessions = new LinkedHashSet<>();
        involvedSessions.add(sourceSessionId);
        involvedSessions.add(resolvedTargetSessionId);
        return queueMutation("quick-move", Set.copyOf(involvedSessions), mutationId -> {
            SessionAuth source = sessionAuth(sourceSessionId);
            SessionAuth target = sessionAuth(resolvedTargetSessionId);
            if (source == null || target == null) {
                return null;
            }
            DesktopDebug.trace(
                "client dispatch mutation={} quick move sourceSession={} sourceSlot={} targetKind={} targetSession={}",
                mutationId, sourceSessionId, sourceSlotIndex, targetKind, targetSessionId
            );
            return new DesktopQuickMovePayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                sourceSessionId, source.token(), source.stateId(), sourceSlotIndex,
                targetKind, targetSessionId, target.token(), target.stateId()
            );
        });
    }

    public static boolean clickButton(int sessionId, int buttonId) {
        SessionAuth owner = sessionAuth(sessionId);
        if (owner == null || !canDispatchOptimisticMutationNow()) return false;
        return immediateMutationDispatched("button", enqueueButton(sessionId, buttonId, owner.token()));
    }

    /** A native control can send several ordered buttons from one press, such as selecting a
     * destination and then inscribing it. Retain the owner, but use its acknowledged state at dispatch. */
    public static void queueNativeButton(NativeContainerView.Input input, int buttonId) {
        int sessionId = input.sessionId();
        if (sessionId == DesktopPackets.PLAYER_MENU_SESSION) {
            clickButton(sessionId, buttonId);
            return;
        }
        if (!canAcceptMutationIntent() || hostedMenu(sessionId) != input.screen().getMenu()) return;
        SessionAuth owner = sessionAuth(sessionId);
        if (owner != null) enqueueButton(sessionId, buttonId, owner.token());
    }

    private static boolean enqueueButton(int sessionId, int buttonId, long token) {
        return queueMutation("button", Set.of(sessionId), mutationId -> {
            SessionAuth auth = sessionAuth(sessionId);
            if (auth == null || auth.token() != token) return null;
            DesktopDebug.trace("client dispatch mutation={} button session={} button={}", mutationId, sessionId, buttonId);
            return new DesktopButtonPayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                sessionId, auth.token(), auth.stateId(), buttonId
            );
        });
    }

    public static boolean placeRecipe(int sessionId, ResourceLocation recipeId, boolean useMaxItems) {
        if (recipeId == null || sessionAuth(sessionId) == null) {
            return false;
        }
        return queueMutation("recipe-place", Set.of(sessionId), mutationId -> {
            SessionAuth auth = sessionAuth(sessionId);
            if (auth == null
                || !CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopProtocol.CAP_RECIPE_TRANSFER, true)) {
                return null;
            }
            DesktopDebug.trace(
                "client dispatch mutation={} recipe place session={} recipe={} useMax={}",
                mutationId, sessionId, recipeId, useMaxItems
            );
            return new DesktopPlaceRecipePayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                sessionId, auth.token(), auth.stateId(), recipeId, useMaxItems
            );
        });
    }

    public static boolean craftToWindow(int sourceSession, int targetSession, ResourceLocation recipe) {
        return craftToWindow(sourceSession, targetSession, recipe, false);
    }

    public static boolean craftStackToWindow(int sourceSession, int targetSession, ResourceLocation recipe) {
        return craftToWindow(sourceSession, targetSession, recipe, true);
    }

    private static boolean craftToWindow(int sourceSession, int targetSession, ResourceLocation recipe, boolean stack) {
        if (recipe == null || sourceSession == targetSession && sourceSession != DesktopPackets.PLAYER_MENU_SESSION || sessionAuth(sourceSession) == null || sessionAuth(targetSession) == null
            || !ClientPlayNetworking.canSend(stack ? DesktopPackets.DesktopCraftStackToWindowPayload.TYPE : DesktopPackets.DesktopCraftToWindowPayload.TYPE)) return false;
        return queueMutation("craft-to-window", Set.copyOf(List.of(sourceSession, targetSession)), mutationId -> {
            SessionAuth source = sessionAuth(sourceSession), target = sessionAuth(targetSession);
            if (source == null || target == null || !CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopProtocol.CAP_RECIPE_TRANSFER, true)) return null;
            var request = new DesktopPackets.DesktopCraftToWindowPayload(CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                sourceSession, source.token(), source.stateId(), targetSession, target.token(), target.stateId(), recipe);
            return stack ? new DesktopPackets.DesktopCraftStackToWindowPayload(request) : request;
        });
    }

    private static void tickRecipeHover() {
        if (recipeHoverSession < 0) return;
        var state = RECIPE_HOVER_STATES.get(recipeHoverSession);
        boolean sameEpoch = state != null && state.epoch() == recipeHoverEpoch;
        if (sameEpoch && !state.active()) return;
        boolean acknowledged = sameEpoch && state.active();
        boolean current = acknowledged && Objects.equals(state.recipeIndex(), recipeHoverIndex);
        // Native menu state can advance while clearing the grid or ticking a furnace.
        // Retry the latest selection until acknowledged, retaining full authentication.
        if (++recipeHoverHeartbeat < (current ? 20 : 4)) return;
        recipeHoverHeartbeat = 0;
        queueRecipeHover(recipeHoverSession, recipeHoverEpoch,
            acknowledged ? DesktopPackets.RECIPE_HOVER_UPDATE : DesktopPackets.RECIPE_HOVER_BEGIN, recipeHoverIndex);
    }

    public static boolean beginRecipeHover(int sourceSession) {
        if (sessionAuth(sourceSession) == null || !ClientPlayNetworking.canSend(DesktopPackets.DesktopRecipeHoverPayload.TYPE)) return false;
        if (recipeHoverSession >= 0) endRecipeHover(recipeHoverSession);
        recipeHoverSession = sourceSession;
        recipeHoverEpoch = recipeHoverEpoch == Long.MAX_VALUE ? 1L : recipeHoverEpoch + 1L;
        recipeHoverIndex = null; recipeHoverHeartbeat = 0;
        RECIPE_HOVER_STATES.clear();
        return queueRecipeHover(sourceSession, recipeHoverEpoch, DesktopPackets.RECIPE_HOVER_BEGIN, null);
    }

    public static boolean updateRecipeHover(int sourceSession, ResourceLocation recipe) {
        if (recipeHoverSession != sourceSession) return false;
        recipeHoverIndex = recipe; recipeHoverHeartbeat = 0;
        return queueRecipeHover(sourceSession, recipeHoverEpoch, DesktopPackets.RECIPE_HOVER_UPDATE, recipeHoverIndex);
    }

    public static void endRecipeHover(int sourceSession) {
        if (recipeHoverSession != sourceSession) return;
        long outgoingEpoch = recipeHoverEpoch;
        recipeHoverSession = -1; recipeHoverIndex = null; recipeHoverHeartbeat = 0;
        RECIPE_HOVER_STATES.remove(sourceSession);
        MUTATION_QUEUE.removeIf(queued -> queued.sessionIds().contains(sourceSession)
            && (queued.label().equals("recipe-hover-begin") || queued.label().equals("recipe-hover-update")));
        queueRecipeHover(sourceSession, outgoingEpoch, DesktopPackets.RECIPE_HOVER_END, null);
    }

    private static boolean queueRecipeHover(int session, long epoch, int action, ResourceLocation recipeIndex) {
        String label = action == DesktopPackets.RECIPE_HOVER_UPDATE ? "recipe-hover-update"
            : action == DesktopPackets.RECIPE_HOVER_END ? "recipe-hover-end" : "recipe-hover-begin";
        if (action == DesktopPackets.RECIPE_HOVER_BEGIN) {
            // Keep the first BEGIN ahead of its UPDATE even if acknowledgements stall.
            for (QueuedMutation queued : MUTATION_QUEUE) {
                if (queued.label().equals(label) && queued.sessionIds().contains(session)) return true;
            }
        } else if (action == DesktopPackets.RECIPE_HOVER_UPDATE) {
            MUTATION_QUEUE.removeIf(queued -> queued.label().equals(label) && queued.sessionIds().contains(session));
        }
        return queueMutation(label, Set.of(session), mutationId -> {
            SessionAuth auth = sessionAuth(session);
            if (auth == null) return null;
            if (action != DesktopPackets.RECIPE_HOVER_END) {
                if (recipeHoverSession != session || recipeHoverEpoch != epoch) return null;
                var state = RECIPE_HOVER_STATES.get(session);
                if (state != null && (!state.active() || action == DesktopPackets.RECIPE_HOVER_BEGIN)) return null;
            }
            return new DesktopPackets.DesktopRecipeHoverPayload(CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                session, auth.token(), auth.stateId(), epoch, action, recipeIndex);
        });
    }

    public static java.util.List<com.salts_inventory_update.api.client.desktop.DesktopRecipeGhost> recipeHoverGhosts(int sourceSession) {
        var state = RECIPE_HOVER_STATES.get(sourceSession);
        if (state == null || !state.active() || state.epoch() != recipeHoverEpoch || !Objects.equals(state.recipeIndex(), recipeHoverIndex)) return List.of();
        return state.ghosts().stream().map(ghost -> new com.salts_inventory_update.api.client.desktop.DesktopRecipeGhost(ghost.slotIndex(), ghost.item())).toList();
    }

    public static boolean recipeHoverMatches(int sourceSession, ResourceLocation recipe) {
        var state = RECIPE_HOVER_STATES.get(sourceSession);
        return state != null && state.active() && state.epoch() == recipeHoverEpoch && recipe != null && Objects.equals(state.recipeIndex(), recipe);
    }

    public static boolean recipeHoverActive(int sourceSession) {
        var state = RECIPE_HOVER_STATES.get(sourceSession);
        return state != null && state.active() && state.epoch() == recipeHoverEpoch && recipeHoverSession == sourceSession;
    }

    public static boolean recipeHoverRejected(int sourceSession) {
        var state = RECIPE_HOVER_STATES.get(sourceSession);
        return state != null && !state.active() && state.epoch() == recipeHoverEpoch && recipeHoverSession == sourceSession;
    }

    public static boolean prepareCookingRecipe(int sourceSession, ResourceLocation recipe) {
        if (recipe == null || sessionAuth(sourceSession) == null || !ClientPlayNetworking.canSend(DesktopPackets.DesktopCookingRecipePayload.TYPE)) return false;
        return queueMutation("cooking-recipe", Set.of(sourceSession), mutationId -> {
            SessionAuth source = sessionAuth(sourceSession);
            if (source == null || !CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopProtocol.CAP_RECIPE_TRANSFER, true)) return null;
            return new DesktopPackets.DesktopCookingRecipePayload(CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                sourceSession, source.token(), source.stateId(), recipe);
        });
    }

    public static boolean transferJeiRecipe(int targetSessionId, ResourceLocation recipeId, boolean maxTransfer) {
        if (recipeId == null
            || sessionAuth(targetSessionId) == null
            || !CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopProtocol.CAP_RECIPE_TRANSFER, true)) {
            return false;
        }
        return queueMutation("jei-transfer", Set.of(targetSessionId), mutationId -> {
            SessionAuth auth = sessionAuth(targetSessionId);
            if (auth == null
                || !CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopProtocol.CAP_RECIPE_TRANSFER, true)) {
                return null;
            }
            DesktopDebug.trace(
                "client dispatch mutation={} JEI transfer targetSession={} recipe={} max={}",
                mutationId, targetSessionId, recipeId, maxTransfer
            );
            return new DesktopJeiTransferPayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                targetSessionId, auth.token(), auth.stateId(), recipeId, maxTransfer
            );
        });
    }

    public static boolean purchaseInventorySlot() {
        if (sessionAuth(DesktopPackets.PLAYER_MENU_SESSION) == null) {
            return false;
        }
        return queueMutation("inventory-slot-purchase", Set.of(DesktopPackets.PLAYER_MENU_SESSION), mutationId -> {
            SessionAuth auth = sessionAuth(DesktopPackets.PLAYER_MENU_SESSION);
            if (auth == null
                || !CONNECTION.authorizes(CONNECTION.connectionNonce(), DesktopProtocol.CAP_INVENTORY_TOPOLOGY, true)) {
                return null;
            }
            DesktopDebug.trace("client dispatch mutation={} inventory slot purchase", mutationId);
            return new InventorySlotPurchasePayload(
                CONNECTION.connectionNonce(), mutationId, auth.token(), auth.stateId()
            );
        });
    }

    public static boolean renameAnvil(int sessionId, String name) {
        if (name == null
            || name.length() > MAX_ANVIL_NAME_LENGTH
            || sessionAuth(sessionId) == null
            || !canDispatchOptimisticMutationNow()) {
            return false;
        }
        boolean queued = queueMutation("rename", Set.of(sessionId), mutationId -> {
            SessionAuth auth = sessionAuth(sessionId);
            if (auth == null) {
                return null;
            }
            DesktopDebug.trace("client dispatch mutation={} rename session={} name={}", mutationId, sessionId, name);
            return new DesktopRenamePayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                sessionId, auth.token(), auth.stateId(), name
            );
        });
        return immediateMutationDispatched("rename", queued);
    }

    public static boolean sendCustomPayload(int sessionId, ResourceLocation channel, byte[] data) {
        if (channel == null
            || channel.toString().length() > DesktopProtocol.MAX_IDENTIFIER_LENGTH
            || data == null
            || data.length > DesktopProtocol.MAX_CUSTOM_DATA_BYTES
            || sessionAuth(sessionId) == null) {
            return false;
        }
        var handler = nativePayloadHandler(sessionId, channel);
        boolean replaceable = handler instanceof DesktopServerPayloadHandler.LatestValue<?>
            || handler != null && channel.toString().equals("minecraft:rename_item");
        boolean ordered = replaceable || handler instanceof DesktopServerPayloadHandler.Ordered<?>;
        if (ordered ? !canAcceptMutationIntent() : !canDispatchOptimisticMutationNow()) {
            return false;
        }
        byte[] intentData = data.clone();
        String label = replaceable ? "native-value:" + channel : "custom";
        // These edits carry their complete desired value. Keep the newest
        // adjacent unsent edit, without crossing another action or session.
        QueuedMutation last = MUTATION_QUEUE.peekLast();
        if (replaceable && last != null && last.label().equals(label)
            && last.sessionIds().equals(Set.of(sessionId))) {
            MUTATION_QUEUE.removeLast();
        }
        MutationPacketFactory intent = mutationId -> {
            SessionAuth auth = sessionAuth(sessionId);
            if (auth == null) {
                return null;
            }
            DesktopDebug.trace(
                "client dispatch mutation={} custom session={} channel={} bytes={}",
                mutationId, sessionId, channel, intentData.length
            );
            return new DesktopCustomPayload(
                CONNECTION.connectionNonce(), mutationId, playerSessionToken,
                sessionId, auth.token(), auth.stateId(), channel, intentData
            );
        };
        boolean queued = queueMutation(label, Set.of(sessionId), intent);
        return ordered ? queued : immediateMutationDispatched(label, queued);
    }

    private static DesktopServerPayloadHandler<?> nativePayloadHandler(int sessionId, ResourceLocation channel) {
        // Use the same owner as NativeSessionPayloadMixin. A local editor
        // can emit a sequence of ordered changes outside the window's input frame.
        var input = NativeContainerView.input();
        if (input == null || input.sessionId() != sessionId) return null;
        var type = NativeContainerView.registeredMenuType(input.screen().getMenu());
        return type == null ? null
            : com.salts_inventory_update.api.server.desktop.DesktopServerApi.findPayloadHandler(type, channel);
    }

    // A double click can arrive in a single tick. Only predict the first edit. Resolve each
    // subsequent edit against the acknowledged cursor, without replaying it across physical clicks.
    static @Nullable ItemStack editCatalogCursor(ItemStack cursor, java.util.function.UnaryOperator<ItemStack> edit) {
        if (!canAcceptMutationIntent() || sessionAuth(DesktopPackets.PLAYER_MENU_SESSION) == null) return null;
        if (canDispatchOptimisticMutationNow()) {
            ItemStack next = edit.apply(cursor);
            if (next == cursor) return null;
            boolean queued = queueMutation("catalog", Set.of(DesktopPackets.PLAYER_MENU_SESSION),
                id -> carriedPayload(id, next.copy()));
            return immediateMutationDispatched("catalog", queued) ? next : null;
        }
        if (inFlightMutation != null && inFlightMutation.label().equals("catalog")
                && MUTATION_QUEUE.stream().allMatch(queued -> queued.label().equals("catalog"))) {
            queueMutation("catalog", Set.of(DesktopPackets.PLAYER_MENU_SESSION), id -> {
                ItemStack current = currentClientCarried();
                if (current == null) return null;
                ItemStack next = edit.apply(current);
                return next == current ? null : carriedPayload(id, next);
            });
        }
        return null;
    }

    private static @Nullable DesktopCarriedPayload carriedPayload(long id, ItemStack stack) {
        SessionAuth auth = sessionAuth(DesktopPackets.PLAYER_MENU_SESSION);
        return auth == null ? null : new DesktopCarriedPayload(
            CONNECTION.connectionNonce(), id, auth.token(), auth.stateId(), stack);
    }

    /** Whether a mutation intent can enter the authenticated mutation lane. */
    public static boolean canAcceptMutationIntent() {
        return isGameplayActive()
            && !mutationQueueBlocked
            && MUTATION_QUEUE.size() < MAX_QUEUED_MUTATIONS;
    }

    /** A timed-out request may remain in flight while the connection recovers. */
    public static boolean awaitingMutationAck() {
        return !mutationQueueBlocked && hasPendingSlotMutations();
    }

    public static boolean hasPendingSlotMutations() {
        return inFlightMutation != null || !MUTATION_QUEUE.isEmpty();
    }

    private static long slotMutationDiscardEpoch;

    public static long slotMutationDiscardEpoch() { return slotMutationDiscardEpoch; }

    /**
     * Native/optimistic controls must not change opaque local state while another mutation owns the
     * lane. Unlike slot gestures, that state cannot be reconstructed safely if a queued intent is
     * later discarded due to a timeout, closed session, or rejected sequence.
     */
    public static boolean canDispatchOptimisticMutationNow() {
        return canAcceptMutationIntent()
            && inFlightMutation == null
            && MUTATION_QUEUE.isEmpty();
    }

    private static boolean immediateMutationDispatched(String label, boolean queued) {
        InFlightMutation inFlight = inFlightMutation;
        return queued
            && !mutationQueueBlocked
            && inFlight != null
            && label.equals(inFlight.label());
    }

    public static void closeSession(int sessionId) {
        closeSession(sessionId, false);
    }

    static void closeSession(int sessionId, boolean individualClose) {
        if (!isGameplayActive()) return;
        // A rejected opening (duplicate source, refused embedded handler, failed transition)
        // has an announced token but no attached local menu or state revision.
        long token = sessionId == DesktopPackets.PLAYER_MENU_SESSION
            ? playerSessionToken : SESSION_TOKENS.getOrDefault(sessionId, 0L);
        if (token == 0L) return;
        DesktopDebug.log("client send close session={}", sessionId);
        send(new DesktopCloseSessionPayload(CONNECTION.connectionNonce(), sessionId, token, individualClose), "close");
    }

    public static void finishWorkspace() {
        discardPendingMutations("workspace-closed");
        SessionAuth auth = sessionAuth(DesktopPackets.PLAYER_MENU_SESSION);
        if (auth == null) {
            return;
        }
        DesktopDebug.log("client send close session={}", DesktopPackets.PLAYER_MENU_SESSION);
        send(new DesktopFinishWorkspacePayload(CONNECTION.connectionNonce(), DesktopPackets.PLAYER_MENU_SESSION, auth.token()), "finish-workspace");
    }



    public static void setSessionVisible(int sessionId, boolean visible) {
        SessionAuth auth = sessionAuth(sessionId);
        if (auth == null) {
            return;
        }
        DesktopDebug.trace("client send visibility session={} visible={}", sessionId, visible);
        send(new DesktopSessionVisibilityPayload(CONNECTION.connectionNonce(), sessionId, auth.token(), visible), "visibility");
    }

    public static void openLinkedSources(int originSessionId) {
        SessionAuth auth = sessionAuth(DesktopPackets.linkSession(originSessionId));
        if (auth == null) {
            return;
        }
        DesktopDebug.trace("client send linked sources origin={}", originSessionId);
        send(new DesktopOpenLinkedSourcesPayload(CONNECTION.connectionNonce(), originSessionId, auth.token()), "open-linked-sources");
    }

    public static void linkSessions(int firstSessionId, int secondSessionId) {
        SessionAuth first = sessionAuth(DesktopPackets.linkSession(firstSessionId));
        SessionAuth second = sessionAuth(DesktopPackets.linkSession(secondSessionId));
        if (first == null || second == null) {
            return;
        }
        send(new DesktopLinkPayload(CONNECTION.connectionNonce(), firstSessionId, first.token(), secondSessionId, second.token(), DesktopLinkPayload.ACTION_LINK), "link");
    }

    public static void detachSession(int sessionId) {
        SessionAuth auth = sessionAuth(DesktopPackets.linkSession(sessionId));
        if (auth == null) {
            return;
        }
        send(new DesktopLinkPayload(CONNECTION.connectionNonce(), sessionId, auth.token(), sessionId, auth.token(), DesktopLinkPayload.ACTION_DETACH), "detach");
    }

    private static boolean queueMutation(String label, Set<Integer> sessionIds, MutationPacketFactory factory) {
        if (!isGameplayActive()) {
            return false;
        }
        if (mutationQueueBlocked) {
            DesktopDebug.warn("client mutation safely dropped label={} reason=queue-blocked", label);
            return true;
        }
        if (MUTATION_QUEUE.size() >= MAX_QUEUED_MUTATIONS) {
            DesktopDebug.warn(
                "client mutation safely dropped label={} queued={} reason=queue-capacity",
                label,
                MUTATION_QUEUE.size()
            );
            return true;
        }
        MUTATION_QUEUE.addLast(new QueuedMutation(label, Set.copyOf(sessionIds), factory));
        dispatchNextMutation();
        return true;
    }

    private static void dispatchNextMutation() {
        if (inFlightMutation != null || mutationQueueBlocked || !isGameplayActive()) {
            return;
        }
        while (!MUTATION_QUEUE.isEmpty()) {
            QueuedMutation queued = MUTATION_QUEUE.removeFirst();
            long mutationId = nextMutationId;
            if (mutationId <= 0L) {
                blockMutationQueue("mutation-id-exhausted", false);
                return;
            }

            CustomPacketPayload payload;
            try {
                payload = queued.factory().create(mutationId);
            } catch (RuntimeException exception) {
                DesktopDebug.warn(
                    "client mutation intent dropped label={} reason={}",
                    queued.label(),
                    exception.toString()
                );
                continue;
            }
            if (payload == null) {
                DesktopDebug.trace("client mutation intent dropped label={} reason=session-invalidated", queued.label());
                continue;
            }

            InFlightMutation inFlight = new InFlightMutation(mutationId, queued.label(), System.nanoTime());
            inFlightMutation = inFlight;
            if (!send(payload, queued.label())) {
                inFlightMutation = null;
                blockMutationQueue("packet-send-failed", false);
                return;
            }
            nextMutationId = mutationId == Long.MAX_VALUE ? Long.MIN_VALUE : mutationId + 1L;
            DesktopDebug.trace(
                "client mutation sent id={} label={} remaining={}",
                mutationId,
                queued.label(),
                MUTATION_QUEUE.size()
            );
            return;
        }
    }

    private static void acceptMutationAck(DesktopMutationAckPayload payload) {
        if (!CONNECTION.authorizes(payload.connectionNonce(), DesktopPackets.CAP_MULTI_MENU_GESTURES, false)
            || payload.playerSessionToken() != playerSessionToken) {
            DesktopDebug.trace("client mutation ack ignored id={} reason=connection-auth", payload.mutationId());
            return;
        }
        InFlightMutation inFlight = inFlightMutation;
        if (inFlight == null) {
            DesktopDebug.trace("client mutation ack ignored id={} reason=no-in-flight", payload.mutationId());
            return;
        }
        if (payload.mutationId() < inFlight.mutationId()) {
            DesktopDebug.trace(
                "client mutation ack ignored id={} expected={} reason=stale",
                payload.mutationId(),
                inFlight.mutationId()
            );
            return;
        }
        if (payload.mutationId() != inFlight.mutationId() || !payload.sequenceAccepted()) {
            DesktopDebug.warn(
                "client mutation queue blocked ack={} expected={} accepted={} reason=sequence",
                payload.mutationId(),
                inFlight.mutationId(),
                payload.sequenceAccepted()
            );
            inFlightMutation = null;
            blockMutationQueue("server-sequence-rejected", false);
            return;
        }

        DesktopDebug.trace(
            "client mutation acknowledged id={} label={} queued={} timedOut={}",
            payload.mutationId(),
            inFlight.label(),
            MUTATION_QUEUE.size(),
            inFlight.timedOut()
        );
        inFlightMutation = null;
        mutationQueueBlocked = false;
        dispatchNextMutation();
    }

    private static void tickMutationQueue() {
        InFlightMutation inFlight = inFlightMutation;
        if (inFlight == null || inFlight.timedOut()
            || System.nanoTime() - inFlight.sentAtNanos() < MUTATION_TIMEOUT_NANOS) {
            return;
        }
        inFlight.markTimedOut();
        discardPendingMutations("ack-timeout");
        mutationQueueBlocked = true;
        DesktopDebug.warn(
            "client mutation queue paused id={} label={} reason=ack-timeout",
            inFlight.mutationId(),
            inFlight.label()
        );
    }

    public static void discardQueuedPlayerMenuMutations() {
        discardQueuedMutationsForSession(DesktopPackets.PLAYER_MENU_SESSION, "player-menu-rebuilt");
    }

    private static void discardQueuedMutationsForSession(int sessionId, String reason) {
        int before = MUTATION_QUEUE.size();
        MUTATION_QUEUE.removeIf(queued -> queued.sessionIds().contains(sessionId));
        int removed = before - MUTATION_QUEUE.size();
        if (removed > 0) {
            slotMutationDiscardEpoch++;
            DesktopDebug.trace(
                "client mutation intents discarded session={} count={} reason={}",
                sessionId,
                removed,
                reason
            );
        }
    }

    private static void discardPendingMutations(String reason) {
        slotMutationDiscardEpoch++;
        if (!MUTATION_QUEUE.isEmpty()) {
            DesktopDebug.trace("client mutation intents discarded count={} reason={}", MUTATION_QUEUE.size(), reason);
            MUTATION_QUEUE.clear();
        }
    }

    private static void blockMutationQueue(String reason, boolean retainInFlight) {
        discardPendingMutations(reason);
        if (!retainInFlight) {
            inFlightMutation = null;
        }
        mutationQueueBlocked = true;
        DesktopDebug.warn("client mutation queue blocked reason={}", reason);
    }

    private static void resetMutationQueue(String reason) {
        boolean hadState = inFlightMutation != null
            || !MUTATION_QUEUE.isEmpty()
            || mutationQueueBlocked
            || nextMutationId != 1L;
        discardPendingMutations(reason);
        inFlightMutation = null;
        mutationQueueBlocked = false;
        nextMutationId = 1L;
        if (hadState) {
            DesktopDebug.trace("client mutation queue reset reason={}", reason);
        }
    }

    private static boolean send(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload, String label) {
        try {
            ClientPlayNetworking.send(payload);
            return true;
        } catch (IllegalStateException | IllegalArgumentException exception) {
            DesktopDebug.warn("client desktop packet failed label={} type={} reason={}", label, payload.type().id(), exception.toString());
            return false;
        }
    }

    public static boolean isDesktopVisible(Minecraft client) {
        return client.screen instanceof InventoryDesktopScreen;
    }

    public static @Nullable AbstractContainerMenu hostedMenu(int sessionId) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || sessionId <= 0 || !client.isSameThread() || !canUseServerSessions()) return null;
        if (sessionAuth(sessionId) == null) return null;
        // 1.21.1 captures a state id in SessionAuth. The menu remains owned by the desktop.
        var session = InventoryDesktopScreen.sessionForNetworking(client, sessionId);
        return session == null ? null : session.menu();
    }

    private static @Nullable SessionAuth sessionAuth(int sessionId) {
        if (!isGameplayActive()) {
            return null;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return null;
        }
        if (sessionId == DesktopPackets.PLAYER_MENU_SESSION) {
            return playerSessionToken == 0L
                ? null
                : new SessionAuth(playerSessionToken, minecraft.player.inventoryMenu.getStateId());
        }
        DesktopContainerSession session = InventoryDesktopScreen.sessionForNetworking(minecraft, sessionId);
        Long token = SESSION_TOKENS.get(sessionId);
        if (session == null || token == null || token == 0L || token != session.sessionToken()) {
            return null;
        }
        return new SessionAuth(token, session.menu().getStateId());
    }

    private static @Nullable List<DesktopSlotReference> authenticatedSlotReferences(List<SlotTarget> targets, int minimum, int maximum) {
        if (targets == null || targets.size() < minimum || targets.size() > maximum) {
            return null;
        }
        LinkedHashSet<SlotTarget> uniqueTargets = new LinkedHashSet<>();
        List<DesktopSlotReference> references = new ArrayList<>(targets.size());
        for (SlotTarget target : targets) {
            if (target == null || !uniqueTargets.add(target)) {
                return null;
            }
            SessionAuth auth = sessionAuth(target.sessionId());
            if (auth == null) {
                return null;
            }
            references.add(new DesktopSlotReference(target.sessionId(), auth.token(), auth.stateId(), target.slotIndex()));
        }
        return List.copyOf(references);
    }

    private static @Nullable List<SlotTarget> validatedSlotTargets(List<SlotTarget> targets, int minimum, int maximum) {
        if (targets == null || targets.size() < minimum || targets.size() > maximum) {
            return null;
        }
        LinkedHashSet<SlotTarget> uniqueTargets = new LinkedHashSet<>();
        for (SlotTarget target : targets) {
            if (target == null || !uniqueTargets.add(target) || sessionAuth(target.sessionId()) == null) {
                return null;
            }
        }
        return List.copyOf(uniqueTargets);
    }

    private static @Nullable List<DesktopSessionReference> authenticatedSessionReferences(List<Integer> sessionIds) {
        List<DesktopSessionReference> references = new ArrayList<>(sessionIds.size());
        for (Integer sessionId : sessionIds) {
            SessionAuth auth = sessionId == null ? null : sessionAuth(sessionId);
            if (auth == null) {
                return null;
            }
            references.add(new DesktopSessionReference(sessionId, auth.token(), auth.stateId()));
        }
        return List.copyOf(references);
    }

    private static Set<Integer> sessionIds(List<SlotTarget> targets) {
        LinkedHashSet<Integer> sessionIds = new LinkedHashSet<>();
        for (SlotTarget target : targets) {
            sessionIds.add(target.sessionId());
        }
        return Set.copyOf(sessionIds);
    }

    private static @Nullable ItemStack currentClientCarried() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player == null ? null : minecraft.player.inventoryMenu.getCarried().copy();
    }

    private static boolean validInboundSession(long connectionNonce, int sessionId, long token) {
        if (!CONNECTION.authorizes(connectionNonce, 0L, false)) {
            return false;
        }
        if (sessionId == DesktopPackets.PLAYER_MENU_SESSION) {
            return token != 0L && token == playerSessionToken;
        }
        return token != 0L && token == SESSION_TOKENS.getOrDefault(sessionId, 0L);
    }

    private static boolean canSendType(CustomPacketPayload.Type<?> type) {
        try {
            return ClientPlayNetworking.canSend(type);
        } catch (IllegalStateException | IllegalArgumentException ignored) {
            return false;
        }
    }

    private static long nextToken() {
        long token;
        do {
            token = SECURE_RANDOM.nextLong();
        } while (token == 0L);
        return token;
    }

    private static void clearRecipeHover() {
        recipeHoverSession = -1;
        recipeHoverIndex = null;
        recipeHoverHeartbeat = 0;
        RECIPE_HOVER_STATES.clear();
    }

    private static void resetConnection() {
        MENUS.invalidate();
        requestedMenus = null;
        automaticNativeReady=false;nativeReadyRetry=0;
        clearRecipeHover();
        SESSION_SNAPSHOTS.clear();
        resetMutationQueue("connection-reset");
        CONNECTION.reset();
        SaltsInventoryRuntime.setServerDesktopCapabilities(0L);
        SESSION_TOKENS.clear();
        PENDING_MENU_OPEN_DATA.clear();
        helloSent = false;
        incompatibilityShown = false;
        requestedUiEnabled = false;
        playerSessionToken = 0L;
        modeSequence = -1L;
        modeResendTicks = 0;
    }

    private static void rejectIncompatible(Minecraft minecraft, String reason) {
        if (incompatibilityShown) {
            return;
        }
        incompatibilityShown = true;
        blockMutationQueue("protocol-incompatible", false);
        CONNECTION.markIncompatible();
        SaltsInventoryRuntime.setServerDesktopCapabilities(0L);
        SaltsInventoryRuntime.setServerDesktopAvailable(false);
        Component message = Component.literal(reason);
        if (minecraft.player != null) {
            minecraft.player.connection.getConnection().disconnect(message);
        }
        DesktopDebug.warn("client desktop protocol rejected reason={}", reason);
    }

    private static List<String> forcedMenuIds(List<String> configured) {
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String raw : configured) {
            if (raw == null || raw.isBlank() || normalized.size() >= DesktopProtocol.MAX_FORCED_MENU_IDS) {
                continue;
            }
            String value = raw.trim();
            if (value.length() > DesktopProtocol.MAX_IDENTIFIER_LENGTH) {
                continue;
            }
            try {
                ResourceLocation.parse(value);
                normalized.add(value);
            } catch (RuntimeException ignored) {
                // Invalid local entries remain local configuration errors and are not sent.
            }
        }
        ArrayList<String> result = new ArrayList<>(normalized);
        result.sort(String::compareTo);
        return java.util.List.copyOf(result);
    }

    private static boolean isCamelOrLlamaSpecial(int specialKind) {
        return specialKind == DesktopPackets.SPECIAL_CAMEL || specialKind == DesktopPackets.SPECIAL_LLAMA;
    }

    private static void mountDiag(String message, Object... args) {
        DesktopDebug.detail("SIU_MOUNT_DIAG " + message, args);
    }

    public record SlotTarget(int sessionId, int slotIndex) {
        public SlotTarget {
            if (sessionId < DesktopPackets.PLAYER_MENU_SESSION
                || slotIndex < 0
                || slotIndex >= DesktopProtocol.MAX_OPEN_SESSION_ITEMS) {
                throw new IllegalArgumentException("Invalid desktop slot target");
            }
        }
    }

    private record SessionAuth(long token, int stateId) {
    }

    @FunctionalInterface
    private interface MutationPacketFactory {
        @Nullable CustomPacketPayload create(long mutationId);
    }

    private record QueuedMutation(String label, Set<Integer> sessionIds, MutationPacketFactory factory) {
    }

    private static final class InFlightMutation {
        private final long mutationId;
        private final String label;
        private final long sentAtNanos;
        private boolean timedOut;

        private InFlightMutation(long mutationId, String label, long sentAtNanos) {
            this.mutationId = mutationId;
            this.label = label;
            this.sentAtNanos = sentAtNanos;
        }

        private long mutationId() {
            return this.mutationId;
        }

        private String label() {
            return this.label;
        }

        private long sentAtNanos() {
            return this.sentAtNanos;
        }

        private boolean timedOut() {
            return this.timedOut;
        }

        private void markTimedOut() {
            this.timedOut = true;
        }
    }

    /** Immutable opening identity; item values and state IDs are deliberately allowed to change. */
    private record SessionSnapshotIdentity(AbstractContainerMenu menu, int sessionId, long sessionToken,
        int menuTypeId, int specialKind, int entityId, int columns, String sourceKey, Component title,
        DesktopProtocol.Display display, boolean recipeTransferSupported, int dataCount, byte[] openingData, List<SnapshotSlot> slots) {
        static SessionSnapshotIdentity capture(AbstractContainerMenu menu, DesktopOpenSessionPayload payload, byte[] openingData) {
            List<SnapshotSlot> slots = new ArrayList<>();
            for (int i = 0; i < DesktopMenuBindings.size(menu); i++) {
                slots.add(SnapshotSlot.capture(menu, DesktopMenuBindings.slot(menu, i)));
            }
            return new SessionSnapshotIdentity(menu, payload.sessionId(), payload.sessionToken(), payload.menuTypeId(),
                payload.specialKind(), payload.entityId(), payload.columns(), payload.sourceKey(), payload.title().copy(),
                payload.display(), payload.recipeTransferSupported(), payload.data().length, openingData.clone(), List.copyOf(slots));
        }

        boolean matches(AbstractContainerMenu currentMenu, DesktopOpenSessionPayload payload, byte[] currentOpeningData,
            int replacesSessionId) {
            if (menu != currentMenu || sessionId != payload.sessionId() || sessionToken != payload.sessionToken()
                || menuTypeId != payload.menuTypeId() || specialKind != payload.specialKind() || entityId != payload.entityId()
                || columns != payload.columns() || !sourceKey.equals(payload.sourceKey()) || !title.equals(payload.title())
                || display != payload.display() || recipeTransferSupported != payload.recipeTransferSupported()
                || dataCount != payload.data().length
                || replacesSessionId > DesktopPackets.PLAYER_MENU_SESSION
                || !java.util.Arrays.equals(openingData, currentOpeningData)
                || slots.size() != payload.items().size() || slots.size() != DesktopMenuBindings.size(menu)) {
                return false;
            }
            for (int i = 0; i < slots.size(); i++) {
                if (!slots.get(i).matches(menu, DesktopMenuBindings.slot(menu, i))) return false;
            }
            return true;
        }

        void apply(DesktopOpenSessionPayload payload) {
            var items = payload.items();
            menu.initializeContents(payload.stateId(), items, payload.carried());
            com.salts_inventory_update.internal.desktop.DesktopResultSnapshots.full(menu, items);
            int[] data = payload.data();
            for (int i = 0; i < data.length; i++) {
                try { menu.setData(i, data[i]); }
                catch (IndexOutOfBoundsException ignored) { break; }
            }
        }
    }

    private record SnapshotSlot(@Nullable Slot slot, @Nullable Object owner, int physicalIndex, int menuIndex, int x, int y) {
        static SnapshotSlot capture(AbstractContainerMenu menu, @Nullable Slot slot) {
            return slot == null ? new SnapshotSlot(null, null, -1, -1, 0, 0)
                : new SnapshotSlot(slot, DesktopMenuBindings.physicalOwner(menu, slot),
                    DesktopMenuBindings.physicalIndex(menu, slot), slot.index, slot.x, slot.y);
        }

        boolean matches(AbstractContainerMenu menu, @Nullable Slot current) {
            return slot == current && (current == null || (owner == DesktopMenuBindings.physicalOwner(menu, current)
                && physicalIndex == DesktopMenuBindings.physicalIndex(menu, current) && menuIndex == current.index
                && x == current.x && y == current.y));
        }
    }

    private record MenuOpenData(long sessionToken, int menuTypeId, int replacesSessionId, byte[] data, int[] companionOwnerIds) {
        private MenuOpenData {
            data = data.clone();
            companionOwnerIds = companionOwnerIds.clone();
        }
    }
}
