package com.salts_inventory_update.functionaltest;

import com.salts_inventory_update.server.DesktopContainerSessions;
import java.lang.reflect.Field;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import org.objenesis.ObjenesisStd;

/** Shared across all mapped Fabric test targets. */
public final class HeadlessFixtures {
    private static final ObjenesisStd ALLOCATOR = new ObjenesisStd();

    private HeadlessFixtures() { }

    /**
     * For fixtures whose constructors require a running client, server or world.
     * Field initializers are skipped too. Set every field exercised by the test.
     */
    public static <T> T uninitialized(Class<T> type) {
        return ALLOCATOR.newInstance(type);
    }

    /** A distinct binding key for an already constructed test menu. */
    public static <T extends AbstractContainerMenu> MenuType<T> menuType() {
        return new MenuType<>((id, inventory) -> {
            throw new AssertionError("Fixture menu types cannot open native screens");
        }, FeatureFlags.VANILLA_SET);
    }

    public static <T extends AbstractContainerMenu> MenuType<T> registerMenuType(String id)
            throws ReflectiveOperationException {
        // Headless bootstrap has already frozen the registry when test classes load.
        Field frozen = BuiltInRegistries.MENU.getClass().getDeclaredField("frozen");
        frozen.setAccessible(true);
        boolean previous = frozen.getBoolean(BuiltInRegistries.MENU);
        frozen.setBoolean(BuiltInRegistries.MENU, false);
        try {
            return Registry.register(BuiltInRegistries.MENU, id, HeadlessFixtures.<T>menuType());
        } finally {
            frozen.setBoolean(BuiltInRegistries.MENU, previous);
        }
    }

    public static Inventory inventory(Player owner) throws ReflectiveOperationException {
        // 1.20.1 and 1.21.1 predate the separate equipment container.
        try {
            Class<?> equipment = Class.forName("net.minecraft.world.entity.EntityEquipment");
            return Inventory.class.getConstructor(Player.class, equipment)
                .newInstance(owner, equipment.getConstructor().newInstance());
        } catch (ClassNotFoundException legacy) {
            return Inventory.class.getConstructor(Player.class).newInstance(owner);
        }
    }

    public static ServerPlayer playerWithInventory() throws ReflectiveOperationException {
        ServerPlayer player = uninitialized(ServerPlayer.class);
        Inventory inventory = inventory(player);
        Field contents = Player.class.getDeclaredField("inventory");
        contents.setAccessible(true);
        contents.set(player, inventory);
        Field menu = Player.class.getDeclaredField("inventoryMenu");
        menu.setAccessible(true);
        menu.set(player, new InventoryMenu(inventory, true, player));
        return player;
    }

    public static Object serverSession(int id, AbstractContainerMenu menu) throws ReflectiveOperationException {
        var constructor = Class.forName(DesktopContainerSessions.class.getName() + "$Session")
            .getDeclaredConstructor(int.class, AbstractContainerMenu.class, Component.class,
                int.class, int.class, int.class, int.class, String.class);
        constructor.setAccessible(true);
        return constructor.newInstance(id, menu, Component.empty(), 0, -1, 0, -1, "");
    }
}
