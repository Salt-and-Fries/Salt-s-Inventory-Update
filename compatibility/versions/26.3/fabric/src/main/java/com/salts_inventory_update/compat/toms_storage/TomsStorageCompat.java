package com.salts_inventory_update.compat.toms_storage;

import org.jspecify.annotations.Nullable;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.item.ItemStack;

import com.salts_inventory_update.compat.CompatibilityLog;

public final class TomsStorageCompat {
    public static final String MOD_ID = "toms_storage";
    public static final boolean LEGACY = false;

    public static final Identifier NBT_CHANNEL = Identifier.fromNamespaceAndPath("salts_inventory_update", "toms_storage_nbt");
    public static final Identifier TERMINAL_ACTION_CHANNEL = Identifier.fromNamespaceAndPath("salts_inventory_update", "toms_storage_terminal_action");
    public static final Identifier TERMINAL_SNAPSHOT_CHANNEL = Identifier.fromNamespaceAndPath("salts_inventory_update", "toms_storage_terminal_snapshot");
    public static final Identifier LINK_SNAPSHOT_CHANNEL = Identifier.fromNamespaceAndPath("salts_inventory_update", "toms_storage_link_snapshot");
    public static final Identifier TAG_SNAPSHOT_CHANNEL = Identifier.fromNamespaceAndPath("salts_inventory_update", "toms_storage_tag_snapshot");

    public static final String STORAGE_TERMINAL = "storage_terminal";
    public static final String CRAFTING_TERMINAL = "crafting_terminal";
    public static final String INVENTORY_CONFIGURATOR = "inventory_configurator";
    public static final String LEVEL_EMITTER = "level_emitter";
    public static final String INVENTORY_LINK = "inventory_link";
    public static final String ITEM_FILTER = "item_filter";
    public static final String TAG_ITEM_FILTER = "tag_item_filter";
    public static final String FILING_CABINET = "filing_cabinet";

    private TomsStorageCompat() {
    }

    public static boolean loaded() {
        return DesktopEnvironment.isModLoaded(MOD_ID);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @SuppressWarnings("unchecked")
    public static @Nullable MenuType<AbstractContainerMenu> menu(String path) {
        if (!loaded()) {
            return null;
        }

        Identifier id = id(path);
        MenuType<?> menuType = BuiltInRegistries.MENU.getValue(id);
        if (menuType == null) {
            CompatibilityLog.warn("Tom's Storage compat missing menu id={}", id);
        }
        return (MenuType<AbstractContainerMenu>) menuType;
    }

    public static boolean isMenu(MenuType<?> menuType, String path) {
        Identifier key = BuiltInRegistries.MENU.getKey(menuType);
        return id(path).equals(key);
    }

    public static boolean isTerminal(MenuType<?> menuType) {
        return isMenu(menuType, STORAGE_TERMINAL) || isMenu(menuType, CRAFTING_TERMINAL);
    }

    public static boolean sameVariant(ItemStack left, ItemStack right) {
        return ItemStack.isSameItemSameComponents(left, right);
    }

    static final String TERMINAL_CLASS = "com.tom.storagemod.inventory.TerminalItemStack";

    static void receive(Class<?> receiver, AbstractContainerMenu menu, ServerPlayer player, CompoundTag tag)
            throws ReflectiveOperationException {
        Method receive = receiver.getMethod("receive", net.minecraft.world.level.storage.ValueInput.class);
        receive.invoke(menu, TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), tag));
    }

    static List<TomsStoragePayloads.LinkChannel> readChannels(Class<?> type, Object connections, ServerPlayer player)
            throws ReflectiveOperationException {
        var method = type.getMethod("streamChannels", net.minecraft.world.entity.player.Player.class);
        return TomsStorageReflect.streamChannels((java.util.stream.Stream<?>) method.invoke(connections, player));
    }
}
