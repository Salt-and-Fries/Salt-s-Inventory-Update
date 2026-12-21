package com.salts_inventory_update.compat.toms_storage;

import org.jspecify.annotations.Nullable;

import com.salts_inventory_update.compat.GameRegistries;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import java.lang.reflect.Method;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.world.item.ItemStack;

import com.salts_inventory_update.compat.CompatibilityLog;

public final class TomsStorageCompat {
    public static final String MOD_ID = "toms_storage";
    public static final boolean LEGACY = true;

    public static final ResourceLocation NBT_CHANNEL = ResourceIds.of("salts_inventory_update", "toms_storage_nbt");
    public static final ResourceLocation TERMINAL_ACTION_CHANNEL = ResourceIds.of("salts_inventory_update", "toms_storage_terminal_action");
    public static final ResourceLocation TERMINAL_SNAPSHOT_CHANNEL = ResourceIds.of("salts_inventory_update", "toms_storage_terminal_snapshot");
    public static final ResourceLocation LINK_SNAPSHOT_CHANNEL = ResourceIds.of("salts_inventory_update", "toms_storage_link_snapshot");
    public static final ResourceLocation TAG_SNAPSHOT_CHANNEL = ResourceIds.of("salts_inventory_update", "toms_storage_tag_snapshot");

    public static final String STORAGE_TERMINAL = "storage_terminal";
    public static final String CRAFTING_TERMINAL = "crafting_terminal";
    public static final String INVENTORY_CONFIGURATOR = "inventory_configurator";
    public static final String LEVEL_EMITTER = "level_emitter";
    public static final String INVENTORY_LINK = "inventory_link";
    public static final String ITEM_FILTER = "item_filter";
    public static final String TAG_ITEM_FILTER = "tag_item_filter";
    public static final String FILING_CABINET = "filing_cabinet";
    public static final ResourceLocation LINK_METADATA_CHANNEL = id("toms_storage_link_metadata");
    public static final ResourceLocation EMITTER_SNAPSHOT_CHANNEL = id("toms_storage_emitter_snapshot");

    /** The 1.7.x native registry predates the plain IDs used by Tom's 2.x. */
    public static ResourceLocation menuId(String path) {
        return id("ts." + (path.equals(INVENTORY_CONFIGURATOR) ? "inv_connector_filter" : path) + ".container");
    }

    private TomsStorageCompat() {
    }

    public static boolean loaded() {
        return DesktopEnvironment.isModLoaded(MOD_ID);
    }

    public static ResourceLocation id(String path) {
        return ResourceIds.of(MOD_ID, path);
    }

    @SuppressWarnings("unchecked")
    public static @Nullable MenuType<AbstractContainerMenu> menu(String path) {
        if (!loaded()) {
            return null;
        }

        ResourceLocation id = menuId(path);
        MenuType<?> menuType = GameRegistries.MENU.get(id);
        if (menuType == null) {
            CompatibilityLog.warn("Tom's Storage compat missing menu id={}", id);
        }
        return (MenuType<AbstractContainerMenu>) menuType;
    }

    public static boolean isMenu(MenuType<?> menuType, String path) {
        ResourceLocation key = GameRegistries.MENU.getKey(menuType);
        return menuId(path).equals(key);
    }

    public static boolean isTerminal(MenuType<?> menuType) {
        return isMenu(menuType, STORAGE_TERMINAL) || isMenu(menuType, CRAFTING_TERMINAL);
    }

    public static boolean sameVariant(ItemStack left, ItemStack right) {
        return ItemStack.isSameItemSameTags(left, right);
    }

    static final String TERMINAL_CLASS = "com.tom.storagemod.util.StoredItemStack";

    static void receive(Class<?> receiver, AbstractContainerMenu menu, ServerPlayer player, CompoundTag tag)
            throws ReflectiveOperationException {
        Method receive = receiver.getMethod("receive", CompoundTag.class);
        receive.invoke(menu, tag);
    }

    static List<TomsStoragePayloads.LinkChannel> readChannels(Class<?> type, Object connections, ServerPlayer player)
            throws ReflectiveOperationException {
        var tags = (net.minecraft.nbt.ListTag)type.getMethod("listChannels", net.minecraft.world.entity.player.Player.class).invoke(connections, player);
        String idKey=(String)type.getField("CHANNEL_ID").get(null);
        String nameKey=(String)type.getField("DISPLAY_NAME").get(null);
        String publicKey=(String)type.getField("PUBLIC_TAG").get(null);
        List<TomsStoragePayloads.LinkChannel> channels = new ArrayList<>();
        for (int i=0;i<tags.size();i++) {
            CompoundTag tag=tags.getCompound(i);
            channels.add(new TomsStoragePayloads.LinkChannel(tag.getUUID(idKey),tag.getString(nameKey),tag.getBoolean(publicKey),null));
        }
        return channels;
    }
}
