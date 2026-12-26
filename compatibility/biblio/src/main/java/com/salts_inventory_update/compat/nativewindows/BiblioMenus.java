package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

import static com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess.invoke;

/** The publisher opens stations with a block position and the slotted book
 * with a hand. The original menus own item filters and quick transfer. */
final class BiblioMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String MOD = "bibliocraft";
    static final List<String> MENUS = List.of("bookcase", "cookie_jar", "disc_rack", "shelf", "potion_shelf",
            "tool_rack", "label", "fancy_armor_stand", "fancy_crafter", "printing_table", "slotted_book");
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();

    static void initialize(boolean modern) {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind(modern));
    }

    static void bind(boolean modern) {
        CompatibilityRegistrations.register(MOD, () -> {
            var owner = new BiblioMenus();
            String root = modern ? "at.minecraftschurli.mods.bibliocraft." : "com.github.minecraftschurlimods.bibliocraft.";
            for (String id : MENUS) {
                var type = NativeMenuSupport.type(MOD + ":" + id);
                if (type == null || !REGISTERED.add(type)) continue;
                NativeMenuSupport.bindNative(type, true);
                DesktopServerApi.registerWindow(type, owner);
                // The two armor columns are paired by equipment type. The
                // label, machine inputs and slotted book are not storage.
                int storage = switch (id) {
                    case "bookcase" -> 16;
                    case "cookie_jar" -> 8;
                    case "disc_rack" -> 9;
                    case "potion_shelf" -> 12;
                    case "tool_rack", "shelf" -> 4;
                    default -> 0;
                };
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index < storage);
                if (id.equals("fancy_crafter") || id.equals("printing_table"))
                    register(type, root + "util.slot.ToggleableSlotSyncPacket", modern, true);
                if (id.equals("printing_table"))
                    register(type, root + "content.printingtable.PrintingTableInputPacket", modern, false);
            }
        });
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    // BiblioCraft relocated all public classes between releases. Resolve
    // its channel and codec together exactly once per registered handler.
    @SuppressWarnings("unchecked")
    private static void register(MenuType<AbstractContainerMenu> type, String packet, boolean modern, boolean grid) {
        try {
            var payload = Class.forName(packet);
            var channel = (CustomPacketPayload.Type<?>) payload.getField("TYPE").get(null);
            var codec = (StreamCodec<ByteBuf, ?>) payload.getField("STREAM_CODEC").get(null);
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> action = context -> {
                var player = context.player();
                var menu = context.menu();
                if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) return;
                var pos = modern ? (BlockPos) invoke(menu, "getBlockPos")
                        : ((BlockEntity) invoke(menu, "getBlockEntity")).getBlockPos();
                if (!pos.closerToCenterThan(player.position(), 8)) return;
                var tile = player.level().getBlockEntity(pos);
                if (tile == null || tile.isRemoved()) return;
                var message = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
                if (!pos.equals(invoke(message, "pos"))) return;
                if (grid) toggle(context, tile, message);
                else print(context, tile, message);
            };
            DesktopServerApi.registerNativePayload(type, channel.id(), action);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing BiblioCraft payload " + packet, failure);
        }
    }

    private static void toggle(DesktopServerPayloadContext<AbstractContainerMenu> context, BlockEntity tile, Object packet) {
        int index = (int) invoke(packet, "slot");
        if (index < 0 || index >= 9 || context.menu().getSlot(index).hasItem()) return;
        boolean disabled = (boolean) invoke(packet, "disabled");
        invoke(context.menu(), "setSlotDisabled", new Class<?>[]{int.class, boolean.class}, index, disabled);
        tile.setChanged();
        context.broadcastChanges();
    }

    private static void print(DesktopServerPayloadContext<AbstractContainerMenu> context, BlockEntity tile, Object packet) {
        if (invoke(context.menu(), "getBlockEntity") != tile) return;
        var mode = (Optional<?>) invoke(packet, "mode");
        var experience = (Optional<?>) invoke(packet, "experience");
        if (mode.isPresent() == experience.isPresent()) return;
        if (mode.isPresent()) {
            var value = (Enum<?>) mode.get();
            invoke(tile, "setMode", new Class<?>[]{value.getDeclaringClass()}, value);
        } else {
            var player = context.player();
            int amount = (int) experience.get();
            int cost = (int) invoke(tile, "getExperienceCost");
            if (!((Enum<?>) invoke(tile, "getMode")).name().equals("CLONE")
                    || (boolean) invoke(tile, "isExperienceFull") || amount <= 0
                    || amount > cost) return;
            // The upstream button requests the full cost even if the tank
            // already contains XP from a previous click or adjacent tank.
            int remaining = cost - (int) invoke(tile, "getExperience");
            int accepted = Math.min(remaining, amount);
            if (accepted <= 0 || (!player.isCreative() && player.totalExperience < accepted)) return;
            invoke(tile, "addExperience", new Class<?>[]{int.class}, accepted);
            if (!player.isCreative()) player.giveExperiencePoints(-accepted);
        }
        context.broadcastChanges();
    }
}
