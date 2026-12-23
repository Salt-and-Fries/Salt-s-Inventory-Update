package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class MysticalMenus {
    static final String AGRICULTURE = "mysticalagriculture";
    static final String AUTOMATION = "mysticalautomation";
    static final List<String> MACHINES = List.of("tinkering_table", "enchanter", "reprocessor",
            "soul_extractor", "harvester", "soulium_spawner", "furnace", "ore_infuser");
    static final List<String> AUTOMATED = List.of("infuser", "crafter", "farmer", "fertilizer",
            "infusion_altarnator", "awakening_altarnator", "enchanternator");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private MysticalMenus() {}

    static boolean selectable(int selection) { return selection >= 1 && selection <= 5; }

    static boolean hasRecipe(String name) {
        return switch (name) {
            case "crafter", "infusion_altarnator", "awakening_altarnator", "enchanternator" -> true;
            default -> false;
        };
    }

    public interface Machine {
        BlockPos siu$machinePosition();
        void siu$bindMachine(BlockEntity source);
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(AGRICULTURE, MysticalMenus::install));
    }

    static void install() {
        for (String name : MACHINES) bind(AGRICULTURE + ":" + name, menu -> menu.slots.size());
    }

    static synchronized MenuType<AbstractContainerMenu> bind(String id, DesktopMenuBindings.SlotAccess slots) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !INSTALLED.add(type)) return null;
        DesktopMenuBindings.register(type, slots, true, (player, menu, data) ->
                DesktopSessions.blockSourceKey(player, ((Machine) menu).siu$machinePosition()),
                null, new DesktopMenuBindings.GesturePolicy() {
                    @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
                    @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) { return false; }
                });
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, BlockEntity>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return menu instanceof Machine machine && player.level().getBlockEntity(machine.siu$machinePosition()) != null;
            }

            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

            @Override public BlockEntity createState(DesktopServerSessionContext<AbstractContainerMenu, BlockEntity> context) {
                var machine = (Machine) context.menu();
                var source = context.player().level().getBlockEntity(machine.siu$machinePosition());
                machine.siu$bindMachine(source);
                return source;
            }
        });
        return type;
    }
}
