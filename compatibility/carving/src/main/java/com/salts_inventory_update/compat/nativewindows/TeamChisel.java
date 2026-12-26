package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Method;
import java.util.function.BiFunction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/** Chisel 3 variant, search and machine template messages. Use the original codecs,
 * family checks, durability cost and persistence on the addressed server menu. */
final class TeamChisel {
    private static final String ROOT = "io.github.chiselteam.chisel.";
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();

    private TeamChisel() {}

    interface Register {
        void bind(MenuType<AbstractContainerMenu> menu, String channel, DesktopServerPayloadHandler<AbstractContainerMenu> handler);
    }

    static void install(Register register) {
        try {
            var tool = NativeMenuSupport.type(CarvingControls.TEAM);
            if (tool != null && REGISTERED.add(tool)) {
                var hand = Class.forName(ROOT + "menu.ChiselContainer").getField("hand");
                BiFunction<Player, AbstractContainerMenu, InteractionHand> source = (player, menu) -> {
                    try {
                        return (InteractionHand) hand.get(menu.getSlot(54).container);
                    } catch (IllegalAccessException failure) {
                        throw new IllegalStateException("Cannot identify the chisel hand", failure);
                    }
                };
                CarvingControls.lock(tool, CarvingControls.TEAM, source);
                // The publisher writes the hand into the server constructor, but
                // SimpleMenuProvider sends no bytes to its client factory. Without
                // this flag the client always protects the selected hotbar slot.
                DesktopServerApi.registerOpeningData(tool, (player, menu, data) ->
                        data.writeBoolean(source.apply(player, menu) == InteractionHand.MAIN_HAND));
                var menu = Class.forName(ROOT + "menu.ChiselMenu");
                var select = menu.getMethod("selectVariant", Player.class, int.class, boolean.class);
                var family = Class.forName(ROOT + "menu.ChiselSelectionInventory").getField("family");
                var contains = family.getType().getMethod("isBlockInFamily", Block.class);
                bind(register, tool, "selection", "ChiselSelectionPacket", (context, message) -> {
                    int index = (int) ForeignMenuAccess.invoke(message, "selectionIndex");
                    boolean bulk = (boolean) ForeignMenuAccess.invoke(message, "bulk");
                    if (index < 0 || index >= 54 || context.menu().getSlot(index).getItem().isEmpty()) return;
                    if (bulk) {
                        var group = family.get(context.menu().getSlot(index).container);
                        if (group == null) return;
                        if (DesktopItemSources.anyLockedSourceMatches(context.player(), item ->
                                item.getItem() instanceof BlockItem block && matches(contains, group, block.getBlock()))) {
                            context.reject("Close the matching item window before chiseling all");
                            return;
                        }
                    }
                    select.invoke(context.menu(), context.player(), index, bulk);
                });
                var search = menu.getMethod("setSearchState", String.class, float.class);
                bind(register, tool, "search", "ChiselSearchPacket", (context, message) -> {
                    String filter = (String) ForeignMenuAccess.invoke(message, "filter");
                    float offset = (float) ForeignMenuAccess.invoke(message, "scrollOffset");
                    if (filter.length() <= 50 && Float.isFinite(offset) && offset >= 0 && offset <= 1)
                        search.invoke(context.menu(), filter, offset);
                });
            }
            var machine = NativeMenuSupport.type(CarvingControls.AUTO);
            if (machine != null && REGISTERED.add(machine)) {
                var block = Class.forName(ROOT + "network.AutoChiselTemplatePacket").getMethod("blockId");
                var choose = Class.forName(ROOT + "menu.AutoChiselMenu")
                        .getMethod("selectTemplateVariant", Player.class, block.getReturnType());
                bind(register, machine, "auto_chisel_template", "AutoChiselTemplatePacket",
                        (context, message) -> choose.invoke(context.menu(), context.player(), block.invoke(message)));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind Chisel 3 actions", failure);
        }
    }

    private static boolean matches(Method contains, Object family, Block block) {
        try {
            return (boolean) contains.invoke(family, block);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot check locked chisel inputs", failure);
        }
    }

    private interface Apply {
        void apply(DesktopServerPayloadContext<AbstractContainerMenu> context, Object packet)
                throws ReflectiveOperationException;
    }

    @SuppressWarnings("unchecked")
    private static void bind(Register register, MenuType<AbstractContainerMenu> menu, String channel, String packet, Apply action)
            throws ReflectiveOperationException {
        var codec = (StreamCodec<FriendlyByteBuf, ?>) Class.forName(ROOT + "network." + packet)
                .getField("STREAM_CODEC").get(null);
        DesktopServerPayloadHandler<AbstractContainerMenu> handler = context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !context.menu().stillValid(player)) return;
            Object message;
            try {
                message = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            } catch (IllegalArgumentException | IndexOutOfBoundsException | io.netty.handler.codec.DecoderException malformed) {
                context.reject("Invalid chisel action");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
                try {
                    action.apply(context, message);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot apply chisel action " + channel, failure);
                }
            });
            context.broadcastChanges();
        };
        // Every search packet carries the complete filter and scroll offset.
        // Rapid typing or dragging can replace a pending search, but selecting
        // a variant or template is a transaction and must never be coalesced.
        if (channel.equals("search")) {
            register.bind(menu, channel, (DesktopServerPayloadHandler.LatestValue<AbstractContainerMenu>) handler::handle);
        } else {
            register.bind(menu, channel, handler);
        }
    }
}
