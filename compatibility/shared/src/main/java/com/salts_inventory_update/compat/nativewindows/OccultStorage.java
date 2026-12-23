package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The three storage screens use the same controller messages. Neither the
 * publisher's input packets nor its periodic replies include a menu id. */
public final class OccultStorage {
    static final String MOD = "occultism";
    static final String ROOT = "com.klikli_dev.occultism.";
    static final List<String> MENUS = List.of("storage_controller", "stable_wormhole", "storage_remote");
    private static final String BASE = ROOT + "common.container.storage.";
    private static final String PROXY = BASE + "StableWormholeContainer";
    private static final String REMOTE = BASE + "StorageRemoteContainer";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final ThreadLocal<AbstractContainerMenu> CHECKING = new ThreadLocal<>();
    private static final ThreadLocal<DesktopServerPayloadContext<AbstractContainerMenu>> CURSOR = new ThreadLocal<>();

    private OccultStorage() {}

    enum Action {
        REFRESH("RequestStacks", 1), CLEAR("ClearCraftingMatrix", 5), TAKE("TakeItem", 6),
        INSERT("InsertMouseHeldItem", 8), ORDER("RequestOrder", 9), SORT("SortItems", 10),
        TEMPLATE("SetRecipe", 4), RECIPE("SetRecipeByID", 19), SETTINGS("UpdateStorageSettings", 28);

        final String name;
        final int legacy;
        Action(String name, int legacy) {
            this.name = "Message" + name;
            this.legacy = legacy;
        }
    }

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> register());
    }

    static synchronized void register() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            for (String name : MENUS) {
                var menu = NativeMenuSupport.type(MOD + ":" + name);
                if (menu != null && BOUND.add(menu)) OccultWire.register(menu);
            }
        });
    }

    private static boolean terminal(AbstractContainerMenu menu) {
        return menu != null && switch (menu.getClass().getName()) {
            case BASE + "StorageControllerContainer", PROXY, REMOTE -> true;
            default -> false;
        };
    }

    /** Every 40 ticks the original menus synchronize from stillValid, outside a packet handler. */
    public static boolean checking(AbstractContainerMenu menu, BooleanSupplier valid) {
        var previous = CHECKING.get();
        CHECKING.set(menu);
        try {
            return valid.getAsBoolean();
        } finally {
            if (previous == null) CHECKING.remove();
            else CHECKING.set(previous);
        }
    }

    public static boolean reply(ServerPlayer player, Object packet) {
        int kind = switch (packet.getClass().getSimpleName()) {
            case "MessageUpdateStacks" -> 1;
            case "MessageUpdateLinkedMachines" -> 2;
            case "MessageUpdateMouseHeldItem" -> 3;
            default -> 0;
        };
        if (kind == 0) return false;
        var checked = CHECKING.get();
        var owner = checked == null ? DesktopSessions.activeNetworkMenu(player).orElse(null) : checked;
        if (!terminal(owner) || !DesktopSessions.hasOpenSessionMatching(player, candidate -> candidate == owner))
            return false;
        if (kind == 3) {
            // Both native cursor actions set the menu cursor, emit this reply, then
            // broadcast. The desktop synchronizer clears detached cursors on that
            // broadcast. Commit the server result here, before it can be discarded.
            var action = CURSOR.get();
            if (action != null && action.player() == player && action.menu() == owner && player.containerMenu == owner) {
                action.setCarriedStack(owner.getCarried());
                CURSOR.remove();
            }
            return true;
        }
        var data = encode(packet, kind, player);
        SessionFragments.send(data, part -> OccultWire.send(player, owner.containerId, part));
        return true;
    }

    private static byte[] encode(Object packet, int kind, ServerPlayer player) {
        var buffer = OccultWire.buffer(Unpooled.buffer(256, 16 * 1024 * 1024), player);
        try {
            buffer.writeByte(kind);
            packet.getClass().getMethod("encode", OccultWire.BUFFER).invoke(packet, buffer);
            var result = new byte[buffer.readableBytes()];
            buffer.readBytes(result);
            return result;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot encode Occultism storage snapshot", e);
        } finally {
            buffer.release();
        }
    }

    static Object decode(FriendlyByteBuf data, String name) {
        try {
            var type = Class.forName(OccultWire.PACKETS + name);
            var packet = type.getConstructor(OccultWire.BUFFER).newInstance(data);
            if (data.isReadable()) throw new IllegalArgumentException("Trailing data in " + name);
            return packet;
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Invalid Occultism packet " + name, e);
        }
    }

    private static Object field(Object packet, String name) {
        try {
            var field = packet.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(packet);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Occultism packet field " + name, e);
        }
    }

    // JEI sends at most five alternatives per grid cell for recipes unavailable by id.
    // The original receiver extracts matching items from the actual inventory and controller.
    private static boolean permitsTemplates(ServerPlayer player, Object value) {
        if (!(value instanceof CompoundTag tag) || tag.isEmpty() || tag.size() > 9) return false;
        int cells = 0;
        for (int i = 0; i < 9; i++) {
            var slot = tag.get("s" + i);
            if (slot == null) continue;
            if (!(slot instanceof ListTag choices) || choices.isEmpty() || choices.size() > 5) return false;
            for (var choice : choices) {
                if (!(choice instanceof CompoundTag stackTag)) return false;
                var stack = OccultRecipes.stack(player, stackTag);
                if (stack.isEmpty() || DesktopItemSources.anyLockedSourceMatches(player, source -> source.is(stack.getItem())))
                    return false;
            }
            cells++;
        }
        return cells == tag.size();
    }

    private static boolean loaded(BlockEntity entity) {
        var level = entity.getLevel();
        var position = entity.getBlockPos();
        return !entity.isRemoved() && level != null && level.hasChunkAt(position) && level.getBlockEntity(position) == entity;
    }

    private static boolean permitted(DesktopServerPayloadContext<AbstractContainerMenu> context,
                                     Action action, Object packet) {
        var menu = context.menu();
        var player = context.player();
        if (!terminal(menu) || context.sessionId() != menu.containerId || player.isSpectator() || !context.visible()
                || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu || !menu.stillValid(player)
                || !(ForeignMenuAccess.invoke(menu, "getStorageController") instanceof BlockEntity controller)
                || !loaded(controller)) return false;
        var owner = controller;
        if (menu.getClass().getName().equals(PROXY)) {
            if (!(ForeignMenuAccess.invoke(menu, "getStableWormhole") instanceof BlockEntity proxy)
                    || !loaded(proxy) || ForeignMenuAccess.invoke(proxy, "getLinkedStorageController") != controller)
                return false;
            owner = proxy;
        }
        boolean remote = menu.getClass().getName().equals(REMOTE);
        if (!remote && player.level() != owner.getLevel()) return false;
        if (action == Action.INSERT || action == Action.TAKE) {
            int button = (int) field(packet, "mouseButton");
            return (button == 0 || button == 1) && context.carriedStack().isEmpty() == (action == Action.TAKE);
        }
        if (action == Action.RECIPE)
            return context.carriedStack().isEmpty() && OccultRecipes.allowed(player, field(packet, "id"));
        if (action == Action.TEMPLATE)
            return context.carriedStack().isEmpty() && permitsTemplates(player, field(packet, "nbt"));
        if (action == Action.SORT)
            return remote ? ((DesktopNativeItemSource) menu).desktopSourceItem(player) == player.getMainHandItem()
                : owner.getBlockPos().equals(field(packet, "entityPosition"));
        if (action == Action.ORDER) {
            var stack = (ItemStack) field(packet, "stack");
            var supply = menu.getSlot(10).getItem();
            return !stack.isEmpty() && !supply.isEmpty() && OccultWire.same(stack, supply)
                && stack.getCount() <= supply.getCount()
                && field(packet, "storageControllerPosition").equals(
                    ForeignMenuAccess.invoke(controller, "getLinkedStorageControllerPosition"))
                && ((Map<?, ?>) ForeignMenuAccess.invoke(controller, "getLinkedMachines"))
                    .containsKey(field(packet, "targetMachinePosition"));
        }
        return true;
    }

    static void receive(DesktopServerPayloadContext<AbstractContainerMenu> context, Action action, FriendlyByteBuf data) {
        var packet = decode(data, action.name);
        if (!permitted(context, action, packet)) return;
        var player = context.player();
        var menu = context.menu();
        var previous = player.containerMenu;
        var previousAction = CURSOR.get();
        var previousCarried = menu.getCarried();
        try {
            if (action == Action.TAKE || action == Action.INSERT) {
                menu.setCarried(context.carriedStack());
                CURSOR.set(context);
            }
            player.containerMenu = menu;
            OccultWire.received(packet, "onServerReceived", MinecraftServer.class, player.level().getServer(),
                ServerPlayer.class, player);
        } finally {
            player.containerMenu = previous;
            // A rejected request may not send a cursor reply. Restore only the
            // temporary copy in that case and leave committed Forge mirrors alone.
            if (CURSOR.get() == context) menu.setCarried(previousCarried);
            if (previousAction == null) CURSOR.remove();
            else CURSOR.set(previousAction);
        }
        context.broadcastChanges();
    }
}
