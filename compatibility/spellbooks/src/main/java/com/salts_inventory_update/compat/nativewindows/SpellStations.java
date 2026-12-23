package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.curios.CurioItemSources;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Only the inscription table aliases equipment. The forge owns a block inventory and one shared preview. */
public final class SpellStations {
    static final String MOD = "irons_spellbooks";
    static final List<String> PATHS = List.of("arcane_anvil", "inscription_table", "scroll_forge");
    private static final String ROOT = "io.redspace.ironsspellbooks.";
    private static final String FORGE = ROOT + "gui.scroll_forge.ScrollForgeMenu";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private SpellStations() {}

    public interface Book {
        boolean siu$borrow();
    }

    static String menuId(String path) { return MOD + ":" + path + "_menu"; }

    static void initialize(boolean legacy) {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> register(legacy));
    }

    static synchronized void register(boolean legacy) {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            for (var path : PATHS) {
                var type = NativeMenuSupport.type(menuId(path));
                if (type == null || !BOUND.add(type)) continue;
                switch (path) {
                    case "arcane_anvil" -> NativeMenuSupport.support(type, ROOT + "gui.arcane_anvil.ArcaneAnvilMenu", false);
                    case "inscription_table" -> {
                        NativeMenuSupport.support(type, ROOT + "gui.inscription_table.InscriptionTableMenu", false);
                        DesktopExternalItemSources.register(type, (player, menu) -> {
                            if (!(menu instanceof Book book) || !book.siu$borrow()) return null;
                            var slot = menu.getSlot(36);
                            return CurioItemSources.acquire(player, "spellbook", 0, () -> matches(player, slot));
                        });
                    }
                    case "scroll_forge" -> {
                        NativeMenuSupport.bindNative(type, true);
                        DesktopServerApi.registerWindow(type, new ForgeHandler());
                        DesktopServerApi.registerOpeningData(type,
                            (player, menu, buffer) -> buffer.writeBlockPos(tile(menu).getBlockPos()));
                        var channel = ResourceLocation.tryParse(MOD + (legacy ? ":messages" : ":scroll_forge_select_spell"));
                        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> select = context -> select(context, legacy);
                        DesktopServerApi.registerNativePayload(type, Objects.requireNonNull(channel), select);
                    }
                    default -> throw new IllegalArgumentException(path);
                }
            }
        });
    }

    private static BlockEntity tile(AbstractContainerMenu menu) {
        try {
            return (BlockEntity) Access.TILE.get(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve the scroll forge", failure);
        }
    }

    static AbstractContainerMenu open(int id, Player player, byte[] data) {
        if (data.length != Long.BYTES) throw new IllegalArgumentException("Invalid scroll forge position");
        var tile = player.level().getBlockEntity(BlockPos.of(ByteBuffer.wrap(data).getLong()));
        if (!Access.TILE.getType().isInstance(tile) || tile.isRemoved())
            throw new IllegalStateException("Missing scroll forge at opening position");
        try {
            return (AbstractContainerMenu) Access.FORGE_MENU.newInstance(id, player.getInventory(), tile);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open scroll forge", failure);
        }
    }

    public static boolean matches(Player player, Slot slot) {
        try {
            var equipped = (ItemStack) Access.EQUIPPED.invoke(null, player);
            return equipped == null || equipped.isEmpty() ? !slot.hasItem() : equipped == slot.getItem();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve the equipped spellbook", failure);
        }
    }

    private static final class ForgeHandler implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
        @Override public boolean supports(net.minecraft.server.level.ServerPlayer player, AbstractContainerMenu menu) {
            return menu.getClass().getName().equals(FORGE);
        }

        @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

        @Override public void closed(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
            releaseViewer(context.menu());
        }
    }

    /** The tile keeps a single menu reference for inventory changes. Hand it
     * back to a viewer of this exact tile, never to an old cached player. */
    private static void releaseViewer(AbstractContainerMenu menu) {
        try {
            var tile = tile(menu);
            if (tile == null || Access.VIEWER.get(tile) != menu) return;
            var next = remainingViewer(tile, menu);
            if (next == null) Access.SELECT.invoke(menu, Access.NONE.invoke(null));
            Access.VIEWER.set(tile, next);
            if (next != null) Access.REFRESH.invoke(next, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot release scroll forge", failure);
        }
    }

    private static AbstractContainerMenu remainingViewer(BlockEntity tile, AbstractContainerMenu departing) {
        var level = tile.getLevel();
        if (tile.isRemoved() || level == null || !level.hasChunkAt(tile.getBlockPos())
                || level.getBlockEntity(tile.getBlockPos()) != tile) return null;
        // The original screen relies on the tile pointer even for spell selection.
        for (var player : level.players()) {
            if (viewing(player, player.containerMenu, tile, departing)) return player.containerMenu;
        }
        AbstractContainerMenu[] match = new AbstractContainerMenu[1];
        for (var player : level.players()) {
            if (DesktopSessions.hasOpenSessionMatching(player, candidate -> {
                if (!viewing(player, candidate, tile, departing)) return false;
                match[0] = candidate;
                return true;
            })) return match[0];
        }
        return null;
    }

    private static boolean viewing(Player player, AbstractContainerMenu menu, BlockEntity tile,
                                   AbstractContainerMenu departing) {
        return menu != departing && menu.getClass().getName().equals(FORGE) && player.isAlive()
                && player.level() == tile.getLevel() && tile(menu) == tile && menu.stillValid(player);
    }

    private static void select(DesktopServerPayloadContext<AbstractContainerMenu> context, boolean legacy) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || !menu.getClass().getName().equals(FORGE) || menu.containerId != context.sessionId()
                || player.isSpectator() || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu
                || !menu.stillValid(player)) return;
        var data = ByteBuffer.wrap(context.data());
        // Forge 3.16.5 multiplexes every action on one channel. Selection has discriminator 19.
        if (data.remaining() < 14 || data.remaining() > 271 || legacy && data.get() != 19) return;
        var pos = new BlockPos(data.getInt(), data.getInt(), data.getInt());
        int length = Byte.toUnsignedInt(data.get());
        if (length >= 128) {
            if (!data.hasRemaining()) return;
            length = (length & 127) | Byte.toUnsignedInt(data.get()) << 7;
            if (length < 128) return;
        }
        if (length < 1 || length > 256 || length != data.remaining()) return;
        var id = StandardCharsets.US_ASCII.decode(data).toString();
        if (ResourceLocation.tryParse(id) == null) return;
        try {
            var tile = (BlockEntity) Access.TILE.get(menu);
            if (tile == null || tile.isRemoved() || !pos.equals(tile.getBlockPos()) || tile.getLevel() != player.level()
                    || player.level().getBlockEntity(pos) != tile) return;
            var spell = Access.SPELL.invoke(null, id);
            if (spell == null || !id.equals(Access.ID.invoke(spell))) return;
            if (spell != Access.NONE.invoke(null) && (!(boolean) Access.ENABLED.invoke(spell)
                    || !(boolean) Access.LEARNED.invoke(spell, player))) return;
            // The ordinary packet writes to the last menu to open this block. Target the authenticated viewer.
            Access.VIEWER.set(tile, menu);
            Access.SELECT.invoke(menu, spell);
            context.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot select scroll forge recipe", failure);
        }
    }

    private static final class Access {
        static final Method EQUIPPED, SPELL, NONE, ID, SELECT, REFRESH, ENABLED, LEARNED;
        static final Field TILE, VIEWER;
        static final java.lang.reflect.Constructor<?> FORGE_MENU;

        static {
            try {
                var forge = Class.forName(FORGE);
                var spell = Class.forName(ROOT + "api.spells.AbstractSpell");
                var registry = Class.forName(ROOT + "api.registry.SpellRegistry");
                EQUIPPED = Class.forName(ROOT + "api.util.Utils").getMethod("getPlayerSpellbookStack", Player.class);
                SPELL = registry.getMethod("getSpell", String.class);
                NONE = registry.getMethod("none");
                ID = spell.getMethod("getSpellId");
                ENABLED = spell.getMethod("isEnabled");
                LEARNED = spell.getMethod("canBeCraftedBy", Player.class);
                SELECT = forge.getMethod("setRecipeSpell", spell);
                REFRESH = forge.getMethod("onSlotsChanged", int.class);
                TILE = forge.getField("blockEntity");
                FORGE_MENU = forge.getConstructor(int.class, net.minecraft.world.entity.player.Inventory.class, BlockEntity.class);
                VIEWER = TILE.getType().getDeclaredField("menu");
                VIEWER.setAccessible(true);
            } catch (ReflectiveOperationException failure) {
                throw new ExceptionInInitializerError(failure);
            }
        }
    }
}
