package com.salts_inventory_update.server;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;

import static com.salts_inventory_update.internal.desktop.DesktopOutputSlots.slotCapacity;
import static com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.physicalSlotIndexInMenu;
import static com.salts_inventory_update.server.SlotMutationPlan.matchesPhysicalSlot;
import static com.salts_inventory_update.server.SlotMutationPlan.rememberPhysicalSlot;

import com.salts_inventory_update.internal.desktop.DesktopContainerOpener;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.security.SecureRandom;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.ToIntBiFunction;

import io.netty.buffer.Unpooled;

import com.salts_inventory_update.platform.fabric.api.event.lifecycle.v1.ServerTickEvents;
import com.salts_inventory_update.platform.fabric.api.networking.v1.ServerPlayConnectionEvents;
import com.salts_inventory_update.platform.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.BlastFurnaceMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.LoomMenu;
import com.salts_inventory_update.api.desktop.DesktopMerchantAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import net.minecraft.resources.ResourceLocation;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopTransferDecision;
import com.salts_inventory_update.api.server.desktop.DesktopTransferRequest;
import com.salts_inventory_update.api.server.desktop.DesktopTransferHandler;
import com.salts_inventory_update.debug.DesktopDebug;
import com.salts_inventory_update.inventory.InventoryExpansion;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks;
import com.salts_inventory_update.internal.desktop.MouseHand;
import com.salts_inventory_update.internal.desktop.ItemSelections;
import com.salts_inventory_update.internal.desktop.ItemVariants;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.internal.desktop.PhysicalSlotKey;
import com.salts_inventory_update.internal.desktop.RecipeSourcePool;
import com.salts_inventory_update.internal.desktop.DesktopSortSlots;
import com.salts_inventory_update.internal.desktop.DesktopResultSlots;
import com.salts_inventory_update.internal.desktop.ContextualCookingAvailability;
import com.salts_inventory_update.internal.desktop.DesktopOutputSlots;
import com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory;
import com.salts_inventory_update.internal.desktop.DesktopSessionSynchronizer;
import com.salts_inventory_update.internal.desktop.DesktopSynchronizerOverride;
import com.salts_inventory_update.network.DesktopMenuOpenDataPayload;
import com.salts_inventory_update.internal.desktop.ItemInspections;
import com.salts_inventory_update.network.DesktopPackets;
import com.salts_inventory_update.network.DesktopPackets.DesktopButtonPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopBundleSelectPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopCarriedPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopClickPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopCloseSessionPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopFinishWorkspacePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopCustomPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopDataPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopMerchantOffersPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopOpenLinkedSourcesPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopOpenSessionPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopGhostRecipePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopJeiTransferPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopPlaceRecipePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopDragSlotsPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopPickupAllPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopQuickMovePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopQuickMoveAllPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSortWindowsPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSortInventoryPayload;
import com.salts_inventory_update.internal.desktop.InventorySortPlan;
import com.salts_inventory_update.internal.desktop.SmartInventoryOrder;
import com.salts_inventory_update.internal.desktop.DesktopFavorites;
import com.salts_inventory_update.network.DesktopPackets.DesktopSessionReference;
import com.salts_inventory_update.network.DesktopPackets.DesktopSlotReference;
import com.salts_inventory_update.network.DesktopPackets.DesktopHelloPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopHelloAckPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopReadyPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopModePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopMutationAckPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopPlayerSessionPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopLinkPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopRenamePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSessionClosedPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSessionVisibilityPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopSlotPayload;
import com.salts_inventory_update.network.DesktopPackets.InventorySlotPurchasePayload;
import com.salts_inventory_update.protocol.DesktopProtocol;
import com.salts_inventory_update.protocol.BoundedLinkGraph;
import com.salts_inventory_update.api.server.desktop.DesktopLinkedStorage;
import com.salts_inventory_update.server.RecipeTransfer.Requirement;
import com.salts_inventory_update.server.RecipeTransfer.Simulation;
import com.salts_inventory_update.protocol.TokenBucket;
import net.minecraft.world.item.crafting.Recipe;

public final class DesktopContainerSessions {
    private static final ResourceLocation INSPECTION_CHANNEL = DesktopPackets.id(ItemInspections.CHANNEL);
    private static final ResourceLocation VARIANT_CHANNEL = DesktopPackets.id(ItemVariants.CHANNEL);
    private static List<Slot> contextualCraftingGrid(RecipeBookMenu<?, ?> menu) {
        if (!(menu instanceof CraftingMenu || menu instanceof InventoryMenu)) return List.of();
        return List.copyOf(menu.slots.subList(1, 1 + menu.getGridWidth() * menu.getGridHeight()));
    }

    private static boolean contextualUsable(ItemStack stack) { return !stack.isDamaged() && !stack.isEnchanted() && !stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME); }

    private static boolean contextualFuel(ItemStack stack) {
        return !stack.isEmpty() && net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.isFuel(stack);
    }

    private static final int MAX_SESSIONS = DesktopProtocol.MAX_DESKTOP_SESSIONS;
    private static final long SUPPORTED_CAPABILITIES = DesktopProtocol.KNOWN_CAPABILITIES
        | DesktopPackets.CAP_MULTI_MENU_GESTURES | DesktopPackets.CAP_SORT_WINDOWS;
    private static final int MAX_RETAINED_SOURCES = DesktopProtocol.MAX_DORMANT_SOURCES;

    private static final int CRAFTER_INPUT_SLOT_COUNT = 9;
    private static final int CRAFTER_SLOT_STATE_ENABLED_FLAG = 16;
    private static final int MERCHANT_RESULT_SLOT = 2;
    private static final int BEACON_EFFECT_ID_MASK = 0xFFFF;
    private static final int BEACON_SECONDARY_EFFECT_SHIFT = 16;
    private static final int MAX_PICKUP_ALL_LOGICAL_SLOTS = 65_536;
    private static final int PICKUP_ALL_SLOTS_PER_RATE_TOKEN = 1_024;
    private static final int MAX_QUICK_MOVE_TRANSACTION_WORK = 1_000_000;
    private static final Map<ServerPlayer, PlayerSessions> PLAYERS = new IdentityHashMap<>();
    private static final Map<ServerPlayer, String> PENDING_USE_TARGETS = new IdentityHashMap<>();
    private static final Set<ServerPlayer> PROTOCOL_REJECTED = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String PLAYER_LINK_NODE = "player";
    private static final String CHARACTER_LINK_NODE = "character";
    private static final Set<String> PLAYER_LINK_NODES = Set.of(PLAYER_LINK_NODE, CHARACTER_LINK_NODE);
    private static final ThreadLocal<SessionTransition> ACTIVE_TRANSITION = new ThreadLocal<>();
    private static final ThreadLocal<NetworkSession> ACTIVE_NETWORK_SESSION = new ThreadLocal<>();
    private static final ThreadLocal<HoverCleanupAuthorization> HOVER_CLEANUP_AUTHORIZATION = new ThreadLocal<>();

    private static final ThreadLocal<Boolean> AUTOMATIC_NATIVE_REOPEN=new ThreadLocal<>();
    private DesktopContainerSessions() {
    }

    // Fabric may already be executing the receiver as a queued server task. Scheduling it
    // again lets a later vanilla interaction (such as right-clicking to close a group)
    // overtake a pending link or inventory change and invalidate its session.
    private static <T extends CustomPacketPayload> void receiveOnServer(
        CustomPacketPayload.Type<T> type, ServerPlayNetworking.PlayPayloadHandler<T> handler
    ) {
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> {
            var server = context.server();
            if (server.isSameThread()) handler.receive(payload, context);
            else server.execute(() -> handler.receive(payload, context));
        });
    }

    public static void initialize() {
        receiveOnServer(com.salts_inventory_update.network.AutomaticNativeReady.TYPE, (payload, context) -> {
            var sessions=PLAYERS.get(context.player());
            if(sessions!=null&&sessions.negotiated&&sessions.connectionNonce==payload.nonce()&&!payload.acknowledged()
                &&sessions.hasCapability(DesktopProtocol.CAP_CUSTOM_WINDOWS)
                &&ServerPlayNetworking.canSend(context.player(),com.salts_inventory_update.network.AutomaticNativeReady.TYPE)){
                sessions.automaticNativeReady=true;send(context.player(),new com.salts_inventory_update.network.AutomaticNativeReady(payload.nonce(),true));
            }
        });
        receiveOnServer(com.salts_inventory_update.network.NativeTemplateCapabilities.TYPE, (payload, context) -> {
            var sessions=PLAYERS.get(context.player());if(sessions==null||!sessions.automaticNativeReady||sessions.connectionNonce!=payload.nonce())return;
            var ids=new HashSet<String>();for(String value:payload.menuIds()){
                var id=ResourceLocation.tryParse(value);if(id!=null&&BuiltInRegistries.MENU.containsKey(id))ids.add(id.toString());
            }sessions.nativeTemplateMenuIds=Set.copyOf(ids);
        });
        receiveOnServer(com.salts_inventory_update.network.AutomaticNativeFallback.TYPE, (payload, context) -> {
            var player=context.player();var sessions=PLAYERS.get(player);
            if(sessions==null||!sessions.automaticNativeReady||sessions.connectionNonce!=payload.nonce())return;
            var session=sessions.sessions.get(payload.sessionId());
            if(session==null||session.sessionToken!=payload.token()||session.specialKind!=DesktopPackets.SPECIAL_AUTOMATIC_NATIVE
                || session.nativeProvider == null || !session.stillValid(player)) return;
            var provider=session.nativeProvider;var writer=session.nativeWriter;sessions.declinedNativeTypes.add(session.menu.getType());
            sessions.closeAll(player,true);var cursor=player.inventoryMenu.getCarried();player.inventoryMenu.setCarried(ItemStack.EMPTY);
            if(!cursor.isEmpty())player.getInventory().placeItemBackInInventory(cursor);player.inventoryMenu.broadcastChanges();syncCarried(player,sessions);
            AUTOMATIC_NATIVE_REOPEN.set(true);try{com.salts_inventory_update.internal.desktop.AutomaticContainerSupport.openNormally(player,provider,writer);}finally{AUTOMATIC_NATIVE_REOPEN.remove();}
        });

        DesktopDebug.log("server desktop session networking initialized");
        receiveOnServer(DesktopHelloPayload.TYPE, (payload, context) ->
            hello(context.player(), payload)
        );
        receiveOnServer(DesktopReadyPayload.TYPE, (payload, context) ->
            rejectLegacyReady(context.player())
        );
        receiveOnServer(DesktopPackets.DesktopMouseHandPayload.TYPE, (payload, context) ->
            mouseHand(context.player(), payload)
        );
        receiveOnServer(DesktopModePayload.TYPE, (payload, context) ->
            setMode(context.player(), payload)
        );
        receiveOnServer(DesktopClickPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "click",
                () -> interruptRecipeHover(context.player(), payload, () -> click(context.player(), payload))
            )
        );
        receiveOnServer(DesktopDragSlotsPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "drag-slots",
                proportionalBatchCost(payload.slots().size(), 8),
                () -> interruptRecipeHover(context.player(), payload, () -> dragSlots(context.player(), payload))
            )
        );
        receiveOnServer(DesktopPickupAllPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "pickup-all",
                proportionalBatchCost(payload.sources().size(), 2),
                () -> interruptRecipeHover(context.player(), payload, () -> pickupAll(context.player(), payload))
            )
        );
        receiveOnServer(DesktopPackets.DesktopFavoritePayload.TYPE, (payload, context) ->
            handleMutation(context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "favorite",
                () -> interruptRecipeHover(context.player(), payload, () -> toggleFavorite(context.player(), payload))));
        receiveOnServer(DesktopSortInventoryPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "sort-inventory", 2.0D,
                () -> interruptRecipeHover(context.player(), payload, () -> sortInventory(context.player(), payload))
            )
        );
        receiveOnServer(DesktopSortWindowsPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "sort-windows",
                proportionalBatchCost(payload.destinations().size(), 8),
                () -> interruptRecipeHover(context.player(), payload, () -> sortWindows(context.player(), payload))
            )
        );
        receiveOnServer(DesktopQuickMoveAllPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "quick-move-all",
                proportionalBatchCost(payload.sources().size(), 8),
                () -> interruptRecipeHover(context.player(), payload, () -> quickMoveAll(context.player(), payload))
            )
        );
        receiveOnServer(DesktopBundleSelectPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "bundle-select",
                () -> interruptRecipeHover(context.player(), payload, () -> selectBundleItem(context.player(), payload))
            )
        );
        receiveOnServer(DesktopQuickMovePayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "quick-move",
                () -> interruptRecipeHover(context.player(), payload, () -> quickMove(context.player(), payload))
            )
        );
        receiveOnServer(DesktopButtonPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "button",
                () -> interruptRecipeHover(context.player(), payload, () -> button(context.player(), payload))
            )
        );
        receiveOnServer(DesktopPlaceRecipePayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "recipe-place",
                () -> interruptRecipeHover(context.player(), payload, () -> placeRecipe(context.player(), payload))
            )
        );
        receiveOnServer(DesktopPackets.DesktopCraftToWindowPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "craft-to-window",
                () -> craftToWindow(context.player(), payload)
            )
        );
        receiveOnServer(DesktopPackets.DesktopCraftStackToWindowPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.request().connectionNonce(), payload.request().playerSessionToken(), payload.request().mutationId(), "craft-stack-to-window",
                () -> craftToWindow(context.player(), payload.request(), true)
            )
        );
        receiveOnServer(DesktopJeiTransferPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "jei-transfer",
                () -> interruptRecipeHover(context.player(), payload, () -> transferJeiRecipe(context.player(), payload))
            )
        );
        receiveOnServer(DesktopPackets.DesktopCookingRecipePayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "cooking-recipe",
                () -> prepareCookingRecipe(context.player(), payload)
            )
        );
        receiveOnServer(DesktopPackets.DesktopRecipeHoverPayload.TYPE, (payload, context) ->
            handleRecipeHoverMutation(context.player(), payload)
        );
        receiveOnServer(DesktopRenamePayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "rename",
                () -> interruptRecipeHover(context.player(), payload, () -> rename(context.player(), payload))
            )
        );
        receiveOnServer(DesktopCloseSessionPayload.TYPE, (payload, context) ->
            closeSession(context.player(), payload)
        );
        receiveOnServer(DesktopFinishWorkspacePayload.TYPE, (payload, context) ->
            finishWorkspace(context.player(), payload)
        );

        receiveOnServer(DesktopSessionVisibilityPayload.TYPE, (payload, context) ->
            setSessionVisibility(context.player(), payload)
        );
        receiveOnServer(DesktopOpenLinkedSourcesPayload.TYPE, (payload, context) ->
            openLinkedSources(context.player(), payload)
        );
        receiveOnServer(DesktopLinkPayload.TYPE, (payload, context) ->
            updateLink(context.player(), payload)
        );
        receiveOnServer(DesktopCustomPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "custom",
                () -> interruptRecipeHover(context.player(), payload, () -> customPayload(context.player(), payload))
            )
        );
        receiveOnServer(DesktopCarriedPayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "carried",
                () -> interruptRecipeHover(context.player(), payload, () -> carried(context.player(), payload))
            )
        );
        receiveOnServer(InventorySlotPurchasePayload.TYPE, (payload, context) ->
            handleMutation(
                context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "inventory-slot-purchase",
                () -> interruptRecipeHover(context.player(), payload, () -> purchaseInventorySlot(context.player(), payload))
            )
        );
        ServerTickEvents.END_SERVER_TICK.register(DesktopContainerSessions::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> disconnect(handler.player));
    }

    public static boolean shouldCapture(ServerPlayer player) {
        if(Boolean.TRUE.equals(AUTOMATIC_NATIVE_REOPEN.get()))return false;
        PlayerSessions sessions = PLAYERS.get(player);
        return sessions != null && sessions.isActive() && sessions.hasCapability(DesktopProtocol.CAP_CUSTOM_WINDOWS);
    }

    public static boolean isGameplayActive(ServerPlayer player) {
        PlayerSessions sessions = PLAYERS.get(player);
        return sessions != null
            && sessions.isGameplayActive()
            && sessions.hasCapability(DesktopProtocol.CAP_INVENTORY_TOPOLOGY | DesktopPackets.CAP_MULTI_MENU_GESTURES);
    }

    public static boolean isTopologyNegotiated(ServerPlayer player) {
        PlayerSessions sessions = PLAYERS.get(player);
        return sessions != null && sessions.negotiated && sessions.hasCapability(DesktopProtocol.CAP_INVENTORY_TOPOLOGY);
    }

    public static void transferPlayerState(ServerPlayer target, ServerPlayer source) {
        if (target == source) {
            return;
        }
        PlayerSessions previous = PLAYERS.get(source);
        PENDING_USE_TARGETS.remove(source);
        if (previous == null) {
            return;
        }
        try {
            previous.closeAll(source, false);
        } finally {
            PLAYERS.remove(source);
        }
        PlayerSessions replacement = new PlayerSessions();
        replacement.negotiated = previous.negotiated;
        replacement.uiEnabled = previous.uiEnabled;
        replacement.gameplayEnabled = previous.gameplayEnabled;
        replacement.capabilities = previous.capabilities;
        replacement.connectionNonce = previous.connectionNonce;
        replacement.playerSessionToken = nextToken();
        // The rotated player token is a new mutation epoch; the client resets to id 1 with it.
        replacement.lastMutationId = 0L;
        replacement.lastModeSequence = previous.lastModeSequence;
        replacement.forcedMenuIds = previous.forcedMenuIds;
        replacement.supportedMenuIds = previous.supportedMenuIds;
        replacement.automaticNativeReady=previous.automaticNativeReady;
        replacement.nativeTemplateMenuIds=previous.nativeTemplateMenuIds;
        // Respawn rotates every token and live menu. Only the player's peer groups and
        // weak physical identities survive, subject to the usual checks on every reopen.
        previous.links.snapshot().forEach((member, peers) -> {
            if (!member.startsWith("session:")) for (String peer : peers) {
                if (!peer.startsWith("session:")) replacement.links.link(member, peer);
            }
        });
        replacement.sourceIdentities.putAll(previous.sourceIdentities);
        PLAYERS.put(target, replacement);
        send(target, new DesktopPlayerSessionPayload(replacement.connectionNonce, replacement.playerSessionToken));
    }

    public static void preparePlayerStateTransfer(ServerPlayer source) {
        PlayerSessions sessions = PLAYERS.get(source);
        if (sessions != null) {
            sessions.closeAll(source, false);
        }
    }

    public static void beforePlayerReplacement(ServerPlayer source) {
        preparePlayerStateTransfer(source);
    }

    public static void afterPlayerReplacement(ServerPlayer target, ServerPlayer source) {
        transferPlayerState(target, source);
    }

    /** Only a validated game-mode block interaction may lend its source identity
     * to a menu opener. Packet cancellation and thread handoff happen outside. */
    public static net.minecraft.world.InteractionResult withUseTarget(ServerPlayer player, BlockHitResult hit,
            net.minecraft.world.item.Item item, java.util.function.Supplier<net.minecraft.world.InteractionResult> action) {
        String target = shouldCapture(player) && hit.getType() == HitResult.Type.BLOCK
            ? sourceKeyForBlock(player, hit.getBlockPos()) : null;
        PlayerSessions sessions = PLAYERS.get(player);
        if (target == null || sessions == null || !sessions.links.contains(target)) {
            return withPendingUseTarget(player, target, action);
        }
        var level = player.serverLevel();
        var pos = hit.getBlockPos();
        var previous = level.getBlockState(pos);
        SourceIdentity known = sessions.linkedIdentity(player, target);
        SourceKey source = SourceKey.parse(target);
        boolean sameSource = known != null && source != null && prevalidateSourcePositions(player, level, source)
            && known.matches(level, source);
        var result = withPendingUseTarget(player, target, action);
        // Never authorize a block merely because something was placed at an old coordinate.
        if (sameSource && result.consumesAction() && level == player.level() && level.isLoaded(pos)
            && level.getBlockState(pos).getBlock() instanceof DesktopLinkedStorage storage
            && !level.getBlockState(pos).is(previous.getBlock()) && storage.desktopUpgradeFrom(previous, item)
            && target.equals(sourceKeyForBlock(player, pos))) {
            SourceIdentity upgraded = captureBlockSourceIdentity(player, target, known.menuId());
            if (upgraded != null) {
                sessions.rememberSourceIdentity(target, upgraded);
                sessions.saveLinks(player);
            }
        }
        return result;
    }

    /** Vanilla has validated the target and reach at dispatch. Anonymous menu providers
     * (including villager trades) inherit the entity only during the actual right click. */
    public static void dispatchEntityInteraction(ServerPlayer player, ServerboundInteractPacket packet,
            ServerboundInteractPacket.Handler handler) {
        var entity = shouldCapture(player) ? packet.getTarget(player.serverLevel()) : null;
        if (entity == null) {
            packet.dispatch(handler);
            return;
        }
        packet.dispatch(new ServerboundInteractPacket.Handler() {
            @Override public void onInteraction(net.minecraft.world.InteractionHand hand) {
                withPendingUseTarget(player, sourceKeyForEntity(player, entity), () -> {
                    handler.onInteraction(hand);
                    return null;
                });
            }
            @Override public void onInteraction(net.minecraft.world.InteractionHand hand, Vec3 hit) {
                withPendingUseTarget(player, sourceKeyForEntity(player, entity), () -> {
                    handler.onInteraction(hand, hit);
                    return null;
                });
            }
            @Override public void onAttack() { handler.onAttack(); }
        });
    }

    private static <T> T withPendingUseTarget(ServerPlayer player, @Nullable String target, java.util.function.Supplier<T> action) {
        var identity = player;
        String previous = PENDING_USE_TARGETS.get(identity);
        if (target == null) PENDING_USE_TARGETS.remove(identity);
        else PENDING_USE_TARGETS.put(identity, target);
        try { return action.get(); }
        finally {
            if (previous == null) PENDING_USE_TARGETS.remove(identity);
            else PENDING_USE_TARGETS.put(identity, previous);
        }
    }

    public static boolean hasOpenSessionForContainer(Player player, Container container) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }

        PlayerSessions sessions = PLAYERS.get(serverPlayer);
        if (sessions == null || !sessions.isActive() || !sessions.hasCapability(DesktopProtocol.CAP_CUSTOM_WINDOWS)) {
            return false;
        }

        for (Session session : sessions.sessions.values()) {
            if (!session.visibleToClient) continue;
            Container sessionContainer = containerForMenu(session.menu);
            if (sessionContainer != null && containsContainer(sessionContainer, container)) {
                DesktopDebug.trace(
                    "server chest opener owned by desktop player={} session={} title={}",
                    serverPlayer.getName().getString(),
                    session.sessionId,
                    session.title.getString()
                );
                return true;
            }
        }

        return false;
    }

    /**
     * Internal compatibility hook for container opener counters that identify an owner from the
     * player's active menu. Salt menus are detached, so optional integrations can use the mod's
     * own ownership predicate against every live desktop menu without exposing session state.
     */
    public static boolean hasOpenSessionMatching(Player player, Predicate<AbstractContainerMenu> menuPredicate) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }

        PlayerSessions sessions = PLAYERS.get(serverPlayer);
        if (sessions == null || !sessions.isActive() || !sessions.hasCapability(DesktopProtocol.CAP_CUSTOM_WINDOWS)) {
            return false;
        }

        for (Session session : sessions.sessions.values()) {
            if (session.visibleToClient && menuPredicate.test(session.menu)) {
                return true;
            }
        }

        return false;
    }

    public static @Nullable OptionalInt openMenuSession(ServerPlayer player, MenuProvider provider) {
        return openMenuSession(player, provider, null, true, true, null);
    }

    public static @Nullable OptionalInt openMenuSession(
        ServerPlayer player,
        MenuProvider provider,
        Consumer<RegistryFriendlyByteBuf> openingDataWriter
    ) {
        return openMenuSession(player, provider, null, true, true, openingDataWriter);
    }

    /** Native openMenu extras use the publisher wire format, not an explicit API payload. */
    public static @Nullable OptionalInt captureNativeMenuSession(ServerPlayer player, MenuProvider provider, @Nullable Consumer<RegistryFriendlyByteBuf> nativeWriter) {
        return openMenuSession(player, provider, null, true, true, nativeWriter, true);
    }

    private static @Nullable OptionalInt openMenuSession(ServerPlayer player, MenuProvider provider, @Nullable String forcedSourceKey, boolean toggleExisting, boolean visibleToClient, @Nullable Consumer<RegistryFriendlyByteBuf> openingDataWriter) {
        return openMenuSession(player, provider, forcedSourceKey, toggleExisting, visibleToClient, openingDataWriter, false);
    }

    private static @Nullable OptionalInt openMenuSession(ServerPlayer player, MenuProvider provider, @Nullable String forcedSourceKey, boolean toggleExisting, boolean visibleToClient, @Nullable Consumer<RegistryFriendlyByteBuf> openingDataWriter, boolean nativeInvocation) {
        if (MouseHand.usingItem(player)) return OptionalInt.empty();
        PlayerSessions owner = PLAYERS.get(player);
        LinkedOpen request = owner == null ? null : owner.linkedOpen;
        if (request == null) return captureMenu(player, provider, forcedSourceKey, toggleExisting, visibleToClient, openingDataWriter, nativeInvocation);
        // A publisher can call openMenu itself. Never fall through to a full-screen vanilla
        // replacement or toggle an already-open peer during a linked request.
        if (owner.sessionForSourceKey(request.key()) != null || owner.sessions.size() >= MAX_SESSIONS
            || !expectedSourceStillLive(player, owner, request.key(), request.identity())) return OptionalInt.empty();
        var result = captureMenu(player, provider, request.key(), false, true, openingDataWriter, nativeInvocation);
        return result == null ? OptionalInt.empty() : result;
    }

    private static @Nullable OptionalInt captureMenu(ServerPlayer player, MenuProvider provider, @Nullable String forcedSourceKey,
            boolean toggleExisting, boolean visibleToClient, @Nullable Consumer<RegistryFriendlyByteBuf> openingDataWriter, boolean nativeInvocation) {
        if (provider == null) {
            DesktopDebug.warn("server capture skipped player={} reason=null-provider", player.getName().getString());
            return OptionalInt.empty();
        }

        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions != null && sessions.closingAll) return OptionalInt.empty();
        if (sessions == null || !sessions.isActive() || !sessions.hasCapability(DesktopProtocol.CAP_CUSTOM_WINDOWS)) {
            return null;
        }
        SessionTransition transition = ACTIVE_TRANSITION.get();
        if (transition != null && transition.player != player) {
            transition = null;
        }
        if (transition != null) {
            forcedSourceKey = transition.oldSession.sourceKey;
            toggleExisting = false;

            visibleToClient = transition.oldSession.visibleToClient;
        }

        if (DesktopMenuBindings.isExcludedProvider(provider)) return null;
        String sourceKey = forcedSourceKey == null ? sourceKeyForProvider(player, provider) : forcedSourceKey;
        var launcher = sourceKey == null ? DesktopServerApi.findPlayerMenu(provider) : null;
        if (launcher != null) {
            sourceKey = "player-menu:" + launcher;
            // Automatic item binding replaces the wire key with the physical slot so
            // both endpoints can lock it. Retain the launcher separately on the server.
            for (Session current : sessions.sessions.values()) {
                if (launcher.equals(current.launcher)) {
                    if (sessions.focusExisting(player, current)) return OptionalInt.empty();
                    break;
                }
            }
        }

        if (toggleExisting && sessions.closeBySourceKey(player, sourceKey, true)) {
            DesktopDebug.log("server toggle close player={} source={} title={}", player.getName().getString(), sourceKey, provider.getDisplayName().getString());
            return OptionalInt.empty();
        }

        AbstractContainerMenu menu = provider.createMenu(nextSessionId(player), player.getInventory(), player);
        if (menu == null) {
            DesktopDebug.warn("server capture skipped player={} title={} reason=null-menu", player.getName().getString(), provider.getDisplayName().getString());
            return OptionalInt.empty();
        }

        if (sessions.linkedOpen != null && !sessions.linkedOpen.allowTierChange()
                && !sessions.linkedOpen.identity().menuId().equals(BuiltInRegistries.MENU.getKey(menu.getType()))) {
            SessionCleanup.discardUnopened(player, menu, false);
            return OptionalInt.empty();
        }
        if (!isDesktopSupportedMenu(player, sessions, menu)) {
            ResourceLocation menuKey = BuiltInRegistries.MENU.getKey(menu.getType());
            DesktopDebug.log(
                "server capture skipped player={} title={} menu={} menuType={} source={} reason=unsupported-menu-vanilla-fallback",
                player.getName().getString(),
                provider.getDisplayName().getString(),
                menuKey,
                menu.getType(),
                sourceKey
            );
            com.salts_inventory_update.internal.desktop.AutomaticContainerSources.release(menu);
            menu.removed(player);
            return null;
        }

        boolean nativeWireFormat = nativeInvocation || openingDataWriter == null;
        if(automaticNative(player,sessions,menu)){
            String inferred=com.salts_inventory_update.internal.desktop.AutomaticContainerSources.bind(player,menu,provider);
            if(inferred!=null)sourceKey=inferred;
            if(openingDataWriter==null)openingDataWriter=com.salts_inventory_update.internal.desktop.AutomaticContainerSupport.openingWriter(provider,player,menu.getType());
        }
        Consumer<RegistryFriendlyByteBuf> nativeOpeningDataWriter=openingDataWriter;
        byte[] openingData;
        try {
            DesktopServerApi.OpeningDataWriter<AbstractContainerMenu> apiWriter = DesktopServerApi.findOpeningDataWriter(menu.getType());
            Consumer<RegistryFriendlyByteBuf> registeredWriter=apiWriter==null?null:buffer->apiWriter.write(player,menu,buffer);
            Consumer<RegistryFriendlyByteBuf> captureWriter=automaticNative(player,sessions,menu)
                ?com.salts_inventory_update.internal.desktop.AutomaticContainerSupport.captureOpeningWriter(provider,menu,openingDataWriter,registeredWriter,nativeWireFormat)
                :com.salts_inventory_update.internal.desktop.AutomaticContainerSupport.registeredOpeningWriter(openingDataWriter,registeredWriter,nativeWireFormat);
            openingData = encodeOpeningData(player,captureWriter,automaticNative(player,sessions,menu));
        } catch (RuntimeException exception) {
            DesktopDebug.warn(
                "server capture skipped player={} title={} reason=invalid-opening-data detail={}",
                player.getName().getString(),
                provider.getDisplayName().getString(),
                exception.toString()
            );
            com.salts_inventory_update.internal.desktop.AutomaticContainerSources.release(menu);
            menu.removed(player);
            return null;
        }
        if ((DesktopMenuBindings.requiresOpeningData(menu) || DesktopServerApi.findOpeningDataWriter(menu.getType()) != null)) {
            if (openingData.length == 0 || !ServerPlayNetworking.canSend(player, DesktopMenuOpenDataPayload.TYPE)) {
                DesktopDebug.log(
                    "server capture skipped player={} title={} menu={} reason=opening-data-transport-unavailable",
                    player.getName().getString(),
                    provider.getDisplayName().getString(),
                    BuiltInRegistries.MENU.getKey(menu.getType())
                );
                com.salts_inventory_update.internal.desktop.AutomaticContainerSources.release(menu);
            menu.removed(player);
                return null;
            }
        }
        String itemSource = com.salts_inventory_update.internal.desktop.AutomaticContainerSources.bindOpeningItem(player, menu);
        if (itemSource != null) sourceKey = itemSource;
        if (sourceKey == null) {
            String target = PENDING_USE_TARGETS.get(player);
            String logical = DesktopMenuBindings.sourceKey(player, menu, openingData);
            // A block click establishes a physical route even for menus with their own
            // locator. A declared main half wins over a side hit. Entity integrations
            // can provide distinct keys for cargo zones on the same vehicle.
            sourceKey = logical == null ? target : logical;
            if (target != null && isBlockBackedSourceKey(target) && !isBlockBackedSourceKey(sourceKey))
                sourceKey = target;
            if (sourceKey == null && menu instanceof com.salts_inventory_update.api.desktop.DesktopNativeBlockSource declared) {
                var position = declared.desktopSourcePosition();
                if (position != null && player.serverLevel().isLoaded(position)
                    && player.serverLevel().getBlockEntity(position) != null) sourceKey = sourceKeyForBlock(player, position);
            }
        }
        if (sourceKey == null) {
            ResourceLocation menuId = BuiltInRegistries.MENU.getKey(menu.getType());
            String owner = menuId == null ? null : DesktopServerApi.menuIdentity(menuId, menu);
            if (owner != null && !owner.isBlank()) sourceKey = "player-menu:" + menuId + "/" + owner;
            // Command providers are often freshly allocated. Only the very same live
            // backing inventory proves that two anonymous chest views are duplicates.
            Session existing = sourceKey == null ? sessions.sameInventory(menu) : sessions.sessionForSourceKey(sourceKey);
            if (existing != null && sessions.focusExisting(player, existing)) {
                SessionCleanup.discardUnopened(player, menu, false);
                return OptionalInt.empty();
            }
        }
        if (toggleExisting && sessions.closeBySourceKey(player, sourceKey, true)) {
            SessionCleanup.discardUnopened(player, menu, false);
            DesktopDebug.log("server toggle close player={} source={} title={}", player.getName().getString(), sourceKey, provider.getDisplayName().getString());
            return OptionalInt.empty();
        }

        // Capturing ServerPlayer.openMenu bypasses its vanilla close packet and cursor return.
        // Close the displaced native menu before publishing this session. A desktop callback
        // can temporarily bind its own menu here and must keep ownership of it.
        var displaced = player.containerMenu;
        if (nativeInvocation && transition == null && displaced != player.inventoryMenu && displaced != menu) {
            Session owner = sessions.sessions.get(displaced.containerId);
            if (owner == null || owner.menu != displaced) player.closeContainer();
        }

        DesktopSortSlots.bindServerChest(menu, provider);
        Session session = new Session(
            menu.containerId,
            menu,
            provider.getDisplayName(),
            automaticNative(player,sessions,menu)?DesktopPackets.SPECIAL_AUTOMATIC_NATIVE:DesktopPackets.SPECIAL_GENERIC,
            -1,
            0,
            DesktopPackets.menuTypeId(menu.getType()),
            sourceKey == null ? "" : sourceKey,
            openingData,
            transition == null ? -1 : transition.oldSession.sessionId
        );
        session.launcher = transition == null ? launcher : transition.oldSession.launcher;

        if(session.specialKind==DesktopPackets.SPECIAL_AUTOMATIC_NATIVE){
            com.salts_inventory_update.internal.desktop.AutomaticContainerSupport.inferStorage(menu,player.getInventory());
            session.nativeProvider=provider;session.nativeWriter=nativeOpeningDataWriter;
            session.nativeLoaderEvents=com.salts_inventory_update.internal.desktop.AutomaticContainerSupport.notifyNativeOpened(player,menu);
        }
        session.visibleToClient = visibleToClient;
        if (!visibleToClient && menu instanceof DesktopContainerOpener opener) {
            opener.salts_inventory_update$setOpenerVisible(player, false);
        }
        if (transition == null) {
            sessions.add(player, session);
        } else if (!sessions.replace(player, transition.oldSession, session)) {
            return OptionalInt.empty();
        }
        // Some native menus intentionally ignore vanilla synchronization. Without an
        // adapter, return ownership to the original opener before sending any snapshot.
        if(session.specialKind==DesktopPackets.SPECIAL_AUTOMATIC_NATIVE&&!session.initialSnapshotSent) {
            sessions.close(player,session.sessionId,false);
            DesktopDebug.log("native menu kept its own synchronization; using original screen type={}",menu.getType());
            return null;
        }
        // Native openers can initialize the successor via containerMenu after openMenu returns.
        // Expose only a live replacement until withSessionTransition restores the previous menu.
        if (transition != null && sessions.owns(session)) player.containerMenu = menu;
        DesktopDebug.log(
            "server capture menu player={} session={} container={} type={} title={} source={} visible={}",
            player.getName().getString(),
            session.sessionId,
            menu.containerId,
            session.menuTypeId,
            provider.getDisplayName().getString(),
            session.sourceKey,
            session.visibleToClient
        );
        return OptionalInt.of(session.sessionId);
    }

    private static java.util.Optional<com.salts_inventory_update.api.server.desktop.DesktopCompanionLease> acquireCompanion(
        ServerPlayer player, PlayerSessions sessions, Session owner,
        com.salts_inventory_update.api.server.desktop.DesktopCompanionSpec spec
    ) {
        requireCompanionThread(player);
        java.util.Objects.requireNonNull(spec, "spec");
        if (PLAYERS.get(player) != sessions || sessions.sessions.get(owner.sessionId) != owner
            || sessions.closingAll || sessions.sessionWorld != player.level() || owner.companion != null || !owner.initialSnapshotSent || !sessions.isActive() || !owner.stillValid(player)
            || !companionAuthorized(player, spec)) return java.util.Optional.empty();
        Companion entry = sessions.companions.get(spec.identity());
        if (entry != null && (!validCompanion(player, sessions, entry.session) || !entry.session.stillValid(player))) {
            if (sessions.sessions.get(entry.session.sessionId) == entry.session) {
                sessions.close(player, entry.session.sessionId, true);
            }
            // Closing a companion can re-enter the desktop or release its requesting owner.
            if (PLAYERS.get(player) != sessions || sessions.sessions.get(owner.sessionId) != owner
                || sessions.companions.containsKey(spec.identity()) || sessions.sessionWorld != player.level()
                || !owner.stillValid(player) || !companionAuthorized(player, spec)) return java.util.Optional.empty();
            entry = null;
        }
        if (entry != null) {
            CompanionOwnership existing = entry.owners.get(owner.sessionId);
            if (existing != null) return java.util.Optional.of(existing);
            CompanionOwnership ownership = new CompanionOwnership(player, sessions, entry, owner, spec);
            entry.owners.put(owner.sessionId, ownership);
            sendCompanionOwners(player, sessions, entry.session, true);
            return java.util.Optional.of(ownership);
        }
        // A companion must never evict a parent at the session cap.
        if (sessions.sessions.size() >= MAX_SESSIONS) return java.util.Optional.empty();
        AbstractContainerMenu menu = spec.provider().createMenu(nextSessionId(player), player.getInventory(), player);
        if (menu == null) return java.util.Optional.empty();
        Session session = null;
        try {
            if (isDesktopSupportedMenu(player, sessions, menu) && menu.stillValid(player)
                && companionAuthorized(player, spec)) {
                DesktopServerApi.OpeningDataWriter<AbstractContainerMenu> writer = DesktopServerApi.findOpeningDataWriter(menu.getType());
                byte[] data = encodeOpeningData(player, writer == null ? null : buffer -> writer.write(player, menu, buffer));
                if (DesktopMenuBindings.requiresOpeningData(menu) && data.length == 0) {
                    throw new IllegalArgumentException("Companion menu requires registered opening data");
                }
                session = new Session(menu.containerId, menu, spec.provider().getDisplayName(),
                    DesktopPackets.SPECIAL_GENERIC, -1, 0, DesktopPackets.menuTypeId(menu.getType()),
                    "companion:" + java.util.UUID.randomUUID(), data, -1);
            }
        } catch (RuntimeException | Error failure) {
            try {
                SessionCleanup.discardUnopened(player, menu, false);
            } catch (RuntimeException | Error cleanup) {
                if (failure != cleanup) failure.addSuppressed(cleanup);
            }
            throw failure;
        }
        if (session == null) {
            SessionCleanup.discardUnopened(player, menu, false);
            return java.util.Optional.empty();
        }
        entry = new Companion(spec.identity(), session, player.level());
        session.companion = entry;
        CompanionOwnership ownership = new CompanionOwnership(player, sessions, entry, owner, spec);
        entry.owners.put(owner.sessionId, ownership);
        sessions.initialize(player, session);
        if (sessions.sessions.get(session.sessionId) != session) return java.util.Optional.empty();
        return java.util.Optional.of(ownership);
    }

    private static void requireCompanionThread(ServerPlayer player) {
        if (player.level().getServer() == null || !player.level().getServer().isSameThread()) {
            throw new IllegalStateException("Use companion ownership on the server main thread");
        }
    }

    private static boolean companionAuthorized(ServerPlayer player,
        com.salts_inventory_update.api.server.desktop.DesktopCompanionSpec spec) {
        try { return spec.authorization().test(player); }
        catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                "companion", "authorization", "Companion authorization failed; releasing ownership", failure);
            return false;
        }
    }

    /** Recipe source discovery must recheck companion guards before the next lifecycle tick. */
    private static boolean companionTransferAuthorized(ServerPlayer player, PlayerSessions sessions, Session session) {
        Companion entry = session.companion;
        if (entry == null) return true;
        if (entry.world != player.level() || sessions.sessions.get(session.sessionId) != session) return false;
        for (CompanionOwnership ownership : List.copyOf(entry.owners.values())) {
            if (!ownership.released && ownership.owner.stillValid(player)
                && companionAuthorized(player, ownership.spec)
                && !ownership.released && sessions.sessions.get(ownership.owner.sessionId) == ownership.owner
                && sessions.sessions.get(session.sessionId) == session) return true;
        }
        return false;
    }

    private static boolean validCompanion(ServerPlayer player, PlayerSessions sessions, Session session) {
        Companion entry = session.companion;
        if (entry == null) return true;
        if (entry.world != player.level()) {
            sessions.close(player, session.sessionId, true);
            return false;
        }
        for (CompanionOwnership ownership : List.copyOf(entry.owners.values())) {
            if (sessions.sessions.get(ownership.owner.sessionId) != ownership.owner
                || !ownership.owner.stillValid(player) || !companionAuthorized(player, ownership.spec)) {
                ownership.close();
            }
        }
        return sessions.sessions.get(session.sessionId) == session && !entry.owners.isEmpty();
    }

    private static void sendCompanionOwners(ServerPlayer player, PlayerSessions sessions, Session session, boolean metadataOnly) {
        if (session.companion == null) return;
        send(player, new DesktopMenuOpenDataPayload(sessions.connectionNonce, session.sessionId,
            session.sessionToken, session.menuTypeId, -1, session.openingData,
            session.companion.owners.keySet().stream().mapToInt(Integer::intValue).toArray(), metadataOnly));
    }

    private static final class Companion {
        private final com.salts_inventory_update.api.desktop.DesktopInventoryIdentity identity;
        private final Session session;
        private final net.minecraft.world.level.Level world;
        private final LinkedHashMap<Integer, CompanionOwnership> owners = new LinkedHashMap<>();
        private Companion(com.salts_inventory_update.api.desktop.DesktopInventoryIdentity identity, Session session, net.minecraft.world.level.Level world) {
            this.identity = identity;
            this.session = session;
            this.world = world;
        }
    }

    private static final class CompanionOwnership implements com.salts_inventory_update.api.server.desktop.DesktopCompanionLease {
        private final ServerPlayer player;
        private final PlayerSessions sessions;
        private final Companion companion;
        private final Session owner;
        private final com.salts_inventory_update.api.server.desktop.DesktopCompanionSpec spec;
        private boolean released;
        private CompanionOwnership(ServerPlayer player, PlayerSessions sessions, Companion companion, Session owner,
            com.salts_inventory_update.api.server.desktop.DesktopCompanionSpec spec) {
            this.player = player; this.sessions = sessions; this.companion = companion; this.owner = owner; this.spec = spec;
        }
        @Override public int sessionId() { requireCompanionThread(player); return companion.session.sessionId; }
        @Override public boolean isOpen() {
            requireCompanionThread(player);
            return !released && PLAYERS.get(player) == sessions
                && sessions.sessions.get(owner.sessionId) == owner
                && sessions.sessions.get(companion.session.sessionId) == companion.session;
        }
        @Override public void close() {
            requireCompanionThread(player);
            if (released) return;
            released = true;
            if (!companion.owners.remove(owner.sessionId, this)) return;
            if (companion.owners.isEmpty()) sessions.close(player, companion.session.sessionId, true);
            else if (sessions.sessions.get(companion.session.sessionId) == companion.session) {
                sendCompanionOwners(player, sessions, companion.session, true);
            }
        }
    }

    private static byte[] encodeOpeningData(ServerPlayer player, Consumer<RegistryFriendlyByteBuf> writer) {
        return encodeOpeningData(player,writer,false);
    }
    private static byte[] encodeOpeningData(
        ServerPlayer player,
        @Nullable Consumer<RegistryFriendlyByteBuf> openingDataWriter, boolean allowEmpty
    ) {
        if (openingDataWriter == null) {
            return new byte[0];
        }
        RegistryFriendlyByteBuf buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(), player.registryAccess());
        try {
            NativePacketContext.run(player,()->openingDataWriter.accept(buffer));
            int length = buffer.readableBytes();
            if (length < (allowEmpty ? 0 : 1) || length > DesktopProtocol.MAX_CUSTOM_DATA_BYTES) {
                throw new IllegalArgumentException("Opening data length out of bounds: " + length);
            }
            byte[] result = new byte[length];
            buffer.getBytes(buffer.readerIndex(), result);
            return result;
        } finally {
            buffer.release();
        }
    }

    /** Runs a supported third-party navigation action against its detached Salt menu. */
    public static void withSessionTransition(ServerPlayer player, int sessionId, Runnable action) {
        PlayerSessions sessions = PLAYERS.get(player);
        Session oldSession = sessions == null ? null : sessions.sessions.get(sessionId);
        if (oldSession == null || !oldSession.stillValid(player) || ACTIVE_TRANSITION.get() != null) {
            return;
        }

        AbstractContainerMenu previousMenu = player.containerMenu;
        ACTIVE_TRANSITION.set(new SessionTransition(player, oldSession));
        player.containerMenu = oldSession.menu;
        try {
            withNetworkSession(player, oldSession, action);
        } finally {
            player.containerMenu = previousMenu;
            ACTIVE_TRANSITION.remove();
        }
    }

    public static java.util.Optional<AbstractContainerMenu> activeNetworkMenu(ServerPlayer player) {
        NetworkSession active = ACTIVE_NETWORK_SESSION.get();
        return active != null && active.player == player ? java.util.Optional.of(active.session.menu) : java.util.Optional.empty();
    }

    public static int activeNetworkSessionId(ServerPlayer player) {
        NetworkSession active = ACTIVE_NETWORK_SESSION.get();
        return active != null && active.player == player ? active.session.sessionId : -1;
    }

    public static boolean hasActiveSessionTransition(ServerPlayer player) {
        SessionTransition transition = ACTIVE_TRANSITION.get();
        return transition != null && transition.player == player;
    }

    public static String blockSourceKey(ServerPlayer player, BlockPos pos) {
        return sourceKeyForBlock(player, pos);
    }

    public static boolean sendSessionPayload(ServerPlayer player, int sessionId, ResourceLocation channel, byte[] data) {
        PlayerSessions sessions = PLAYERS.get(player);
        Session session = sessions == null ? null : sessions.sessions.get(sessionId);
        if (session == null || data == null || data.length > DesktopProtocol.MAX_CUSTOM_DATA_BYTES) {
            return false;
        }
        send(player, new DesktopCustomPayload(
            sessions.connectionNonce,
            0L,
            sessions.playerSessionToken,
            session.sessionId,
            session.sessionToken,
            session.menu.getStateId(),
            channel,
            data
        ));
        return true;
    }

    private static void withNetworkSession(ServerPlayer player, Session session, Runnable action) {
        NetworkSession previous = ACTIVE_NETWORK_SESSION.get();
        ACTIVE_NETWORK_SESSION.set(new NetworkSession(player, session));
        try {
            action.run();
        } finally {
            if (previous == null) {
                ACTIVE_NETWORK_SESSION.remove();
            } else {
                ACTIVE_NETWORK_SESSION.set(previous);
            }
        }
    }

    // Native menus may broadcast inside clicked(), before the shared cursor is committed.
    private static final ThreadLocal<AbstractContainerMenu> CURSOR_MUTATION_MENU = new ThreadLocal<>();
    static void withCursorMutation(AbstractContainerMenu menu, Runnable action) {
        AbstractContainerMenu previous = CURSOR_MUTATION_MENU.get();
        CURSOR_MUTATION_MENU.set(menu);
        try { action.run(); }
        finally {
            if (previous == null) CURSOR_MUTATION_MENU.remove();
            else CURSOR_MUTATION_MENU.set(previous);
        }
    }

    private static void withMenuNetworkSession(
        ServerPlayer player,
        PlayerSessions sessions,
        AbstractContainerMenu menu,
        Runnable action
    ) {
        for (Session session : sessions.sessions.values()) {
            if (session.menu == menu) {
                withNetworkSession(player, session, action);
                return;
            }
        }
        action.run();
    }

    public static void openHorseSession(ServerPlayer player, AbstractHorse horse, Container container) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions != null && sessions.closingAll) return;
        if (sessions == null || !sessions.isActive() || !sessions.hasCapability(DesktopProtocol.CAP_CUSTOM_WINDOWS)) {
            return;
        }
        String sourceKey = sourceKeyForEntity(player, horse);
        int columns = horse.getInventoryColumns();
        int specialKind = horseSpecialKind(horse);
        if (isCamelOrLlama(horse)) {
            mountDiag(
                "server_openHorse_start player={} entityId={} entityType={} entityClass={} special={} source={} columns={} containerClass={} containerSize={} sessions={} ready={}",
                player.getName().getString(),
                horse.getId(),
                BuiltInRegistries.ENTITY_TYPE.getKey(horse.getType()),
                horse.getClass().getName(),
                specialKind,
                sourceKey,
                columns,
                container.getClass().getName(),
                container.getContainerSize(),
                sessions.sessions.size(),
                sessions.isActive()
            );
        }
        if (sessions.closeBySourceKey(player, sourceKey, true)) {
            DesktopDebug.log("server toggle close horse player={} source={}", player.getName().getString(), sourceKey);
            if (isCamelOrLlama(horse)) {
                mountDiag("server_openHorse_toggled_closed player={} entityId={} source={}", player.getName().getString(), horse.getId(), sourceKey);
            }
            return;
        }

        int sessionId = nextSessionId(player);
        HorseInventoryMenu menu = new HorseInventoryMenu(sessionId, player.getInventory(), container, horse, columns);
        if (isCamelOrLlama(horse)) {
            mountDiag(
                "server_openHorse_menu_created player={} session={} entityId={} special={} menuClass={} menuSlots={} stillValid={}",
                player.getName().getString(),
                sessionId,
                horse.getId(),
                specialKind,
                menu.getClass().getName(),
                menu.slots.size(),
                menu.stillValid(player)
            );
        }
        sessions.add(player, new Session(
            sessionId,
            menu,
            horse.getDisplayName(),
            specialKind,
            horse.getId(),
            columns,
            -1,
            sourceKey
        ));
        DesktopDebug.log("server capture horse player={} session={} entity={} kind={} columns={}", player.getName().getString(), sessionId, horse.getId(), specialKind, columns);
        if (isCamelOrLlama(horse)) {
            mountDiag("server_openHorse_session_added player={} session={} entityId={} special={} source={}", player.getName().getString(), sessionId, horse.getId(), specialKind, sourceKey);
        }
    }

    private static int horseSpecialKind(AbstractHorse horse) {
        if (horse instanceof Camel) {
            return DesktopPackets.SPECIAL_CAMEL;
        }
        if (horse instanceof Llama) {
            return DesktopPackets.SPECIAL_LLAMA;
        }
        return DesktopPackets.SPECIAL_HORSE;
    }

    private static boolean isCamelOrLlama(AbstractHorse horse) {
        return horse instanceof Camel || horse instanceof Llama;
    }

    private static boolean isCamelOrLlamaSpecial(int specialKind) {
        return specialKind == DesktopPackets.SPECIAL_CAMEL || specialKind == DesktopPackets.SPECIAL_LLAMA;
    }

    private static void mountDiag(String message, Object... args) {
        DesktopDebug.detail("SIU_MOUNT_DIAG " + message, args);
    }

    private static boolean automaticNative(ServerPlayer player,PlayerSessions sessions,AbstractContainerMenu menu) {
        var type=menu.getType();var id=type==null?null:BuiltInRegistries.MENU.getKey(type);
        return sessions!=null&&sessions.automaticNativeReady&&id!=null&&sessions.supportedMenuIds.contains(id.toString())
            &&!sessions.declinedNativeTypes.contains(type)&&com.salts_inventory_update.internal.desktop.AutomaticContainerSupport.candidate(player,menu,sessions.nativeTemplateMenuIds.contains(id.toString()));
    }
    private static boolean isDesktopSupportedMenu(ServerPlayer player, PlayerSessions sessions, AbstractContainerMenu menu) {
        MenuType<?> type = menu.getType();
        ResourceLocation key = BuiltInRegistries.MENU.getKey(type);
        var handler = DesktopServerApi.findWindowHandler(type);
        if (handler != null && handler.usesNativeOpening()) {
            // No generic fallback can reconstruct the opening bytes after a native decline.
            return automaticNative(player, sessions, menu);
        }
        if (key != null && sessions.forcedMenuIds.contains(key.toString())) {
            DesktopDebug.log("server capture force-enabled menu={}", key);
            return true;
        }

        // An explicit per-instance rejection also applies to vanilla-shaped
        // menus. Virtual selectors may intentionally use a vanilla chest type.
        if (handler != null && !DesktopServerApi.supportsWindow(player, menu)) {
            return false;
        }

        if (isKnownVanillaDesktopMenu(type)) {
            return true;
        }

        if (DesktopServerApi.supportsWindow(player, menu) && key != null && sessions.supportedMenuIds.contains(key.toString())) {
            return true;
        }

        return automaticNative(player,sessions,menu);
    }

    private static boolean isKnownVanillaDesktopMenu(MenuType<?> type) {
        return type == MenuType.GENERIC_9x1
            || type == MenuType.GENERIC_9x2
            || type == MenuType.GENERIC_9x3
            || type == MenuType.GENERIC_9x4
            || type == MenuType.GENERIC_9x5
            || type == MenuType.GENERIC_9x6
            || type == MenuType.GENERIC_3x3
            || type == MenuType.CRAFTER_3x3
            || type == MenuType.ANVIL
            || type == MenuType.BEACON
            || type == MenuType.BLAST_FURNACE
            || type == MenuType.BREWING_STAND
            || type == MenuType.CRAFTING
            || type == MenuType.ENCHANTMENT
            || type == MenuType.FURNACE
            || type == MenuType.GRINDSTONE
            || type == MenuType.HOPPER
            || type == MenuType.LOOM
            || type == MenuType.MERCHANT
            || type == MenuType.SHULKER_BOX
            || type == MenuType.SMITHING
            || type == MenuType.SMOKER
            || type == MenuType.CARTOGRAPHY_TABLE
            || type == MenuType.STONECUTTER;
    }

    public static boolean sendMerchantOffers(ServerPlayer player, int containerId, MerchantOffers offers, int villagerLevel, int villagerXp, boolean showProgress, boolean canRestock) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null
            || !sessions.isActive()
            || !sessions.hasCapability(DesktopProtocol.CAP_CUSTOM_WINDOWS)
            || !sessions.sessions.containsKey(containerId)) {
            return false;
        }

        if (sessions.sessions.get(containerId).menu instanceof DesktopMerchantAccess merchantMenu) {
            merchantMenu.desktopSetOffers(offers);
            merchantMenu.desktopSetLevel(villagerLevel);
            merchantMenu.desktopSetXp(villagerXp);
            merchantMenu.desktopSetProgress(showProgress);
            merchantMenu.desktopSetRestock(canRestock);
        }

        send(player, new DesktopMerchantOffersPayload(containerId, offers, villagerLevel, villagerXp, showProgress, canRestock));
        DesktopDebug.trace("server merchant offers player={} session={}", player.getName().getString(), containerId);
        return true;
    }

    private static void hello(ServerPlayer player, DesktopHelloPayload payload) {
        if (PROTOCOL_REJECTED.contains(player)) {
            return;
        }
        PlayerSessions sessions = sessions(player);
        if (sessions.negotiated) {
            PENDING_USE_TARGETS.remove(player);
            sessions.closeAll(player, false);
            sessions.uiEnabled = false;
            sessions.gameplayEnabled = false;
            sessions.negotiated = false;
            sessions.links.clear();
            PROTOCOL_REJECTED.add(player);
            player.connection.disconnect(Component.literal("Salt's Inventory Update received a repeated desktop handshake."));
            return;
        }
        PENDING_USE_TARGETS.remove(player);
        if (payload.protocolVersion() != DesktopProtocol.VERSION
            || payload.clientNonce() == 0L
            || (payload.capabilities() & ~SUPPORTED_CAPABILITIES) != 0L
            || (payload.capabilities() & DesktopPackets.CAP_MULTI_MENU_GESTURES) == 0L) {
            Component reason = Component.literal("Salt's Inventory Update versions do not match. Update the mod on both client and server.");
            DesktopDebug.warn(
                "server desktop handshake rejected player={} protocol={} expected={} capabilities={} required={}",
                player.getName().getString(), payload.protocolVersion(), DesktopProtocol.VERSION,
                payload.capabilities(), SUPPORTED_CAPABILITIES
            );
            PROTOCOL_REJECTED.add(player);
            player.connection.disconnect(reason);
            return;
        }

        sessions.connectionNonce = nextToken();
        sessions.playerSessionToken = nextToken();
        sessions.capabilities = payload.capabilities() & SUPPORTED_CAPABILITIES;
        sessions.forcedMenuIds = validateForcedMenuIds(payload.forcedMenuIds());
        sessions.supportedMenuIds = validateForcedMenuIds(payload.supportedMenuIds());
        sessions.negotiated = true;
        sessions.uiEnabled = payload.uiEnabled();
        sessions.gameplayEnabled = payload.uiEnabled();
        sessions.lastModeSequence = -1L;
        sessions.lastMutationId = 0L;
        sessions.closeAll(player, false);
        DesktopLinkData.load(player, sessions.links);
        send(player, new DesktopHelloAckPayload(
            DesktopProtocol.VERSION,
            payload.clientNonce(),
            sessions.connectionNonce,
            sessions.capabilities,
            sessions.uiEnabled,
            sessions.playerSessionToken
        ));
        InventoryExpansion.appendMissingMenuSlots(player.inventoryMenu, player);
        InventoryExpansion.syncToClient(player);
        DesktopDebug.log("server desktop handshake accepted player={} ui={} capabilities={}", player.getName().getString(), sessions.uiEnabled, sessions.capabilities);
    }

    private static void setMode(ServerPlayer player, DesktopModePayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null
            || !sessions.negotiated
            || payload.connectionNonce() != sessions.connectionNonce
            || payload.sequence() <= sessions.lastModeSequence
            || !sessions.modeRateLimit.tryConsume(1.0D, System.nanoTime())) {
            DesktopDebug.trace("server desktop mode dropped player={} sequence={} reason=unauthorized-or-stale", player.getName().getString(), payload.sequence());
            return;
        }
        sessions.lastModeSequence = payload.sequence();
        sessions.forcedMenuIds = validateForcedMenuIds(payload.forcedMenuIds());
        sessions.supportedMenuIds = validateForcedMenuIds(payload.supportedMenuIds());
        if (!payload.uiEnabled()) {
            PENDING_USE_TARGETS.remove(player);
            sessions.uiEnabled = false;
            sessions.closeAll(player, true);
            sessions.gameplayEnabled = false;
        } else {
            sessions.gameplayEnabled = true;
            sessions.uiEnabled = true;
        }
        DesktopDebug.log("server desktop mode player={} ui={} sequence={}", player.getName().getString(), sessions.uiEnabled, sessions.lastModeSequence);
    }

    private static void rejectLegacyReady(ServerPlayer player) {
        if (!PROTOCOL_REJECTED.add(player)) {
            return;
        }
        PENDING_USE_TARGETS.remove(player);
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions != null) {
            sessions.closeAll(player, false);
            sessions.uiEnabled = false;
            sessions.gameplayEnabled = false;
            sessions.negotiated = false;
            sessions.links.clear();
        }
        DesktopDebug.warn("server rejected legacy desktop-ready packet player={} expectedProtocol={}", player.getName().getString(), DesktopProtocol.VERSION);
        player.connection.disconnect(Component.literal("Salt's Inventory Update is incompatible. Update the mod on both client and server."));
    }

    private static void disconnect(ServerPlayer player) {
        PlayerSessions sessions = PLAYERS.get(player);
        PENDING_USE_TARGETS.remove(player);
        try {
            if (sessions != null) {
                DesktopDebug.log("server disconnect close player={} sessions={}", player.getName().getString(), sessions.sessions.size());
                sessions.closeAll(player, false);
            }
        } finally {
            PLAYERS.remove(player);
            PROTOCOL_REJECTED.remove(player);
        }
    }

    /** Revoke old state IDs now; publish after native end-of-tick equipment sync has materialized slots. */
    public static void playerMenuRebuilt(ServerPlayer player) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions != null && sessions.isActive()) {
            player.inventoryMenu.incrementStateId();
            sessions.playerMenuRebuilt = true;
        }
    }

    private static void mouseHand(ServerPlayer player, DesktopPackets.DesktopMouseHandPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || !sessions.authorizesMutationConnection(payload.connectionNonce(), payload.playerSessionToken())) return;
        boolean active = payload.active() && sessions.isActive() && mayMutateInventory(player)
            && player.containerMenu == player.inventoryMenu && !player.inventoryMenu.getCarried().isEmpty()
            && !DesktopItemSourceLocks.matchesLockedSource(player, player.inventoryMenu.getCarried());
        boolean refresh = payload.active() && (MouseHand.active(player) || !active);
        MouseHand.set(player, active);
        // A client-side item prediction can fail on the server (e.g. blocked placement).
        // In that case vanilla has no changed cursor to broadcast.
        if (refresh && sessions.isActive()) syncCarried(player, sessions);
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PlayerSessions sessions = PLAYERS.get(player);
            if (MouseHand.active(player) && (sessions == null || !sessions.isActive() || !mayMutateInventory(player)
                    || player.containerMenu != player.inventoryMenu || player.inventoryMenu.getCarried().isEmpty()
                    || sessions.sessionWorld != null && sessions.sessionWorld != player.level())) {
                MouseHand.set(player, false);
            }
            if (sessions != null && (sessions.isActive()
                || sessions.sessionWorld != null && sessions.sessionWorld != player.level())) {
                sessions.tick(player);
                if (!sessions.isActive()) {
                    sessions.playerClickSnapshots.expireIdle();
                } else if (sessions.playerClickSnapshots.needsCursorUpdate(
                        player.inventoryMenu, player.containerMenu, !sessions.sessions.isEmpty())) {
                    sendPublishedCarried(player, sessions);
                }
                if (sessions.playerMenuRebuilt && sessions.isActive()) {
                    sessions.playerMenuRebuilt = false;
                    InventoryExpansion.syncToClient(player);
                    player.inventoryMenu.broadcastFullState();
                    syncPlayerMenu(player);
                }
            }
        }
    }

    private static void handleMutation(
        ServerPlayer player,
        long connectionNonce,
        long playerSessionToken,
        long mutationId,
        String operation,
        Runnable mutation
    ) {
        handleMutation(player, connectionNonce, playerSessionToken, mutationId, operation, 0.0D, mutation);
    }

    private static void handleMutation(
        ServerPlayer player,
        long connectionNonce,
        long playerSessionToken,
        long mutationId,
        String operation,
        double preAuthorizationCost,
        Runnable mutation
    ) {
        handleMutation(player, connectionNonce, playerSessionToken, mutationId, operation, preAuthorizationCost, mutation, () -> { });
    }

    private static void handleMutation(
        ServerPlayer player, long connectionNonce, long playerSessionToken, long mutationId, String operation,
        double preAuthorizationCost, Runnable mutation, Runnable beforeAcknowledgement
    ) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null
            || !sessions.authorizesMutationConnection(connectionNonce, playerSessionToken)) {
            DesktopDebug.trace(
                "server mutation dropped player={} id={} operation={} reason=connection-or-player-auth",
                player.getName().getString(), mutationId, operation
            );
            return;
        }

        MutationSequence sequence = sessions.acceptMutation(mutationId);
        boolean sequenceAccepted = sequence != MutationSequence.REJECTED;
        boolean acknowledge = sequence == MutationSequence.NEXT
            || sessions.allowMutationReplay(player, operation);
        try {
            if (sequence == MutationSequence.NEXT) {
                if (preAuthorizationCost <= 0.0D
                    || sessions.allowOperation(player, operation + "-preauthorize", preAuthorizationCost)) {
                    mutation.run();
                    if ((operation.equals("craft-to-window") || operation.equals("craft-stack-to-window")) && sessions.recipeHover != null) {
                        RecipeHover hover = sessions.recipeHover;
                        restoreRecipeHoverIngredients(player, sessions, hover);
                        stageRecipeHover(player, sessions, hover);
                        sendRecipeHoverState(player, sessions, hover);
                        broadcastGesture(player, sessions);
                    }
                    if (operation.equals("cooking-recipe") && sessions.recipeHover != null) {
                        sendRecipeHoverState(player, sessions, sessions.recipeHover);
                        broadcastGesture(player, sessions);
                    }
                }
            } else if (sequence == MutationSequence.DUPLICATE) {
                DesktopDebug.trace(
                    "server mutation duplicate player={} id={} operation={}",
                    player.getName().getString(), mutationId, operation
                );
            } else {
                if (acknowledge) {
                    DesktopDebug.warn(
                        "server mutation sequence rejected player={} id={} expected={} operation={}",
                        player.getName().getString(), mutationId, sessions.nextMutationId(), operation
                    );
                    // Immediate-only optimistic controls may already have changed opaque client
                    // state. Keep the negative acknowledgement responsive, but use the stricter
                    // resync bucket for the comparatively expensive all-session snapshot.
                    if (sessions.allowResync(player, operation + "-sequence")) {
                        resyncGesture(player, sessions);
                    }
                } else {
                    DesktopDebug.trace(
                        "server mutation sequence rejected without reply player={} id={} expected={} operation={}",
                        player.getName().getString(), mutationId, sessions.nextMutationId(), operation
                    );
                }
            }
        } catch (RuntimeException exception) {
            DesktopDebug.warn(
                "server mutation failed player={} id={} operation={} reason={}",
                player.getName().getString(), mutationId, operation, exception.toString()
            );
            recoverGesture(player, sessions, operation + "-mutation", exception);
        } finally {
            try { beforeAcknowledgement.run(); }
            finally {
                if (acknowledge) finishMutation(player, sessions, mutationId, sequenceAccepted);
            }
        }
    }

    /** Authorizes the real incoming states before restoring borrowed ingredients. Native grid
     * callbacks can publish a new result immediately, so simply deferring broadcast is insufficient.
     * The resulting permission is limited to this one action and its exact post-cleanup states. */
    private static void interruptRecipeHover(ServerPlayer player, CustomPacketPayload payload, Runnable mutation) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || sessions.recipeHover == null) { mutation.run(); return; }
        if (!mayMutateInventory(player)) return;
        HoverMutationRequest request = hoverMutationRequest(payload);
        Map<Integer, HoverCleanupGrant> grants = new LinkedHashMap<>();
        for (DesktopSessionReference reference : request.references) {
            HoverCleanupGrant previous = grants.get(reference.sessionId());
            if (previous != null && !previous.reference.equals(reference)) return;
            SessionAuthorization authorization = authorizeMenu(player, sessions, request.nonce, reference.sessionId(), reference.sessionToken(),
                reference.stateId(), 0L, "hover-interruption-preauthorize");
            if (authorization == null) return;
            grants.put(reference.sessionId(), new HoverCleanupGrant(reference, authorization.menu(), -1));
        }
        if (!endRecipeHover(player, sessions)) return;
        grants.replaceAll((id, grant) -> new HoverCleanupGrant(grant.reference, grant.menu, grant.menu.getStateId()));
        HoverCleanupAuthorization previous = HOVER_CLEANUP_AUTHORIZATION.get();
        HOVER_CLEANUP_AUTHORIZATION.set(new HoverCleanupAuthorization(player, sessions, request.nonce, Map.copyOf(grants)));
        try { mutation.run(); }
        finally {
            if (previous == null) HOVER_CLEANUP_AUTHORIZATION.remove();
            else HOVER_CLEANUP_AUTHORIZATION.set(previous);
        }
    }

    private static HoverMutationRequest hoverMutationRequest(CustomPacketPayload payload) {
        return switch (payload) {
            case DesktopClickPayload p -> hoverRequest(p.connectionNonce(), p.sessionId(), p.sessionToken(), p.stateId());
            case DesktopDragSlotsPayload p -> new HoverMutationRequest(p.connectionNonce(), hoverSlotReferences(p.slots()));
            case DesktopPickupAllPayload p -> new HoverMutationRequest(p.connectionNonce(), p.sources());
            case DesktopPackets.DesktopFavoritePayload p ->
                new HoverMutationRequest(p.connectionNonce(), hoverSlotReferences(List.of(p.target())));
            case DesktopSortInventoryPayload p -> new HoverMutationRequest(p.connectionNonce(), List.of(p.target()));
            case DesktopSortWindowsPayload p -> {
                List<DesktopSessionReference> refs = new ArrayList<>(p.destinations()); refs.add(p.source());
                yield new HoverMutationRequest(p.connectionNonce(), refs);
            }
            case DesktopQuickMoveAllPayload p -> {
                List<DesktopSessionReference> refs = new ArrayList<>(hoverSlotReferences(p.sources())); refs.add(p.target());
                yield new HoverMutationRequest(p.connectionNonce(), refs);
            }
            case DesktopBundleSelectPayload p -> new HoverMutationRequest(p.connectionNonce(), hoverSlotReferences(List.of(p.target())));
            case DesktopQuickMovePayload p -> new HoverMutationRequest(p.connectionNonce(), List.of(
                new DesktopSessionReference(p.sourceSessionId(), p.sourceSessionToken(), p.sourceStateId()),
                new DesktopSessionReference(p.targetKind() == DesktopPackets.QUICK_TARGET_SESSION ? p.targetSessionId() : DesktopPackets.PLAYER_MENU_SESSION,
                    p.targetSessionToken(), p.targetStateId())));
            case DesktopButtonPayload p -> hoverRequest(p.connectionNonce(), p.sessionId(), p.sessionToken(), p.stateId());
            case DesktopPlaceRecipePayload p -> hoverRequest(p.connectionNonce(), p.sessionId(), p.sessionToken(), p.stateId());
            case DesktopJeiTransferPayload p -> hoverRequest(p.connectionNonce(), p.targetSessionId(), p.targetSessionToken(), p.targetStateId());
            case DesktopRenamePayload p -> hoverRequest(p.connectionNonce(), p.sessionId(), p.sessionToken(), p.stateId());
            case DesktopCustomPayload p -> hoverRequest(p.connectionNonce(), p.sessionId(), p.sessionToken(), p.stateId());
            case DesktopCarriedPayload p -> hoverRequest(p.connectionNonce(), DesktopPackets.PLAYER_MENU_SESSION, p.playerSessionToken(), p.stateId());
            case InventorySlotPurchasePayload p -> hoverRequest(p.connectionNonce(), DesktopPackets.PLAYER_MENU_SESSION, p.playerSessionToken(), p.stateId());
            default -> throw new IllegalArgumentException("Unsupported recipe-hover interruption payload");
        };
    }

    private static HoverMutationRequest hoverRequest(long nonce, int sessionId, long token, int stateId) {
        return new HoverMutationRequest(nonce, List.of(new DesktopSessionReference(sessionId, token, stateId)));
    }
    private static List<DesktopSessionReference> hoverSlotReferences(List<DesktopSlotReference> slots) {
        return slots.stream().map(slot -> new DesktopSessionReference(slot.sessionId(), slot.sessionToken(), slot.stateId())).distinct().toList();
    }
    private record HoverMutationRequest(long nonce, List<DesktopSessionReference> references) { }
    private record HoverCleanupGrant(DesktopSessionReference reference, AbstractContainerMenu menu, int cleanupState) { }
    private record HoverCleanupAuthorization(ServerPlayer player, PlayerSessions sessions, long nonce, Map<Integer, HoverCleanupGrant> grants) { }

    private static boolean authorizedHoverCleanupState(ServerPlayer player, PlayerSessions sessions, long nonce, int sessionId,
        long token, int requestedState, AbstractContainerMenu menu) {
        HoverCleanupAuthorization scope = HOVER_CLEANUP_AUTHORIZATION.get();
        if (scope == null || scope.player != player || scope.sessions != sessions || scope.nonce != nonce) return false;
        HoverCleanupGrant grant = scope.grants.get(sessionId);
        return grant != null && grant.menu == menu && grant.reference.sessionToken() == token && grant.reference.stateId() == requestedState
            && grant.cleanupState == menu.getStateId();
    }

    private static void handleRecipeHoverMutation(ServerPlayer player, DesktopPackets.DesktopRecipeHoverPayload payload) {
        handleMutation(player, payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId(), "recipe-hover", 0.0D,
            () -> recipeHover(player, payload), () -> {
            PlayerSessions sessions = PLAYERS.get(player);
            if (sessions != null && sessions.authorizesMutationConnection(payload.connectionNonce(), payload.playerSessionToken())
                && payload.action() != DesktopPackets.RECIPE_HOVER_END) {
                RecipeHover current = sessions.recipeHover;
                boolean ownsPreview = current != null && current.sessionId == payload.sessionId() && current.epoch == payload.epoch();
                if (payload.action() == DesktopPackets.RECIPE_HOVER_BEGIN || !ownsPreview) {
                    if (ownsPreview) sendRecipeHoverState(player, sessions, current);
                    else send(player, new DesktopPackets.DesktopRecipeHoverStatePayload(sessions.connectionNonce, payload.sessionId(), payload.epoch(), false, null, List.of()));
                }
            }
        });
    }

    private static double proportionalBatchCost(int count, int entriesPerAdditionalToken) {
        return 1.0D + Math.max(0, count - 1) / entriesPerAdditionalToken;
    }

    private static void finishMutation(
        ServerPlayer player,
        PlayerSessions sessions,
        long mutationId,
        boolean sequenceAccepted
    ) {
        // Every handler emits its authoritative sync (or recovery sync) before returning.
        // The networking layer preserves that send order, so this acknowledgement releases
        // the shared-cursor lane only after those earlier updates have been enqueued.
        if (mutationId > 0L) {
            send(player, new DesktopMutationAckPayload(
                sessions.connectionNonce,
                sessions.playerSessionToken,
                mutationId,
                sequenceAccepted
            ));
        }
    }

    private static void click(ServerPlayer player, DesktopClickPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            DesktopDebug.trace("server click dropped player={} session={} reason=not-ready", player.getName().getString(), payload.sessionId());
            return;
        }
        SessionAuthorization authorization;
        if (payload.sessionId() == DesktopPackets.PLAYER_MENU_SESSION
                && payload.stateId() != player.inventoryMenu.getStateId()
                && revalidatesPlayerClick(player, sessions, payload.stateId(), payload.slotIndex(),
                    payload.button(), payload.inputName(), payload.clientCarried())) {
            authorization = authorizeSession(player, sessions, payload.connectionNonce(), payload.sessionId(),
                payload.sessionToken(), 0L, true, "click");
        } else {
            authorization = authorizeMenu(player, sessions, payload.connectionNonce(), payload.sessionId(),
                payload.sessionToken(), payload.stateId(), 0L, "click");
        }
        if (authorization == null) {
            return;
        }

        ClickType input;
        try {
            input = ClickType.valueOf(payload.inputName());
        } catch (IllegalArgumentException exception) {
            DesktopDebug.warn("server click dropped player={} session={} reason=bad-input input={}", player.getName().getString(), payload.sessionId(), payload.inputName());
            return;
        }
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "click", 1.0D)) {
            DesktopDebug.trace("server click dropped player={} session={} reason=player-state", player.getName().getString(), payload.sessionId());
            return;
        }

        if (authorization.session() == null) {
            DesktopDebug.trace("server click player-menu id={} player={} slot={} button={} input={} clientCarried={}", payload.debugId(), player.getName().getString(), payload.slotIndex(), payload.button(), input, payload.clientCarried());
            clickMenu(payload.debugId(), player, sessions, authorization.menu(), payload.slotIndex(), payload.button(), input, payload.clientCarried());
            player.inventoryMenu.broadcastChanges();
            sessions.broadcastAll(player);
            syncCarried(player, sessions);
            return;
        }

        Session session = authorization.session();
        DesktopDebug.trace("server click session id={} player={} session={} slot={} button={} input={} clientCarried={}", payload.debugId(), player.getName().getString(), payload.sessionId(), payload.slotIndex(), payload.button(), input, payload.clientCarried());
        clickMenu(payload.debugId(), player, sessions, session.menu, payload.slotIndex(), payload.button(), input, payload.clientCarried());
        sessions.broadcastAll(player);
        syncCarried(player, sessions);
    }

    private static void dragSlots(ServerPlayer player, DesktopDragSlotsPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || !mayMutateInventory(player)) {
            return;
        }
        int quickCraftType = payload.quickCraftType();
        if (quickCraftType == AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE && !player.hasInfiniteMaterials()) {
            DesktopDebug.trace("server drag slots dropped player={} reason=invalid-clone", player.getName().getString());
            return;
        }

        List<AuthorizedSlot> targets = authorizeGestureSlots(player, sessions, payload.connectionNonce(), payload.slots(), "drag-slots");
        if (targets == null) {
            return;
        }
        ItemStack carried = player.inventoryMenu.getCarried().copy();
        if (carried.isEmpty() || DesktopItemSourceLocks.matchesLockedSource(player, carried)) {
            resyncGesture(player, sessions);
            return;
        }

        runGestureMutation(player, sessions, "drag-slots", () -> {
            if (executeDrag(player, sessions, targets, carried, quickCraftType)) {
                broadcastGesture(player, sessions);
                DesktopDebug.trace("server drag slots player={} type={} targets={} carriedBefore={} carriedAfter={}",
                    player.getName().getString(), quickCraftType, targets.size(), carried, player.inventoryMenu.getCarried());
            } else {
                resyncGesture(player, sessions);
            }
        });
    }

    private static boolean executeDrag(ServerPlayer player, PlayerSessions sessions, List<AuthorizedSlot> targets,
                                       ItemStack carried, int quickCraftType) {
        // A policy or permission callback can change another slot before its turn. Capture
        // every physical target, even those ultimately receiving zero, before calling them.
        List<SlotMutationPlan> plans = new ArrayList<>(targets.size());
        IdentityHashMap<Object, Set<Integer>> physicalSlots = new IdentityHashMap<>();
        for (AuthorizedSlot target : targets) {
            var plan = new SlotMutationPlan(target.authorization().menu(), target.slot(), target.slot().getItem());
            if (!rememberPhysicalSlot(physicalSlots, plan.physicalOwner(), plan.physicalIndex())) return false;
            plans.add(plan);
        }

        boolean clone = quickCraftType == AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE;
        try {
            int remaining = carried.getCount();
            ItemStack offered = carried.copy();
            for (SlotMutationPlan plan : plans) {
                if (!allowsDrag(player, plan, offered)) {
                    verifyDragTargets(targets, plans, false);
                    if (!ItemStack.matches(carried, player.inventoryMenu.getCarried()))
                        throw new IllegalStateException("Rejected drag changed the cursor");
                    return false;
                }
                int existing = plan.before().getCount();
                int placement = DesktopMenuBindings.quickCraftPlaceCount(
                    plan.menu(), plan.slot(), plans.size(), quickCraftType, offered);
                int maximum = slotCapacity(plan.menu(), plan.slot(), offered);
                int inserted = Math.max(0, Math.min(maximum, saturatingAdd(existing, placement)) - existing);
                if (!clone) {
                    inserted = Math.min(inserted, remaining);
                    remaining -= inserted;
                }
                if (inserted > 0) plan.expect(carried.copyWithCount(existing + inserted));
            }

            verifyDragTargets(targets, plans, false);
            for (int index = 0; index < plans.size(); index++) {
                var plan = plans.get(index);
                if (plan.unchanged()) continue;
                // Another insertion can change capacity, eligibility or the logical slot
                // backing a still-visible cell. Never write through a stale slot reference.
                if (!allowsDrag(player, plan, offered)
                    || plan.expected().getCount() > slotCapacity(plan.menu(), plan.slot(), offered)
                    || !ItemStack.matches(carried, offered)
                    || !ItemStack.matches(carried, player.inventoryMenu.getCarried())
                    || !dragTargetBound(targets.get(index), plan) || !plan.matchesBefore()) {
                    throw new IllegalStateException("Drag target or cursor changed before commit");
                }
                withMenuNetworkSession(player, sessions, plan.menu(), () ->
                    plan.slot().setByPlayer(plan.expected(), plan.before())
                );
                if (!plan.matchesExpected())
                    throw new IllegalStateException("Drag target did not accept the verified stack");
            }

            verifyDragTargets(targets, plans, true);
            if (!ItemStack.matches(carried, player.inventoryMenu.getCarried()))
                throw new IllegalStateException("Drag cursor changed before remainder commit");

            ItemStack carriedAfter = carried.copyWithCount(remaining);
            setSharedCarried(player, sessions, carriedAfter);
            if (!ItemStack.matches(carriedAfter, player.inventoryMenu.getCarried()))
                throw new IllegalStateException("Drag cursor did not accept the verified remainder");
            verifyDragTargets(targets, plans, true);
            return true;
        } catch (RuntimeException failure) {
            try {
                rollback(player, sessions).rollbackDrag(plans, carried, clone);
            } catch (RuntimeException rollbackFailure) {
                if (failure != rollbackFailure) failure.addSuppressed(rollbackFailure);
            }
            throw failure;
        }
    }

    private static boolean allowsDrag(ServerPlayer player, SlotMutationPlan plan, ItemStack carried) {
        Slot slot = plan.slot();
        return !DesktopItemSourceLocks.isSlotLocked(player, slot)
            && com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot)
            && !slot.isFake() && !DesktopMenuBindings.isVirtualSlot(plan.menu(), slot)
            && (!slot.hasItem() || ItemStack.isSameItemSameComponents(slot.getItem(), carried))
            && slot.mayPlace(carried) && plan.menu().canDragTo(slot)
            && DesktopMenuBindings.canQuickCraft(plan.menu(), slot, carried);
    }

    private static boolean dragTargetBound(AuthorizedSlot target, SlotMutationPlan plan) {
        return DesktopMenuBindings.slot(plan.menu(), target.reference().slotIndex()) == plan.slot() && plan.stillBound();
    }

    private static void verifyDragTargets(List<AuthorizedSlot> targets, List<SlotMutationPlan> plans, boolean committed) {
        // Physical identities were distinct at capture. Matching each original identity
        // also establishes uniqueness without allocating a new owner map on every write.
        for (int index = 0; index < plans.size(); index++) {
            var plan = plans.get(index);
            if (!dragTargetBound(targets.get(index), plan) || !(committed ? plan.matchesExpected() : plan.matchesBefore()))
                throw new IllegalStateException("Drag target changed during the transaction");
        }
    }

    private static void pickupAll(ServerPlayer player, DesktopPickupAllPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || !mayMutateInventory(player)) {
            return;
        }
        LinkedHashMap<Integer, SessionAuthorization> sources = authorizeGestureSessions(
            player, sessions, payload.connectionNonce(), payload.sources(), "pickup-all"
        );
        if (sources == null) {
            return;
        }
        int totalLogicalSlots = 0;
        try {
            for (SessionAuthorization source : sources.values()) {
                int logicalSlots = DesktopMenuBindings.size(source.menu());
                if (logicalSlots < 0 || logicalSlots > MAX_PICKUP_ALL_LOGICAL_SLOTS - totalLogicalSlots) {
                    DesktopDebug.trace(
                        "server pickup all dropped player={} reason=logical-scan-limit slots={}",
                        player.getName().getString(), totalLogicalSlots + (long) logicalSlots
                    );
                    resyncGesture(player, sessions);
                    return;
                }
                totalLogicalSlots += logicalSlots;
            }
        } catch (RuntimeException exception) {
            recoverGesture(player, sessions, "pickup-all-size", exception);
            return;
        }
        double supplementalScanCost = Math.max(0, totalLogicalSlots - 1) / (double) PICKUP_ALL_SLOTS_PER_RATE_TOKEN;
        if (supplementalScanCost > 0.0D
            && !sessions.allowOperation(player, "pickup-all-logical-scan", Math.min(64.0D, supplementalScanCost))) {
            return;
        }
        SessionAuthorization anchorAuthorization = sources.get(payload.anchorSessionId());
        Slot anchor = anchorAuthorization == null
            ? null
            : DesktopMenuBindings.slot(anchorAuthorization.menu(), payload.anchorSlotIndex());
        boolean cursorWasEmpty = player.inventoryMenu.getCarried().isEmpty();
        ItemStack carried = anchorAuthorization == null
            ? ItemStack.EMPTY
            : preparePickupAllCarried(player, sessions, anchorAuthorization.menu(), payload.anchorSlotIndex(), payload.button());
        if (cursorWasEmpty && !carried.isEmpty()) {
            // The preceding placement may have emptied the cursor after the client chose
            // collect-all. Publish the native pickup even if no additional items are found.
            broadcastGesture(player, sessions);
        }
        if (anchor == null
            || carried.isEmpty()
            || DesktopMenuBindings.isVirtualSlot(anchorAuthorization.menu(), anchor)
            || anchor.hasItem() && anchor.mayPickup(player)
            || !DesktopMenuBindings.allowsPickupAllAnchor(anchorAuthorization.menu(), carried, anchor)
            || DesktopItemSourceLocks.matchesLockedSource(player, carried)) {
            resyncGesture(player, sessions);
            return;
        }

        List<PickupSource> candidates = new ArrayList<>();
        try {
            IdentityHashMap<Object, Set<Integer>> physicalSlots = new IdentityHashMap<>();
            for (SessionAuthorization source : sources.values()) {
                List<Slot> slots = source.session() == null
                    ? DesktopMenuBindings.all(source.menu())
                    : containerSlots(source.menu(), player);
                if (payload.button() != 0) {
                    slots = new ArrayList<>(slots);
                    java.util.Collections.reverse(slots);
                }
                for (Slot slot : slots) {
                    if (DesktopFavorites.isFavorite(slot.getItem())) continue;
                    // An ineligible read-only alias (for example a settings view) must not hide an
                    // eligible alias to the same resource handler that appears later in the scan.
                    if (DesktopItemSourceLocks.isSlotLocked(player, slot)
                        || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot)
                        || slot.isFake()
                        || !slot.hasItem()
                        || !slot.mayPickup(player)
                        || DesktopOutputSlots.consumesRecipe(source.menu(), slot)
                        || !DesktopMenuBindings.canQuickCraft(source.menu(), slot, carried)
                        || !DesktopMenuBindings.allowsPickupAll(source.menu(), carried, slot)) {
                        continue;
                    }
                    Object physicalOwner = DesktopMenuBindings.physicalOwner(source.menu(), slot);
                    int physicalIndex = DesktopMenuBindings.physicalIndex(source.menu(), slot);
                    if (rememberPhysicalSlot(physicalSlots, physicalOwner, physicalIndex)) {
                        candidates.add(new PickupSource(
                            source.menu(), slot, physicalOwner, physicalIndex
                        ));
                    }
                }
            }
        } catch (RuntimeException exception) {
            recoverGesture(player, sessions, "pickup-all-validate", exception);
            return;
        }

        ItemStack carriedBeforePickup = carried.copy();
        int before = carried.getCount();
        List<SlotMutationPlan> plans = new ArrayList<>(candidates.size());
        try {
            // Snapshot every physically unique candidate before invoking the first arbitrary slot
            // callback. Lazy snapshots would allow one source callback to rewrite a later source
            // and have that rewritten value incorrectly accepted as the gesture's starting state.
            for (PickupSource candidate : candidates) {
                SlotMutationPlan plan = new SlotMutationPlan(
                    candidate.menu(), candidate.slot(), candidate.physicalOwner(),
                    candidate.physicalIndex(), candidate.slot().getItem()
                );
                plans.add(plan);
            }
        } catch (RuntimeException exception) {
            recoverGesture(player, sessions, "pickup-all-snapshot", exception);
            return;
        }
        if (!runGestureMutation(player, sessions, "pickup-all", () -> {
            if (!ItemStack.matches(carriedBeforePickup, player.inventoryMenu.getCarried())) {
                throw new IllegalStateException("Pickup-all cursor changed before commit");
            }
            for (int pass = 0; pass < 2 && carried.getCount() < carried.getMaxStackSize(); pass++) {
                for (SlotMutationPlan plan : plans) {
                    Slot slot = plan.slot();
                    if (carried.getCount() >= carried.getMaxStackSize()) {
                        break;
                    }
                    if (!plan.stillBound() || !plan.matchesExpected()) {
                        throw new IllegalStateException("Pickup-all source changed before its commit");
                    }
                    if (DesktopItemSourceLocks.isSlotLocked(player, slot)
                        || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot)
                        || slot.isFake()
                        || !slot.hasItem()
                        || !slot.mayPickup(player)
                        || !ItemStack.isSameItemSameComponents(carried, slot.getItem())
                        || DesktopMenuBindings.isVirtualSlot(plan.menu(), slot)
                        || DesktopOutputSlots.consumesRecipe(plan.menu(), slot)
                        || !DesktopMenuBindings.canQuickCraft(plan.menu(), slot, carried)
                        || !DesktopMenuBindings.allowsPickupAll(plan.menu(), carried, slot)) {
                        continue;
                    }
                    ItemStack sourceBefore = plan.expected();
                    if (pass == 0 && sourceBefore.getCount() == sourceBefore.getMaxStackSize()) {
                        continue;
                    }
                    int requested = Math.min(
                        sourceBefore.getCount(),
                        carried.getMaxStackSize() - carried.getCount()
                    );
                    if (requested <= 0) {
                        continue;
                    }
                    ItemStack[] removed = {ItemStack.EMPTY};
                    withMenuNetworkSession(player, sessions, plan.menu(), () ->
                        removed[0] = slot.safeTake(sourceBefore.getCount(), requested, player)
                    );
                    ItemStack taken = removed[0];
                    if (taken == null
                        || taken.getCount() < 0
                        || taken.getCount() > requested
                        || !taken.isEmpty() && !ItemStack.isSameItemSameComponents(carried, taken)) {
                        throw new IllegalStateException("Pickup-all source returned an invalid stack");
                    }
                    ItemStack expectedSource = sourceBefore.copy();
                    expectedSource.shrink(taken.getCount());
                    if (!ItemStack.matches(expectedSource, slot.getItem())) {
                        throw new IllegalStateException("Pickup-all source removal could not be verified");
                    }
                    plan.expect(expectedSource);
                    if (!ItemStack.matches(carriedBeforePickup, player.inventoryMenu.getCarried())) {
                        throw new IllegalStateException("Pickup-all source callback changed the canonical cursor");
                    }
                    carried.grow(taken.getCount());
                }
            }

            verifyPickupSources(plans);

            if (carried.getCount() != before) {
                setSharedCarried(player, sessions, carried);
                if (!ItemStack.matches(carried, player.inventoryMenu.getCarried())) {
                    throw new IllegalStateException("Pickup-all cursor did not accept the verified collection");
                }
                verifyPickupSources(plans);
                broadcastGesture(player, sessions);
            } else {
                syncCarried(player, sessions);
            }
        }, () -> rollback(player, sessions).rollbackPickupAll(plans, carriedBeforePickup))) {
            return;
        }

        if (carried.getCount() != before) {
            DesktopDebug.trace(
                "server pickup all player={} sessions={} candidates={} collected={} carried={}",
                player.getName().getString(), sources.size(), candidates.size(), carried.getCount() - before, carried
            );
        }
    }

    private static ItemStack preparePickupAllCarried(
        ServerPlayer player, PlayerSessions sessions, AbstractContainerMenu menu, int slotIndex, int button
    ) {
        ItemStack carried = player.inventoryMenu.getCarried().copy();
        if (!carried.isEmpty()) {
            return carried;
        }
        Slot anchor = DesktopMenuBindings.slot(menu, slotIndex);
        if (button != 0 || anchor == null || !menu.stillValid(player)
            || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(anchor) || anchor.isFake() || !anchor.hasItem() || !anchor.mayPickup(player)
            || DesktopItemSourceLocks.isSlotLocked(player, anchor)
            || DesktopMenuBindings.isVirtualSlot(menu, anchor)
            || DesktopOutputSlots.consumesRecipe(menu, anchor)
            || !DesktopMenuBindings.allowsPickupAllAnchor(menu, anchor.getItem(), anchor)
            || !sessions.allowOperation(player, "pickup-all-anchor", 1.0D)) {
            return ItemStack.EMPTY;
        }
        // Resolve the double-click against the canonical cursor. Use the ordinary menu
        // click so extraction callbacks, result slots, and shared-cursor ownership survive.
        clickMenu(0, player, sessions, menu, slotIndex, 0, ClickType.PICKUP, ItemStack.EMPTY);
        return player.inventoryMenu.getCarried().copy();
    }

    private static void verifyPickupSources(List<SlotMutationPlan> plans) {
        IdentityHashMap<Object, Set<Integer>> physicalSlots = new IdentityHashMap<>();
        for (SlotMutationPlan plan : plans) {
            if (!plan.claim(physicalSlots)
                || !plan.matchesExpected()) {
                throw new IllegalStateException("Pickup-all source transaction changed after its verified removal");
            }
        }
    }

    private record SortDestination(SessionAuthorization authorization, List<Slot> slots, List<ItemStack> contents) {}

    private static List<Slot> inventorySortSlots(ServerPlayer player, AbstractContainerMenu menu,
            boolean inventory, @Nullable IntPredicate machineSlots) {
        List<Slot> candidates = inventory ? mainInventorySlots(player) : containerSlots(menu, player).stream()
            .filter(slot -> machineSlots == null ? DesktopSortSlots.storageSlot(menu, slot)
                : slot.index >= 0 && slot.index < menu.slots.size() && menu.slots.get(slot.index) == slot
                    && machineSlots.test(slot.index)).toList();
        IdentityHashMap<Object, Set<Integer>> seen = new IdentityHashMap<>();
        return candidates.stream().filter(slot -> slot.isActive() && !slot.isFake() && !DesktopFavorites.isFavorite(slot.getItem())
            && !DesktopMenuBindings.isVirtualSlot(menu, slot) && (!slot.hasItem() || slot.mayPickup(player))
            && !DesktopItemSourceLocks.isSlotLocked(player, slot) && rememberPhysicalSlot(seen, menu, slot)).toList();
    }

    private static void toggleFavorite(ServerPlayer player, DesktopPackets.DesktopFavoritePayload payload) {
        var sessions = PLAYERS.get(player);
        if (sessions == null || !mayMutateInventory(player) || !player.inventoryMenu.getCarried().isEmpty()) return;
        var ref = payload.target();
        var auth = authorizeMenu(player, sessions, payload.connectionNonce(), ref.sessionId(), ref.sessionToken(),
            ref.stateId(), DesktopPackets.CAP_MULTI_MENU_GESTURES, "favorite");
        if (auth == null) return;
        var menu = auth.menu();
        Slot slot = DesktopMenuBindings.slot(menu, ref.slotIndex());
        if (slot == null || !slot.hasItem() || slot.isFake() || !slot.isActive() || !slot.mayPickup(player)
                || DesktopMenuBindings.isVirtualSlot(menu, slot) || DesktopItemSourceLocks.isSlotLocked(player, slot)
                || isVanillaResultSlot(menu, ref.slotIndex()) || DesktopOutputSlots.consumesRecipe(menu, slot)) return;
        ItemStack before = slot.getItem().copy();
        ItemStack marked = DesktopFavorites.toggled(before);
        if (!slot.mayPlace(marked) || !ItemStack.matches(before, slot.getItem())) return;
        runGestureMutation(player, sessions, "favorite", () -> {
            withMenuNetworkSession(player, sessions, menu, () -> slot.setByPlayer(marked.copy(), before.copy()));
            if (!ItemStack.matches(marked, slot.getItem())) throw new IllegalStateException("Favorite marker rejected");
            broadcastGesture(player, sessions);
        }, () -> withMenuNetworkSession(player, sessions, menu, () -> slot.set(before)));
    }

    private static void sortInventory(ServerPlayer player, DesktopSortInventoryPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || !mayMutateInventory(player) || !player.inventoryMenu.getCarried().isEmpty()) return;
        var reference = payload.target();
        SessionAuthorization target = authorizeMenu(player, sessions, payload.connectionNonce(), reference.sessionId(),
            reference.sessionToken(), reference.stateId(), DesktopPackets.CAP_SORT_WINDOWS, "sort-inventory");
        if (target == null) return;
        AbstractContainerMenu menu = target.menu();
        boolean inventory = target.sessionId() == DesktopPackets.PLAYER_MENU_SESSION;
        if (!inventory && !DesktopSortSlots.isStorage(menu)) return;
        List<Slot> slots = inventorySortSlots(player, menu, inventory, null);
        runGestureMutation(player, sessions, "sort-inventory", () -> {
            var server = player.level().getServer();
            if (server.isDedicatedServer()) SmartInventoryOrder.prepare(server);
            executeInventorySort(player, sessions, menu, slots, SmartInventoryOrder.forServer(server).comparator());
            broadcastGesture(player, sessions);
        });
    }

    private record InventorySortSnapshot(Slot slot, int logicalIndex, Object owner, int physicalIndex, ItemStack before) {}

    private static boolean executeInventorySort(ServerPlayer player, PlayerSessions sessions, AbstractContainerMenu menu,
                                                List<Slot> slots, Comparator<ItemStack> order) {
        if (slots.isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        if (DesktopMenuBindings.size(menu) > DesktopProtocol.MAX_OPEN_SESSION_ITEMS) return false;
        List<InventorySortSnapshot> snapshots = new ArrayList<>();
        IdentityHashMap<Object, Set<Integer>> seen = new IdentityHashMap<>();
        for (int i = 0; i < DesktopMenuBindings.size(menu); i++) {
            Slot slot = DesktopMenuBindings.slot(menu, i);
            if (slot != null && !DesktopMenuBindings.isVirtualSlot(menu, slot) && rememberPhysicalSlot(seen, menu, slot))
                snapshots.add(new InventorySortSnapshot(slot, i, DesktopMenuBindings.physicalOwner(menu, slot),
                    DesktopMenuBindings.physicalIndex(menu, slot), slot.getItem().copy()));
        }
        if (snapshots.isEmpty()) return false;
        Map<Slot, ItemStack> expected = new IdentityHashMap<>();
        for (var snapshot : snapshots) expected.put(snapshot.slot(), snapshot.before());
        // Only occupied inputs can add groups to the planner. In a sparse store, reserving a
        // full-menu verification for every empty cell would reject even a two-stack sort.
        int passLimit = MAX_QUICK_MOVE_TRANSACTION_WORK / snapshots.size() - 2;
        if (slots.size() > passLimit) {
            int occupied = 0;
            for (Slot slot : slots) {
                ItemStack before = expected.get(slot);
                if (before == null || !before.isEmpty() && ++occupied > passLimit) return false;
            }
        }
        try {
            var proposed = InventorySortPlan.create(slots, order, (slot, stack) -> slotCapacity(menu, slot, stack));
            verifyInventorySort(player, menu, snapshots, expected);
            if (proposed.isEmpty()) return false;
            List<ItemStack> contents = proposed.get();
            if (slots.size() > passLimit) {
                // Splitting restricted stacks can change more slots than the number of inputs.
                // Reserve every complete snapshot check before running the first setter.
                int changes = 0;
                for (int i = 0; i < slots.size(); i++) {
                    if (!ItemStack.matches(expected.get(slots.get(i)), contents.get(i)) && ++changes > passLimit) return false;
                }
            }
            for (int i = 0; i < slots.size(); i++) {
                Slot slot = slots.get(i);
                ItemStack next = contents.get(i);
                ItemStack before = expected.get(slot);
                if (before == null) throw new IllegalStateException("Sort slot is not in the authenticated menu");
                if (ItemStack.matches(before, next)) continue;
                if (!slot.isActive() || slot.isFake() || DesktopItemSourceLocks.isSlotLocked(player, slot)
                    || slot.hasItem() && !slot.mayPickup(player) || !next.isEmpty() && (!slot.mayPlace(next)
                        || next.getCount() > slotCapacity(menu, slot, next)))
                    throw new IllegalStateException("Sort slot permissions changed");
                expected.put(slot, next);
                withMenuNetworkSession(player, sessions, menu, () -> slot.setByPlayer(next.copy(), before.copy()));
                verifyInventorySort(player, menu, snapshots, expected);
            }
            return true;
        } catch (RuntimeException failure) {
            // Restore the entire menu: a custom slot callback may have changed a protected neighbour.
            for (var snapshot : snapshots) {
                try {
                    if (!matchesPhysicalSlot(menu, snapshot.slot(), snapshot.owner(), snapshot.physicalIndex()))
                        throw new IllegalStateException("Sort rollback physical slot changed");
                    if (!ItemStack.matches(snapshot.before(), snapshot.slot().getItem())) {
                        if(com.salts_inventory_update.internal.desktop.AutomaticContainerSources.permitsBackingTagUpdate(menu,snapshot.slot(),snapshot.before())) {
                            var current=snapshot.slot().getItem();
                            for(var component:java.util.Set.copyOf(current.getComponents().keySet()))current.remove(component);
                            current.applyComponents(snapshot.before().getComponents());
                        } else restoreSlot(player, sessions, menu, snapshot.slot(), snapshot.before(), "inventory sort");
                    }
                    expected.put(snapshot.slot(), snapshot.before());
                } catch (RuntimeException rollback) { if (failure != rollback) failure.addSuppressed(rollback); }
            }
            player.inventoryMenu.setCarried(ItemStack.EMPTY);
            try { verifyInventorySort(player, menu, snapshots, expected); }
            catch (RuntimeException rollback) { if (failure != rollback) failure.addSuppressed(rollback); }
            throw failure;
        }
    }

    private static void verifyInventorySort(ServerPlayer player, AbstractContainerMenu menu,
                                            List<InventorySortSnapshot> snapshots, Map<Slot, ItemStack> expected) {
        if (!menu.stillValid(player) || !player.inventoryMenu.getCarried().isEmpty())
            throw new IllegalStateException("Sort menu or cursor changed");
        for (var snapshot : snapshots) {
            if (DesktopMenuBindings.slot(menu, snapshot.logicalIndex()) != snapshot.slot()
                || !matchesPhysicalSlot(menu, snapshot.slot(), snapshot.owner(), snapshot.physicalIndex())
                || (!ItemStack.matches(expected.get(snapshot.slot()), snapshot.slot().getItem())
                    && !com.salts_inventory_update.internal.desktop.AutomaticContainerSources.permitsBackingTagUpdate(menu,snapshot.slot(),expected.get(snapshot.slot()))))
                throw new IllegalStateException("Sort snapshot changed during a slot callback");
        }
    }

    private static void sortWindows(ServerPlayer player, DesktopSortWindowsPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || !mayMutateInventory(player) || !player.inventoryMenu.getCarried().isEmpty()) return;
        var reference = payload.source();
        SessionAuthorization source = authorizeMenu(player, sessions, payload.connectionNonce(),
            reference.sessionId(), reference.sessionToken(), reference.stateId(), DesktopPackets.CAP_SORT_WINDOWS, "sort-source");
        if (source == null) return;
        AbstractContainerMenu sourceMenu = source.menu();
        boolean inventory = source.sessionId() == DesktopPackets.PLAYER_MENU_SESSION;
        if (!inventory && !DesktopSortSlots.isSource(sourceMenu)) return;
        List<Slot> sourceSlots = inventory ? mainInventorySlots(player) : containerSlots(sourceMenu, player).stream()
            .filter(slot -> DesktopSortSlots.sourceSlot(sourceMenu, slot)).toList();
        Set<Object> owners = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        for (Slot slot : sourceSlots) owners.add(DesktopMenuBindings.physicalOwner(sourceMenu, slot));
        List<SortDestination> destinations = new ArrayList<>();
        Set<String> sourceKeys = new HashSet<>();
        if (source.session() != null && !source.session().sourceKey.isBlank()) sourceKeys.add(source.session().sourceKey);
        for (var targetRef : payload.destinations()) {
            if (targetRef.sessionId() == source.sessionId()) continue;
            SessionAuthorization target = authorizeMenu(player, sessions, payload.connectionNonce(),
                targetRef.sessionId(), targetRef.sessionToken(), targetRef.stateId(), DesktopPackets.CAP_SORT_WINDOWS, "sort-target");
            if (target == null) { resyncGesture(player, sessions); return; }
            List<Slot> slots;
            if (target.sessionId() == DesktopPackets.PLAYER_MENU_SESSION) {
                slots = inventorySortSlots(player, target.menu(), true, null);
            } else {
                if (!DesktopSortSlots.isStorage(target.menu())) continue;
                String key = target.session().sourceKey;
                if (!key.isBlank() && !sourceKeys.add(key)) continue;
                slots = containerSlots(target.menu(), player).stream()
                    .filter(slot -> DesktopSortSlots.storageSlot(target.menu(), slot))
                    .filter(slot -> com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot) && !slot.isFake()).toList();
            }
            if (slots.isEmpty() || slots.stream().anyMatch(slot -> owners.contains(DesktopMenuBindings.physicalOwner(target.menu(), slot)))) continue;
            for (Slot slot : slots) owners.add(DesktopMenuBindings.physicalOwner(target.menu(), slot));
            destinations.add(new SortDestination(target, slots, slots.stream().map(slot -> slot.getItem().copy()).toList()));
        }
        // Capture sources as well: output callbacks must not introduce new work into this action.
        List<SlotSource> sources = new ArrayList<>();
        List<ItemStack> snapshots = new ArrayList<>();
        IdentityHashMap<Object, Set<Integer>> seen = new IdentityHashMap<>();
        for (Slot slot : sourceSlots) {
            if (!slot.hasItem() || DesktopFavorites.isFavorite(slot.getItem())
                || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot) || slot.isFake() || !slot.mayPickup(player)
                || DesktopItemSourceLocks.isSlotLocked(player, slot)
                || !DesktopMenuBindings.allowsTargetedQuickMoveSource(sourceMenu, slot)
                || DesktopMenuBindings.repeatedQuickMoveLimit(sourceMenu, slot, slot.getItem()) <= 0
                || !rememberPhysicalSlot(seen, sourceMenu, slot)) continue;
            sources.add(new SlotSource(source.sessionId(), sourceMenu, slot, source.session()));
            snapshots.add(slot.getItem().copy());
        }
        runGestureMutation(player, sessions, "sort-windows", () -> {
            executeSortTransfers(player, sessions, sources, snapshots, destinations, payload.focusedSessionId(), payload.shift());
            broadcastGesture(player, sessions);
        });
    }

    private static void executeSortTransfers(ServerPlayer player, PlayerSessions sessions, List<SlotSource> sources,
        List<ItemStack> snapshots, List<SortDestination> destinations, int focusedSessionId, boolean shift) {
        QuickMoveWorkBudget budget = new QuickMoveWorkBudget(MAX_QUICK_MOVE_TRANSACTION_WORK);
        for (int index = 0; index < sources.size(); index++) {
            SlotSource slotSource = sources.get(index);
            ItemStack original = snapshots.get(index);
            if (!ItemStack.matches(original, slotSource.slot.getItem())) break;
            Set<SortDestination> attempted = new HashSet<>();
            for (int priority = 0; priority < (shift ? 4 : 1); priority++) {
                for (SortDestination target : destinations) {
                    if (!slotSource.slot.hasItem()) break;
                    boolean matches = switch (priority) {
                        case 0 -> target.contents().stream().anyMatch(stack -> !stack.isEmpty() && ItemStack.isSameItem(original, stack));
                        case 1 -> target.contents().stream().anyMatch(stack -> !stack.isEmpty()
                            && original.getTags().anyMatch(stack::is));
                        case 2 -> target.authorization().sessionId() == focusedSessionId;
                        default -> target.contents().stream().allMatch(ItemStack::isEmpty);
                    };
                    if (!matches || !attempted.add(target)) continue;
                    if (!slotSource.menu.stillValid(player) || !target.authorization().menu().stillValid(player)) continue;
                    List<Slot> unlocked = target.slots().stream()
                        .filter(slot -> !DesktopItemSourceLocks.isSlotLocked(player, slot)).toList();
                    moveSortStack(player, sessions, slotSource, target.authorization().menu(), unlocked, budget, false);
                }
            }
        }
    }

    /** Keep transaction validation bounded even for very large modded storage grids. */
    private static void moveSortStack(ServerPlayer player, PlayerSessions sessions, SlotSource source,
        AbstractContainerMenu targetMenu, List<Slot> slots, QuickMoveWorkBudget budget, boolean onePerSource) {
        List<Slot> candidates = new ArrayList<>();
        ItemStack moving = source.slot.getItem();
        for (Slot slot : slots) {
            if (slot.hasItem() && ItemStack.isSameItemSameComponents(moving, slot.getItem())) candidates.add(slot);
        }
        for (Slot slot : slots) if (!slot.hasItem()) candidates.add(slot);
        int index = 0;
        while (source.slot.hasItem() && index < candidates.size()) {
            List<Slot> batch = new ArrayList<>();
            long capacity = 0;
            ItemStack current = source.slot.getItem();
            while (index < candidates.size() && batch.size() < (onePerSource ? 1 : 16) && capacity < current.getCount()) {
                Slot slot = candidates.get(index++);
                if (!com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot) || slot.isFake() || !slot.mayPlace(current)) continue;
                int room = slotCapacity(targetMenu, slot, current) - slot.getItem().getCount();
                if (room <= 0) continue;
                batch.add(slot);
                capacity += room;
            }
            if (!batch.isEmpty() && moveSlotStack(player, sessions, source, targetMenu, batch, budget, true, onePerSource)
                    && onePerSource) return;
        }
    }

    private static void quickMoveAll(ServerPlayer player, DesktopQuickMoveAllPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || !mayMutateInventory(player)) {
            return;
        }
        if (payload.targetKind() < DesktopPackets.QUICK_TARGET_DEFAULT
            || payload.targetKind() > DesktopPackets.QUICK_TARGET_PLAYER_STORAGE) {
            return;
        }
        List<AuthorizedSlot> sources = authorizeGestureSlots(
            player, sessions, payload.connectionNonce(), payload.sources(), "quick-move-all"
        );
        SessionAuthorization target = authorizeMenu(
            player,
            sessions,
            payload.connectionNonce(),
            payload.target().sessionId(),
            payload.target().sessionToken(),
            payload.target().stateId(),
            DesktopPackets.CAP_MULTI_MENU_GESTURES,
            "quick-move-all-target"
        );
        if (sources == null || target == null) {
            return;
        }
        int expectedTargetSession = payload.targetKind() == DesktopPackets.QUICK_TARGET_SESSION
            ? payload.target().sessionId()
            : DesktopPackets.PLAYER_MENU_SESSION;
        int sourceSession = sources.get(0).reference().sessionId();
        AbstractContainerMenu sourceMenu = sources.get(0).authorization().menu();
        Slot firstSlot = sources.get(0).slot();
        ItemStack match = firstSlot.getItem().copy();
        if (payload.target().sessionId() != expectedTargetSession
            || payload.targetKind() == DesktopPackets.QUICK_TARGET_SESSION && expectedTargetSession == sourceSession
            || match.isEmpty() || DesktopFavorites.isFavorite(match)
            || !player.inventoryMenu.getCarried().isEmpty()) {
            resyncGesture(player, sessions);
            return;
        }

        List<QuickMoveSourceSnapshot> sourceSnapshots = new ArrayList<>(sources.size());
        try {
            Object firstPhysicalOwner = DesktopMenuBindings.physicalOwner(sourceMenu, firstSlot);
            IdentityHashMap<Object, Set<Integer>> physicalSlots = new IdentityHashMap<>();
            for (AuthorizedSlot source : sources) {
                Slot slot = source.slot();
                Object physicalOwner = DesktopMenuBindings.physicalOwner(source.authorization().menu(), slot);
                int physicalIndex = DesktopMenuBindings.physicalIndex(source.authorization().menu(), slot);
                if (source.reference().sessionId() != sourceSession
                    || physicalOwner != firstPhysicalOwner
                    || !rememberPhysicalSlot(physicalSlots, physicalOwner, physicalIndex)
                    || DesktopItemSourceLocks.isSlotLocked(player, slot)
                    || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot)
                    || slot.isFake() && !isVanillaResultSlot(source.authorization().menu(), source.reference().slotIndex())
                    || DesktopOutputSlots.consumesRecipe(source.authorization().menu(), slot)
                    || !slot.hasItem()
                    || !slot.mayPickup(player)
                    || !allowsQuickMoveRouting(source.authorization().menu(), slot, payload.targetKind())
                    || DesktopMenuBindings.repeatedQuickMoveLimit(
                        source.authorization().menu(), slot, slot.getItem()
                    ) <= 0
                    || !ItemStack.isSameItemSameComponents(match, slot.getItem())) {
                    resyncGesture(player, sessions);
                    return;
                }
                sourceSnapshots.add(new QuickMoveSourceSnapshot(
                    source.reference(), source.authorization(), physicalOwner, physicalIndex, slot.getItem().copy()
                ));
            }
        } catch (RuntimeException exception) {
            recoverGesture(player, sessions, "quick-move-all-validate", exception);
            return;
        }

        boolean[] moved = {false};
        boolean[] nativeClickAttempted = {false};
        boolean[] staleSource = {false};
        QuickMoveWorkBudget quickMoveWork = new QuickMoveWorkBudget(MAX_QUICK_MOVE_TRANSACTION_WORK);
        boolean nativeQuickMove = payload.targetKind() == DesktopPackets.QUICK_TARGET_DEFAULT
            && DesktopMenuBindings.useNativeQuickMove(sourceMenu);
        if (!runGestureMutation(player, sessions, "quick-move-all", () -> {
            for (QuickMoveSourceSnapshot source : sourceSnapshots) {
                Slot currentSlot = DesktopMenuBindings.slot(sourceMenu, source.reference().slotIndex());
                if (currentSlot == null
                    || DesktopMenuBindings.physicalOwner(sourceMenu, currentSlot) != source.physicalOwner()
                    || DesktopMenuBindings.physicalIndex(sourceMenu, currentSlot) != source.physicalIndex()
                    || DesktopItemSourceLocks.isSlotLocked(player, currentSlot)
                    || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(currentSlot)
                    || currentSlot.isFake() && !isVanillaResultSlot(sourceMenu, source.reference().slotIndex())
                    || DesktopOutputSlots.consumesRecipe(sourceMenu, currentSlot)
                    || !currentSlot.hasItem()
                    || !currentSlot.mayPickup(player)
                    || !allowsQuickMoveRouting(sourceMenu, currentSlot, payload.targetKind())
                    || DesktopMenuBindings.repeatedQuickMoveLimit(sourceMenu, currentSlot, currentSlot.getItem()) <= 0
                    || !ItemStack.matches(source.stack(), currentSlot.getItem())) {
                    staleSource[0] = true;
                    break;
                }

                ItemStack before = currentSlot.getItem().copy();
                SlotSource slotSource = new SlotSource(
                    source.reference().sessionId(), sourceMenu, currentSlot, source.authorization().session()
                );
                int nativeTargetSlot = payload.targetKind() == DesktopPackets.QUICK_TARGET_SESSION
                    && isPlayerInventorySlot(player, currentSlot)
                    && DesktopMenuBindings.useNativeQuickMove(target.menu())
                        ? physicalSlotIndexInMenu(sourceMenu, currentSlot, target.menu())
                        : -1;
                if (nativeTargetSlot >= 0) {
                    clickGestureMenu(player, sessions, target.menu(), nativeTargetSlot);
                    nativeClickAttempted[0] = true;
                    moved[0] |= !ItemStack.matches(before, currentSlot.getItem());
                    continue;
                }
                if (usesNativeResultQuickMove(payload.targetKind(), slotSource, source.reference().slotIndex())) {
                    clickGestureMenu(player, sessions, sourceMenu, source.reference().slotIndex());
                    nativeClickAttempted[0] = true;
                    moved[0] |= !ItemStack.matches(before, currentSlot.getItem());
                    continue;
                }
                if (nativeQuickMove) {
                    // StorageContainerMenuBase.clicked performs its upgrade bookkeeping and owns
                    // repeated crafting/block-converter quick moves. Calling quickMoveStack skips both.
                    clickGestureMenu(player, sessions, sourceMenu, source.reference().slotIndex());
                    nativeClickAttempted[0] = true;
                    moved[0] |= !ItemStack.matches(before, currentSlot.getItem());
                    continue;
                }
                List<Slot> targets = new ArrayList<>(quickMoveTargets(
                    player, sessions, slotSource, payload.targetKind(), payload.target().sessionId()
                ));
                targets.removeIf(slot -> DesktopItemSourceLocks.isSlotLocked(player, slot));
                moved[0] |= moveSlotStack(
                    player, sessions, slotSource, target.menu(), targets, quickMoveWork
                );
            }

            if (staleSource[0]) {
                resyncGesture(player, sessions);
            } else if (moved[0] || nativeClickAttempted[0]) {
                broadcastGesture(player, sessions);
            } else {
                syncCarried(player, sessions);
            }
        })) {
            return;
        }

        if (staleSource[0]) {
            DesktopDebug.trace(
                "server quick move all stopped player={} sourceSession={} reason=source-changed-during-batch",
                player.getName().getString(), sourceSession
            );
            return;
        }

        if (moved[0]) {
            DesktopDebug.trace(
                "server quick move all player={} sourceSession={} sources={} targetKind={} targetSession={}",
                player.getName().getString(), sourceSession, sources.size(), payload.targetKind(), payload.target().sessionId()
            );
        }
    }

    private static void selectBundleItem(ServerPlayer player, DesktopBundleSelectPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) return;
        DesktopSlotReference target = payload.target();
        SessionAuthorization owner = authorizeMenu(player, sessions, payload.connectionNonce(), target.sessionId(),
            target.sessionToken(), target.stateId(), DesktopPackets.CAP_MULTI_MENU_GESTURES, "bundle-select");
        if (owner == null) return;
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "bundle-select", 1.0D)) {
            resyncGesture(player, sessions);
            return;
        }
        Slot slot = DesktopMenuBindings.slot(owner.menu(), target.slotIndex());
        var adapter = slot == null || slot.isFake() ? null : ItemSelections.authorize(
            player, owner.menu(), target.slotIndex(), slot, payload.selectedItemIndex());
        if (adapter == null) {
            resyncGesture(player, sessions);
            return;
        }
        runGestureMutation(player, sessions, "bundle-select", () -> {
            withMenuNetworkSession(player, sessions, owner.menu(), () -> {
                adapter.select(player, slot.getItem(), payload.selectedItemIndex());
                slot.setChanged();
            });
            broadcastGesture(player, sessions);
        });
    }

    private static @Nullable List<AuthorizedSlot> authorizeGestureSlots(
        ServerPlayer player,
        PlayerSessions sessions,
        long connectionNonce,
        List<DesktopSlotReference> references,
        String operation
    ) {
        LinkedHashMap<Integer, SessionAuthorization> authorizations = new LinkedHashMap<>();
        LinkedHashMap<Integer, DesktopSlotReference> sessionReferences = new LinkedHashMap<>();
        List<AuthorizedSlot> slots = new ArrayList<>(references.size());
        for (DesktopSlotReference reference : references) {
            DesktopSlotReference existing = sessionReferences.get(reference.sessionId());
            if (existing != null
                && (existing.sessionToken() != reference.sessionToken() || existing.stateId() != reference.stateId())) {
                DesktopDebug.trace("server {} dropped player={} session={} reason=inconsistent-auth", operation, player.getName().getString(), reference.sessionId());
                return null;
            }
            SessionAuthorization authorization = authorizations.get(reference.sessionId());
            if (authorization == null) {
                authorization = authorizeMenu(
                    player, sessions, connectionNonce, reference.sessionId(), reference.sessionToken(),
                    reference.stateId(), DesktopPackets.CAP_MULTI_MENU_GESTURES, operation
                );
                if (authorization == null) {
                    return null;
                }
                authorizations.put(reference.sessionId(), authorization);
                sessionReferences.put(reference.sessionId(), reference);
            }
            Slot slot = DesktopMenuBindings.slot(authorization.menu(), reference.slotIndex());
            if (slot == null) {
                DesktopDebug.trace("server {} dropped player={} session={} slot={} reason=out-of-range", operation, player.getName().getString(), reference.sessionId(), reference.slotIndex());
                return null;
            }
            slots.add(new AuthorizedSlot(reference, authorization, slot));
        }
        return slots;
    }

    private static @Nullable LinkedHashMap<Integer, SessionAuthorization> authorizeGestureSessions(
        ServerPlayer player,
        PlayerSessions sessions,
        long connectionNonce,
        List<DesktopSessionReference> references,
        String operation
    ) {
        LinkedHashMap<Integer, SessionAuthorization> authorizations = new LinkedHashMap<>();
        for (DesktopSessionReference reference : references) {
            SessionAuthorization authorization = authorizeMenu(
                player, sessions, connectionNonce, reference.sessionId(), reference.sessionToken(),
                reference.stateId(), DesktopPackets.CAP_MULTI_MENU_GESTURES, operation
            );
            if (authorization == null) {
                return null;
            }
            authorizations.put(reference.sessionId(), authorization);
        }
        return authorizations;
    }

    private static int saturatingAdd(int first, int second) {
        long result = (long) first + second;
        return result >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) Math.max(0L, result);
    }

    private static void broadcastGesture(ServerPlayer player, PlayerSessions sessions) {
        sessions.broadcastAll(player);
        syncCarried(player, sessions);
    }

    private static void resyncGesture(ServerPlayer player, PlayerSessions sessions) {
        try {
            syncPlayerMenu(player);
        } catch (RuntimeException exception) {
            DesktopDebug.warn(
                "server gesture player-menu resync failed player={} reason={}",
                player.getName().getString(),
                exception.toString()
            );
        }
        for (Session session : List.copyOf(sessions.sessions.values())) {
            try {
                withNetworkSession(player, session, session.menu::sendAllDataToRemote);
            } catch (RuntimeException exception) {
                DesktopDebug.warn(
                    "server gesture session resync failed player={} session={} reason={}",
                    player.getName().getString(),
                    session.sessionId,
                    exception.toString()
                );
            }
        }
        try {
            syncCarried(player, sessions);
        } catch (RuntimeException exception) {
            DesktopDebug.warn(
                "server gesture carried resync failed player={} reason={}",
                player.getName().getString(),
                exception.toString()
            );
        }
    }

    private static boolean runGestureMutation(
        ServerPlayer player,
        PlayerSessions sessions,
        String operation,
        Runnable mutation
    ) {
        return runGestureMutation(player, sessions, operation, mutation, () -> {
        });
    }

    private static boolean runGestureMutation(
        ServerPlayer player,
        PlayerSessions sessions,
        String operation,
        Runnable mutation,
        Runnable rollback
    ) {
        try {
            mutation.run();
            return true;
        } catch (RuntimeException exception) {
            try {
                rollback.run();
            } catch (RuntimeException rollbackException) {
                if (exception != rollbackException) exception.addSuppressed(rollbackException);
                DesktopDebug.warn(
                    "server {} rollback failed player={} reason={}",
                    operation,
                    player.getName().getString(),
                    rollbackException.toString()
                );
            }
            recoverGesture(player, sessions, operation, exception);
            return false;
        }
    }

    private static void recoverGesture(
        ServerPlayer player,
        PlayerSessions sessions,
        String operation,
        RuntimeException exception
    ) {
        DesktopDebug.warn(
            "server {} failed player={} reason={}",
            operation,
            player.getName().getString(),
            exception.toString()
        );
        try {
            clearDetachedCarried(sessions);
        } catch (RuntimeException clearException) {
            DesktopDebug.warn(
                "server {} detached cursor reset failed player={} reason={}",
                operation,
                player.getName().getString(),
                clearException.toString()
            );
        }
        resyncGesture(player, sessions);
    }

    /** Invokes QUICK_MOVE through the owning menu so mod overrides retain their bookkeeping. */
    private static void clickGestureMenu(
        ServerPlayer player,
        PlayerSessions sessions,
        AbstractContainerMenu menu,
        int slotIndex
    ) {
        ItemStack carriedBefore = player.inventoryMenu.getCarried().copy();
        boolean committedCarried = false;
        try {
            menu.setCarried(carriedBefore.copy());
            withMenuNetworkSession(player, sessions, menu, () -> quickMoveFromMenu(player, menu, slotIndex));
            player.inventoryMenu.setCarried(menu.getCarried().copy());
            committedCarried = true;
        } finally {
            if (!committedCarried) {
                player.inventoryMenu.setCarried(carriedBefore);
            }
            clearDetachedCarried(sessions);
        }
    }

    private static void quickMoveFromMenu(ServerPlayer player, AbstractContainerMenu menu, int slotIndex) {
        Slot result = DesktopMenuBindings.slot(menu, slotIndex);
        if (result == null || result.getItem().getCount() <= 1 || isVanillaResultSlot(menu, slotIndex)
            || !DesktopOutputSlots.recipeResult(menu, result) || DesktopMenuBindings.useNativeQuickMove(menu)) {
            menu.clicked(slotIndex, 0, ClickType.QUICK_MOVE, player);
            return;
        }
        // AbstractContainerMenu.clicked repeats quickMoveStack internally. Converters like
        // Sawmill spend a whole ingredient even when only one plank fits. Check each batch
        // against the player slots exposed by this menu, then let the mod do the craft.
        List<Slot> targets = new ArrayList<>();
        long seen = 0;
        for (Slot slot : menu.slots) {
            if (!isPlayerInventorySlot(player, slot)) continue;
            int index = slot.getContainerSlot();
            if (index < 0 || index >= net.minecraft.world.entity.player.Inventory.INVENTORY_SIZE
                || (seen & (1L << index)) != 0 || DesktopMenuBindings.isVirtualSlot(menu, slot)) continue;
            seen |= 1L << index;
            targets.add(slot);
        }
        ItemStack first = result.getItem().copy();
        int limit = Math.min(targets.size() * first.getMaxStackSize(),
            DesktopMenuBindings.repeatedQuickMoveLimit(menu, result, first));
        for (int n = 0; n < limit && ItemStack.isSameItemSameComponents(first, result.getItem()); n++) {
            if (!result.isActive() || !result.mayPickup(player) || DesktopItemSourceLocks.isSlotLocked(player, result)
                || !craftOutputFits(player, menu, result.getItem(), targets)
                || menu.quickMoveStack(player, slotIndex).isEmpty()) break;
        }
    }

    private static void clickQuickMoveMenu(
        ServerPlayer player,
        PlayerSessions sessions,
        AbstractContainerMenu menu,
        int slotIndex,
        ItemStack carriedBefore
    ) {
        if (!carriedBefore.isEmpty()) {
            setSharedCarried(player, sessions, ItemStack.EMPTY);
        }
        try {
            clickGestureMenu(player, sessions, menu, slotIndex);
        } finally {
            if (!carriedBefore.isEmpty()) {
                setSharedCarried(player, sessions, carriedBefore);
            }
        }
    }

    private static void carried(ServerPlayer player, DesktopCarriedPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || authorizeMenu(
            player, sessions, payload.connectionNonce(), DesktopPackets.PLAYER_MENU_SESSION,
            payload.playerSessionToken(), payload.stateId(), 0L, "carried"
        ) == null) {
            DesktopDebug.trace("server carried dropped player={} reason=not-ready stack={}", player.getName().getString(), payload.carried());
            return;
        }
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "carried", 1.0D)) {
            syncCarried(player, sessions);
            return;
        }

        if (!player.hasInfiniteMaterials()) {
            DesktopDebug.trace("server carried dropped player={} reason=not-creative stack={} serverCarried={}", player.getName().getString(), payload.carried(), player.inventoryMenu.getCarried());
            syncCarried(player, sessions);
            return;
        }

        ItemStack carried = payload.carried().copy();
        player.inventoryMenu.setCarried(carried.copy());
        for (Session session : sessions.sessions.values()) {
            session.menu.setCarried(ItemStack.EMPTY);
        }
        DesktopDebug.trace("server carried sync player={} stack={}", player.getName().getString(), carried);
        syncCarried(player, sessions);
    }

    private static @Nullable SessionAuthorization authorizeQuickMoveSide(
        ServerPlayer player, PlayerSessions sessions, DesktopQuickMovePayload move, int sessionId,
        long token, int revision, String operation
    ) {
        boolean fromPlayer = move.sourceSessionId() == DesktopPackets.PLAYER_MENU_SESSION;
        if (sessionId == DesktopPackets.PLAYER_MENU_SESSION
                && (!fromPlayer || move.targetKind() == DesktopPackets.QUICK_TARGET_SESSION)
                && revision != player.inventoryMenu.getStateId()
                && sessions.playerClickSnapshots.permitsQuickMove(revision, move.sourceSlotIndex(), fromPlayer,
                    player.inventoryMenu.slots, player.inventoryMenu.getCarried(),
                    slot -> DesktopItemSourceLocks.isSlotLocked(player, slot), System.nanoTime())) {
            return authorizeSession(player, sessions, move.connectionNonce(), sessionId, token, 0L, true, operation);
        }
        return authorizeMenu(player, sessions, move.connectionNonce(), sessionId, token, revision, 0L, operation);
    }

    private static void quickMove(ServerPlayer player, DesktopQuickMovePayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            DesktopDebug.trace("server quick move dropped player={} sourceSession={} reason=not-ready", player.getName().getString(), payload.sourceSessionId());
            return;
        }
        if (payload.targetKind() < DesktopPackets.QUICK_TARGET_DEFAULT
            || payload.targetKind() > DesktopPackets.QUICK_TARGET_PLAYER_STORAGE
            || payload.targetKind() == DesktopPackets.QUICK_TARGET_SESSION
                && payload.targetSessionId() == payload.sourceSessionId()) {
            DesktopDebug.trace("server quick move dropped player={} sourceSession={} targetKind={} targetSession={} reason=invalid-target", player.getName().getString(), payload.sourceSessionId(), payload.targetKind(), payload.targetSessionId());
            return;
        }

        SessionAuthorization sourceAuthorization = authorizeQuickMoveSide(player, sessions, payload,
            payload.sourceSessionId(), payload.sourceSessionToken(), payload.sourceStateId(), "quick-move-source");
        if (sourceAuthorization == null) {
            return;
        }
        int authorizedTargetId = payload.targetKind() == DesktopPackets.QUICK_TARGET_SESSION
            ? payload.targetSessionId()
            : DesktopPackets.PLAYER_MENU_SESSION;
        SessionAuthorization targetAuthorization = authorizeQuickMoveSide(player, sessions, payload,
            authorizedTargetId, payload.targetSessionToken(), payload.targetStateId(), "quick-move-target");
        if (targetAuthorization == null) {
            return;
        }

        SlotSource source = resolveSlot(player, sessions, payload.sourceSessionId(), payload.sourceSlotIndex());
        if (source == null) {
            return;
        }
        if (DesktopFavorites.isFavorite(source.slot.getItem())) return;
        if (!allowsQuickMoveRouting(source.menu, source.slot, payload.targetKind())) {
            DesktopDebug.trace(
                "server quick move dropped player={} sourceSession={} sourceSlot={} reason=source-disallows-target",
                player.getName().getString(), payload.sourceSessionId(), payload.sourceSlotIndex()
            );
            resyncGesture(player, sessions);
            return;
        }
        if (DesktopItemSourceLocks.isSlotLocked(player, source.slot)) {
            DesktopDebug.trace("server quick move dropped player={} sourceSession={} sourceSlot={} reason=locked-item-source", player.getName().getString(), payload.sourceSessionId(), payload.sourceSlotIndex());
            syncPlayerMenu(player);
            return;
        }
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "quick-move", 1.0D)) {
            DesktopDebug.trace("server quick move dropped player={} sourceSession={} reason=player-state", player.getName().getString(), payload.sourceSessionId());
            resyncGesture(player, sessions);
            return;
        }

        ItemStack carriedBeforeQuickMove = player.inventoryMenu.getCarried().copy();
        if (!carriedBeforeQuickMove.isEmpty()) {
            DesktopDebug.trace(
                "server quick move treating carried as empty player={} sourceSession={} sourceSlot={} carried={}",
                player.getName().getString(),
                payload.sourceSessionId(),
                payload.sourceSlotIndex(),
                carriedBeforeQuickMove
            );
        }

        if (usesNativeResultQuickMove(payload.targetKind(), source, payload.sourceSlotIndex())) {
            DesktopDebug.trace(
                "server quick move vanilla result player={} sourceSession={} sourceSlot={} menu={}",
                player.getName().getString(),
                payload.sourceSessionId(),
                payload.sourceSlotIndex(),
                source.menu.getClass().getSimpleName()
            );
            runGestureMutation(player, sessions, "quick-move-result", () -> {
                clickQuickMoveMenu(player, sessions, source.menu, payload.sourceSlotIndex(), carriedBeforeQuickMove);
                broadcastGesture(player, sessions);
            });
            return;
        }

        if (payload.targetKind() == DesktopPackets.QUICK_TARGET_SESSION && payload.targetSessionId() != source.sessionId) {
            Session targetSession = sessions.sessions.get(payload.targetSessionId());
            if (quickMoveIntoNativeInventory(player, sessions, source, targetSession, carriedBeforeQuickMove)) {
                return;
            }
        }

        int nativeTargetSlot = payload.targetKind() == DesktopPackets.QUICK_TARGET_SESSION
            && isPlayerInventorySlot(player, source.slot)
            && DesktopMenuBindings.useNativeQuickMove(targetAuthorization.menu())
                ? physicalSlotIndexInMenu(source.menu, source.slot, targetAuthorization.menu())
                : -1;
        if (nativeTargetSlot >= 0) {
            runGestureMutation(player, sessions, "quick-move-native-target", () -> {
                clickQuickMoveMenu(player, sessions, targetAuthorization.menu(), nativeTargetSlot, carriedBeforeQuickMove);
                broadcastGesture(player, sessions);
            });
            return;
        }

        if (payload.targetKind() == DesktopPackets.QUICK_TARGET_DEFAULT
            && DesktopMenuBindings.useNativeQuickMove(source.menu)) {
            runGestureMutation(player, sessions, "quick-move-native", () -> {
                clickQuickMoveMenu(player, sessions, source.menu, payload.sourceSlotIndex(), carriedBeforeQuickMove);
                broadcastGesture(player, sessions);
            });
            return;
        }

        boolean[] moved = {false};
        if (!runGestureMutation(player, sessions, "quick-move", () -> {
            moved[0] = quickMoveToDestination(player, sessions, payload, source, sourceAuthorization, targetAuthorization);
            if (moved[0]) {
                broadcastGesture(player, sessions);
            }
        })) {
            return;
        }
        DesktopDebug.trace(
            "server quick move player={} sourceSession={} sourceSlot={} targetKind={} targetSession={} moved={}",
            player.getName().getString(),
            payload.sourceSessionId(),
            payload.sourceSlotIndex(),
            payload.targetKind(),
            payload.targetSessionId(),
            moved[0]
        );
    }

    /** A directed shift-click bypasses AbstractContainerMenu.clicked and its result repetition.
     * Run one paid take at a time. A plain modded output may also refill from onTake. */
    private static boolean quickMoveToDestination(
        ServerPlayer player, PlayerSessions sessions, DesktopQuickMovePayload payload, SlotSource source,
        SessionAuthorization from, SessionAuthorization to
    ) {
        QuickMoveWorkBudget budget = new QuickMoveWorkBudget(MAX_QUICK_MOVE_TRANSACTION_WORK);
        Slot slot = source.slot;
        if (source.menu instanceof AbstractFurnaceMenu || isPlayerInventorySlot(player, slot)
                || !(isVanillaResultSource(source, payload.sourceSlotIndex())
                    || DesktopOutputSlots.recipeResult(source.menu, slot) || DesktopOutputSlots.takeOnly(slot))) {
            List<Slot> targets = new ArrayList<>(quickMoveTargets(player, sessions, source, payload));
            targets.removeIf(target -> DesktopItemSourceLocks.isSlotLocked(player, target));
            return !targets.isEmpty() && moveSlotStack(player, sessions, source, to.menu(), targets, budget);
        }

        ItemStack first = slot.getItem().copy();
        int limit = Math.min(DesktopPackets.MAX_GESTURE_SLOTS,
            DesktopMenuBindings.repeatedQuickMoveLimit(source.menu, slot, first));
        int batches = 0;
        // Vanilla repeats crafting by item type. Recipes can stamp different components
        // on each output, so always plan and insert the actual stack for this take.
        boolean craftingOutput = slot instanceof net.minecraft.world.inventory.ResultSlot;
        while (batches < limit && slot.hasItem() && !DesktopFavorites.isFavorite(slot.getItem())
                && (craftingOutput ? ItemStack.isSameItem(first, slot.getItem())
                    : ItemStack.isSameItemSameComponents(first, slot.getItem()))) {
            if (!mayMutateInventory(player) || !recipeSessionLive(player, sessions, from)
                    || !recipeSessionLive(player, sessions, to)
                    || DesktopMenuBindings.slot(source.menu, payload.sourceSlotIndex()) != slot
                    || DesktopItemSourceLocks.isSlotLocked(player, slot)
                    || !allowsQuickMoveRouting(source.menu, slot, payload.targetKind())) break;
            // A callback may change the target layout, recipe, remaining inputs or stack capacity.
            // Reserve only the physical slots needed for this batch, even in very large storage.
            List<Slot> candidates = uniqueQuickMoveTargets(source, to.menu(), quickMoveTargets(player, sessions, source, payload));
            List<Slot> batch = contextualCraftTargets(player, to.menu(), slot.getItem(), candidates, Map.of());
            if (batch.isEmpty() || !moveSlotStack(player, sessions, source, to.menu(), batch, budget)) break;
            batches++;
            refreshDeferredCraftingResult(player, source);
        }
        return batches > 0;
    }

    /**
     * FastWorkbench defers grid updates until the end of the tick. Its native shift-click
     * reassembles between takes, but a transfer to another window bypasses that loop.
     * Recheck the real grid after each paid take, outside the committed transfer's rollback
     * scope. Use the existing menu synchronizer instead of a recipe packet with no session id.
     */
    private static void refreshDeferredCraftingResult(ServerPlayer player, SlotSource source) {
        var result = DesktopResultSlots.boundCraftingResult(source.menu, source.slot);
        if (result == null || !(source.menu.getSlot(1).container instanceof CraftingContainer grid)) return;
        var input = grid.asCraftInput();
        var level = player.level();
        var cached = result.getRecipeUsed();
        if (cached != null && cached.value() instanceof CraftingRecipe recipe && recipe.matches(input, level)) {
            result.setItem(0, recipe.assemble(input, player.registryAccess()));
            return;
        }
        var match = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        result.setRecipeUsed(match.orElse(null));
        result.setItem(0, match.map(holder -> holder.value().assemble(input, player.registryAccess())).orElse(ItemStack.EMPTY));
    }

    private static boolean mayMutateInventory(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator();
    }

    private static @Nullable SessionAuthorization authorizeSession(
        ServerPlayer player,
        PlayerSessions sessions,
        long connectionNonce,
        int sessionId,
        long sessionToken,
        long capability,
        boolean requireVisible,
        String operation
    ) {
        if (sessions.sessionWorld != null && sessions.sessionWorld != player.level()) return null;
        long requiredCapabilities = capability | capabilityForSession(sessionId);
        if (!sessions.authorizes(connectionNonce, requiredCapabilities)) {
            DesktopDebug.trace("server {} dropped player={} reason=connection-auth", operation, player.getName().getString());
            return null;
        }
        if (sessionId == DesktopPackets.PLAYER_MENU_SESSION) {
            if (sessionToken != sessions.playerSessionToken) {
                DesktopDebug.trace("server {} dropped player={} reason=player-token", operation, player.getName().getString());
                return null;
            }
            return new SessionAuthorization(sessionId, player.inventoryMenu, null, PLAYER_LINK_NODE);
        }
        Session session = sessions.sessions.get(sessionId);
        if (session == null || session.sessionToken != sessionToken || (requireVisible && !session.visibleToClient)) {
            DesktopDebug.trace("server {} dropped player={} session={} reason=session-auth", operation, player.getName().getString(), sessionId);
            return null;
        }
        if (!sessions.validForAction(player, session)) {
            if (sessions.owns(session)) sessions.close(player, sessionId, true);
            return null;
        }
        if (requireVisible && !session.visibleToClient) return null;
        String linkNode = session.sourceKey.isBlank() ? "session:" + session.sessionId : session.sourceKey;
        return new SessionAuthorization(sessionId, session.menu, session, linkNode);
    }

    private static boolean preauthorizesSession(
        PlayerSessions sessions,
        long connectionNonce,
        int sessionId,
        long sessionToken,
        long capability,
        boolean requireVisible
    ) {
        long requiredCapabilities = capability | capabilityForSession(sessionId);
        if (!sessions.authorizes(connectionNonce, requiredCapabilities)) {
            return false;
        }
        if (sessionId == DesktopPackets.PLAYER_MENU_SESSION) {
            return sessionToken == sessions.playerSessionToken;
        }
        Session session = sessions.sessions.get(sessionId);
        return session != null
            && session.sessionToken == sessionToken
            && (!requireVisible || session.visibleToClient);
    }

    private static long capabilityForSession(int sessionId) {
        return sessionId == DesktopPackets.PLAYER_MENU_SESSION
            ? DesktopProtocol.CAP_INVENTORY_TOPOLOGY
            : DesktopProtocol.CAP_CUSTOM_WINDOWS;
    }

    private static @Nullable SessionAuthorization authorizeMenu(
        ServerPlayer player,
        PlayerSessions sessions,
        long connectionNonce,
        int sessionId,
        long sessionToken,
        int expectedStateId,
        long capability,
        String operation
    ) {
        SessionAuthorization authorization = authorizeSession(
            player, sessions, connectionNonce, sessionId, sessionToken, capability, true, operation
        );
        if (authorization == null) {
            return null;
        }
        if (authorization.menu().getStateId() != expectedStateId
            && !authorizedHoverCleanupState(player, sessions, connectionNonce, sessionId, sessionToken, expectedStateId, authorization.menu())) {
            DesktopDebug.trace(
                "server {} dropped player={} session={} reason=state-id expected={} actual={}",
                operation, player.getName().getString(), sessionId, expectedStateId, authorization.menu().getStateId()
            );
            if (sessions.allowResync(player, operation)) {
                if (authorization.session() == null) {
                    syncPlayerMenu(player);
                } else {
                    withNetworkSession(player, authorization.session(), authorization.menu()::sendAllDataToRemote);
                }
                syncCarried(player, sessions);
            }
            return null;
        }
        return authorization;
    }

    private static void purchaseInventorySlot(ServerPlayer player, InventorySlotPurchasePayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null
            || authorizeMenu(
                player, sessions, payload.connectionNonce(), DesktopPackets.PLAYER_MENU_SESSION,
                payload.playerSessionToken(), payload.stateId(), DesktopProtocol.CAP_INVENTORY_TOPOLOGY,
                "inventory-slot-purchase"
            ) == null
            || !mayMutateInventory(player)
            || !sessions.allowOperation(player, "inventory-slot-purchase", 1.0D)) {
            DesktopDebug.trace("server inventory slot purchase dropped player={} reason=unauthorized", player.getName().getString());
            return;
        }
        InventoryExpansion.tryPurchase(player);
    }

    private static boolean quickMoveIntoNativeInventory(ServerPlayer player, PlayerSessions sessions, SlotSource source,
                                                        @Nullable Session target, ItemStack carried) {
        if (target == null || !target.visibleToClient || !sessions.validForAction(player, target)
                || target.menuType() == null || !source.slot.hasItem()
                || !DesktopMenuBindings.isPlayerInventorySlot(source.menu, source.slot, player.getInventory())) return false;

        return PhysicalPlayerInventory.dispatchQuickMove(target.menu, player.getInventory(), source.physicalIndex(),
                index -> runGestureMutation(player, sessions, "quick-move-native-inventory", () -> {
                    try {
                        if (!carried.isEmpty()) setSharedCarried(player, sessions, ItemStack.EMPTY);
                        withNetworkSession(player, target, () -> target.menu.quickMoveStack(player, index));
                    } finally {
                        if (!carried.isEmpty()) setSharedCarried(player, sessions, carried);
                    }
                    broadcastGesture(player, sessions);
                }));
    }

    private static boolean isVanillaResultSource(SlotSource source, int slotIndex) {
        return isVanillaResultSlot(source.menu, slotIndex);
    }

    private static boolean isVanillaResultSlot(AbstractContainerMenu menu, int slotIndex) {
        if (menu instanceof InventoryMenu) {
            return slotIndex == 0;
        }
        if (menu instanceof CraftingMenu) {
            return slotIndex == 0;
        }
        if (menu instanceof AbstractFurnaceMenu) {
            return slotIndex == AbstractFurnaceMenu.RESULT_SLOT;
        }
        if (menu instanceof AnvilMenu) {
            return slotIndex == AnvilMenu.RESULT_SLOT;
        }
        if (menu instanceof CartographyTableMenu) {
            return slotIndex == CartographyTableMenu.RESULT_SLOT;
        }
        if (menu instanceof GrindstoneMenu) {
            return slotIndex == GrindstoneMenu.RESULT_SLOT;
        }
        if (menu instanceof LoomMenu) {
            return slotIndex == 3;
        }
        if (menu instanceof DesktopMerchantAccess) {
            return slotIndex == MERCHANT_RESULT_SLOT;
        }
        if (menu instanceof SmithingMenu) {
            return slotIndex == SmithingMenu.RESULT_SLOT;
        }
        if (menu instanceof StonecutterMenu) {
            return slotIndex == StonecutterMenu.RESULT_SLOT;
        }
        return false;
    }

    private static boolean usesNativeResultQuickMove(int targetKind, SlotSource source, int slotIndex) {
        // These result menus move their output to the player's storage slots. Native
        // handling retains recipe repetition, recipe consumption, experience and item statistics.
        return (targetKind == DesktopPackets.QUICK_TARGET_DEFAULT
            || targetKind == DesktopPackets.QUICK_TARGET_PLAYER_STORAGE && !(source.menu instanceof CraftingMenu || source.menu instanceof InventoryMenu))
            && (isVanillaResultSource(source, slotIndex)
                || !source.slot.isFake() && DesktopOutputSlots.recipeResult(source.menu, source.slot)
                    && source.menu.slots.stream().anyMatch(slot -> slot.container instanceof net.minecraft.world.entity.player.Inventory));
    }

    private static void button(ServerPlayer player, DesktopButtonPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            DesktopDebug.trace("server button dropped player={} session={} button={} reason=not-ready", player.getName().getString(), payload.sessionId(), payload.buttonId());
            return;
        }
        SessionAuthorization authorization = authorizeMenu(
            player, sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(),
            payload.stateId(), 0L, "button"
        );
        Session session = authorization == null ? null : authorization.session();
        if (session == null) {
            return;
        }
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "button", 1.0D)) {
            DesktopDebug.trace("server button dropped player={} session={} reason=player-state", player.getName().getString(), payload.sessionId());
            resyncGesture(player, sessions);
            return;
        }

        ItemStack carriedBefore = player.inventoryMenu.getCarried().copy();
        boolean committedCarried = false;
        boolean clicked;
        try {
            session.menu.setCarried(carriedBefore.copy());
            if (session.menu instanceof CrafterMenu crafterMenu) {
                int slotId = payload.buttonId() & ~CRAFTER_SLOT_STATE_ENABLED_FLAG;
                boolean enabled = (payload.buttonId() & CRAFTER_SLOT_STATE_ENABLED_FLAG) != 0;
                clicked = slotId >= 0 && slotId < CRAFTER_INPUT_SLOT_COUNT;
                if (clicked) {
                    Slot slot = crafterMenu.getSlot(slotId);
                    clicked = enabled || (!slot.hasItem() && crafterMenu.getCarried().isEmpty());
                    if (clicked) {
                        crafterMenu.setSlotState(slotId, enabled);
                    }
                }
            } else if (session.menu instanceof BeaconMenu beaconMenu) {
                clicked = applyBeaconButton(beaconMenu, payload.buttonId());
            } else if (session.menu instanceof DesktopMerchantAccess merchantMenu) {
                clicked = payload.buttonId() >= 0 && payload.buttonId() < merchantMenu.desktopOffers().size();
                if (clicked) {
                    merchantMenu.desktopSelect(payload.buttonId());
                    merchantMenu.desktopMovePayment(payload.buttonId());
                }
            } else {
                clicked = session.menu.clickMenuButton(player, payload.buttonId());
            }
            player.inventoryMenu.setCarried(session.menu.getCarried().copy());
            committedCarried = true;
        } catch (RuntimeException exception) {
            player.inventoryMenu.setCarried(carriedBefore.copy());
            throw exception;
        } finally {
            if (!committedCarried) {
                player.inventoryMenu.setCarried(carriedBefore.copy());
            }
            clearDetachedCarried(sessions);
        }

        DesktopDebug.trace(
            "server button player={} session={} button={} clicked={}",
            player.getName().getString(),
            payload.sessionId(),
            payload.buttonId(),
            clicked
        );
        if (clicked) {
            broadcastGesture(player, sessions);
        } else {
            resyncGesture(player, sessions);
        }
    }

    private static void recipeHover(ServerPlayer player, DesktopPackets.DesktopRecipeHoverPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) return;
        RecipeHover current = sessions.recipeHover;
        if (payload.action() == DesktopPackets.RECIPE_HOVER_END) {
            // Cleanup remains possible with an obsolete menu state id, but still requires the
            // authenticated connection and the exact epoch which owns the borrowed stacks.
            if (current != null && current.epoch == payload.epoch() && current.sessionId == payload.sessionId()) endRecipeHover(player, sessions);
            return;
        }
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "recipe-hover", 1.0D)
            || !player.inventoryMenu.getCarried().isEmpty()) return;
        SessionAuthorization authorization = authorizeMenu(player, sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(),
            payload.stateId(), DesktopProtocol.CAP_RECIPE_TRANSFER, "recipe-hover");
        if (authorization == null || !(authorization.menu() instanceof RecipeBookMenu<?, ?> || authorization.menu() instanceof AbstractFurnaceMenu)) return;
        if (current == null || current.epoch != payload.epoch() || current.sessionId != payload.sessionId()) {
            if (payload.action() != DesktopPackets.RECIPE_HOVER_BEGIN) return;
            if (!endRecipeHover(player, sessions)) return;
            current = new RecipeHover(payload.sessionId(), payload.epoch(), authorization.menu(), sessions.lifecycleTicks);
            if (!clearRecipeHoverSlots(player, sessions, current, true)) {
                send(player, new DesktopPackets.DesktopRecipeHoverStatePayload(sessions.connectionNonce, current.sessionId, current.epoch, false, null, List.of()));
                return;
            }
            sessions.recipeHover = current;
        }
        current.touchedTick = sessions.lifecycleTicks;
        if (payload.action() == DesktopPackets.RECIPE_HOVER_UPDATE && !Objects.equals(current.recipeIndex, payload.recipeIndex())) {
            restoreRecipeHoverIngredients(player, sessions, current);
            current.recipeIndex = payload.recipeIndex();
            stageRecipeHover(player, sessions, current);
        }
        sendRecipeHoverState(player, sessions, current);
        broadcastGesture(player, sessions);
    }

    /** Clears only owned slots. A crafting result is derived and disappears with its inputs. */
    private static boolean clearRecipeHoverSlots(ServerPlayer player, PlayerSessions sessions, RecipeHover hover, boolean includeOutput) {
        List<Slot> inputs = recipeHoverInputSlots(hover.menu);
        List<Slot> owned = new ArrayList<>(inputs);
        Slot output = includeOutput && hover.menu instanceof AbstractFurnaceMenu ? hover.menu.getSlot(2) : null;
        if (output != null) owned.add(output);
        if (owned.stream().allMatch(slot -> slot.getItem().isEmpty())) return true;
        Set<Slot> excluded = new HashSet<>(owned);
        if (hover.menu instanceof AbstractFurnaceMenu) { excluded.add(hover.menu.getSlot(1)); excluded.add(hover.menu.getSlot(2)); }
        var storage = new LinkedHashMap<Slot, AbstractContainerMenu>();
        contextualRecipeSourcePool(player, sessions, hover.menu, excluded, storage);
        var planned = planRecipeHoverClear(player, owned, storage);
        if (planned == null) return false;
        ItemStack[] extracted = {ItemStack.EMPTY};
        return runGestureMutation(player, sessions, "recipe-hover-clear", () -> {
            // Storage accepts its stacks before we remove the furnace result. Only a verified
            // transfer earns the native result slot's statistics, recipe awards and XP.
            boolean committed = planned.commit((slot, stack) ->
                withMenuNetworkSession(player, sessions, storage.getOrDefault(slot, hover.menu), () -> {
                    if (slot == output) {
                        ItemStack before = slot.getItem().copy();
                        extracted[0] = slot.remove(before.getCount());
                        if (!ItemStack.matches(before, extracted[0]))
                            throw new IllegalStateException("Furnace output changed during hover clear");
                    } else RecipeVariant.write(slot, stack);
                }));
            if (!committed) throw new IllegalStateException("Recipe hover clear became stale");
            if (output != null && !extracted[0].isEmpty())
                withMenuNetworkSession(player, sessions, hover.menu, () -> output.onTake(player, extracted[0]));
        });
    }

    /** Plan all displaced items before clearing any slot. Each destination uses its own menu's storage limit. */
    static @Nullable Simulation planRecipeHoverClear(ServerPlayer player, List<Slot> owned,
            Map<Slot, AbstractContainerMenu> storage) {
        var planned = new Simulation(List.copyOf(storage.keySet()), owned);
        var capacity = returnCapacity(storage);
        for (Slot slot : owned) {
            ItemStack displaced = planned.targetStacks().get(slot);
            if (displaced.isEmpty()) continue;
            if (DesktopFavorites.isFavorite(displaced)
                || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot)
                || !slot.mayPickup(player) || DesktopItemSourceLocks.isSlotLocked(player, slot)) return null;
            if (!RecipeTransfer.insert(storage.keySet(), planned.sourceStacks(), displaced, capacity)) return null;
            planned.targetStacks().put(slot, ItemStack.EMPTY);
        }
        return planned;
    }

    private static List<Slot> recipeHoverInputSlots(AbstractContainerMenu menu) {
        return menu instanceof RecipeBookMenu<?, ?> crafting && !(menu instanceof AbstractFurnaceMenu) ? contextualCraftingGrid(crafting) : List.of(menu.getSlot(0));
    }

    private static void stageRecipeHover(ServerPlayer player, PlayerSessions sessions, RecipeHover hover) {
        hover.ghosts = List.of();
        if (hover.recipeIndex == null) return;
        MinecraftServer server = player.level().getServer();
        var display=server==null?null:server.getRecipeManager().byKey(hover.recipeIndex).orElse(null);
        if(display==null || !player.getRecipeBook().contains(display) || display.value().isSpecial())return;
        List<HoverRequirement> requirements=new ArrayList<>();
        if((hover.menu instanceof CraftingMenu || hover.menu instanceof InventoryMenu) && display.value() instanceof CraftingRecipe recipe) {
            RecipeBookMenu<?, ?> crafting=(RecipeBookMenu<?, ?>)hover.menu;
            List<net.minecraft.world.item.crafting.Ingredient> ingredients=contextualRecipeGrid(crafting,recipe);
            if(ingredients.isEmpty())return;
            List<Slot> grid=contextualCraftingGrid(crafting);
            for(int i=0;i<ingredients.size();i++)if(!ingredients.get(i).isEmpty())requirements.add(new HoverRequirement(grid.get(i),ingredients.get(i)));
        } else if(hover.menu instanceof AbstractFurnaceMenu furnace && display.value() instanceof net.minecraft.world.item.crafting.AbstractCookingRecipe recipe
                && contextualCookingTypeMatches(furnace,recipe) && !recipe.getIngredients().isEmpty()) {
            requirements.add(new HoverRequirement(furnace.getSlot(0),recipe.getIngredients().getFirst()));
        } else return;
        if (requirements.isEmpty() || requirements.size() > 9) return;
        // Explicitly committed cooking/crafting leftovers are owned, not borrowed. Move them
        // into storage before the next hover without changing or clearing furnace fuel.
        if (recipeHoverInputSlots(hover.menu).stream().anyMatch(Slot::hasItem) && !clearRecipeHoverSlots(player, sessions, hover, false)) return;
        List<Slot> grid = recipeHoverInputSlots(hover.menu);
        Set<Slot> excluded = new HashSet<>(grid);
        if (hover.menu instanceof AbstractFurnaceMenu) { excluded.add(hover.menu.getSlot(1)); excluded.add(hover.menu.getSlot(2)); }
        List<Slot> sources = contextualRecipeSourceSlots(player, sessions, hover.menu, excluded);
        boolean[] available = new boolean[requirements.size()];
        for (int row = 0; row < requirements.size(); row++) {
            HoverRequirement requirement = requirements.get(row);
            available[row] = com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(requirement.target) && !requirement.target.isFake() && requirement.target.mayPickup(player)
                && !DesktopItemSourceLocks.isSlotLocked(player, requirement.target);
        }
        int[] counts = new int[sources.size()];
        for (int i = 0; i < counts.length; i++) counts[i] = sources.get(i).getItem().getCount();
        int[] assignment = com.salts_inventory_update.internal.desktop.PartialRecipeAllocation.allocate(
            requirements.size(), counts, (row, source) -> {
                if (!available[row]) return false;
                HoverRequirement requirement = requirements.get(row);
                ItemStack stack = sources.get(source).getItem();
                return !stack.isEmpty() && contextualUsable(stack) && requirement.ingredient.test(stack)
                    && ContextualCookingAvailability.acceptsOne(requirement.target, stack, 0);
            });
        List<HoverPlacement> placements = new ArrayList<>();
        List<DesktopPackets.RecipeHoverGhost> ghosts = new ArrayList<>();
        var borrowed = java.util.Arrays.stream(assignment).filter(i -> i >= 0).distinct().mapToObj(sources::get).toList();
        var planned = new Simulation(borrowed, grid);
        for (int r = 0; r < requirements.size(); r++) {
            HoverRequirement requirement = requirements.get(r);
            if (assignment[r] < 0) {
                ItemStack example = requirement.ingredient.getItems().length==0?ItemStack.EMPTY:requirement.ingredient.getItems()[0].copy();
                if (!example.isEmpty()) ghosts.add(new DesktopPackets.RecipeHoverGhost(requirement.target.index, example));
                continue;
            }
            Slot origin = sources.get(assignment[r]);
            ItemStack stock = planned.sourceStacks().get(origin);
            if (stock.isEmpty() || !planned.targetStacks().get(requirement.target).isEmpty()) return;
            ItemStack item = stock.copyWithCount(1);
            stock.shrink(1);
            planned.targetStacks().put(requirement.target, item);
            placements.add(new HoverPlacement(requirement.target, origin, item, cookingCounter(requirement.target), null));
        }
        boolean applied = runGestureMutation(player, sessions, "recipe-hover-stage", () ->
            withMenuNetworkSession(player, sessions, hover.menu, () -> {
                if (!planned.commit()) throw new IllegalStateException("Recipe hover staging became stale");
            }));
        if (applied) {
            for (HoverPlacement placement : placements) hover.placements.add(new HoverPlacement(placement.target, placement.origin,
                placement.item, placement.cookingCounter, placement.target.getItem()));
            hover.ghosts = List.copyOf(ghosts);
        }
    }

    private static void restoreRecipeHoverIngredients(ServerPlayer player, PlayerSessions sessions, RecipeHover hover) {
        // Detach before callbacks can re-enter cleanup. A broken notification must not
        // strand the rest of a borrowed grid. Report failures after every return attempt.
        var placements = List.copyOf(hover.placements);
        hover.placements.clear();
        hover.ghosts = List.of();
        try (SessionCleanup cleanup = new SessionCleanup()) {
            for (HoverPlacement placement : placements)
                cleanup.attempt(() -> restoreRecipeHoverIngredient(player, sessions, hover, placement, cleanup));
        }
    }

    private static void restoreRecipeHoverIngredient(ServerPlayer player, PlayerSessions sessions,
            RecipeHover hover, HoverPlacement placement, SessionCleanup cleanup) {
        // Only withdraw the surviving borrowed variant. Cooking may have consumed it or
        // crafting may have replaced it with a recipe remainder, which must stay owned.
        ItemStack current = placement.target.getItem();
        if (current.isEmpty() || current != placement.stackIdentity || !ItemStack.isSameItemSameComponents(current, placement.item)
            || placement.cookingCounter >= 0 && cookingCounter(placement.target) != placement.cookingCounter) return;
        ItemStack returning = withdrawHoverIngredient(placement, current.getCount(), cleanup);
        if (returning.isEmpty()) return;
        try {
            cleanup.attempt(placement.target::setChanged);
            cleanup.attempt(() -> {
                var origin = hoverOriginMenu(player, sessions, placement.origin);
                if (origin != null) withMenuNetworkSession(player, sessions, origin,
                    () -> insertHoverReturn(origin, placement.origin, returning));
            });
            if (returning.isEmpty()) return;
            Set<Slot> excluded = new HashSet<>(recipeHoverInputSlots(hover.menu));
            if (hover.menu instanceof AbstractFurnaceMenu) { excluded.add(hover.menu.getSlot(1)); excluded.add(hover.menu.getSlot(2)); }
            var storage = new LinkedHashMap<Slot, AbstractContainerMenu>();
            contextualRecipeSourcePool(player, sessions, hover.menu, excluded, storage);
            for (var entry : storage.entrySet()) {
                if (entry.getKey() == placement.origin) continue;
                cleanup.attempt(() -> withMenuNetworkSession(player, sessions, entry.getValue(),
                    () -> insertHoverReturn(entry.getValue(), entry.getKey(), returning)));
                if (returning.isEmpty()) break;
            }
        } finally {
            // A failing destination must not discard a unit already removed from the grid.
            if (!returning.isEmpty()) player.drop(returning.copy(), false, false);
        }
    }

    private static ItemStack withdrawHoverIngredient(HoverPlacement placement, int before, SessionCleanup cleanup) {
        int requested = Math.min(before, placement.item.getCount());
        ItemStack[] removed = {ItemStack.EMPTY};
        cleanup.attempt(() -> removed[0] = placement.target.remove(requested));

        // A crafting grid calls slotsChanged after splitting the stack but before returning it.
        // Use the actual decrease even when a slot throws or misreports its extraction.
        ItemStack after = placement.target.getItem();
        if (!after.isEmpty() && !ItemStack.isSameItemSameComponents(after, placement.item)) {
            // A replacement is not proof of removal. Only accept a real matching return.
            return ItemStack.isSameItemSameComponents(removed[0], placement.item)
                ? removed[0].copyWithCount(Math.min(requested, removed[0].getCount())) : ItemStack.EMPTY;
        }
        int lost = Math.min(requested, before - after.getCount());
        if (removed[0] != after && lost == removed[0].getCount() && ItemStack.isSameItemSameComponents(removed[0], placement.item))
            return removed[0];
        return lost > 0 ? placement.item.copyWithCount(lost) : ItemStack.EMPTY;
    }

    private static @Nullable AbstractContainerMenu hoverOriginMenu(ServerPlayer player, PlayerSessions sessions, Slot origin) {
        if (!com.salts_inventory_update.internal.desktop.ContextualRecipeSources.canAccess(player, origin)) return null;
        if (DesktopMenuBindings.all(player.inventoryMenu).contains(origin)
            && !DesktopMenuBindings.isVirtualSlot(player.inventoryMenu, origin)) return player.inventoryMenu;
        for (Session session : sessions.sessions.values()) {
            if (DesktopMenuBindings.all(session.menu).contains(origin)
                && !DesktopMenuBindings.isVirtualSlot(session.menu, origin)
                && session.stillValid(player)
                && companionTransferAuthorized(player, sessions, session)) return session.menu;
        }
        return null;
    }

    static void insertHoverReturn(AbstractContainerMenu menu, Slot target, ItemStack moving) {
        if (moving.isEmpty() || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(target) || target.isFake()) return;
        ItemStack present = target.getItem();
        if (!present.isEmpty() && !ItemStack.isSameItemSameComponents(present, moving)) return;
        int before = present.getCount();
        int amount = Math.min(moving.getCount(), Math.max(0, slotCapacity(menu, target, moving) - before));
        if (amount <= 0) return;
        ItemStack proposed = moving.copyWithCount(before + amount);
        if (!target.mayPlace(proposed) || proposed.getCount() > slotCapacity(menu, target, proposed)) return;
        try {
            RecipeVariant.write(target, proposed);
        } finally {
            // setByPlayer has no return value. Account only for items the destination actually
            // retained, even if its notification threw after updating the backing storage.
            ItemStack after = target.getItem();
            if (ItemStack.isSameItemSameComponents(after, moving) && after.getCount() > before)
                moving.shrink(Math.min(amount, after.getCount() - before));
        }
    }

    private static void sendRecipeHoverState(ServerPlayer player, PlayerSessions sessions, RecipeHover hover) {
        send(player, new DesktopPackets.DesktopRecipeHoverStatePayload(sessions.connectionNonce, hover.sessionId, hover.epoch, true, hover.recipeIndex, hover.ghosts));
    }

    private static boolean endRecipeHover(ServerPlayer player, PlayerSessions sessions) {
        RecipeHover hover = sessions.recipeHover;
        if (hover == null) return true;
        sessions.recipeHover = null;
        boolean restored = runGestureMutation(player, sessions, "recipe-hover-return", () ->
            withMenuNetworkSession(player, sessions, hover.menu, () -> restoreRecipeHoverIngredients(player, sessions, hover)));
        send(player, new DesktopPackets.DesktopRecipeHoverStatePayload(sessions.connectionNonce, hover.sessionId, hover.epoch, false, null, List.of()));
        broadcastGesture(player, sessions);
        return restored;
    }

    private record HoverRequirement(Slot target, net.minecraft.world.item.crafting.Ingredient ingredient) { }
    private static long cookingCounter(Slot slot) {
        return slot.container instanceof com.salts_inventory_update.internal.desktop.FurnaceCookingCounter counter
            ? counter.salts_inventory_update$completedCookingOperations() : -1L;
    }
    private record HoverPlacement(Slot target, Slot origin, ItemStack item, long cookingCounter, @Nullable ItemStack stackIdentity) { }
    private static final class RecipeHover {
        final int sessionId; final long epoch; final AbstractContainerMenu menu;
        ResourceLocation recipeIndex; long touchedTick;
        final List<HoverPlacement> placements = new ArrayList<>();
        List<DesktopPackets.RecipeHoverGhost> ghosts = List.of();
        RecipeHover(int sessionId, long epoch, AbstractContainerMenu menu, long tick) {
            this.sessionId = sessionId; this.epoch = epoch; this.menu = menu; this.touchedTick = tick;
        }
    }

    private static void craftToWindow(ServerPlayer player, DesktopPackets.DesktopCraftToWindowPayload payload) {
        craftToWindow(player, payload, false);
    }

    private static void craftToWindow(ServerPlayer player, DesktopPackets.DesktopCraftToWindowPayload payload, boolean stack) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || !mayMutateInventory(player) || !sessions.allowOperation(player, "craft-to-window", 4.0D)
            || !player.inventoryMenu.getCarried().isEmpty()) return;
        SessionAuthorization sourceAuthorization = authorizeMenu(player, sessions, payload.connectionNonce(),
            payload.sourceSessionId(), payload.sourceSessionToken(), payload.sourceStateId(), DesktopProtocol.CAP_RECIPE_TRANSFER, "craft-source");
        SessionAuthorization targetAuthorization = authorizeMenu(player, sessions, payload.connectionNonce(),
            payload.targetSessionId(), payload.targetSessionToken(), payload.targetStateId(), 0L, "craft-target");
        if (sourceAuthorization == null || targetAuthorization == null
            || !(sourceAuthorization.menu() instanceof RecipeBookMenu<?, ?> crafting) || sourceAuthorization.menu() instanceof AbstractFurnaceMenu) return;
        if (sessions.recipeHover != null) restoreRecipeHoverIngredients(player, sessions, sessions.recipeHover);
        MinecraftServer server = player.level().getServer();
        if (server == null) return;
        RecipeHolder<?> displayInfo = server.getRecipeManager().byKey(payload.recipeId()).orElse(null);
        if (displayInfo == null || !(displayInfo.value() instanceof net.minecraft.world.item.crafting.CraftingRecipe recipe)
            || !player.getRecipeBook().contains(displayInfo)
            || recipe.isSpecial()) return;
        List<Slot> grid = contextualCraftingGrid(crafting);
        if (grid.stream().anyMatch(slot -> DesktopFavorites.isFavorite(slot.getItem())
                || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot) || slot.isFake() || !slot.mayPickup(player) || DesktopItemSourceLocks.isSlotLocked(player, slot))) return;
        SlotSource source = resolveSlot(player, sessions, payload.sourceSessionId(), crafting.getSlot(crafting.getResultSlotIndex()).index);
        if (source == null || !allowsQuickMoveRouting(crafting, source.slot,
            payload.targetSessionId() == DesktopPackets.PLAYER_MENU_SESSION ? DesktopPackets.QUICK_TARGET_PLAYER_STORAGE : DesktopPackets.QUICK_TARGET_SESSION)) return;
        List<Slot> targets = quickMoveTargets(player, sessions, source,
            payload.targetSessionId() == DesktopPackets.PLAYER_MENU_SESSION ? DesktopPackets.QUICK_TARGET_PLAYER_STORAGE : DesktopPackets.QUICK_TARGET_SESSION,
            payload.targetSessionId());
        List<Slot> acceptedTargets = uniqueQuickMoveTargets(source, targetAuthorization.menu(), targets);
        QuickMoveWorkBudget workBudget = new QuickMoveWorkBudget(MAX_QUICK_MOVE_TRANSACTION_WORK);
        ItemStack firstOutput = ItemStack.EMPTY;
        int produced = 0, outputLimit = 0;
        // Re-simulate after each complete native onTake operation. This respects recipe remainders,
        // changing alternatives, source locks, destination capacity, and the real output stack limit.
        do {
            if (!recipeSessionLive(player, sessions, sourceAuthorization)
                || !recipeSessionLive(player, sessions, targetAuthorization)) break;
            var storage = new LinkedHashMap<Slot, AbstractContainerMenu>();
            Map<PhysicalSlotKey, Slot> ingredientPool = contextualRecipeSourcePool(player, sessions, crafting,
                new HashSet<>(grid), storage);
            List<Slot> ingredientSources = new ArrayList<>(ingredientPool.values());
            List<Requirement> requirements = contextualCraftingRequirements(crafting, recipe, ingredientSources);
            if (requirements == null) break;
            var sources = recipeSources(ingredientSources, storage);
            Simulation placement = RecipeTransfer.simulate(player, grid, requirements, sources, false, 1);
            if (placement == null) break;
            var simulatedInput = net.minecraft.world.item.crafting.CraftingInput.of(crafting.getGridWidth(), crafting.getGridHeight(),
                grid.stream().map(slot -> placement.targetStacks().getOrDefault(slot, ItemStack.EMPTY)).toList());
            if (!recipe.matches(simulatedInput, player.level())) break;
            ItemStack preview = recipe.assemble(simulatedInput, player.registryAccess());
            if (preview.isEmpty() || preview.getCount() <= 0) break;
            if (firstOutput.isEmpty()) {
                firstOutput = preview.copyWithCount(1);
                outputLimit = stack ? preview.getMaxStackSize() : preview.getCount();
            }
            if (!ItemStack.isSameItemSameComponents(firstOutput, preview) || preview.getCount() > outputLimit - produced) break;
            Map<PhysicalSlotKey, ItemStack> plannedSources = new LinkedHashMap<>();
            for (var entry : ingredientPool.entrySet()) plannedSources.put(entry.getKey(), placement.sourceStacks().get(entry.getValue()));
            List<Slot> batchTargets = contextualCraftTargets(player, targetAuthorization.menu(), preview, acceptedTargets, plannedSources);
            if (batchTargets.isEmpty()) break;
            boolean[] extractionStarted = {false}, moved = {false};
            boolean completed = runGestureMutation(player, sessions, "craft-to-window", () -> {
                withMenuNetworkSession(player, sessions, crafting, placement::commit);
                if (!placement.committed()) return;
                refreshDeferredCraftingResult(player, source);
                ItemStack output = crafting.getSlot(crafting.getResultSlotIndex()).getItem();
                if (!output.isEmpty() && ItemStack.isSameItemSameComponents(preview, output) && preview.getCount() == output.getCount()
                    && recipeSessionLive(player, sessions, sourceAuthorization) && recipeSessionLive(player, sessions, targetAuthorization)
                    && craftOutputFits(player, targetAuthorization.menu(), output, batchTargets)) {
                    extractionStarted[0] = true;
                    moved[0] = moveSlotStack(player, sessions, source, targetAuthorization.menu(), batchTargets, workBudget);
                }
                if (!moved[0]) {
                    withMenuNetworkSession(player, sessions, crafting, placement::restore);
                    refreshDeferredCraftingResult(player, source);
                }
            }, () -> {
                if (!extractionStarted[0]) {
                    withMenuNetworkSession(player, sessions, crafting, placement::restore);
                    refreshDeferredCraftingResult(player, source);
                }
            });
            if (!completed || !moved[0]) break;
            produced += preview.getCount();
        } while (stack && produced < outputLimit);
        clearDetachedCarried(sessions);
        broadcastGesture(player, sessions);
    }

    private static boolean recipeSessionLive(ServerPlayer player, PlayerSessions sessions, SessionAuthorization authorization) {
        if (PLAYERS.get(player) != sessions) return false;
        Session session = authorization.session();
        if (session == null) return authorization.menu() == player.inventoryMenu;
        return sessions.sessions.get(session.sessionId) == session && session.menu == authorization.menu()
            && session.visibleToClient && companionTransferAuthorized(player, sessions, session) && session.stillValid(player)
            && sessions.sessions.get(session.sessionId) == session;
    }

    private static ToIntBiFunction<Slot, ItemStack> returnCapacity(Map<Slot, AbstractContainerMenu> storage) {
        return (slot, stack) -> slotCapacity(storage.get(slot), slot, stack);
    }

    static RecipeTransfer.Sources recipeSources(List<Slot> ingredients, Map<Slot, AbstractContainerMenu> storage) {
        return new RecipeTransfer.Sources(ingredients, storage.keySet(), returnCapacity(storage));
    }

    /** Select only enough real capacity for one batch, including space freed by its ingredient placement. */
    static List<Slot> contextualCraftTargets(ServerPlayer player, AbstractContainerMenu targetMenu, ItemStack output, List<Slot> candidates, Map<PhysicalSlotKey, ItemStack> consumedSources) {
        List<Slot> result = new ArrayList<>();
        long capacity = 0;
        boolean hotbarFirst = candidates.stream().anyMatch(slot -> isPlayerHotbarSlot(player, slot));
        for (int pass = 0; pass < (hotbarFirst ? 4 : 2); pass++) for (Slot slot : candidates) {
            if (hotbarFirst && isPlayerHotbarSlot(player, slot) != (pass < 2)) continue;
            if (!com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot) || slot.isFake() || DesktopMenuBindings.isVirtualSlot(targetMenu, slot)
                || DesktopItemSourceLocks.isSlotLocked(player, slot) || !slot.mayPlace(output)) continue;
            var key = PhysicalSlotKey.of(targetMenu, slot);
            ItemStack present = consumedSources.getOrDefault(key, slot.getItem());
            if (present.isEmpty() != (pass % 2 == 1) || !present.isEmpty() && !ItemStack.isSameItemSameComponents(present, output)) continue;
            int available = Math.max(0, slotCapacity(targetMenu, slot, output) - present.getCount());
            if (available == 0) continue;
            result.add(slot); capacity += available;
            if (capacity >= output.getCount()) return result;
        }
        return List.of();
    }

    private static List<Slot> contextualRecipeSourceSlots(ServerPlayer player, PlayerSessions sessions, AbstractContainerMenu excludedMenu, Set<Slot> excluded) {
        return new ArrayList<>(contextualRecipeSourcePool(player, sessions, excludedMenu, excluded, null).values());
    }

    /** Retain the originating menu's physical identity through ingredient and destination simulation. */
    private static Map<PhysicalSlotKey, Slot> contextualRecipeSourcePool(ServerPlayer player, PlayerSessions sessions,
            AbstractContainerMenu excludedMenu, Set<Slot> excluded,
            @Nullable Map<Slot, AbstractContainerMenu> storage) {
        Map<PhysicalSlotKey, Slot> result = new LinkedHashMap<>();
        List<AbstractContainerMenu> menus = new ArrayList<>();
        menus.add(player.inventoryMenu);
        for (Session session : List.copyOf(sessions.sessions.values())) {
            if (sessions.sessions.get(session.sessionId) != session || !session.visibleToClient
                || DesktopSortSlots.manualOnly(session.menu)
                || !companionTransferAuthorized(player, sessions, session) || !session.stillValid(player)) continue;
            menus.add(session.menu);
        }
        Set<PhysicalSlotKey> excludedKeys = new HashSet<>();
        for (Slot slot : excluded)
            excludedKeys.add(PhysicalSlotKey.of(excludedMenu, slot));
        for (AbstractContainerMenu menu : menus) for (Slot slot : DesktopMenuBindings.all(menu)) {
            if (addContextualRecipeSource(player, result, menu, slot, excludedKeys)
                && storage != null && RecipeSourcePool.returnStorage(player, menu, slot)) storage.put(slot, menu);
        }
        return result;
    }

    private static boolean addContextualRecipeSource(ServerPlayer player, Map<PhysicalSlotKey, Slot> sources,
        AbstractContainerMenu menu, Slot slot, Set<PhysicalSlotKey> excluded) {
        if (DesktopMenuBindings.isVirtualSlot(menu, slot) || DesktopFavorites.isFavorite(slot.getItem())
            || !com.salts_inventory_update.internal.desktop.ContextualRecipeSources.eligible(player, slot, true)) return false;
        var key = PhysicalSlotKey.of(menu, slot);
        return !excluded.contains(key) && sources.putIfAbsent(key, slot) == null;
    }

    private static List<net.minecraft.world.item.crafting.Ingredient> contextualRecipeGrid(RecipeBookMenu<?, ?> menu, net.minecraft.world.item.crafting.CraftingRecipe recipe) {
        int width=menu.getGridWidth(),height=menu.getGridHeight();
        if(!recipe.canCraftInDimensions(width,height))return List.of();
        var grid=new ArrayList<>(java.util.Collections.nCopies(width*height,net.minecraft.world.item.crafting.Ingredient.EMPTY));
        if(recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped) {
            int offsetX=shaped.getWidth()<width/2f?(int)Math.floor(width/2f-shaped.getWidth()/2f):0;
            int offsetY=shaped.getHeight()<height/2f?(int)Math.floor(height/2f-shaped.getHeight()/2f):0;
            for(int y=0;y<shaped.getHeight();y++)for(int x=0;x<shaped.getWidth();x++)grid.set((y+offsetY)*width+x+offsetX,shaped.getIngredients().get(y*shaped.getWidth()+x));
        } else {int index=0;for(var ingredient:recipe.getIngredients())if(!ingredient.isEmpty()){if(index>=grid.size())return List.of();grid.set(index++,ingredient);}}
        return List.copyOf(grid);
    }

    static @Nullable List<Requirement> contextualCraftingRequirements(RecipeBookMenu<?, ?> menu,
            net.minecraft.world.item.crafting.CraftingRecipe recipe,List<Slot> sources) {
        var ingredients=contextualRecipeGrid(menu,recipe);if(ingredients.isEmpty())return null;
        List<Slot> grid=contextualCraftingGrid(menu);
        List<ItemStack> available=new ArrayList<>();for(Slot source:sources)available.add(source.getItem());for(Slot target:grid)available.add(target.getItem());
        List<Requirement> result=new ArrayList<>();
        for(int i=0;i<ingredients.size();i++)if(!ingredients.get(i).isEmpty()) {
            var alternatives=contextualIngredientVariants(ingredients.get(i),available,grid.get(i));result.add(new Requirement(grid.get(i), alternatives));
        }
        return result.isEmpty() || result.stream().anyMatch(requirement->requirement.alternatives().isEmpty())?null:result;
    }

    static List<ItemStack> contextualIngredientVariants(net.minecraft.world.item.crafting.Ingredient ingredient,
                                                        List<ItemStack> available, Slot target) {
        Map<RecipeVariant, Long> supply = new LinkedHashMap<>();
        for (ItemStack stack : available) {
            if (stack.isEmpty() || !contextualUsable(stack) || !ingredient.test(stack)) continue;
            if (ContextualCookingAvailability.acceptsOne(target, stack, 0))
                supply.merge(new RecipeVariant(stack), (long) stack.getCount(), Long::sum);
        }
        int limit = DesktopProtocol.MAX_ALTERNATIVES_PER_REQUIREMENT;
        if (supply.size() <= limit) return supply.keySet().stream().map(key -> key.withCount(1)).toList();
        // A local tag can match more variants than the bounded planner accepts. Keep
        // the staged choice and favour plentiful alternatives, preserving ties in source order.
        if (target.hasItem()) supply.replace(new RecipeVariant(target.getItem()), Long.MAX_VALUE);
        return supply.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
            .limit(limit).map(entry -> entry.getKey().withCount(1)).toList();
    }

    private static void prepareCookingRecipe(ServerPlayer player, DesktopPackets.DesktopCookingRecipePayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || !mayMutateInventory(player) || !sessions.allowOperation(player, "cooking-recipe", 4.0D) || !player.inventoryMenu.getCarried().isEmpty()) return;
        SessionAuthorization authorization = authorizeMenu(player, sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(),
            payload.stateId(), DesktopProtocol.CAP_RECIPE_TRANSFER, "cooking-recipe");
        if (authorization == null || !(authorization.menu() instanceof AbstractFurnaceMenu furnace)) return;
        MinecraftServer server = player.level().getServer();
        var displayInfo = server == null ? null : server.getRecipeManager().byKey(payload.recipeId()).orElse(null);
        if (displayInfo == null || !(displayInfo.value() instanceof net.minecraft.world.item.crafting.AbstractCookingRecipe recipe)
            || !player.getRecipeBook().contains(displayInfo) || recipe.isSpecial()
            || recipe.getIngredients().isEmpty() || !contextualCookingTypeMatches(furnace, recipe)) return;
        RecipeHover hover = sessions.recipeHover;
        boolean matchingPreview = matchesCookingHover(hover, furnace, payload.recipeId());
        if (hover != null && !matchingPreview) {
            if (hover.menu == furnace && Objects.equals(hover.recipeIndex, payload.recipeId())) {
                // Automatic heartbeats never replenish cooked inputs. An explicit confirmation
                // may request another operation, with fresh provenance and normal supply limits.
                restoreRecipeHoverIngredients(player, sessions, hover);
                stageRecipeHover(player, sessions, hover);
                matchingPreview = matchesCookingHover(hover, furnace, payload.recipeId());
                if (!matchingPreview) return;
            } else if (!endRecipeHover(player, sessions)) return;
        }
        Slot input = furnace.getSlot(0), fuel = furnace.getSlot(1), output = furnace.getSlot(2);
        if (!input.getItem().isEmpty() && !recipe.getIngredients().getFirst().test(input.getItem())
            || !furnace.isLit() && !fuel.getItem().isEmpty() && !contextualFuel(fuel.getItem())) return;
        ItemStack result = recipe.getResultItem(player.registryAccess());
        if (result.isEmpty() || !contextualCookingOutputFits(result, output)) return;
        boolean needsFuel = !furnace.isLit() && fuel.getItem().isEmpty();
        List<Slot> sources = contextualRecipeSourceSlots(player, sessions, furnace, Set.of(input, fuel, output));
        Simulation placement = planCooking(player, recipe, input, fuel, sources, !matchingPreview, needsFuel);
        if (placement == null || !recipeSessionLive(player, sessions, authorization)) return;
        runGestureMutation(player, sessions, "cooking-recipe", () -> {
            withMenuNetworkSession(player, sessions, furnace, placement::commit);
            if (!placement.committed()) return;
            // Native block-entity fuel use, cooking progress, output and XP are untouched.
            clearDetachedCarried(sessions); broadcastGesture(player, sessions);
        }, () -> withMenuNetworkSession(player, sessions, furnace, placement::restore));
    }

    private static boolean matchesCookingHover(@Nullable RecipeHover hover, AbstractFurnaceMenu furnace, ResourceLocation recipeIndex) {
        return hover != null && hover.menu == furnace && Objects.equals(hover.recipeIndex, recipeIndex) && hover.ghosts.isEmpty()
            && hover.placements.stream().anyMatch(placement -> placement.target == furnace.getSlot(0)
                && placement.stackIdentity == furnace.getSlot(0).getItem() && (placement.cookingCounter < 0 || cookingCounter(placement.target) == placement.cookingCounter));
    }

    static @Nullable Simulation planCooking(ServerPlayer player, net.minecraft.world.item.crafting.AbstractCookingRecipe recipe,
        Slot input, Slot fuel, List<Slot> sources, boolean addInput, boolean needsFuel) {
        if (!input.isActive() || input.isFake() || DesktopItemSourceLocks.isSlotLocked(player, input)
            || needsFuel && (!fuel.isActive() || fuel.isFake() || DesktopItemSourceLocks.isSlotLocked(player, fuel))) return null;
        return RecipeTransfer.cook(sources, input, fuel, addInput, needsFuel,
            stack -> contextualUsable(stack) && recipe.getIngredients().getFirst().test(stack),
            stack -> contextualFuel(stack));
    }

    private static RecipeType<? extends AbstractCookingRecipe> cookingType(AbstractFurnaceMenu menu) {
        if (menu instanceof SmokerMenu) return RecipeType.SMOKING;
        if (menu instanceof BlastFurnaceMenu) return RecipeType.BLASTING;
        return RecipeType.SMELTING;
    }

    static boolean contextualCookingTypeMatches(AbstractFurnaceMenu menu, AbstractCookingRecipe recipe) {
        return recipe.getType() == cookingType(menu);
    }

    static boolean contextualCookingOutputFits(ItemStack result, Slot output) {
        ItemStack existing = output.getItem();
        return (existing.isEmpty() || ItemStack.isSameItemSameComponents(existing, result))
            && (long) existing.getCount() + result.getCount() <= Math.min(result.getMaxStackSize(), output.getMaxStackSize(result));
    }

    static boolean craftOutputFits(ServerPlayer player, AbstractContainerMenu menu, ItemStack output, List<Slot> targets) {
        return DesktopOutputSlots.fits(player, menu, output, targets,
            com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi::serverSlotActive);
    }

    private static void placeRecipe(ServerPlayer player, DesktopPlaceRecipePayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            DesktopDebug.trace("server recipe place dropped player={} session={} recipe={} reason=not-ready", player.getName().getString(), payload.sessionId(), payload.recipeId());
            return;
        }
        SessionAuthorization authorization = authorizeMenu(
            player, sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(),
            payload.stateId(), DesktopProtocol.CAP_RECIPE_TRANSFER, "recipe-place"
        );
        Session session = authorization == null ? null : authorization.session();
        if (session == null) {
            return;
        }
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "recipe-place", 2.0D)) {
            DesktopDebug.trace("server recipe place dropped player={} session={} recipe={} reason=player-state", player.getName().getString(), payload.sessionId(), payload.recipeId());
            return;
        }
        if (!(session.menu instanceof RecipeBookMenu<?, ?> recipeBookMenu)) {
            DesktopDebug.trace("server recipe place dropped player={} session={} recipe={} menu={} reason=not-recipe-menu", player.getName().getString(), payload.sessionId(), payload.recipeId(), session.menuTypeDescription());
            return;
        }

        MinecraftServer server = player.level().getServer();
        if (server == null) {
            DesktopDebug.trace("server recipe place dropped player={} session={} recipe={} reason=no-server", player.getName().getString(), payload.sessionId(), payload.recipeId());
            return;
        }

        RecipeHolder<?> recipe = server.getRecipeManager().byKey(payload.recipeId()).orElse(null);
        if (recipe == null) {
            DesktopDebug.trace("server recipe place dropped player={} session={} recipe={} reason=missing-recipe", player.getName().getString(), payload.sessionId(), payload.recipeId());
            return;
        }

        if (!player.getRecipeBook().contains(recipe)) {
            DesktopDebug.trace("server recipe place dropped player={} session={} recipe={} recipeKey={} reason=not-unlocked", player.getName().getString(), payload.sessionId(), payload.recipeId(), recipe.id());
            return;
        }
        if (recipe.value().isIncomplete()) {
            DesktopDebug.trace("server recipe place dropped player={} session={} recipe={} recipeKey={} reason=incomplete", player.getName().getString(), payload.sessionId(), payload.recipeId(), recipe.id());
            return;
        }
        if (DesktopItemSourceLocks.anyLockedSourceMatches(
            player,
            stack -> recipe.value().getIngredients().stream().anyMatch(ingredient -> ingredient.test(stack))
        )) {
            DesktopDebug.trace("server recipe place dropped player={} session={} recipe={} reason=locked-item-source", player.getName().getString(), payload.sessionId(), payload.recipeId());
            syncPlayerMenu(player);
            return;
        }

        ItemStack carriedBefore = player.inventoryMenu.getCarried().copy();
        boolean committedCarried = false;
        boolean canCraft = player.isCreative() || canCraftRecipe(recipeBookMenu, player, recipe);
        try {
            session.menu.setCarried(carriedBefore.copy());
            recipeBookMenu.handlePlacement(payload.useMaxItems(), recipe, player);
            player.inventoryMenu.setCarried(session.menu.getCarried().copy());
            committedCarried = true;
        } catch (RuntimeException exception) {
            player.inventoryMenu.setCarried(carriedBefore.copy());
            throw exception;
        } finally {
            if (!committedCarried) {
                player.inventoryMenu.setCarried(carriedBefore.copy());
            }
            clearDetachedCarried(sessions);
        }

        DesktopDebug.trace(
            "server recipe place player={} session={} recipe={} recipeKey={} useMax={} canCraft={} carried={}",
            player.getName().getString(),
            payload.sessionId(),
            payload.recipeId(),
            recipe.id(),
            payload.useMaxItems(),
            canCraft,
            player.inventoryMenu.getCarried()
        );

        if (!canCraft) {
            send(player, new DesktopGhostRecipePayload(session.sessionId, recipe.id()));
        }
        withNetworkSession(player, session, session.menu::broadcastChanges);
        player.inventoryMenu.broadcastChanges();
        sessions.broadcastAll(player);
        syncCarried(player, sessions);
    }

    private static void transferJeiRecipe(ServerPlayer player, DesktopJeiTransferPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            DesktopDebug.trace("server JEI transfer dropped player={} targetSession={} reason=not-ready", player.getName().getString(), payload.targetSessionId());
            return;
        }
        SessionAuthorization target = authorizeMenu(
            player, sessions, payload.connectionNonce(), payload.targetSessionId(), payload.targetSessionToken(),
            payload.targetStateId(), DesktopProtocol.CAP_RECIPE_TRANSFER, "jei-transfer"
        );
        if (target == null) {
            return;
        }
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "jei-transfer", 8.0D)) {
            DesktopDebug.trace("server JEI transfer dropped player={} targetSession={} reason=player-state", player.getName().getString(), payload.targetSessionId());
            return;
        }
        if (!player.inventoryMenu.getCarried().isEmpty()) {
            DesktopDebug.trace("server JEI transfer dropped player={} targetSession={} reason=carried carried={}", player.getName().getString(), payload.targetSessionId(), player.inventoryMenu.getCarried());
            syncCarried(player, sessions);
            return;
        }

        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return;
        }
        RecipeHolder<?> recipe = server.getRecipeManager().byKey(payload.recipeId()).orElse(null);
        if (recipe == null || recipe.value().isIncomplete()) {
            DesktopDebug.trace("server JEI transfer dropped player={} recipe={} reason=unknown-recipe", player.getName().getString(), payload.recipeId());
            return;
        }
        // Vanilla recipe-book placement searches only the player's inventory, even when the
        // browser has counted ingredients in open windows. Use the same authorized pool here.
        if (target.menu() instanceof CraftingMenu || target.menu() instanceof InventoryMenu) {
            if (recipe.value() instanceof net.minecraft.world.item.crafting.CraftingRecipe crafting
                && (crafting.isSpecial() || !player.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_LIMITED_CRAFTING)
                    || player.getRecipeBook().contains(recipe))) {
                fillBrowserCraftingGrid(player, sessions, target, crafting, payload.maxTransfer());
            }
            return;
        }

        if (target.menu() instanceof RecipeBookMenu<?, ?> recipeBookMenu) {
            // The vanilla fallback cannot omit a locked slot, unlike the physical source pool.
            if (DesktopItemSourceLocks.anyLockedSourceMatches(player,
                stack -> recipe.value().getIngredients().stream().anyMatch(ingredient -> ingredient.test(stack)))) {
                syncPlayerMenu(player);
                return;
            }
            ItemStack carriedBefore = player.inventoryMenu.getCarried().copy();
            boolean committedCarried = false;
            try {
                target.menu().setCarried(carriedBefore.copy());
                recipeBookMenu.handlePlacement(payload.maxTransfer(), recipe, player);
                player.inventoryMenu.setCarried(target.menu().getCarried().copy());
                committedCarried = true;
            } catch (RuntimeException exception) {
                player.inventoryMenu.setCarried(carriedBefore.copy());
                throw exception;
            } finally {
                if (!committedCarried) {
                    player.inventoryMenu.setCarried(carriedBefore.copy());
                }
                clearDetachedCarried(sessions);
            }
            withMenuNetworkSession(player, sessions, target.menu(), target.menu()::broadcastChanges);
            player.inventoryMenu.broadcastChanges();
            sessions.broadcastAll(player);
            syncCarried(player, sessions);
            return;
        }

        Session session = target.session();
        if (session == null || !(session.serverHandler instanceof DesktopTransferHandler<AbstractContainerMenu, Object> validator)) {
            DesktopDebug.trace("server JEI transfer dropped player={} targetSession={} reason=unsupported-custom-menu", player.getName().getString(), payload.targetSessionId());
            return;
        }
        DesktopTransferDecision decision;
        sessions.beginHandlerCallback();
        try {
            decision = java.util.Objects.requireNonNull(validator.validateTransfer(
                new DesktopTransferRequest<>(new ServerSessionContext(player, sessions, session), recipe.value(), payload.maxTransfer())
            ), "validateTransfer returned null");
        } catch (RuntimeException exception) {
            session.quarantineServerHandler(player, "transfer-validation", exception);
            // The validator receives a live session context and may have requested or performed a
            // mutation before failing. Let the outer mutation boundary recover and resync before ACK.
            throw exception;
        } finally {
            sessions.endHandlerCallback(player);
        }
        if (!decision.allowed() || sessions.sessions.get(session.sessionId) != session || !session.visibleToClient) {
            return;
        }
        List<Slot> recipeSlots = resolveJeiTransferRecipeSlots(target.menu(), decision.destinationSlots());
        List<Requirement> requirements = RecipeTransfer.resolve(target.menu(), decision);
        int maximumCrafts = decision.maximumCrafts();

        if (recipeSlots == null || recipeSlots.isEmpty() || requirements == null || requirements.isEmpty()) {
            DesktopDebug.trace("server JEI transfer dropped player={} targetSession={} reason=bad-server-transfer-plan", player.getName().getString(), payload.targetSessionId());
            return;
        }

        Set<PhysicalSlotKey> grid = new HashSet<>();
        for (Slot slot : recipeSlots) {
            if (DesktopMenuBindings.isVirtualSlot(target.menu(), slot) || DesktopItemSourceLocks.isSlotLocked(player, slot)
                || !grid.add(PhysicalSlotKey.of(target.menu(), slot))) return;
        }
        var sources = jeiTransferSourceSlots(player, sessions, grid);
        Simulation simulation = RecipeTransfer.simulate(player, recipeSlots, requirements, sources, payload.maxTransfer(), maximumCrafts);
        if (simulation == null) {
            DesktopDebug.trace("server JEI transfer dropped player={} targetSession={} reason=simulation-failed", player.getName().getString(), payload.targetSessionId());
            return;
        }

        if (!recipeSessionLive(player, sessions, target) || !mayMutateInventory(player)
            || !player.inventoryMenu.getCarried().isEmpty()) return;
        if (!simulation.commit()) return;
        withMenuNetworkSession(player, sessions, target.menu(), target.menu()::broadcastChanges);
        player.inventoryMenu.broadcastChanges();
        sessions.broadcastAll(player);
        syncCarried(player, sessions);
        DesktopDebug.trace(
            "server JEI transfer player={} targetSession={} recipeSlots={} requirements={} sources={} max={}",
            player.getName().getString(),
            payload.targetSessionId(),
            recipeSlots.size(),
            requirements.size(),
            sources.slots().size(),
            payload.maxTransfer()
        );
    }

    private static void fillBrowserCraftingGrid(ServerPlayer player, PlayerSessions sessions, SessionAuthorization target,
                                                net.minecraft.world.item.crafting.CraftingRecipe recipe, boolean maximum) {
        RecipeBookMenu<?, ?> menu = (RecipeBookMenu<?, ?>) target.menu();
        List<Slot> grid = contextualCraftingGrid(menu);
        Set<PhysicalSlotKey> excluded = new HashSet<>();
        for (Slot slot : grid) {
            if (!com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot)
                || slot.isFake() || !slot.mayPickup(player) || DesktopMenuBindings.isVirtualSlot(menu, slot)
                || DesktopFavorites.isFavorite(slot.getItem()) || DesktopItemSourceLocks.isSlotLocked(player, slot)
                || !excluded.add(PhysicalSlotKey.of(menu, slot))) return;
        }
        var sources = jeiTransferSourceSlots(player, sessions, excluded);
        List<Requirement> requirements = contextualCraftingRequirements(menu, recipe, sources.slots());
        if (requirements == null) return;
        int width = menu.getGridWidth(), height = menu.getGridHeight();
        var existing = net.minecraft.world.item.crafting.CraftingInput.of(width, height,
            grid.stream().map(slot -> slot.getItem().copy()).toList());
        Simulation placement = RecipeTransfer.crafting(player, grid, requirements, sources, maximum,
            recipe.matches(existing, player.level()));
        if (placement == null) return;
        var planned = net.minecraft.world.item.crafting.CraftingInput.of(width, height,
            grid.stream().map(slot -> placement.targetStacks().get(slot).copy()).toList());
        // A modded recipe can impose additional restrictions beyond its ingredient list.
        if (!recipe.matches(planned, player.level()) || !recipeSessionLive(player, sessions, target)
            || !mayMutateInventory(player) || !player.inventoryMenu.getCarried().isEmpty()) return;
        withMenuNetworkSession(player, sessions, menu, placement::commit);
        if (placement.committed()) broadcastGesture(player, sessions);
    }

    private static @Nullable List<Slot> resolveJeiTransferRecipeSlots(AbstractContainerMenu menu, List<Integer> slotIds) {
        if (slotIds.isEmpty()) {
            return null;
        }
        List<Slot> slots = new ArrayList<>(slotIds.size());
        Set<Integer> seen = new HashSet<>();
        for (int slotId : slotIds) {
            if (!seen.add(slotId) || slotId < 0 || slotId >= menu.slots.size()) {
                return null;
            }
            Slot slot = menu.slots.get(slotId);
            if (DesktopFavorites.isFavorite(slot.getItem())
                    || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot) || slot.isFake()) {
                return null;
            }
            slots.add(slot);
        }
        return slots;
    }

    private static RecipeTransfer.Sources jeiTransferSourceSlots(ServerPlayer player, PlayerSessions sessions,
                                                                 Set<PhysicalSlotKey> targetRecipeSlots) {
        var pool = new RecipeSourcePool(player, targetRecipeSlots);
        var storage = new LinkedHashMap<Slot, AbstractContainerMenu>();
        pool.collectForTransfer(player.inventoryMenu, storage);
        for (Session session : List.copyOf(sessions.sessions.values())) {
            if (sessions.sessions.get(session.sessionId) != session || !session.visibleToClient
                || !companionTransferAuthorized(player, sessions, session) || !session.stillValid(player)) continue;
            pool.collectForTransfer(session.menu, storage);
        }
        storage.keySet().removeIf(slot -> DesktopFavorites.isFavorite(slot.getItem()));
        return recipeSources(pool.slots().stream().filter(slot -> !DesktopFavorites.isFavorite(slot.getItem())).toList(), storage);
    }

    private static boolean canCraftRecipe(RecipeBookMenu<?, ?> recipeBookMenu, ServerPlayer player, RecipeHolder<?> recipe) {
        StackedContents contents = new StackedContents();
        player.getInventory().fillStackedContents(contents);
        recipeBookMenu.fillCraftSlotsStackedContents(contents);
        return contents.canCraft(recipe.value(), null);
    }

    private static void rename(ServerPlayer player, DesktopRenamePayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            DesktopDebug.trace("server rename dropped player={} session={} reason=not-ready", player.getName().getString(), payload.sessionId());
            return;
        }
        SessionAuthorization authorization = authorizeMenu(
            player, sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(),
            payload.stateId(), 0L, "rename"
        );
        Session session = authorization == null ? null : authorization.session();
        if (session == null) {
            return;
        }
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "rename", 1.0D)) {
            DesktopDebug.trace("server rename dropped player={} session={} reason=player-state", player.getName().getString(), payload.sessionId());
            resyncGesture(player, sessions);
            return;
        }

        if (!(session.menu instanceof AnvilMenu anvilMenu)) {
            DesktopDebug.trace("server rename dropped player={} session={} reason=not-anvil", player.getName().getString(), payload.sessionId());
            resyncGesture(player, sessions);
            return;
        }

        boolean changed = anvilMenu.setItemName(payload.name());
        DesktopDebug.trace("server rename player={} session={} changed={} name={}", player.getName().getString(), payload.sessionId(), changed, payload.name());
        if (changed) {
            broadcastGesture(player, sessions);
        } else {
            resyncGesture(player, sessions);
        }
    }

    private static void storageAction(ServerPlayer player, PlayerSessions sessions, @Nullable Session session,
        DesktopCustomPayload payload, com.salts_inventory_update.api.server.desktop.DesktopStorageAction storageAction) {
        var menu = session == null ? player.inventoryMenu : session.menu;
        boolean carrying = !player.inventoryMenu.getCarried().isEmpty();
        if (player.containerMenu != player.inventoryMenu || carrying && (!storageAction.acceptsCarried()
                || DesktopFavorites.isFavorite(player.inventoryMenu.getCarried()))
                || session != null && !menu.getCarried().isEmpty()) return;
        // A manual menu must not opt back into automatic deposits as a machine.
        if (DesktopSortSlots.manualOnly(menu)) return;
        boolean machine = session != null && !DesktopSortSlots.isStorage(menu);
        var machineSlots = machine ? storageAction.machineSlots(menu) : null;
        if (machine && machineSlots == null) return;
        var request = storageAction.resolve(player, menu, payload.data());
        if (request == null || carrying != (request instanceof com.salts_inventory_update.api.server.desktop.DesktopStorageAction.DropMatching)) return;
        var slots = inventorySortSlots(player, menu, session == null, machineSlots);
        var budget = new QuickMoveWorkBudget(MAX_QUICK_MOVE_TRANSACTION_WORK);
        runGestureMutation(player, sessions, "storage-action", () -> {
            StorageActions.execute(player, menu, request, slots, ItemStack::isSameItemSameComponents,
                (ordered, order) -> executeInventorySort(player, sessions, menu, ordered, order),
                (source, toStorage, targets, onePerSource) -> {
                    var origin = toStorage || session == null
                        ? new SlotSource(DesktopPackets.PLAYER_MENU_SESSION, player.inventoryMenu, source, null)
                        : new SlotSource(session.sessionId, menu, source, session);
                    moveSortStack(player, sessions, origin, toStorage ? menu : player.inventoryMenu, targets, budget, onePerSource);
                }, (owner, slot) -> {
                    boolean outside = slot == AbstractContainerMenu.SLOT_CLICKED_OUTSIDE;
                    if (!outside && DesktopFavorites.isFavorite(serverSlotStack(owner, slot))) return false;
                    if (!sessions.allowOperation(player, "click", 1.0D)) return false;
                    clickMenu(0, player, sessions, owner, slot, outside ? 0 : 1,
                        outside ? ClickType.PICKUP : ClickType.THROW, player.inventoryMenu.getCarried());
                    return true;
                });
            broadcastGesture(player, sessions);
        });
    }

    private static void customPayload(ServerPlayer player, DesktopCustomPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            DesktopDebug.trace("server custom dropped player={} session={} channel={} reason=not-ready", player.getName().getString(), payload.sessionId(), payload.channel());
            return;
        }
        SessionAuthorization authorization = authorizeMenu(
            player, sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(),
            payload.stateId(), DesktopProtocol.CAP_CUSTOM_WINDOWS, "custom"
        );
        if (authorization == null) return;
        if (!mayMutateInventory(player) || !sessions.allowOperation(player, "custom", 2.0D)) {
            DesktopDebug.trace("server custom dropped player={} session={} reason=player-state", player.getName().getString(), payload.sessionId());
            resyncGesture(player, sessions);
            return;
        }

        if (VARIANT_CHANNEL.equals(payload.channel())) {
            if (player.containerMenu != player.inventoryMenu) return;
            var menu = authorization.menu();
            runGestureMutation(player, sessions, ItemVariants.CHANNEL, () ->
                    withMenuNetworkSession(player, sessions, menu, () -> {
                        if (ItemVariants.apply(player, menu, payload.data(), slot -> !slot.isFake(), ItemStack::transmuteCopy))
                            broadcastGesture(player, sessions);
                    }));
            return;
        }
        if (INSPECTION_CHANNEL.equals(payload.channel())) {
            if (authorization.menu() != player.inventoryMenu || !player.isCreative())
                ItemInspections.dispatch(player, authorization.menu(), payload.data(), slot -> !slot.isFake());
            return;
        }

        Session session = authorization.session();
        if (session == null) {
            var action = DesktopServerApi.findPlayerPayload(payload.channel());
            if (action == null) {
                var storage = DesktopServerApi.findStorageAction(payload.channel());
                if (storage != null && storage.acceptsPlayerInventory()) storageAction(player, sessions, null, payload, storage);
                return;
            }
            if (player.containerMenu != player.inventoryMenu) return;
            try {
                action.accept(player, payload.data());
            } finally {
                clearDetachedCarried(sessions);
                broadcastGesture(player, sessions);
            }
            return;
        }

        var storageAction = DesktopServerApi.findStorageAction(payload.channel());
        if (storageAction != null) {
            storageAction(player, sessions, session, payload, storageAction);
            return;
        }

        @Nullable MenuType<?> menuType = session.menuType();
        if (menuType == null) {
            DesktopDebug.trace("server custom dropped player={} session={} channel={} reason=no-menu-type", player.getName().getString(), payload.sessionId(), payload.channel());
            resyncGesture(player, sessions);
            return;
        }

        DesktopServerPayloadHandler<AbstractContainerMenu> handler = DesktopServerApi.findPayloadHandler(menuType, payload.channel());
        if (handler == null) {
            DesktopDebug.warn(
                "server custom dropped player={} session={} channel={} menu={} reason=no-handler",
                player.getName().getString(),
                payload.sessionId(),
                payload.channel(),
                menuType
            );
            resyncGesture(player, sessions);
            return;
        }

        DesktopDebug.trace(
            "server custom player={} session={} channel={} bytes={}",
            player.getName().getString(),
            payload.sessionId(),
            payload.channel(),
            payload.data().length
        );
        sessions.beginHandlerCallback();
        try {
            withNetworkSession(player, session, () -> handler.handle(new ServerPayloadContext(player, sessions, session, payload)));
        } catch (RuntimeException exception) {
            throw exception;
        } finally {
            sessions.endHandlerCallback(player);
        }
    }

    private static boolean applyBeaconButton(BeaconMenu menu, int buttonId) {
        int primaryId = buttonId & BEACON_EFFECT_ID_MASK;
        int secondaryId = buttonId >>> BEACON_SECONDARY_EFFECT_SHIFT & BEACON_EFFECT_ID_MASK;
        Holder<MobEffect> primary = BeaconMenu.decodeEffect(primaryId);
        Holder<MobEffect> secondary = BeaconMenu.decodeEffect(secondaryId);
        if (!menu.hasPayment() || !canSelectBeaconPrimary(menu, primary) || !canSelectBeaconSecondary(menu, primary, secondary)) {
            return false;
        }

        menu.updateEffects(Optional.of(primary), Optional.ofNullable(secondary));
        return true;
    }

    private static boolean canSelectBeaconPrimary(BeaconMenu menu, @Nullable Holder<MobEffect> effect) {
        if (effect == null) {
            return false;
        }

        int unlockedTiers = Math.min(menu.getLevels(), Math.min(3, BeaconBlockEntity.BEACON_EFFECTS.size()));
        for (int tier = 0; tier < unlockedTiers; tier++) {
            if (BeaconBlockEntity.BEACON_EFFECTS.get(tier).contains(effect)) {
                return true;
            }
        }
        return false;
    }

    private static boolean canSelectBeaconSecondary(BeaconMenu menu, Holder<MobEffect> primary, @Nullable Holder<MobEffect> secondary) {
        if (secondary == null) {
            return true;
        }
        if (menu.getLevels() < 4) {
            return false;
        }
        if (primary.equals(secondary)) {
            return true;
        }
        return BeaconBlockEntity.BEACON_EFFECTS.size() > 3 && BeaconBlockEntity.BEACON_EFFECTS.get(3).contains(secondary);
    }

    private static @Nullable SlotSource resolveSlot(ServerPlayer player, PlayerSessions sessions, int sessionId, int slotIndex) {
        AbstractContainerMenu menu;
        Session session = null;
        if (sessionId == DesktopPackets.PLAYER_MENU_SESSION) {
            menu = player.inventoryMenu;
        } else {
            session = sessions.sessions.get(sessionId);
            if (session == null) {
                DesktopDebug.trace("server quick move dropped player={} session={} reason=missing-session", player.getName().getString(), sessionId);
                return null;
            }
            if (!session.visibleToClient) {
                DesktopDebug.trace("server quick move dropped player={} session={} reason=hidden", player.getName().getString(), sessionId);
                return null;
            }
            if (!sessions.validForAction(player, session)) {
                DesktopDebug.log("server quick move invalid player={} session={} title={}", player.getName().getString(), session.sessionId, session.title.getString());
                if (sessions.owns(session)) sessions.close(player, session.sessionId, true);
                return null;
            }
            menu = session.menu;
        }

        Slot slot = DesktopMenuBindings.slot(menu, slotIndex);
        if (slot == null) {
            DesktopDebug.trace("server quick move dropped player={} session={} slot={} reason=out-of-range", player.getName().getString(), sessionId, slotIndex);
            return null;
        }

        return new SlotSource(sessionId, menu, slot, session);
    }

    private static List<net.minecraft.world.inventory.Slot> quickMoveTargets(ServerPlayer player, PlayerSessions sessions, SlotSource source, DesktopQuickMovePayload payload) {
        return quickMoveTargets(player, sessions, source, payload.targetKind(), payload.targetSessionId());
    }

    private static List<net.minecraft.world.inventory.Slot> quickMoveTargets(
        ServerPlayer player,
        PlayerSessions sessions,
        SlotSource source,
        int targetKind,
        int targetSessionId
    ) {
        if (targetKind == DesktopPackets.QUICK_TARGET_PLAYER_EQUIPMENT) {
            // These are precisely the crafting inputs, armor and offhand shown by Character.
            // Result slot zero is an output and must never become an insertion destination.
            List<Slot> equipment = new ArrayList<>(com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.quickMoveTargets(player, source.slot.getItem()));
            for (int slotIndex = 1; slotIndex <= 8 && slotIndex < player.inventoryMenu.slots.size(); slotIndex++) {
                equipment.add(player.inventoryMenu.slots.get(slotIndex));
            }
            if (player.inventoryMenu.slots.size() > 45) equipment.add(player.inventoryMenu.slots.get(45));
            return equipment;
        }
        if (targetKind == DesktopPackets.QUICK_TARGET_PLAYER_STORAGE) {
            List<Slot> storage = new ArrayList<>(mainInventorySlots(player));
            storage.addAll(hotbarSlots(player));
            return storage;
        }
        if (targetKind == DesktopPackets.QUICK_TARGET_SESSION) {
            Session targetSession = sessions.sessions.get(targetSessionId);
            if (targetSession != null && targetSession.visibleToClient && sessions.validForAction(player, targetSession)) {
                if (targetSession.menu instanceof AbstractFurnaceMenu furnace && furnace.slots.size() > 1) {
                    ItemStack stack = source.slot.getItem();
                    if (furnace.getSlot(1).mayPlace(stack)) {
                        Level level = player.level();
                        return List.of(furnaceFuelTarget(furnace, stack, level.getRecipeManager(), level));
                    }
                }
                // Inserting an input can immediately replace the derived output (e.g. a
                // grindstone). It is neither an insertion target nor stable storage.
                List<Slot> targets = containerSlots(targetSession.menu, player);
                targets.removeIf(slot -> isVanillaResultSlot(targetSession.menu, slot.index)
                    || DesktopOutputSlots.consumesRecipe(targetSession.menu, slot));
                return targets;
            }
            return List.of();
        }

        if (targetKind == DesktopPackets.QUICK_TARGET_HOTBAR && !isPlayerInventorySlot(player, source.slot)) {
            return hotbarSlots(player);
        }

        return defaultPlayerTargets(player, source.slot);
    }

    /** Vanilla tries the cooking input first for dual-use fuels, even if the input is full.
     * Custom menus can use a different recipe type. Native gesture handlers run before this route. */
    static Slot furnaceFuelTarget(AbstractFurnaceMenu furnace, ItemStack stack, RecipeManager recipes, Level level) {
        Class<?> type = furnace.getClass();
        if ((type == FurnaceMenu.class || type == SmokerMenu.class || type == BlastFurnaceMenu.class)
                && recipes.getRecipeFor(cookingType(furnace), new SingleRecipeInput(stack), level).isPresent()) {
            return furnace.getSlot(0);
        }
        return furnace.getSlot(1);
    }

    /**
     * A menu may either opt a slot into Salt's explicit destination routing, or retain its native
     * DEFAULT quick-move implementation. Slots which opt into neither (notably settings/memory
     * displays) are never fed through the generic transfer path.
     */
    private static boolean allowsQuickMoveRouting(AbstractContainerMenu menu, Slot slot, int targetKind) {
        // A native filter may use Shift-click to edit its sample. Never let SIU
        // extract the sample into a different inventory.
        return targetKind == DesktopPackets.QUICK_TARGET_DEFAULT && DesktopMenuBindings.useNativeQuickMove(menu)
            || !DesktopMenuBindings.isVirtualSlot(menu, slot) && DesktopMenuBindings.allowsTargetedQuickMoveSource(menu, slot);
    }

    /** Finds the target menu's logical slot that wraps the exact same physical source slot. */
    private static List<net.minecraft.world.inventory.Slot> defaultPlayerTargets(ServerPlayer player, net.minecraft.world.inventory.Slot sourceSlot) {
        boolean sourceIsPlayerInventory = isPlayerInventorySlot(player, sourceSlot);
        boolean sourceIsMainInventory = InventoryExpansion.isMainInventorySlot(player, sourceSlot);
        int sourceContainerSlot = sourceSlot.getContainerSlot();
        if (sourceIsPlayerInventory || sourceIsMainInventory) {
            List<Slot> destinations = new ArrayList<>(com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.quickMoveTargets(player, sourceSlot.getItem()));
            destinations.addAll(sourceIsMainInventory ? hotbarSlots(player) : mainInventorySlots(player));
            return destinations;
        }

        List<net.minecraft.world.inventory.Slot> slots = new ArrayList<>();
        slots.addAll(mainInventorySlots(player));
        slots.addAll(hotbarSlots(player));
        return slots;
    }

    private static boolean moveSlotStack(
        ServerPlayer player,
        PlayerSessions sessions,
        SlotSource source,
        AbstractContainerMenu targetMenu,
        List<net.minecraft.world.inventory.Slot> targets,
        QuickMoveWorkBudget workBudget
    ) {
        return moveSlotStack(player, sessions, source, targetMenu, targets, workBudget, false, false);
    }

    private static boolean moveSlotStack(
        ServerPlayer player, PlayerSessions sessions, SlotSource source, AbstractContainerMenu targetMenu,
        List<Slot> targets, QuickMoveWorkBudget workBudget, boolean sortExtraction, boolean onePerSource
    ) {
        Slot sourceSlot = source.slot;
        // Storage integrations can select player and hotbar sources separately
        // from the storage-side list filtered by inventorySortSlots.
        if (DesktopFavorites.isFavorite(sourceSlot.getItem())) return false;
        boolean nativeResult = isVanillaResultSource(source, sourceSlot.index);
        if (!com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(sourceSlot) || sourceSlot.isFake() && !nativeResult
            || DesktopMenuBindings.isVirtualSlot(source.menu, sourceSlot) || !sourceSlot.hasItem() || !sourceSlot.mayPickup(player)) {
            return false;
        }

        ItemStack sourceBefore = sourceSlot.getItem().copy();
        ItemStack moving = sourceBefore.copy();
        // Modded converters also repopulate a ResultContainer from onTake. Rolling back
        // the destination after this callback would consume the input and lose the output.
        boolean replenishingResult = !(source.menu instanceof AbstractFurnaceMenu)
            && (nativeResult || DesktopOutputSlots.recipeResult(source.menu, sourceSlot));
        ItemStack carriedBefore = player.inventoryMenu.getCarried().copy();
        List<Slot> uniqueTargets = uniqueQuickMoveTargets(source, targetMenu, targets);
        // Modded placement and capacity checks can trigger callbacks. Snapshot all destinations
        // before planning so that a changed neighbour cannot become the new baseline.
        int targetCount = uniqueTargets.size();
        workBudget.requireAvailable(Math.max(1, targetCount) + 2L * (targetCount + 1L));
        workBudget.consume(Math.max(1, targetCount));
        List<SlotMutationPlan> plans = new ArrayList<>(uniqueTargets.size());
        for (Slot target : uniqueTargets) {
            plans.add(new SlotMutationPlan(targetMenu, target, target.getItem()));
        }

        try {
            int insertions = onePerSource ? Math.min(1, targetCount)
                : plannedQuickMoveInsertions(player, targetMenu, uniqueTargets, moving);
            workBudget.requireAvailable((3L * insertions + 2L) * (targetCount + 1L));
            // Take-only slots can also refill onTake. Never spend an input on a partial delivery.
            boolean wholeBatch = !sortExtraction && sourceBefore.getCount() > 1
                && !isPlayerInventorySlot(player, sourceSlot)
                && (replenishingResult || !nativeResult && DesktopOutputSlots.takeOnly(sourceSlot));
            if (wholeBatch && (onePerSource || !craftOutputFits(player, targetMenu, moving, uniqueTargets))) {
                verifyQuickMoveTransaction(player, carriedBefore, source, moving, plans, workBudget);
                return false;
            }
            boolean hotbarFirst = nativeResult && source.menu instanceof RecipeBookMenu<?, ?> && !(source.menu instanceof AbstractFurnaceMenu)
                && targetMenu == player.inventoryMenu && uniqueTargets.stream().anyMatch(slot -> isPlayerHotbarSlot(player, slot));
            java.util.function.Predicate<Slot> first = slot -> !hotbarFirst || isPlayerHotbarSlot(player, slot);
            int moved;
            if (onePerSource) {
                // The candidate has already passed the ordinary slot and capacity filters.
                // Keep the full source snapshot for validation, taking a single item only at insertion.
                moved = plans.isEmpty() ? 0 : insertQuickMoveTarget(
                    player, sessions, source, targetMenu, plans.get(0), moving, carriedBefore, plans, workBudget, 1);
            } else {
                moved = insertIntoMatchingSlots(
                    player, sessions, source, targetMenu, plans, moving, carriedBefore, workBudget, first
                );
                moved += insertIntoEmptySlots(
                    player, sessions, source, targetMenu, plans, moving, carriedBefore, workBudget, first
                );
                if (hotbarFirst) {
                    java.util.function.Predicate<Slot> remaining = slot -> !isPlayerHotbarSlot(player, slot);
                    moved += insertIntoMatchingSlots(player, sessions, source, targetMenu, plans, moving, carriedBefore, workBudget, remaining);
                    moved += insertIntoEmptySlots(player, sessions, source, targetMenu, plans, moving, carriedBefore, workBudget, remaining);
                }
            }
            // Even a target that reports a zero insertion may have run arbitrary container
            // callbacks. Validate the complete source/target set before treating this as a no-op.
            verifyQuickMoveTransaction(player, carriedBefore, source, moving, plans, workBudget);
            if (moved <= 0) {
                return false;
            }
            if (wholeBatch && !moving.isEmpty()) {
                // A handler may accept less than its advertised capacity.
                rollback(player, sessions).rollbackQuickMoveTransaction(
                    new SlotMutationPlan(source.menu, source.slot, source.physicalOwner, source.physicalIndex, sourceBefore),
                    carriedBefore, plans
                );
                return false;
            }

            ItemStack remainder = moving.copy();
            final int extractedCount = moved;
            withMenuNetworkSession(player, sessions, source.menu, () -> {
                if (sortExtraction || nativeResult || replenishingResult) {
                    sourceSlot.onQuickCraft(remainder, sourceBefore);
                }
                sourceSlot.onTake(player, sourceBefore.copyWithCount(extractedCount));
            });
            // Recipe result callbacks consume inputs and may publish the next recipe's
            // result. That newly computed output belongs to the source rather than this transfer.
            // Keep checking the source's original physical identity, the cursor and every target.
            // Some mods implement the output with their own Slot and Container. A verified
            // empty source can be refilled by onTake even without vanilla recipe metadata.
            // Never infer recipe consumption for a partial transfer or a writable slot.
            boolean refilledOutput = moving.isEmpty() && !sortExtraction && !nativeResult
                && !replenishingResult && !isPlayerInventorySlot(player, sourceSlot)
                && DesktopOutputSlots.takeOnly(sourceSlot) && !sourceSlot.mayPlace(sourceBefore);
            ItemStack afterTake = replenishingResult || refilledOutput ? sourceSlot.getItem().copy() : moving;
            verifyQuickMoveTransaction(player, carriedBefore, source, afterTake, plans, workBudget);
            if (replenishingResult && !remainder.isEmpty()) {
                // CraftingMenu's native quick-move also drops an uninserted partial output after
                // consuming one recipe. Never discard it when a precise destination partly fills.
                player.drop(remainder.copy(), false);
            }
            return true;
        } catch (RuntimeException exception) {
            try {
                rollback(player, sessions).rollbackQuickMoveTransaction(
                    new SlotMutationPlan(source.menu, source.slot, source.physicalOwner, source.physicalIndex, sourceBefore),
                    carriedBefore, plans
                );
            } catch (RuntimeException rollbackException) {
                if (exception != rollbackException) exception.addSuppressed(rollbackException);
            }
            throw exception;
        }
    }

    private static void verifyQuickMoveTransaction(
        ServerPlayer player,
        ItemStack expectedCarried,
        SlotSource source,
        ItemStack expectedSource,
        List<SlotMutationPlan> plans,
        QuickMoveWorkBudget workBudget
    ) {
        workBudget.consume(plans.size() + 1L);
        IdentityHashMap<Object, Set<Integer>> physicalSlots = new IdentityHashMap<>();
        if (!matchesPhysicalSlot(
                source.menu, source.slot, source.physicalOwner, source.physicalIndex
            )
            || !rememberPhysicalSlot(physicalSlots, source.physicalOwner, source.physicalIndex)) {
            throw new IllegalStateException("Quick-move source physical identity changed");
        }
        if (!ItemStack.matches(expectedCarried, player.inventoryMenu.getCarried())) {
            throw new IllegalStateException("Quick-move callback changed the canonical cursor");
        }
        if (!ItemStack.matches(expectedSource, source.slot.getItem())) {
            throw new IllegalStateException("Quick-move source changed after its verified commit");
        }
        for (SlotMutationPlan plan : plans) {
            if (!plan.claim(physicalSlots)
                || !plan.matchesExpected()) {
                throw new IllegalStateException("Quick-move target changed after its verified commit");
            }
        }
    }

    private static List<Slot> uniqueQuickMoveTargets(
        SlotSource source,
        AbstractContainerMenu targetMenu,
        List<Slot> targets
    ) {
        IdentityHashMap<Object, Set<Integer>> physicalSlots = new IdentityHashMap<>();
        if (!matchesPhysicalSlot(source.menu, source.slot, source.physicalOwner, source.physicalIndex)
            || !rememberPhysicalSlot(physicalSlots, source.physicalOwner, source.physicalIndex)) {
            return List.of();
        }
        List<Slot> unique = new ArrayList<>(targets.size());
        for (Slot target : targets) {
            if (!DesktopMenuBindings.isVirtualSlot(targetMenu, target) && rememberPhysicalSlot(physicalSlots, targetMenu, target)) {
                unique.add(target);
            }
        }
        return unique;
    }

    /** Match the merge-before-empty order. A handler may still accept less than advertised. */
    private static int plannedQuickMoveInsertions(ServerPlayer player, AbstractContainerMenu menu,
                                                  List<Slot> slots, ItemStack stack) {
        int left = stack.getCount();
        int insertions = 0;
        for (int pass = stack.isStackable() ? 0 : 1; pass < 2; pass++) {
            for (Slot slot : slots) {
                ItemStack present = slot.getItem();
                if (present.isEmpty() != (pass == 1) || !present.isEmpty() && !ItemStack.isSameItemSameComponents(stack, present)
                    || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(slot)
                    || slot.isFake() || DesktopItemSourceLocks.isSlotLocked(player, slot) || !slot.mayPlace(stack)) continue;
                int room = slotCapacity(menu, slot, stack) - present.getCount();
                if (room <= 0) continue;
                insertions++;
                left -= room;
                if (left <= 0) return insertions;
            }
        }
        return insertions;
    }

    private static int insertIntoMatchingSlots(
        ServerPlayer player,
        PlayerSessions sessions,
        SlotSource source,
        AbstractContainerMenu targetMenu,
        List<SlotMutationPlan> targets,
        ItemStack moving,
        ItemStack carriedBefore,
        QuickMoveWorkBudget workBudget,
        java.util.function.Predicate<Slot> eligible
    ) {
        if (!moving.isStackable()) {
            return 0;
        }

        int moved = 0;
        for (SlotMutationPlan plan : targets) {
            if (moving.isEmpty()) {
                break;
            }
            Slot target = plan.slot();
            if (!eligible.test(target)) continue;
            if (!plan.matchesExpected()) {
                throw new IllegalStateException("Quick-move target changed before matching-slot insertion");
            }
            if (!com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(target) || target.isFake() || !target.hasItem()) {
                continue;
            }
            if (!ItemStack.isSameItemSameComponents(moving, target.getItem())) {
                continue;
            }
            if (!target.mayPlace(moving)) {
                continue;
            }
            moved += insertQuickMoveTarget(
                player, sessions, source, targetMenu, plan, moving, carriedBefore, targets, workBudget, moving.getCount()
            );
        }
        return moved;
    }

    private static int insertIntoEmptySlots(
        ServerPlayer player,
        PlayerSessions sessions,
        SlotSource source,
        AbstractContainerMenu targetMenu,
        List<SlotMutationPlan> targets,
        ItemStack moving,
        ItemStack carriedBefore,
        QuickMoveWorkBudget workBudget,
        java.util.function.Predicate<Slot> eligible
    ) {
        int moved = 0;
        for (SlotMutationPlan plan : targets) {
            if (moving.isEmpty()) {
                break;
            }
            Slot target = plan.slot();
            if (!eligible.test(target)) continue;
            if (!plan.matchesExpected()) {
                throw new IllegalStateException("Quick-move target changed before empty-slot insertion");
            }
            if (!com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(target) || target.isFake() || target.hasItem()) {
                continue;
            }
            if (!target.mayPlace(moving)) {
                continue;
            }
            moved += insertQuickMoveTarget(
                player, sessions, source, targetMenu, plan, moving, carriedBefore, targets, workBudget, moving.getCount()
            );
        }
        return moved;
    }

    private static int insertQuickMoveTarget(
        ServerPlayer player,
        PlayerSessions sessions,
        SlotSource source,
        AbstractContainerMenu targetMenu,
        SlotMutationPlan plan,
        ItemStack moving,
        ItemStack carriedBefore,
        List<SlotMutationPlan> plans, QuickMoveWorkBudget workBudget, int offered
    ) {
        Slot target = plan.slot();
        offered = Math.min(offered, slotCapacity(targetMenu, target, moving) - target.getItem().getCount());
        if (offered <= 0) return 0;
        // A handler can decline a planned insertion or accept only part of it. Reserve all
        // three verification passes plus both final checks before touching another target.
        workBudget.requireAvailable(5L * (plans.size() + 1L));
        verifyQuickMoveTransaction(player, carriedBefore, source, moving, plans, workBudget);
        ItemStack sourceBefore = source.slot.getItem().copy();
        ItemStack targetBefore = plan.expected();
        if (DesktopItemSourceLocks.isSlotLocked(player, source.slot)
            || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(source.slot)
            || source.slot.isFake() && !isVanillaResultSource(source, source.slot.index)
            || !source.slot.hasItem()
            || !source.slot.mayPickup(player)
            || !ItemStack.matches(sourceBefore, moving)) {
            throw new IllegalStateException("Quick-move source changed or became ineligible before target commit");
        }
        if (DesktopItemSourceLocks.isSlotLocked(player, target)
            || !com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.serverSlotActive(target)
            || target.isFake()) {
            return 0;
        }

        if (!ItemStack.matches(targetBefore, target.getItem())) {
            throw new IllegalStateException("Quick-move target changed before target commit");
        }

        ItemStack attempt = sourceBefore.copyWithCount(offered);
        ItemStack[] returnedRemainder = {null};
        withMenuNetworkSession(player, sessions, targetMenu, () ->
            returnedRemainder[0] = target.safeInsert(attempt)
        );
        ItemStack remainder = returnedRemainder[0];
        if (remainder == null
            || !remainder.isEmpty() && !ItemStack.isSameItemSameComponents(sourceBefore, remainder)
            || remainder.getCount() < 0
            || remainder.getCount() > offered) {
            throw new IllegalStateException("Quick-move target returned an invalid remainder");
        }
        int inserted = offered - remainder.getCount();
        if (inserted <= 0) {
            if (!ItemStack.matches(targetBefore, target.getItem())) {
                throw new IllegalStateException("Quick-move target changed without consuming an item");
            }
            verifyQuickMoveTransaction(player, carriedBefore, source, moving, plans, workBudget);
            return 0;
        }

        ItemStack expectedTarget = targetBefore.isEmpty()
            ? sourceBefore.copyWithCount(inserted)
            : targetBefore.copyWithCount(Math.addExact(targetBefore.getCount(), inserted));
        if (!ItemStack.matches(expectedTarget, target.getItem())) {
            throw new IllegalStateException("Quick-move target gain could not be verified");
        }
        if (!ItemStack.matches(sourceBefore, source.slot.getItem())) {
            throw new IllegalStateException("Quick-move source changed during target insertion");
        }
        plan.expect(expectedTarget);
        verifyQuickMoveTransaction(player, carriedBefore, source, moving, plans, workBudget);

        ItemStack sourceAfter = sourceBefore.copy();
        sourceAfter.shrink(inserted);
        withMenuNetworkSession(player, sessions, source.menu, () -> {
            if (!DesktopResultSlots.writeCraftingOutput(source.menu, source.slot, sourceAfter))
                source.slot.setByPlayer(sourceAfter.copy(), sourceBefore.copy());
        });
        // The shared remainder is updated only after both physical slots have committed.
        moving.setCount(sourceAfter.getCount());
        verifyQuickMoveTransaction(player, carriedBefore, source, moving, plans, workBudget);
        return inserted;
    }

    private static SlotRollback rollback(ServerPlayer player, PlayerSessions sessions) {
        return new SlotRollback(
            player.inventoryMenu, stack -> setSharedCarried(player, sessions, stack),
            (menu, slot, snapshot, description) -> restoreSlot(player, sessions, menu, slot, snapshot, description),
            ItemStack::isSameItemSameComponents
        );
    }

    private static void restoreSlot(
        ServerPlayer player,
        PlayerSessions sessions,
        AbstractContainerMenu menu,
        Slot slot,
        ItemStack snapshot,
        String description
    ) {
        ItemStack replaced = slot.getItem().copy();
        withMenuNetworkSession(player, sessions, menu, () -> {
            if (!DesktopResultSlots.writeCraftingOutput(menu, slot, snapshot))
                slot.setByPlayer(snapshot.copy(), replaced);
        });
        if (!ItemStack.matches(snapshot, slot.getItem())) {
            throw new IllegalStateException(description + " rollback could not be verified");
        }
    }

    private static List<net.minecraft.world.inventory.Slot> containerSlots(AbstractContainerMenu menu, ServerPlayer player) {
        List<net.minecraft.world.inventory.Slot> slots = new ArrayList<>();
        for (net.minecraft.world.inventory.Slot slot : DesktopMenuBindings.all(menu)) {
            if (!DesktopMenuBindings.isPlayerInventorySlot(menu, slot, player.getInventory()) && !InventoryExpansion.isExtraSlot(slot)
                && !DesktopMenuBindings.isVirtualSlot(menu, slot)) {
                slots.add(slot);
            }
        }
        return slots;
    }

    private static List<net.minecraft.world.inventory.Slot> mainInventorySlots(ServerPlayer player) {
        List<net.minecraft.world.inventory.Slot> slots = new ArrayList<>();
        for (net.minecraft.world.inventory.Slot slot : player.inventoryMenu.slots) {
            if (InventoryExpansion.isMainInventorySlot(player, slot)) {
                slots.add(slot);
            }
        }
        slots.sort(Comparator.comparingInt(InventoryExpansion::storageOrder));
        return slots;
    }

    private static List<net.minecraft.world.inventory.Slot> hotbarSlots(ServerPlayer player) {
        List<net.minecraft.world.inventory.Slot> slots = new ArrayList<>();
        for (net.minecraft.world.inventory.Slot slot : player.inventoryMenu.slots) {
            if (isPlayerInventorySlot(player, slot) && slot.getContainerSlot() >= 0 && slot.getContainerSlot() < 9) {
                slots.add(slot);
            }
        }
        return slots;
    }

    private static boolean isPlayerInventorySlot(ServerPlayer player, net.minecraft.world.inventory.Slot slot) {
        return slot.container == player.getInventory();
    }

    private static @Nullable Container containerForMenu(AbstractContainerMenu menu) {
        if (menu instanceof ChestMenu chestMenu) {
            return chestMenu.getContainer();
        }

        return null;
    }

    private static boolean containsContainer(Container owner, Container target) {
        return owner == target || owner instanceof CompoundContainer compoundContainer && compoundContainer.contains(target);
    }

    private static void clickMenu(int debugId, ServerPlayer player, PlayerSessions sessions, AbstractContainerMenu menu, int slotIndex, int button, ClickType input, ItemStack clientCarried) {
        if (!mayMutateInventory(player) || !sessions.canClick(player, menu)) {
            DesktopDebug.trace("server click ignored id={} player={} menu={} reason=invalid-player-or-menu", debugId, player.getName().getString(), menu.containerId);
            return;
        }
        if (slotIndex != AbstractContainerMenu.SLOT_CLICKED_OUTSIDE
            && DesktopMenuBindings.slot(menu, slotIndex) == null) {
            DesktopDebug.trace("server click ignored id={} player={} menu={} slot={} reason=out-of-range", debugId, player.getName().getString(), menu.containerId, slotIndex);
            return;
        }

        ItemStack slotBefore = serverSlotStack(menu, slotIndex);
        ItemStack carriedBefore = player.inventoryMenu.getCarried().copy();
        ItemStack menuCarriedBefore = menu.getCarried().copy();
        ItemStack effectiveCarried = player.hasInfiniteMaterials() ? clientCarried.copy() : player.inventoryMenu.getCarried().copy();
        if (input == ClickType.QUICK_MOVE && slotIndex >= 0) {
            Slot source = DesktopMenuBindings.slot(menu, slotIndex);
            if (source != null && DesktopFavorites.isFavorite(source.getItem())) return;
        }
        if (DesktopItemSources.shouldRejectClick(player, menu, slotIndex, button, input, effectiveCarried)) {
            DesktopDebug.trace(
                "server click ignored id={} player={} menu={} slot={} button={} input={} reason=locked-item-source",
                debugId,
                player.getName().getString(),
                menu.containerId,
                slotIndex,
                button,
                input
            );
            syncPlayerMenu(player);
            syncCarried(player, sessions);
            return;
        }
        DesktopDebug.trace(
            "server click before id={} player={} menu={} slot={} button={} input={} slotBefore={} sessionsCarried={} menuCarried={} clientCarried={} effectiveCarried={} creative={}",
            debugId,
            player.getName().getString(),
            menu.containerId,
            slotIndex,
            button,
            input,
            slotBefore,
            carriedBefore,
            menuCarriedBefore,
            clientCarried,
            effectiveCarried,
            player.hasInfiniteMaterials()
        );
        boolean committedCarried = false;
        try {
            menu.setCarried(effectiveCarried);
            withCursorMutation(menu, () -> withMenuNetworkSession(player, sessions, menu, () -> {
                if (button == 0 || button == 1) {
                    if (input == ClickType.THROW && slotIndex >= 0 && menu.getCarried().isEmpty()) {
                        Slot slot = DesktopMenuBindings.slot(menu, slotIndex);
                        if (slot != null && DesktopServerApi.handleDrop(player, menu, slot, button == 1)) return;
                    } else if (input == ClickType.PICKUP && slotIndex == AbstractContainerMenu.SLOT_CLICKED_OUTSIDE
                            && !menu.getCarried().isEmpty() && DesktopServerApi.handleDrop(player, menu, null, button == 0)) return;
                }
                menu.clicked(slotIndex, button, input, player);
            }));
            player.inventoryMenu.setCarried(menu.getCarried().copy());
            committedCarried = true;
        } catch (RuntimeException exception) {
            player.inventoryMenu.setCarried(carriedBefore.copy());
            throw exception;
        } finally {
            if (!committedCarried) {
                player.inventoryMenu.setCarried(carriedBefore.copy());
            }
            clearDetachedCarried(sessions);
        }
        DesktopDebug.trace(
            "server click after id={} player={} menu={} slot={} slotAfter={} sessionsCarried={} playerMenuCarried={}",
            debugId,
            player.getName().getString(),
            menu.containerId,
            slotIndex,
            serverSlotStack(menu, slotIndex),
            player.inventoryMenu.getCarried(),
            player.inventoryMenu.getCarried()
        );
    }

    private static boolean revalidatesPlayerClick(ServerPlayer player, PlayerSessions sessions, int revision,
            int slot, int button, String input, ItemStack clientCarried) {
        if (!"PICKUP".equals(input) || (button != 0 && button != 1)) return false;
        var menu = player.inventoryMenu;
        long now = System.nanoTime();
        if (sessions.playerClickSnapshots.permits(revision, slot, menu.slots, menu.getCarried(), clientCarried,
                candidate -> DesktopItemSourceLocks.isSlotLocked(player, candidate), now)) return true;
        if (!MouseHand.active(player) || player.containerMenu != menu) return false;
        boolean deposit = sessions.playerClickSnapshots.permitsCursorDeposit(revision, slot, menu.slots,
            menu.getCarried(), clientCarried, candidate -> isPlayerInventorySlot(player, candidate)
                && candidate.getContainerSlot() >= 0
                && candidate.getContainerSlot() < net.minecraft.world.entity.player.Inventory.INVENTORY_SIZE
                && candidate.isActive() && !candidate.isFake() && !DesktopMenuBindings.isVirtualSlot(menu, candidate)
                && !DesktopItemSourceLocks.isSlotLocked(player, candidate), now);
        if (deposit) DesktopDebug.trace("server mouse-hand deposit after pickup slot={} revision={} current={}",
            slot, revision, menu.getStateId());
        return deposit;
    }

    private static ItemStack serverSlotStack(AbstractContainerMenu menu, int slotIndex) {
        Slot slot = DesktopMenuBindings.slot(menu, slotIndex);
        if (slot == null) {
            return ItemStack.EMPTY;
        }

        return slot.getItem().copy();
    }

    private static void syncCarried(ServerPlayer player, PlayerSessions sessions) {
        sessions.playerClickSnapshots.rememberPublished(player.inventoryMenu, System.nanoTime());
        sendPublishedCarried(player, sessions);
    }

    private static void sendPublishedCarried(ServerPlayer player, PlayerSessions sessions) {
        ItemStack carried = sessions.playerClickSnapshots.publishCursor(player.inventoryMenu);
        DesktopDebug.trace("server sync carried player={} stack={}", player.getName().getString(), carried);
        send(player, new DesktopCarriedPayload(
            sessions.connectionNonce, 0L, sessions.playerSessionToken, player.inventoryMenu.getStateId(), carried
        ));
    }

    private static void syncPlayerMenu(ServerPlayer player) {
        InventoryExpansion.appendMissingMenuSlots(player.inventoryMenu, player);
        PlayerSessions snapshotOwner = PLAYERS.get(player);
        if (snapshotOwner != null) snapshotOwner.playerClickSnapshots.rememberPublished(player.inventoryMenu, System.nanoTime());
        int stateId = player.inventoryMenu.getStateId();
        for (int slotIndex = 0; slotIndex < player.inventoryMenu.slots.size(); slotIndex++) {
            Slot slot = player.inventoryMenu.slots.get(slotIndex);
            if (slotIndex >= InventoryExpansion.VANILLA_PLAYER_MENU_SLOTS
                    && com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.hasDynamicEquipment()) {
                String key = com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.slotKey(slot);
                if (!key.isEmpty()) send(player, new DesktopPackets.DesktopPlayerSlotPayload(key, stateId, slot.getItem().copy()));
                continue;
            }
            send(player, new DesktopSlotPayload(
                DesktopPackets.PLAYER_MENU_SESSION,
                slotIndex,
                stateId,
                slot.getItem().copy()
            ));
        }
        DesktopDebug.trace("server sync player-menu player={} slots={}", player.getName().getString(), player.inventoryMenu.slots.size());
    }

    private static void requireCursorContext(ServerPlayer player, PlayerSessions sessions, Session session) {
        var level = player.level();
        var server = level == null ? null : level.getServer();
        if (server == null || !server.isSameThread() || PLAYERS.get(player) != sessions
            || !sessions.validForAction(player, session)) {
            throw new IllegalStateException("Shared cursor access requires a live server-thread session");
        }
    }

    private static void setSharedCarried(ServerPlayer player, PlayerSessions sessions, ItemStack stack) {
        player.inventoryMenu.setCarried(stack.copy());
        clearDetachedCarried(sessions);
    }

    private static void clearDetachedCarried(PlayerSessions sessions) {
        for (Session session : sessions.sessions.values()) {
            session.menu.setCarried(ItemStack.EMPTY);
        }
    }

    public static void syncCraftingResult(ServerPlayer player, CraftingMenu menu) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null || !sessions.isActive() || !sessions.hasCapability(DesktopProtocol.CAP_CUSTOM_WINDOWS)) {
            return;
        }

        for (Session session : sessions.sessions.values()) {
            if (session.menu == menu && session.visibleToClient) {
                syncCraftingResultSlot(player, session);
                return;
            }
        }
    }

    private static void syncCraftingResultSlot(ServerPlayer player, Session session) {
        if (!(session.menu instanceof CraftingMenu craftingMenu)) {
            return;
        }

        Slot resultSlot = craftingMenu.slots.get(0);
        int slotIndex = session.menu.slots.indexOf(resultSlot);
        if (slotIndex < 0) {
            return;
        }

        // This direct sync bypasses AbstractContainerMenu.broadcastChanges. Its delta
        // baseline must still reflect what the client saw. Otherwise a deferred result
        // going from four planks to empty and back to four loses the final update.
        ItemStack snapshot = resultSlot.getItem().copy();
        send(player, new DesktopSlotPayload(session.sessionId, slotIndex, craftingMenu.getStateId(), snapshot));
        craftingMenu.setRemoteSlot(slotIndex, snapshot);
    }

    private static void syncMerchantOffers(ServerPlayer player, Session session) {
        syncMerchantOffers(player, session, true);
    }

    private static void syncMerchantOffers(ServerPlayer player, Session session, boolean force) {
        if (!(session.menu instanceof DesktopMerchantAccess merchantMenu)) {
            return;
        }

        // Native merchant XP and offer uses are not ordinary menu data slots.
        // Refresh their existing payload when their authoritative values change,
        // including after purchases/restocks, without resending every tick.
        MerchantOffers offers = merchantMenu.desktopOffers();
        var buffer = DesktopPayloadCodecs.wrap(io.netty.buffer.Unpooled.buffer(), player.registryAccess());
        byte[] state;
        try {
            NativePacketContext.run(player,()->MerchantOffers.STREAM_CODEC.encode(buffer, offers));
            buffer.writeVarInt(merchantMenu.desktopLevel());buffer.writeVarInt(merchantMenu.desktopXp());
            buffer.writeBoolean(merchantMenu.desktopShowProgress());buffer.writeBoolean(merchantMenu.desktopCanRestock());
            state = new byte[buffer.readableBytes()];buffer.getBytes(buffer.readerIndex(),state);
        } finally {buffer.release();}
        if (!force && java.util.Arrays.equals(state,session.merchantSyncState)) return;
        session.merchantSyncState = state;
        send(player, new DesktopMerchantOffersPayload(
            session.sessionId,
            offers,
            merchantMenu.desktopLevel(),
            merchantMenu.desktopXp(),
            merchantMenu.desktopShowProgress(),
            merchantMenu.desktopCanRestock()
        ));
    }

    private static boolean isPlayerHotbarSlot(ServerPlayer player, Slot slot) {
        return isPlayerInventorySlot(player, slot) && slot.getContainerSlot() >= 0 && slot.getContainerSlot() < 9;
    }

    /** Vanilla owns the grid return/drop rules; the retained desktop cursor has separate ownership. */
    private static void settlePlayerCraftingGrid(ServerPlayer player, PlayerSessions sessions) {
        endRecipeHover(player, sessions);
        ItemStack carried = player.inventoryMenu.getCarried().copy();
        player.inventoryMenu.setCarried(ItemStack.EMPTY);
        try { player.inventoryMenu.removed(player); }
        finally { setSharedCarried(player, sessions, carried); }
        broadcastGesture(player, sessions);
    }

    private static void closeSession(ServerPlayer player, DesktopCloseSessionPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null
            || !preauthorizesSession(sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(), 0L, false)
            // A real session can be closed exactly once. Dropping its authenticated
            // close leaves an invisible menu open after the client discards its token.
            || (payload.sessionId() == DesktopPackets.PLAYER_MENU_SESSION && !sessions.allowControl(player, "close", 1.0D))
            || authorizeSession(
                player, sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(), 0L, false, "close"
            ) == null) {
            return;
        }
        if (payload.sessionId() == DesktopPackets.PLAYER_MENU_SESSION) {
            settlePlayerCraftingGrid(player, sessions);
            return;
        }
        Session closing = sessions.sessions.get(payload.sessionId());
        if (closing != null && closing.companion != null) return;
        DesktopDebug.log("server close request player={} session={}", player.getName().getString(), payload.sessionId());
        // The client flushes native state and sends ordinary closes for known
        // peers before the user's individual close. Do not consume that close early.
        if (closing != null && payload.individualClose()) sessions.closeGroup(player, closing, true, true);
        else if (closing != null) sessions.close(player, closing.sessionId, true);
    }

    private static void finishWorkspace(ServerPlayer player, DesktopFinishWorkspacePayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (payload.sessionId() != DesktopPackets.PLAYER_MENU_SESSION || sessions == null
            || !preauthorizesSession(sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(), 0L, false)
            || !sessions.allowControl(player, "close", 1.0D)
            || authorizeSession(
                player, sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(), 0L, false, "close"
            ) == null) {
            return;
        }
        endRecipeHover(player, sessions);
        // Vanilla returns the shared cursor and 2x2 inputs, dropping only overflow.
        player.inventoryMenu.removed(player);
        setSharedCarried(player, sessions, ItemStack.EMPTY);
        broadcastGesture(player, sessions);
    }



    private static void setSessionVisibility(ServerPlayer player, DesktopSessionVisibilityPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            DesktopDebug.trace("server visibility dropped player={} session={} reason=not-ready", player.getName().getString(), payload.sessionId());
            return;
        }

        if (!preauthorizesSession(sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(), 0L, false)
            || !sessions.acceptVisibility(payload.sessionId(), payload.visible())) {
            return;
        }
        SessionAuthorization authorization = authorizeSession(
            player, sessions, payload.connectionNonce(), payload.sessionId(), payload.sessionToken(), 0L, false, "visibility"
        );
        Session session = authorization == null ? null : authorization.session();
        if (session == null) {
            return;
        }
        sessions.setVisible(player, session, payload.visible(), true);
    }

    private static void openLinkedSources(ServerPlayer player, DesktopOpenLinkedSourcesPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            DesktopDebug.trace("server linked open dropped player={} reason=not-ready", player.getName().getString());
            return;
        }
        if (!preauthorizesSession(
            sessions, payload.connectionNonce(), DesktopPackets.linkSession(payload.originSessionId()), payload.originSessionToken(),
            DesktopProtocol.CAP_LINK_GRAPH | DesktopProtocol.CAP_CUSTOM_WINDOWS, true
        )) return;
        // Siblings can each request the same batch before the client receives the
        // final open. Coalesce completed requests without charging another open.
        Session waiting = sessions.sessions.get(payload.originSessionId());
        String node = waiting != null ? waiting.sourceKey
            : payload.originSessionId() == DesktopPackets.CHARACTER_LINK ? CHARACTER_LINK_NODE : PLAYER_LINK_NODE;
        var peers = sessions.links.connectedComponent(node, MAX_RETAINED_SOURCES);
        if (waiting != null) waiting.pendingGroupOpen = false;
        if (peers.stream().noneMatch(key -> {
            if (key.equals(node) || !isBlockBackedSourceKey(key)) return false;
            var peer = sessions.sessionForSourceKey(key);
            return peer == null || !peer.visibleToClient;
        })) return;
        if (!sessions.openRate.tryConsume(System.nanoTime())) {
            // At most one outstanding request per authenticated live menu.
            // Dropping the menu also drops its request, including during death.
            if (waiting != null) waiting.pendingGroupOpen = true;
            return;
        }
        SessionAuthorization origin = authorizeSession(
            player, sessions, payload.connectionNonce(), DesktopPackets.linkSession(payload.originSessionId()), payload.originSessionToken(),
            DesktopProtocol.CAP_LINK_GRAPH | DesktopProtocol.CAP_CUSTOM_WINDOWS, true, "open-linked"
        );
        if (origin == null) {
            return;
        }
        for (String sourceKey : peers) {
            if (origin.session() != null && !sessions.owns(origin.session())) break;
            if (sourceKey.equals(node)) continue;
            if (sourceKey == null || sourceKey.isBlank() || !isBlockBackedSourceKey(sourceKey)) {
                DesktopDebug.trace("server linked open skipped player={} source={} reason=unsupported-source", player.getName().getString(), sourceKey);
                continue;
            }

            Session existing = sessions.sessionForSourceKey(sourceKey);
            if (existing != null) {
                if (!existing.visibleToClient) {
                    sessions.setVisible(player, existing, true, true);
                }
                continue;
            }

            SourceIdentity sourceIdentity = sessions.linkedIdentity(player, sourceKey);
            if (sourceIdentity == null) {
                DesktopDebug.trace("server linked open skipped player={} source={} reason=missing-source-identity", player.getName().getString(), sourceKey);
                continue;
            }
            // A batch must never evict its own origin or an unrelated window.
            if (sessions.sessions.size() >= MAX_SESSIONS) break;
            resolveRetainedSource(player, sourceKey, sourceIdentity, (level, pos) -> {
                if (!expectedSourceStillLive(player, sessions, sourceKey, sourceIdentity)
                    || sessions.linkedOpen != null || sessions.sessions.size() >= MAX_SESSIONS) return Boolean.FALSE;
                BlockState state = level.getBlockState(pos);
                sessions.linkedOpen = new LinkedOpen(sourceKey, sourceIdentity, state.getBlock() instanceof DesktopLinkedStorage);
                try {
                    if (state.getBlock() instanceof DesktopLinkedStorage storage && !storage.desktopAccessible(player, pos))
                        return Boolean.FALSE;
                    // Vanilla builds Ender Chest providers during use. Shulker boxes check
                    // lid collision there. Never replay use on an arbitrary modded block.
                    if (state.is(net.minecraft.world.level.block.Blocks.ENDER_CHEST)
                        || state.getBlock().getClass() == net.minecraft.world.level.block.ShulkerBoxBlock.class
                        || state.getBlock() instanceof DesktopLinkedStorage) {
                        var hit = new BlockHitResult(Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false);
                        state.useWithoutItem(level, player, hit);
                        return Boolean.TRUE;
                    }
                    var opener = DesktopServerApi.linkedMenuOpener(sourceIdentity.menuId());
                    if (opener != null && opener.open(player, pos, sourceIdentity.menuId())) return Boolean.TRUE;
                    MenuProvider provider = state.getMenuProvider(level, pos);
                    if (provider != null) openMenuSession(player, provider, sourceKey, false, true, null);
                    return Boolean.TRUE;
                } catch (RuntimeException | LinkageError failure) {
                    // Keep other peers independent if a publisher fails during a callback.
                    Session partial = sessions.sessionForSourceKey(sourceKey);
                    if (partial != null) sessions.close(player, partial.sessionId, true);
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                        com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                        sourceIdentity.menuId().toString(), "linked-open", "Could not reopen " + sourceKey, failure);
                    return Boolean.FALSE;
                } finally {
                    sessions.linkedOpen = null;
                }
            });
        }
    }

    private static boolean expectedSourceStillLive(ServerPlayer player, PlayerSessions sessions, String key, SourceIdentity identity) {
        // The publisher access event can itself open a menu or replace the block.
        SourceKey source = SourceKey.parse(key);
        return source != null && PLAYERS.get(player) == sessions && sessions.sessionForSourceKey(key) == null
            && source.dimension().equals(player.level().dimension().location().toString())
            && prevalidateSourcePositions(player, player.serverLevel(), source) && identity.matches(player.serverLevel(), source);
    }

    private static void updateLink(ServerPlayer player, DesktopLinkPayload payload) {
        PlayerSessions sessions = PLAYERS.get(player);
        if (sessions == null) {
            return;
        }
        int firstId = DesktopPackets.linkSession(payload.firstSessionId());
        int secondId = DesktopPackets.linkSession(payload.secondSessionId());
        if (!preauthorizesSession(
            sessions, payload.connectionNonce(), firstId, payload.firstSessionToken(),
            DesktopProtocol.CAP_LINK_GRAPH, false
        ) || !preauthorizesSession(
            sessions, payload.connectionNonce(), secondId, payload.secondSessionToken(),
            DesktopProtocol.CAP_LINK_GRAPH, false
        ) || !sessions.linkRate.tryConsume(System.nanoTime())) {
            return;
        }
        SessionAuthorization first = authorizeSession(
            player, sessions, payload.connectionNonce(), firstId, payload.firstSessionToken(),
            DesktopProtocol.CAP_LINK_GRAPH, false, "link-first"
        );
        if (first == null) return;
        SessionAuthorization second = firstId == secondId ? first : authorizeSession(
            player, sessions, payload.connectionNonce(), secondId, payload.secondSessionToken(),
            DesktopProtocol.CAP_LINK_GRAPH, false, "link-second"
        );
        if (second == null) return;
        String a = payload.firstSessionId() == DesktopPackets.CHARACTER_LINK ? CHARACTER_LINK_NODE : first.linkNode();
        String b = payload.secondSessionId() == DesktopPackets.CHARACTER_LINK ? CHARACTER_LINK_NODE : second.linkNode();
        if (payload.action() == DesktopLinkPayload.ACTION_DETACH) {
            if (a.equals(b) ? sessions.links.leaveGroup(a) : sessions.links.unlink(a, b)) sessions.saveLinks(player);
        } else if (!sessions.links.connectedComponent(a, DesktopProtocol.MAX_LINK_NODES).contains(b)
            && sessions.links.link(a, b)) {
            sessions.saveLinks(player);
        }
    }

    private static int nextSessionId(ServerPlayer player) {
        PlayerSessions sessions = sessions(player);
        for (int attempt = 0; attempt <= MAX_SESSIONS; attempt++) {
            int candidate = sessions.nextSessionId <= 0 ? 1 : sessions.nextSessionId;
            sessions.nextSessionId = candidate == Integer.MAX_VALUE ? 1 : candidate + 1;
            if (!sessions.sessions.containsKey(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("No free desktop session identifier");
    }

    private static PlayerSessions sessions(ServerPlayer player) {
        return PLAYERS.computeIfAbsent(player, ignored -> new PlayerSessions());
    }

    private static void send(ServerPlayer player, CustomPacketPayload payload) {
        boolean canSend = ServerPlayNetworking.canSend(player, payload.type());
        if (payload instanceof DesktopOpenSessionPayload openPayload && isCamelOrLlamaSpecial(openPayload.specialKind())) {
            mountDiag(
                "server_send_open player={} session={} special={} entityId={} columns={} visible={} source={} items={} data={} canSend={}",
                player.getName().getString(),
                openPayload.sessionId(),
                openPayload.specialKind(),
                openPayload.entityId(),
                openPayload.columns(),
                openPayload.display().visible(),
                openPayload.sourceKey(),
                openPayload.items().size(),
                openPayload.data().length,
                canSend
            );
        }
        if (canSend) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    private enum MutationSequence {
        NEXT,
        DUPLICATE,
        REJECTED
    }

    private static final class PlayerSessions {
        private boolean closingAll;
        private final PlayerMenuClickSnapshots playerClickSnapshots = new PlayerMenuClickSnapshots();
        private boolean automaticNativeReady;
        private Set<MenuType<?>> declinedNativeTypes=new HashSet<>();
        private Set<String> nativeTemplateMenuIds=Set.of();
        private boolean playerMenuRebuilt;
        private @Nullable RecipeHover recipeHover;
        private final LinkedHashMap<Integer, Session> sessions = new LinkedHashMap<>();
        private net.minecraft.world.level.@Nullable Level sessionWorld;
        private final Map<com.salts_inventory_update.api.desktop.DesktopInventoryIdentity, Companion> companions = new LinkedHashMap<>();

        private final LinkedHashMap<String, SourceIdentity> sourceIdentities = new LinkedHashMap<>();
        private @Nullable LinkedOpen linkedOpen;
        private final TokenBucket operationRateLimit = new TokenBucket(40.0D, 80.0D, System.nanoTime());
        private final TokenBucket controlRateLimit = new TokenBucket(10.0D, 20.0D, System.nanoTime());
        private final TokenBucket openRate = new TokenBucket(5, 10, System.nanoTime());
        private final TokenBucket linkRate = new TokenBucket(40, 4 * MAX_SESSIONS, System.nanoTime());
        private final TokenBucket modeRateLimit = new TokenBucket(1.0D, 4.0D, System.nanoTime());
        private final TokenBucket resyncRateLimit = new TokenBucket(1.0D, 2.0D, System.nanoTime());
        private final TokenBucket mutationReplayRateLimit = new TokenBucket(20.0D, 40.0D, System.nanoTime());
        private final BoundedLinkGraph<String> links = new BoundedLinkGraph<>();
        private boolean negotiated;
        private boolean uiEnabled;
        private boolean gameplayEnabled;
        private long capabilities;
        private long connectionNonce;
        private long playerSessionToken;
        private long lastModeSequence = -1L;
        private long lastMutationId;
        private Set<String> forcedMenuIds = Set.of();
        private Set<String> supportedMenuIds = Set.of();
        private int nextSessionId = 1;

        private long lifecycleTicks;
        private int handlerCallbackDepth;
        private boolean handlerBroadcastPending;

        private boolean isActive() {
            return this.negotiated && this.uiEnabled;
        }

        private boolean isGameplayActive() {
            return this.negotiated && this.gameplayEnabled;
        }

        private boolean authorizes(long nonce, long capability) {
            return this.isActive() && nonce != 0L && nonce == this.connectionNonce && this.hasCapability(capability);
        }

        private boolean authorizesMutationConnection(long nonce, long token) {
            return this.negotiated
                && nonce != 0L
                && nonce == this.connectionNonce
                && token != 0L
                && token == this.playerSessionToken
                && this.hasCapability(DesktopPackets.CAP_MULTI_MENU_GESTURES);
        }

        private boolean hasCapability(long capability) {
            return (this.capabilities & capability) == capability;
        }

        private MutationSequence acceptMutation(long mutationId) {
            if (mutationId <= 0L) {
                return MutationSequence.REJECTED;
            }
            if (this.lastMutationId > 0L && mutationId == this.lastMutationId) {
                return MutationSequence.DUPLICATE;
            }
            if (this.lastMutationId == Long.MAX_VALUE || mutationId != this.lastMutationId + 1L) {
                return MutationSequence.REJECTED;
            }
            this.lastMutationId = mutationId;
            return MutationSequence.NEXT;
        }

        private long nextMutationId() {
            return this.lastMutationId == Long.MAX_VALUE ? -1L : this.lastMutationId + 1L;
        }

        private boolean allowOperation(ServerPlayer player, String operation, double cost) {
            boolean allowed = this.operationRateLimit.tryConsume(cost, System.nanoTime());
            if (!allowed) {
                DesktopDebug.trace("server desktop operation rate-limited player={} operation={}", player.getName().getString(), operation);
            }
            return allowed;
        }

        private boolean allowControl(ServerPlayer player, String operation, double cost) {
            boolean allowed = this.controlRateLimit.tryConsume(cost, System.nanoTime());
            if (!allowed) {
                DesktopDebug.trace("server desktop control rate-limited player={} operation={}", player.getName().getString(), operation);
            }
            return allowed;
        }

        private boolean allowResync(ServerPlayer player, String operation) {
            boolean allowed = this.resyncRateLimit.tryConsume(1.0D, System.nanoTime());
            if (!allowed) {
                DesktopDebug.trace("server desktop resync rate-limited player={} operation={}", player.getName().getString(), operation);
            }
            return allowed;
        }

        private boolean allowMutationReplay(ServerPlayer player, String operation) {
            boolean allowed = this.mutationReplayRateLimit.tryConsume(1.0D, System.nanoTime());
            if (!allowed) {
                DesktopDebug.trace(
                    "server mutation replay acknowledgement rate-limited player={} operation={}",
                    player.getName().getString(),
                    operation
                );
            }
            return allowed;
        }

        private void add(ServerPlayer player, Session session) {
            while (this.sessions.size() >= MAX_SESSIONS) {
                Iterator<Integer> iterator = this.sessions.keySet().iterator();
                if (!iterator.hasNext()) {
                    break;
                }
                Integer sessionId = iterator.next();
                DesktopDebug.log("server session cap close player={} session={}", player.getName().getString(), sessionId);
                this.close(player, sessionId, true);
            }

            this.initialize(player, session);
        }

        private boolean replace(ServerPlayer player, Session oldSession, Session replacement) {
            if (this.sessions.get(oldSession.sessionId) != oldSession
                || !oldSession.sourceKey.equals(replacement.sourceKey)) {
                SessionCleanup.discardUnopened(player, replacement.menu, replacement.nativeLoaderEvents);
                return false;
            }
            this.initialize(player, replacement);
            if (this.sessions.get(replacement.sessionId) != replacement) return false;
            this.close(player, oldSession.sessionId, true);
            DesktopDebug.log(
                "server session transition player={} oldSession={} newSession={} source={}",
                player.getName().getString(),
                oldSession.sessionId,
                replacement.sessionId,
                replacement.sourceKey
            );
            return true;
        }

        // Native menu hooks and integration handlers can close or replace sessions synchronously.
        private boolean owns(Session session) {
            return this.sessions.get(session.sessionId) == session;
        }

        private boolean validForAction(ServerPlayer player, Session session) {
            return owns(session) && validCompanion(player, this, session) && owns(session)
                && session.stillValid(player) && owns(session);
        }

        private boolean canClick(ServerPlayer player, AbstractContainerMenu menu) {
            if (menu == player.inventoryMenu) return menu.stillValid(player);
            Session session = this.sessions.get(menu.containerId);
            return session != null && session.menu == menu && session.visibleToClient
                && validForAction(player, session) && session.visibleToClient;
        }

        private void initialize(ServerPlayer player, Session session) {
            if (this.closingAll) {
                SessionCleanup.discardUnopened(player, session.menu, session.nativeLoaderEvents);
                return;
            }
            boolean registered = false;
            try {
                if (this.sessionWorld != null && this.sessionWorld != player.level()) this.closeAll(player, true);
                this.sessionWorld = player.level();
                if (isBlockBackedSourceKey(session.sourceKey)) {
                    ResourceLocation type = BuiltInRegistries.MENU.getKey(session.menu.getType());
                    if (type != null) session.sourceIdentity = captureBlockSourceIdentity(player, session.sourceKey, type);
                }
                if (session.sourceIdentity != null) {
                    // A direct open proves access to the new menu, not ownership of the
                    // previous block's group. Validate before replacing its weak identity.
                    // linkedIdentity accepts chunk reloads and upgrades recorded by withUseTarget.
                    if (this.links.contains(session.sourceKey) && this.linkedIdentity(player, session.sourceKey) == null
                            && this.links.leaveGroup(session.sourceKey)) {
                        this.saveLinks(player);
                        // Remove the client's coordinate-based link before it sees the new window.
                        send(player, new DesktopPackets.DesktopLinkDetachedPayload(this.connectionNonce, session.sourceKey));
                    }
                    this.rememberSourceIdentity(session.sourceKey, session.sourceIdentity);
                }
                session.sourceLock = DesktopItemSourceLocks.acquire(player, session.menu);
                this.sessions.put(session.sessionId, session);
                registered = true;
                if (session.companion != null) this.companions.put(session.companion.identity, session.companion);
                this.startSession(player, session);
            } catch (RuntimeException | Error failure) {
                // A callback may already have closed this session or installed another owner.
                try {
                    if (!registered) {
                        try {
                            SessionCleanup.discardUnopened(player, session.menu, session.nativeLoaderEvents);
                        } finally {
                            session.releaseSourceLock();
                        }
                    } else if (owns(session)) {
                        // Authorization and opening data can precede the first snapshot.
                        this.close(player, session.sessionId, true);
                    }
                } catch (RuntimeException | Error cleanup) {
                    if (failure != cleanup) failure.addSuppressed(cleanup);
                }
                throw failure;
            }
        }

        private void startSession(ServerPlayer player, Session session) {
            session.initializeServerHandler(player, this);
            if (!owns(session)) return;
            session.menu.setCarried(ItemStack.EMPTY);
            if (!owns(session)) return;
            SessionSynchronizer synchronizer = new SessionSynchronizer(player, session);
            withNetworkSession(player, session, () -> DesktopSynchronizerOverride.run(
                synchronizer,
                () -> session.menu.setSynchronizer(synchronizer)
            ));
            if (!owns(session)) return;
            syncMerchantOffers(player, session);
            DesktopDebug.log("server session add player={} session={} title={} count={}", player.getName().getString(), session.sessionId, session.title.getString(), this.sessions.size());
            if (owns(session)) session.dispatchOpened(player, this);
        }

        private boolean acceptVisibility(int id, boolean visible) {
            Session session = this.sessions.get(id);
            if (session == null) return false;
            session.pendingRestore = false;
            if (!visible) session.pendingGroupOpen = false;
            if (session.visibleToClient == visible) return false;
            session.pendingRestore = visible && !session.restoreRate.tryConsume(System.nanoTime());
            return !session.pendingRestore;
        }

        private void closeGroup(ServerPlayer player, Session origin, boolean notify, boolean individual) {
            // The client may still be waiting for a linked open it cannot close yet.
            // Capture exact sessions before callbacks can open successor windows.
            var peers = this.links.connectedComponent(origin.sourceKey, DesktopProtocol.MAX_LINK_NODES);
            var live = peers.isEmpty() ? List.<Session>of() : this.sessions.values().stream()
                .filter(s -> s != origin && s.companion == null && peers.contains(s.sourceKey)).toList();
            try (SessionCleanup cleanup = new SessionCleanup()) {
                cleanup.attempt(() -> this.close(player, origin.sessionId, notify, individual));
                for (Session peer : live) {
                    if (owns(peer)) cleanup.attempt(() -> this.close(player, peer.sessionId, notify));
                }
            }
        }

        private boolean closeBySourceKey(ServerPlayer player, @Nullable String sourceKey, boolean notifyClient) {
            if (sourceKey == null || sourceKey.isEmpty()) {
                return false;
            }

            boolean handled = false;
            for (Session session : List.copyOf(this.sessions.values())) {
                // A chest can gain or lose a half between two packets in the same tick.
                // Its old menu still passes vanilla stillValid while sharing half the new inventory.
                if (owns(session) && session.sourceIdentity != null && !session.sourceIdentity.live(player.serverLevel())) {
                    this.close(player, session.sessionId, notifyClient);
                    continue;
                }
                if (owns(session) && sourceKey.equals(session.sourceKey)) {
                    if (!session.visibleToClient) {
                        this.setVisible(player, session, true, notifyClient);
                    } else {
                        this.closeGroup(player, session, notifyClient, false);
                    }
                    handled = true;
                }
            }

            return handled;
        }

        private void saveLinks(ServerPlayer player) {
            DesktopLinkData.store(player, links, PLAYER_LINK_NODES, key -> {
                SourceIdentity identity = sourceIdentities.get(key);
                return identity == null ? null : new DesktopLinkData.Source(identity.menuId(), identity.blockIds());
            });
        }

        private @Nullable SourceIdentity linkedIdentity(ServerPlayer player, String key) {
            if (!links.contains(key)) return null;
            SourceKey source = SourceKey.parse(key);
            ServerLevel level = player.serverLevel();
            if (source == null || !source.dimension().equals(level.dimension().location().toString())
                    || !prevalidateSourcePositions(player, level, source)) return null;
            var live = sourceIdentities.get(key);
            if (live != null) {
                if (live.matches(level, source)) return live;
                // A dormant link can outlive a loaded chunk. Never refresh a live menu
                // or accept a different block entity in a still-resident half.
                if (sessionForSourceKey(key) != null || !live.canRebindAfterReload(level, source)) return null;
            }
            var saved = DesktopLinkData.source(player, key);
            if (saved == null) return null;
            var current = captureLoadedSourceIdentity(level, source, saved.menu());
            if (!current.blockIds().equals(saved.blocks()) || !current.matches(level, source)) return null;
            rememberSourceIdentity(key, current);
            return current;
        }

        private void rememberSourceIdentity(String sourceKey, SourceIdentity identity) {
            this.sourceIdentities.remove(sourceKey);
            while (this.sourceIdentities.size() >= DesktopProtocol.MAX_LINK_NODES) {
                String unused = this.sourceIdentities.keySet().stream().filter(key -> !this.links.contains(key)).findFirst().orElse(null);
                if (unused == null) return;
                this.sourceIdentities.remove(unused);
            }
            this.sourceIdentities.put(sourceKey, identity);
        }

        private void setVisible(ServerPlayer player, Session session, boolean visible, boolean notifyClient) {
            if (!owns(session) || session.visibleToClient == visible) {
                return;
            }

            boolean canRestore = !visible || canRestoreHiddenSession(player, session);
            if (!owns(session)) return;
            if (!canRestore) {
                DesktopDebug.log("server session restore rejected player={} session={} title={} source={}", player.getName().getString(), session.sessionId, session.title.getString(), session.sourceKey);
                this.close(player, session.sessionId, notifyClient);
                return;
            }

            session.visibleToClient = visible;
            if (session.menu instanceof DesktopContainerOpener opener) {
                opener.salts_inventory_update$setOpenerVisible(player, visible);
                if (!owns(session) || session.visibleToClient != visible) return;
            }
            DesktopDebug.log("server session visibility player={} session={} title={} visible={} notify={}", player.getName().getString(), session.sessionId, session.title.getString(), visible, notifyClient);
            if (notifyClient) {
                send(player, new DesktopSessionVisibilityPayload(this.connectionNonce, session.sessionId, session.sessionToken, visible));
            }
            if (visible) {
                withNetworkSession(player, session, session.menu::sendAllDataToRemote);
                if (!owns(session)) return;
                syncMerchantOffers(player, session);
                syncCarried(player, this);
            }
            if (owns(session) && session.visibleToClient == visible) session.dispatchVisibilityChanged(player, this);
        }

        private void close(ServerPlayer player, int sessionId, boolean notifyClient) {
            close(player, sessionId, notifyClient, false);
        }

        private void close(ServerPlayer player, int sessionId, boolean notifyClient, boolean individualClose) {
            try (SessionCleanup cleanup = new SessionCleanup()) {
                // A preview can borrow ingredients from the closing window.
                cleanup.attempt(() -> endRecipeHover(player, this));
                Session session = this.sessions.remove(sessionId);
                if (session == null) {
                    DesktopDebug.trace("server close ignored player={} session={} reason=missing", player.getName().getString(), sessionId);
                    return;
                }
                try {
                    if (session.companion != null) {
                        this.companions.remove(session.companion.identity, session.companion);
                        for (CompanionOwnership ownership : session.companion.owners.values()) ownership.released = true;
                        session.companion.owners.clear();
                    }
                    for (Companion companion : List.copyOf(this.companions.values())) {
                        CompanionOwnership ownership = companion.owners.get(sessionId);
                        if (ownership != null) cleanup.attempt(ownership::close);
                    }
                    DesktopDebug.log("server session close player={} session={} title={} notify={}", player.getName().getString(), sessionId, session.title.getString(), notifyClient);
                    cleanup.attempt(() -> session.dispatchClosed(player, this, individualClose));
                    // removed() must never settle a mirror of the canonical player cursor.
                    boolean cleared = cleanup.attempt(() -> session.menu.setCarried(ItemStack.EMPTY));
                    if (session.nativeLoaderEvents) {
                        cleanup.attempt(() -> com.salts_inventory_update.internal.desktop.AutomaticContainerSupport.notifyNativeClosed(player, session.menu));
                    }
                    if (cleared) cleanup.removeMenu(session.menu, player);
                } finally {
                    cleanup.attempt(session::releaseSourceLock);
                    cleanup.attempt(() -> com.salts_inventory_update.internal.desktop.AutomaticContainerSources.release(session.menu));
                    if (notifyClient) cleanup.attempt(() -> send(player, new DesktopSessionClosedPayload(sessionId)));
                }
            }
        }

        private void closeAll(ServerPlayer player, boolean notifyClient) {
            // Removal callbacks can call back into the opener or request a nested teardown.
            if (this.closingAll) return;
            this.closingAll = true;
            try (SessionCleanup cleanup = new SessionCleanup()) {
                cleanup.attempt(() -> endRecipeHover(player, this));
                for (int sessionId : List.copyOf(this.sessions.keySet())) {
                    cleanup.attempt(() -> this.close(player, sessionId, notifyClient));
                }
                this.sourceIdentities.keySet().removeIf(key -> !this.links.contains(key));
            } finally {
                this.playerClickSnapshots.clear();
                this.sessionWorld = null;
                this.closingAll = false;
            }
        }

        private void tick(ServerPlayer player) {
            if (this.sessionWorld != null && this.sessionWorld != player.level()) {
                this.closeAll(player, true);
                return;
            }
            this.lifecycleTicks++;
            if (this.recipeHover != null && (this.lifecycleTicks - this.recipeHover.touchedTick > 60
                || !this.isActive() || !mayMutateInventory(player) || !this.recipeHover.menu.stillValid(player)))
                endRecipeHover(player, this);
            for (Session session : List.copyOf(this.sessions.values())) {
                if (!owns(session)) continue;
                if (session.pendingRestore && session.restoreRate.tryConsume(System.nanoTime())) {
                    session.pendingRestore = false;
                    this.setVisible(player, session, true, true);
                    if (!owns(session)) continue;
                }
                if (session.pendingGroupOpen && session.visibleToClient) {
                    openLinkedSources(player, new DesktopOpenLinkedSourcesPayload(
                        this.connectionNonce, session.sessionId, session.sessionToken));
                    if (!owns(session)) continue;
                }
                boolean valid = validForAction(player, session);
                if (!owns(session)) continue;
                if (!valid) {
                    DesktopDebug.log("server session invalid player={} session={} title={}", player.getName().getString(), session.sessionId, session.title.getString());
                    if (isCamelOrLlamaSpecial(session.specialKind)) {
                        mountDiag(
                            "server_session_invalid player={} session={} special={} entityId={} title={} visible={} source={}",
                            player.getName().getString(),
                            session.sessionId,
                            session.specialKind,
                            session.entityId,
                            session.title.getString(),
                            session.visibleToClient,
                            session.sourceKey
                        );
                    }

                    this.close(player, session.sessionId, true);
                } else {
                    withNetworkSession(player, session, session.menu::broadcastChanges);
                    if (!owns(session)) continue;
                    session.dispatchTick(player, this);
                    if (owns(session)) syncMerchantOffers(player, session, false);
                }
            }

        }

        private void beginHandlerCallback() {
            this.handlerCallbackDepth++;
        }

        private void endHandlerCallback(ServerPlayer player) {
            if (this.handlerCallbackDepth <= 0) {
                throw new IllegalStateException("Unbalanced desktop handler callback");
            }
            this.handlerCallbackDepth--;
            this.flushHandlerBroadcast(player);
        }

        private void requestHandlerBroadcast(ServerPlayer player) {
            this.handlerBroadcastPending = true;
            this.flushHandlerBroadcast(player);
        }

        private void flushHandlerBroadcast(ServerPlayer player) {
            if (this.handlerCallbackDepth != 0 || !this.handlerBroadcastPending) {
                return;
            }
            this.handlerBroadcastPending = false;
            this.broadcastAll(player);
            syncCarried(player, this);
        }

        private void broadcastAll(ServerPlayer player) {
            for (Session session : List.copyOf(this.sessions.values())) {
                if (!owns(session)) continue;
                withNetworkSession(player, session, session.menu::broadcastChanges);
            }
            player.inventoryMenu.broadcastChanges();
        }

        private @Nullable Session sameInventory(AbstractContainerMenu menu) {
            if (menu.getClass() != ChestMenu.class) return null;
            var backing = ((ChestMenu) menu).getContainer();
            for (Session current : sessions.values()) {
                if (current.sourceKey.isBlank() && current.menu.getClass() == ChestMenu.class
                    && current.menu.getType() == menu.getType() && ((ChestMenu) current.menu).getContainer() == backing)
                    return current;
            }
            return null;
        }

        private boolean focusExisting(ServerPlayer player, @Nullable Session open) {
            if (open == null) return false;
            if (!open.visibleToClient) setVisible(player, open, true, true);
            else if (validForAction(player, open)) send(player, new DesktopSessionVisibilityPayload(
                connectionNonce, open.sessionId, open.sessionToken, true));
            else if (owns(open)) close(player, open.sessionId, true);
            return owns(open);
        }

        private @Nullable Session sessionForSourceKey(String sourceKey) {
            for (Session session : this.sessions.values()) {
                if (sourceKey.equals(session.sourceKey)) {
                    return session;
                }
            }
            return null;
        }
    }

    private static final class Session {
        private @Nullable ResourceLocation launcher;
        private MenuProvider nativeProvider;
        private Consumer<RegistryFriendlyByteBuf> nativeWriter;
        private boolean nativeLoaderEvents;
        private final int sessionId;
        private final long sessionToken;
        private final AbstractContainerMenu menu;
        private Component title;
        private final int specialKind;
        private final int entityId;
        private final int columns;
        private final int menuTypeId;
        private final String sourceKey;
        private final byte[] openingData;
        private final int replacesSessionId;
        private @Nullable SourceIdentity sourceIdentity;
        private final TokenBucket restoreRate = new TokenBucket(10, 20, System.nanoTime());
        private boolean pendingGroupOpen;
        private boolean pendingRestore;
        private @Nullable byte[] merchantSyncState;

        private boolean visibleToClient = true;
        private @Nullable DesktopServerWindowHandler<AbstractContainerMenu, Object> serverHandler;
        private @Nullable Object serverState;
        private DesktopItemSourceLocks.Lease sourceLock;
        private boolean initialSnapshotSent;
        private @Nullable Companion companion;

        private boolean sourceValid() {
            return (this.specialKind != DesktopPackets.SPECIAL_AUTOMATIC_NATIVE && !this.sourceKey.startsWith("automatic-item:"))
                || com.salts_inventory_update.internal.desktop.AutomaticContainerSources.valid(this.menu);
        }

        private boolean stillValid(ServerPlayer player) {
            return (this.sourceIdentity == null || this.sourceIdentity.live(player.serverLevel()))
                && this.menu.stillValid(player) && this.sourceValid()
                && (this.sourceLock == null || this.sourceLock.isValid());
        }

        private Session(int sessionId, AbstractContainerMenu menu, Component title, int specialKind, int entityId, int columns, int menuTypeId, String sourceKey) {
            this(sessionId, menu, title, specialKind, entityId, columns, menuTypeId, sourceKey, new byte[0], -1);
        }

        private Session(
            int sessionId,
            AbstractContainerMenu menu,
            Component title,
            int specialKind,
            int entityId,
            int columns,
            int menuTypeId,
            String sourceKey,
            byte[] openingData,
            int replacesSessionId
        ) {
            this.sessionId = sessionId;
            this.sessionToken = nextToken();
            this.menu = menu;
            this.title = title;
            this.specialKind = specialKind;
            this.entityId = entityId;
            this.columns = columns;
            this.menuTypeId = menuTypeId;
            this.sourceKey = sourceKey;
            this.openingData = openingData.clone();
            this.replacesSessionId = replacesSessionId;
        }

        private @Nullable MenuType<?> menuType() {
            if (this.menuTypeId < 0) {
                return null;
            }
            try {
                return this.menu.getType();
            } catch (UnsupportedOperationException exception) {
                return null;
            }
        }

        private String menuTypeDescription() {
            MenuType<?> menuType = this.menuType();
            return menuType == null ? "special:" + this.specialKind : String.valueOf(menuType);
        }

        private void releaseSourceLock() {
            if (this.sourceLock == null) {
                return;
            }
            this.sourceLock.close();
            this.sourceLock = null;
        }

        private void initializeServerHandler(ServerPlayer player, PlayerSessions sessions) {
            MenuType<?> menuType = this.menuType();
            if (menuType == null) {
                return;
            }

            this.serverHandler = DesktopServerApi.findWindowHandler(menuType);
            if (this.serverHandler == null) {
                return;
            }

            sessions.beginHandlerCallback();
            try {
                this.title = java.util.Objects.requireNonNull(this.serverHandler.openingTitle(this.menu, this.title));
                this.serverState = this.serverHandler.createState(new ServerSessionContext(player, sessions, this));
            } catch (RuntimeException exception) {
                this.quarantineServerHandler(player, "create-state", exception);
            } finally {
                sessions.endHandlerCallback(player);
            }
        }

        private boolean recipeTransferSupported() {
            return this.menu instanceof CraftingMenu
                || this.serverHandler instanceof DesktopTransferHandler<?, ?>;
        }

        private void dispatchOpened(ServerPlayer player, PlayerSessions sessions) {
            if (this.serverHandler == null) {
                return;
            }
            sessions.beginHandlerCallback();
            try {
                this.serverHandler.opened(new ServerSessionContext(player, sessions, this));
            } catch (RuntimeException exception) {
                this.quarantineServerHandler(player, "opened", exception);
            } finally {
                sessions.endHandlerCallback(player);
            }
        }

        private void dispatchTick(ServerPlayer player, PlayerSessions sessions) {
            if (this.serverHandler == null) {
                return;
            }
            sessions.beginHandlerCallback();
            try {
                NativePacketContext.run(player,()->this.serverHandler.tick(new ServerSessionContext(player, sessions, this)));
            } catch (RuntimeException exception) {
                this.quarantineServerHandler(player, "tick", exception);
            } finally {
                sessions.endHandlerCallback(player);
            }
        }

        private void dispatchClosed(ServerPlayer player, PlayerSessions sessions, boolean individualClose) {
            if (this.serverHandler == null) {
                return;
            }
            sessions.beginHandlerCallback();
            try {
                this.serverHandler.closed(new ServerSessionContext(player, sessions, this, individualClose));
            } catch (RuntimeException exception) {
                this.quarantineServerHandler(player, "closed", exception);
            } finally {
                sessions.endHandlerCallback(player);
            }
        }

        private void dispatchVisibilityChanged(ServerPlayer player, PlayerSessions sessions) {
            if (this.serverHandler == null) {
                return;
            }
            sessions.beginHandlerCallback();
            try {
                this.serverHandler.visibilityChanged(new ServerSessionContext(player, sessions, this), this.visibleToClient);
            } catch (RuntimeException exception) {
                this.quarantineServerHandler(player, "visibility", exception);
            } finally {
                sessions.endHandlerCallback(player);
            }
        }



        private void quarantineServerHandler(ServerPlayer player, String callback, RuntimeException exception) {
            DesktopDebug.warn(
                "server window handler quarantined player={} session={} title={} callback={} reason={}",
                player.getName().getString(),
                this.sessionId,
                this.title.getString(),
                callback,
                exception.toString()
            );
            this.serverHandler = null;
            this.serverState = null;
        }
    }

    private record SlotSource(
        int sessionId,
        AbstractContainerMenu menu,
        net.minecraft.world.inventory.Slot slot,
        @Nullable Session session,
        Object physicalOwner,
        int physicalIndex
    ) {
        private SlotSource(
            int sessionId,
            AbstractContainerMenu menu,
            net.minecraft.world.inventory.Slot slot,
            @Nullable Session session
        ) {
            this(
                sessionId,
                menu,
                slot,
                session,
                DesktopMenuBindings.physicalOwner(menu, slot),
                DesktopMenuBindings.physicalIndex(menu, slot)
            );
        }
    }

    private record AuthorizedSlot(
        DesktopSlotReference reference,
        SessionAuthorization authorization,
        Slot slot
    ) {
    }

    private record PickupSource(
        AbstractContainerMenu menu,
        Slot slot,
        Object physicalOwner,
        int physicalIndex
    ) {
    }

    private record QuickMoveSourceSnapshot(
        DesktopSlotReference reference,
        SessionAuthorization authorization,
        Object physicalOwner,
        int physicalIndex,
        ItemStack stack
    ) {
        private QuickMoveSourceSnapshot {
            stack = stack.copy();
        }
    }

    private record SessionAuthorization(
        int sessionId,
        AbstractContainerMenu menu,
        @Nullable Session session,
        String linkNode
    ) {
    }

    private record LinkedOpen(String key, SourceIdentity identity, boolean allowTierChange) {}

    private record SourceIdentity(List<SourceBackingIdentity> backing, ResourceLocation menuId) {
        List<String> blockIds() {
            return backing.stream().map(part -> BuiltInRegistries.BLOCK.getKey(part.block()).toString()).toList();
        }

        private SourceIdentity {
            backing = List.copyOf(backing);
        }

        private boolean matches(ServerLevel level, SourceKey source) {
            if (backing.size() != source.positions().size()) return false;
            for (int i = 0; i < backing.size(); i++) {
                if (!backing.get(i).pos().equals(source.positions().get(i))) return false;
            }
            return live(level);
        }

        private boolean canRebindAfterReload(ServerLevel level, SourceKey source) {
            if (backing.size() != source.positions().size()) return false;
            boolean reloaded = false;
            for (int i = 0; i < backing.size(); i++) {
                var part = backing.get(i);
                var pos = source.positions().get(i);
                if (!part.pos().equals(pos) || !level.getBlockState(pos).is(part.block())) return false;
                var current = level.getBlockEntity(pos);
                if ((part.blockEntity() == null) != (current == null)) return false;
                if (part.chunk().get() != level.getChunkAt(pos)) {
                    reloaded = true;
                } else if (part.blockEntity() != null && part.blockEntity().get() != current) {
                    return false;
                }
            }
            return reloaded;
        }

        private boolean live(ServerLevel level) {
            for (int i = 0; i < backing.size(); i++) {
                SourceBackingIdentity part = backing.get(i);
                BlockPos pos = part.pos();
                if (!level.isLoaded(pos)) return false;
                BlockState state = level.getBlockState(pos);
                if (!state.is(part.block())) return false;
                BlockEntity current = level.getBlockEntity(pos);
                if (part.blockEntity() == null ? current != null
                        : current == null || current.isRemoved() || part.blockEntity().get() != current) return false;
                BlockPos partner = backing.size() == 1 ? pos : backing.get(1 - i).pos();
                if (!partner.equals(storagePartner(state, pos))) return false;
            }
            return true;
        }
    }

    private record SourceBackingIdentity(
        BlockPos pos,
        net.minecraft.world.level.block.Block block,
        WeakReference<net.minecraft.world.level.chunk.LevelChunk> chunk,
        @Nullable WeakReference<BlockEntity> blockEntity
    ) {
    }



    private record SessionTransition(ServerPlayer player, Session oldSession) {
    }

    private record NetworkSession(ServerPlayer player, Session session) {
    }

    private record ServerSessionContext(
        ServerPlayer player,
        PlayerSessions sessions,
        Session session,
        boolean individualClose
    ) implements DesktopServerSessionContext<AbstractContainerMenu, Object> {
        private ServerSessionContext(ServerPlayer player, PlayerSessions sessions, Session session) {
            this(player, sessions, session, false);
        }

        @Override public java.util.Optional<com.salts_inventory_update.api.server.desktop.DesktopCompanionLease> acquireCompanion(
            com.salts_inventory_update.api.server.desktop.DesktopCompanionSpec spec) {
            return DesktopContainerSessions.acquireCompanion(player, sessions, session, spec);
        }
        @Override
        public AbstractContainerMenu menu() {
            return this.session.menu;
        }

        @Override
        public int sessionId() {
            return this.session.sessionId;
        }

        @Override
        public String sourceKey() {
            return this.session.sourceKey;
        }

        @Override
        public boolean visible() {
            return this.session.visibleToClient;
        }



        @Override
        public Object state() {
            return this.session.serverState;
        }

        @Override
        public void sendToClient(ResourceLocation channel, byte[] data) {
            send(this.player, new DesktopCustomPayload(
                this.sessions.connectionNonce, 0L, this.sessions.playerSessionToken,
                this.session.sessionId, this.session.sessionToken,
                this.session.menu.getStateId(), channel, data
            ));
        }

        @Override
        public net.minecraft.world.item.ItemStack carriedStack() {
            requireCursorContext(this.player, this.sessions, this.session);
            return this.player.inventoryMenu.getCarried().copy();
        }

        @Override
        public void setCarriedStack(net.minecraft.world.item.ItemStack stack) {
            requireCursorContext(this.player, this.sessions, this.session);
            setSharedCarried(this.player, this.sessions, java.util.Objects.requireNonNull(stack, "stack"));
        }

        @Override
        public void broadcastChanges() {
            this.sessions.requestHandlerBroadcast(this.player);
        }
    }

    private record ServerPayloadContext(
        ServerPlayer player,
        PlayerSessions sessions,
        Session session,
        DesktopCustomPayload payload
    ) implements DesktopServerPayloadContext<AbstractContainerMenu> {
        @Override public java.util.Optional<com.salts_inventory_update.api.server.desktop.DesktopCompanionLease> acquireCompanion(
            com.salts_inventory_update.api.server.desktop.DesktopCompanionSpec spec) {
            return DesktopContainerSessions.acquireCompanion(player, sessions, session, spec);
        }
        @Override
        public AbstractContainerMenu menu() {
            return this.session.menu;
        }

        @Override
        public int sessionId() {
            return this.session.sessionId;
        }

        @Override
        public String sourceKey() {
            return this.session.sourceKey;
        }

        @Override
        public boolean visible() {
            return this.session.visibleToClient;
        }



        @Override
        public Object state() {
            return this.session.serverState;
        }

        @Override
        public ResourceLocation channel() {
            return this.payload.channel();
        }

        @Override
        public byte[] data() {
            return this.payload.data();
        }

        @Override
        public void withNativeCursor(Runnable receiver) {
            if (CURSOR_MUTATION_MENU.get() != null) throw new IllegalStateException("Nested native cursor action");
            NativeMenuCursor.apply(this, receiver);
        }

        @Override
        public boolean pickupCraftingResult(int slotIndex) {
            requireCursorContext(this.player, this.sessions, this.session);
            var menu = this.session.menu;
            if (!(DesktopMenuBindings.slot(menu, slotIndex) instanceof net.minecraft.world.inventory.ResultSlot result)
                    || !result.hasItem() || !result.isActive() || !result.mayPickup(this.player)) return false;
            var carried = this.player.inventoryMenu.getCarried();
            var output = result.getItem();
            int before = carried.getCount();
            if (!carried.isEmpty() && (!ItemStack.isSameItemSameComponents(carried, output)
                    || output.getCount() > carried.getMaxStackSize() - before)) return false;
            clickMenu(0, this.player, this.sessions, menu, slotIndex, 0, ClickType.PICKUP, carried);
            return this.player.inventoryMenu.getCarried().getCount() > before;
        }

        @Override
        public void sendToClient(ResourceLocation channel, byte[] data) {
            send(this.player, new DesktopCustomPayload(
                this.sessions.connectionNonce, 0L, this.sessions.playerSessionToken,
                this.session.sessionId, this.session.sessionToken,
                this.session.menu.getStateId(), channel, data
            ));
        }

        @Override
        public net.minecraft.world.item.ItemStack carriedStack() {
            requireCursorContext(this.player, this.sessions, this.session);
            return this.player.inventoryMenu.getCarried().copy();
        }

        @Override
        public void setCarriedStack(net.minecraft.world.item.ItemStack stack) {
            requireCursorContext(this.player, this.sessions, this.session);
            setSharedCarried(this.player, this.sessions, java.util.Objects.requireNonNull(stack, "stack"));
        }

        @Override
        public void broadcastChanges() {
            this.sessions.requestHandlerBroadcast(this.player);
        }
    }

    private static final class SessionSynchronizer implements ContainerSynchronizer, DesktopSessionSynchronizer {
        private final ServerPlayer player;
        private final Session session;

        private SessionSynchronizer(ServerPlayer player, Session session) {
            this.player = player;
            this.session = session;
        }

        @Override
        public void sendInitialData(AbstractContainerMenu menu, NonNullList<ItemStack> stacks, ItemStack carried, int[] dataSlots) {
            DesktopDebug.log("server send initial player={} session={} title={} slots={} data={}", this.player.getName().getString(), this.session.sessionId, this.session.title.getString(), stacks.size(), dataSlots.length);
            if (isCamelOrLlamaSpecial(this.session.specialKind)) {
                mountDiag(
                    "server_initial_data player={} session={} special={} entityId={} columns={} visible={} source={} menuSlots={} stacks={} data={} carried={}",
                    this.player.getName().getString(),
                    this.session.sessionId,
                    this.session.specialKind,
                    this.session.entityId,
                    this.session.columns,
                    this.session.visibleToClient,
                    this.session.sourceKey,
                    menu.slots.size(),
                    stacks.size(),
                    dataSlots.length,
                    carried
                );
            }
            PlayerSessions sessions = PLAYERS.get(this.player);
            int replacesSessionId = this.session.initialSnapshotSent ? -1 : this.session.replacesSessionId;
            // A transition also needs metadata when its native constructor has
            // no opening bytes (e.g. anvil/reforge). Otherwise the client sees
            // an unauthorized duplicate physical source and rejects the new UI.
            if (sessions != null && (this.session.openingData.length > 0 || this.session.companion != null
                    || replacesSessionId > DesktopPackets.PLAYER_MENU_SESSION)) {
                send(this.player, new DesktopMenuOpenDataPayload(
                    sessions.connectionNonce,
                    this.session.sessionId,
                    this.session.sessionToken,
                    this.session.menuTypeId,
                    replacesSessionId,
                    this.session.openingData,
                    this.session.companion == null ? new int[0]
                        : this.session.companion.owners.keySet().stream().mapToInt(Integer::intValue).toArray(),
                    false
                ));
            }
            send(this.player, new DesktopOpenSessionPayload(
                this.session.sessionId,
                this.session.sessionToken,
                this.session.menuTypeId,
                this.session.specialKind,
                this.session.entityId,
                this.session.columns,
                menu.getStateId(),
                DesktopProtocol.Display.of(this.session.visibleToClient, DesktopSortSlots.manualChest(menu)),
                this.session.recipeTransferSupported(),
                this.session.sourceKey,
                this.session.title,
                stacks,
                this.player.inventoryMenu.getCarried().copy(),
                dataSlots
            ));
            this.session.initialSnapshotSent = true;
            if (sessions != null) {
                syncCarried(this.player, sessions);
            }
        }

        @Override
        public void sendSlotChange(AbstractContainerMenu menu, int slot, ItemStack stack) {
            DesktopDebug.trace("server send slot player={} session={} slot={} stack={}", this.player.getName().getString(), this.session.sessionId, slot, stack);
            send(this.player, new DesktopSlotPayload(this.session.sessionId, slot, menu.getStateId(), stack.copy()));
        }

        @Override
        public void sendCarriedChange(AbstractContainerMenu menu, ItemStack stack) {
            // A native callback may broadcast its temporary cursor before the
            // canonical player cursor commits. The final sync owns publication.
            if (CURSOR_MUTATION_MENU.get() == menu) return;
            ItemStack canonicalCarried = this.player.inventoryMenu.getCarried().copy();
            menu.setCarried(ItemStack.EMPTY);
            menu.setRemoteCarried(ItemStack.EMPTY);
            PlayerSessions sessions = PLAYERS.get(this.player);
            if (sessions != null) {
                syncCarried(this.player, sessions);
            }
            DesktopDebug.trace(
                "server ignored detached carried player={} session={} reported={} canonical={}",
                this.player.getName().getString(),
                this.session.sessionId,
                stack,
                canonicalCarried
            );
        }

        @Override
        public void sendDataChange(AbstractContainerMenu menu, int dataSlotIndex, int value) {
            DesktopDebug.trace("server send data player={} session={} data={} value={}", this.player.getName().getString(), this.session.sessionId, dataSlotIndex, value);
            send(this.player, new DesktopDataPayload(this.session.sessionId, dataSlotIndex, value));
        }

    }

    private static @Nullable String sourceKeyForProvider(ServerPlayer player, MenuProvider provider) {
        if (provider instanceof BlockEntity blockEntity) {
            // A mounted or virtual provider can share coordinates with unrelated storage.
            var level = player.serverLevel();
            var pos = blockEntity.getBlockPos();
            return blockEntity.getLevel() == level && level.isLoaded(pos) && level.getBlockEntity(pos) == blockEntity
                ? sourceKeyForBlock(player, pos) : null;
        }

        if (provider instanceof net.minecraft.world.entity.Entity entity) {
            return sourceKeyForEntity(player, entity);
        }

        return null;
    }

    private static boolean isBlockBackedSourceKey(String sourceKey) {
        return sourceKey.startsWith("block:") || sourceKey.startsWith("chest:");
    }

    private static <T> @Nullable T resolveRetainedSource(ServerPlayer player, String sourceKey, @Nullable SourceIdentity expectedIdentity,
            java.util.function.BiFunction<ServerLevel, BlockPos, T> resolve) {
        SourceKey source = SourceKey.parse(sourceKey);
        if (source == null
            || expectedIdentity == null
            || !source.dimension().equals(player.level().dimension().location().toString())) {
            return null;
        }

        ServerLevel level = player.serverLevel();
        if (!prevalidateSourcePositions(player, level, source)
            || !expectedIdentity.matches(level, source)) {
            return null;
        }
        for (BlockPos pos : source.positions()) {
            if (!canReachDormantSource(player, level, pos)) {
                continue;
            }

            if (!sourceKey.equals(sourceKeyForBlock(player, pos))) {
                continue;
            }

            // Either half grants access to the entire chest. Revalidate after each
            // protection callback, which may mutate the world or teleport the player.
            for (BlockPos part : source.positions()) {
                if (!DesktopServerApi.allowsLinkedAccess(player, part) || player.level() != level
                    || !prevalidateSourcePositions(player, level, source) || !expectedIdentity.matches(level, source)
                    || !sourceKey.equals(sourceKeyForBlock(player, pos))) return null;
            }
            if (!canReachDormantSource(player, level, pos)) return null;
            T match = resolve.apply(level, pos);
            if (match != null) return match;
        }

        return null;
    }

    private static boolean canRestoreHiddenSession(ServerPlayer player, Session session) {
        if (!session.stillValid(player)) {
            return false;
        }
        if (isBlockBackedSourceKey(session.sourceKey)) {
            return resolveRetainedSource(player, session.sourceKey, session.sourceIdentity,
                (level, pos) -> {
                    // A retained menu skips the provider's createMenu lock checks.
                    for (var part : session.sourceIdentity.backing()) {
                        if (level.getBlockEntity(part.pos()) instanceof net.minecraft.world.level.block.entity.BaseContainerBlockEntity container
                                && !container.canOpen(player)) return null;
                    }
                    if (level.getBlockState(pos).getBlock() instanceof DesktopLinkedStorage storage) {
                        return storage.desktopAccessible(player, pos) && session.stillValid(player) ? session.menu : null;
                    }
                    if (session.menu instanceof com.salts_inventory_update.api.server.desktop.DesktopRetainedBlockMenu retained) {
                        var tile = level.getBlockEntity(pos);
                        return tile != null && retained.canResumeDesktopMenu(player, tile) && session.stillValid(player)
                                ? session.menu : null;
                    }
                    return RetainedBlockMenus.resume(player, level, pos, session.menu, true);
                }) != null;
        }
        return true;
    }

    private static @Nullable SourceIdentity captureBlockSourceIdentity(ServerPlayer player, String sourceKey, ResourceLocation menuId) {
        SourceKey source = SourceKey.parse(sourceKey);
        if (source == null || !source.dimension().equals(player.level().dimension().location().toString())) {
            return null;
        }
        ServerLevel level = player.serverLevel();
        return prevalidateSourcePositions(player, level, source) ? captureLoadedSourceIdentity(level, source, menuId) : null;
    }

    private static boolean prevalidateSourcePositions(ServerPlayer player, ServerLevel level, SourceKey source) {
        for (BlockPos pos : source.positions()) {
            if (!level.isInWorldBounds(pos)
                || !level.isLoaded(pos)
                || !level.mayInteract(player, pos)) {
                return false;
            }
        }
        return true;
    }

    private static SourceIdentity captureLoadedSourceIdentity(ServerLevel level, SourceKey source, ResourceLocation menuId) {
        List<SourceBackingIdentity> backing = new ArrayList<>(source.positions().size());
        for (BlockPos pos : source.positions()) {
            BlockState state = level.getBlockState(pos);
            BlockEntity blockEntity = level.getBlockEntity(pos);
            backing.add(new SourceBackingIdentity(
                pos,
                state.getBlock(),
                new WeakReference<>(level.getChunkAt(pos)),
                blockEntity == null ? null : new WeakReference<>(blockEntity)
            ));
        }
        return new SourceIdentity(backing, menuId);
    }

    private static boolean canReachDormantSource(ServerPlayer player, ServerLevel level, BlockPos pos) {
        Vec3 target = Vec3.atCenterOf(pos);
        Vec3 eye = player.getEyePosition();
        double range = player.blockInteractionRange();
        if (!Double.isFinite(range) || range < 0.0D) {
            return false;
        }
        if (eye.distanceToSqr(target) > range * range) {
            return false;
        }

        BlockHitResult hit = level.clip(new ClipContext(
            eye,
            target,
            ClipContext.Block.OUTLINE,
            ClipContext.Fluid.NONE,
            player
        ));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(pos);
    }

    private record SourceKey(String kind, String dimension, List<BlockPos> positions) {
        private static @Nullable SourceKey parse(String sourceKey) {
            if (sourceKey == null || sourceKey.isBlank() || sourceKey.length() > DesktopProtocol.MAX_SOURCE_TEXT_LENGTH) {
                return null;
            }
            int firstColon = sourceKey.indexOf(':');
            int lastColon = sourceKey.lastIndexOf(':');
            if (firstColon <= 0 || lastColon <= firstColon) {
                return null;
            }

            String kind = sourceKey.substring(0, firstColon);
            if (!kind.equals("block") && !kind.equals("chest")) {
                return null;
            }

            String dimension = sourceKey.substring(firstColon + 1, lastColon);
            String positionsPart = sourceKey.substring(lastColon + 1);
            List<BlockPos> positions = new ArrayList<>();
            for (String positionPart : positionsPart.split("\\|")) {
                if (positions.size() >= 2) {
                    return null;
                }
                BlockPos pos = parseBlockPos(positionPart);
                if (pos == null) {
                    return null;
                }
                positions.add(pos);
            }

            int expectedPositions = kind.equals("chest") ? 2 : 1;
            return positions.size() == expectedPositions ? new SourceKey(kind, dimension, List.copyOf(positions)) : null;
        }
    }

    private static @Nullable BlockPos parseBlockPos(String value) {
        String[] parts = value.split(",");
        if (parts.length != 3) {
            return null;
        }

        try {
            return new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String sourceKeyForEntity(ServerPlayer player, net.minecraft.world.entity.Entity entity) {
        return "entity:" + player.level().dimension().location() + ":" + entity.getUUID();
    }

    private static BlockPos storagePartner(BlockState state, BlockPos pos) {
        if (state.getBlock() instanceof DesktopLinkedStorage storage) {
            return storage.desktopPartner(state, pos);
        } else if (state.getBlock() instanceof ChestBlock && state.hasProperty(ChestBlock.TYPE)
                && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            return pos.relative(ChestBlock.getConnectedDirection(state));
        }
        return pos;
    }

    private static String sourceKeyForBlock(ServerPlayer player, BlockPos pos) {
        String dimension = player.level().dimension().location().toString();
        BlockPos partner = storagePartner(player.level().getBlockState(pos), pos);
        if (!partner.equals(pos)) {
            String first = blockPosKey(pos), second = blockPosKey(partner);
            return "chest:" + dimension + ":" + (first.compareTo(second) < 0
                ? first + "|" + second : second + "|" + first);
        }

        return "block:" + dimension + ":" + blockPosKey(pos);
    }

    private static String blockPosKey(BlockPos pos) {
        return pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    private static long nextToken() {
        long token;
        do {
            token = SECURE_RANDOM.nextLong();
        } while (token == 0L);
        return token;
    }

    private static Set<String> validateForcedMenuIds(List<String> rawIds) {
        Set<String> validated = new HashSet<>();
        for (String raw : rawIds) {
            if (raw == null || raw.isBlank() || raw.length() > DesktopProtocol.MAX_IDENTIFIER_LENGTH) {
                continue;
            }
            try {
                ResourceLocation id = ResourceLocation.parse(raw);
                if (BuiltInRegistries.MENU.containsKey(id)) {
                    validated.add(id.toString());
                }
            } catch (RuntimeException ignored) {
                // Invalid client configuration never becomes server authority.
            }
        }
        return Set.copyOf(validated);
    }
}
