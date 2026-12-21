package com.salts_inventory_update.compat.toms_storage.server;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityLog;
import com.salts_inventory_update.compat.toms_storage.TomsStorageCompat;
import com.salts_inventory_update.compat.toms_storage.TomsStoragePayloads;
import com.salts_inventory_update.compat.toms_storage.TomsStoragePayloads.TerminalEntry;
import com.salts_inventory_update.compat.toms_storage.TomsStorageReflect;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.ObjLongConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class TomsStorageServerCompat {
    private TomsStorageServerCompat() {}

    public static void initialize() {
        DesktopEnvironment.onServerStarting(server -> {
            try {
                DesktopEnvironment.registerIntegration(TomsStorageCompat.MOD_ID, TomsStorageServerCompat::registerAll);
            } catch (RuntimeException | LinkageError failure) {
                CompatibilityLog.LOGGER.error("Tom's Storage server registration failed", failure);
            }
        });
    }

    private static void registerAll() {
        register(TomsStorageCompat.STORAGE_TERMINAL);
        register(TomsStorageCompat.CRAFTING_TERMINAL);
        register(TomsStorageCompat.INVENTORY_CONFIGURATOR);
        register(TomsStorageCompat.LEVEL_EMITTER);
        register(TomsStorageCompat.INVENTORY_LINK);
        register(TomsStorageCompat.ITEM_FILTER);
        register(TomsStorageCompat.TAG_ITEM_FILTER);
        if (!TomsStorageCompat.LEGACY) register(TomsStorageCompat.FILING_CABINET);
    }

    private static void register(String menuId) {
        var type = TomsStorageCompat.menu(menuId);
        if (type == null) return;
        DesktopServerWindowHandler<?, ?> existing = DesktopServerApi.findWindowHandler(type);
        if (existing instanceof Handler) return;
        var handler = new Handler(menuId, TomsStorageCompat.isTerminal(type));
        DesktopServerApi.registerWindow(type, handler);
        DesktopServerApi.registerPayload(type, TomsStorageCompat.NBT_CHANNEL, TomsStorageServerCompat::handleNbt);
        if (handler.terminal()) {
            DesktopServerApi.registerPayload(type, TomsStorageCompat.TERMINAL_ACTION_CHANNEL, TomsStorageServerCompat::handleTerminalAction);
        }
    }

    private static void handleNbt(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var tag = TomsStoragePayloads.readNbt(context.data());
        if (TomsStorageReflect.receiveNbt(context.player(), context.menu(), tag)) context.broadcastChanges();
    }

    private static void handleTerminalAction(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var action = TomsStoragePayloads.readTerminalAction(context.player().level().registryAccess(), context.data());
        context.menu().setCarried(context.carriedStack());
        if (TomsStorageReflect.invokeTerminalAction(
                context.menu(), action.action(), action.modifier(), action.stack(), action.quantity())) {
            context.setCarriedStack(context.menu().getCarried().copy());
            context.broadcastChanges();
        }
    }

    private record Handler(String menuId, boolean terminal) implements DesktopServerWindowHandler<AbstractContainerMenu, State> {
        @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
            return terminal;
        }

        @Override public State createState(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            return new State();
        }

        @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            if (terminal) context.state().syncTerminal(context);
            else if (TomsStorageCompat.INVENTORY_LINK.equals(menuId)) context.state().syncLink(context);
            else if (TomsStorageCompat.TAG_ITEM_FILTER.equals(menuId)) context.state().syncTags(context);
            else if (TomsStorageCompat.LEGACY && TomsStorageCompat.LEVEL_EMITTER.equals(menuId)) {
                context.state().syncLegacyMetadata(context, false);
            }
        }
    }

    private static final class State implements ObjLongConsumer<ItemStack> {
        private static final Comparator<TerminalEntry> ORDER = Comparator
            .comparing(TerminalEntry::itemId)
            .thenComparing(entry -> entry.stack().getHoverName().getString())
            .thenComparingLong(TerminalEntry::quantity);

        private List<String> tags;
        private List<TomsStoragePayloads.LinkChannel> channels;
        private UUID selected;
        private CompoundTag metadata;
        private final List<TerminalEntry> entries = new ArrayList<>();
        private int index;
        private boolean dirty = true;
        private boolean truncated;

        // Compare in native iteration order. Keep detached copies so an in-place
        // publisher mutation cannot also change our previous observation.
        @Override public void accept(ItemStack stack, long quantity) {
            int current = index++;
            if (current < entries.size()) {
                var previous = entries.get(current);
                if (previous.quantity() == quantity && TomsStorageCompat.sameVariant(previous.stack(), stack)) return;
                entries.set(current, new TerminalEntry(stack.copyWithCount(1), quantity));
            } else {
                entries.add(new TerminalEntry(stack.copyWithCount(1), quantity));
            }
            dirty = true;
        }

        private void syncTerminal(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            index = 0;
            TomsStorageReflect.forEachStoredStack(context.menu(), this);
            if (index < entries.size()) {
                entries.subList(index, entries.size()).clear();
                dirty = true;
            }
            if (!dirty) return;
            var sorted = new ArrayList<>(entries);
            sorted.sort(ORDER);
            byte[] data = TomsStoragePayloads.writeTerminalSnapshot(context.player().level().registryAccess(), sorted);
            context.sendToClient(TomsStorageCompat.TERMINAL_SNAPSHOT_CHANNEL, data);
            // The first field of every terminal snapshot is the truncation flag.
            if (!truncated && data[0] != 0) {
                CompatibilityLog.warn("Tom's Storage terminal snapshot truncated session={} entries={}", context.sessionId(), index);
            }
            truncated = data[0] != 0;
            dirty = false;
        }

        private void syncTags(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            var next = TomsStorageReflect.tagFilterTags(context.menu());
            if (!next.equals(tags)) {
                context.sendToClient(TomsStorageCompat.TAG_SNAPSHOT_CHANNEL, TomsStoragePayloads.writeTagSnapshot(next));
                tags = next;
            }
        }

        private void syncLink(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
            var next = TomsStorageReflect.inventoryLinkChannels(context.player());
            UUID selection = TomsStorageReflect.inventoryLinkSelected(context.menu());
            if (!next.equals(channels) || !java.util.Objects.equals(selected, selection)) {
                context.sendToClient(TomsStorageCompat.LINK_SNAPSHOT_CHANNEL,
                    TomsStoragePayloads.writeLinkSnapshot(context.player().level().registryAccess(), next, selection));
                channels = next;
                selected = selection;
            }
            if (TomsStorageCompat.LEGACY) syncLegacyMetadata(context, true);
        }

        private void syncLegacyMetadata(DesktopServerSessionContext<AbstractContainerMenu, State> context, boolean link) {
            Object tile = TomsStorageReflect.field(context.menu(), "te");
            try {
                CompoundTag next = new CompoundTag();
                var number = (Number) tile.getClass().getMethod(link ? "getBeaconLevel" : "getCount").invoke(tile);
                var flag = (Boolean) tile.getClass().getMethod(link ? "isRemote" : "isLessThan").invoke(tile);
                next.putInt(link ? "level" : "count", number.intValue());
                next.putBoolean(link ? "remote" : "lessThan", flag);
                if (!next.equals(metadata)) {
                    context.sendToClient(TomsStorageCompat.id(link ? "toms_storage_link_metadata" : "toms_storage_emitter_snapshot"),
                        TomsStoragePayloads.writeNbt(next));
                    metadata = next;
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Native Tom's Storage metadata failed", failure);
            }
        }
    }
}
