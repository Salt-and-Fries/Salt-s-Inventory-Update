package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.curios.CurioItemSources;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Keeps the publisher's chisel location, recipe costs, shapes and conversion rules. */
final class ChiselControls {
    static final String MOD = "rechiseled";
    static final String MENU = MOD + ":chisel_container";
    private static final String ROOT = "com.supermartijn642.rechiseled.";
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();
    private final CoreLibChannel channel;
    private final Field location;
    private final Method get;
    private final Field recipe;
    private final Method contains;
    private final Object[] shapes;
    private final Constructor<?> select;
    private final Constructor<?> all;
    private final int selectId;
    private final int allId;

    private ChiselControls() throws ReflectiveOperationException {
        channel = new CoreLibChannel(ROOT + "Rechiseled");
        var menu = Class.forName(ROOT + "screen.ChiselContainer");
        location = menu.getField("location");
        get = location.getType().getMethod("get", Player.class);
        recipe = menu.getField("currentRecipe");
        contains = recipe.getType().getMethod("contains", ItemLike.class);
        var shape = Class.forName(ROOT + "api.chiseling.ChiselingBlockShape");
        shapes = shape.getEnumConstants();
        select = Class.forName(ROOT + "packet.PacketSelectEntry").getConstructor(int.class, shape, boolean.class);
        all = Class.forName(ROOT + "packet.PacketChiselAll").getConstructor(boolean.class);
        selectId = channel.index(select.getDeclaringClass());
        allId = channel.index(all.getDeclaringClass());
    }

    static synchronized void bind(BiConsumer<MenuType<AbstractContainerMenu>,
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>> register) {
        var type = NativeMenuSupport.type(MENU);
        if (type == null || !REGISTERED.add(type)) return;
        try {
            var controls = new ChiselControls();
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            DesktopItemSources.register(type, controls::source);
            DesktopExternalItemSources.register(type, controls::equipped);
            register.accept(type, controls::receive);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot resolve Rechiseled controls", error);
        }
    }

    private ItemStack stack(Object source, Player player) {
        try {
            return (ItemStack) get.invoke(source, player);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot locate the chisel", error);
        }
    }

    private Object location(AbstractContainerMenu menu) {
        try {
            return location.get(menu);
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Cannot read chisel location", error);
        }
    }

    private DesktopItemSources.Source source(Player player, AbstractContainerMenu menu) {
        var source = location(menu);
        var type = ((Enum<?>) ForeignMenuAccess.invoke(source, "type")).name();
        if (type.equals("CURIOS") || type.equals("TRINKETS")) return null;
        var original = stack(source, player);
        var inventory = player.getInventory();
        // HAND encodes the hand ordinal, not a hotbar index. Resolve it through
        // the mod's own accessor, including offhand and key-bound inventory use.
        for (int index = 0; index < inventory.getContainerSize(); index++) {
            if (inventory.getItem(index) != original || original.isEmpty()) continue;
            var item = original.getItem();
            return new DesktopItemSources.Source(index, MENU + "/" + index, original, current ->
                    player instanceof ServerPlayer ? current == original && stack(source, player) == original : current.is(item));
        }
        throw new IllegalStateException("No inventory chisel at " + source);
    }

    private DesktopExternalItemSources.Lease equipped(Player player, AbstractContainerMenu menu) {
        var source = location(menu);
        var group = (String) ForeignMenuAccess.invoke(source, "slot");
        int index = (int) ForeignMenuAccess.invoke(source, "index");
        var original = stack(source, player);
        if (group == null || index < 0 || original.isEmpty()) throw new IllegalStateException("Missing equipped chisel");
        var item = original.getItem();
        java.util.function.BooleanSupplier valid = () -> {
            var current = stack(source, player);
            return player instanceof ServerPlayer ? current == original && current.is(item) : current.is(item);
        };
        return ((Enum<?>) ForeignMenuAccess.invoke(source, "type")).name().equals("TRINKETS")
                ? TrinketItemSources.acquire(player, original, index, valid)
                : CurioItemSources.acquire(player, group, index, valid);
    }

    private boolean matches(Object currentRecipe, ItemStack item) {
        try {
            return (boolean) contains.invoke(currentRecipe, item.getItem());
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot check a protected chisel input", error);
        }
    }

    private void receive(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || player.isSpectator() || !location.getDeclaringClass().isInstance(menu)
                || !menu.stillValid(player)) return;
        try {
            var data = ByteBuffer.wrap(context.data());
            int id = channel.readIndex(data);
            var current = recipe.get(menu);
            if (current == null) return;
            Object message;
            if (id == selectId && data.remaining() == 6) {
                int entry = data.getInt();
                int shape = Byte.toUnsignedInt(data.get());
                int connecting = Byte.toUnsignedInt(data.get());
                if (entry < 0 || shape >= shapes.length || connecting > 1) return;
                message = select.newInstance(entry, shapes[shape], connecting == 1);
            } else if (id == allId && data.remaining() == 1) {
                int includeShapes = Byte.toUnsignedInt(data.get());
                if (includeShapes > 1) return;
                // Conversion consumes matching stacks across the full inventory.
                if (DesktopItemSources.anyLockedSourceMatches(player, item -> matches(current, item))) {
                    context.reject("Close the matching item window before chiseling all");
                    return;
                }
                message = all.newInstance(includeShapes == 1);
            } else return;
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
                try {
                    channel.receive(message, player);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Cannot apply chisel action", error);
                }
            });
            context.broadcastChanges();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot decode chisel action", error);
        }
    }
}
