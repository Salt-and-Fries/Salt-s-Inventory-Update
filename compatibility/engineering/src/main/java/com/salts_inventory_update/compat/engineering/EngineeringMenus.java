package com.salts_inventory_update.compat.engineering;

import blusunrize.immersiveengineering.common.gui.CrateMenu;
import blusunrize.immersiveengineering.common.gui.IEContainerMenu;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.gui.ItemContainer;
import blusunrize.immersiveengineering.common.gui.MaintenanceKitContainer;
import blusunrize.immersiveengineering.common.gui.RevolverContainer;
import blusunrize.immersiveengineering.common.items.ToolboxItem;
import blusunrize.immersiveengineering.common.gui.sync.GenericDataSerializers.DataPair;
import blusunrize.immersiveengineering.common.network.MessageContainerData;
import com.mojang.datafixers.util.Pair;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.SessionFragments;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

public final class EngineeringMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String MOD = "immersiveengineering";
    static final List<String> MENUS = List.of("woodencrate", "craftingtable", "workbench", "circuittable",
            "sorter", "fluidsorter", "item_batcher", "logic_unit", "toolboxblock", "cloche", "turret_gun", "turret_chem",
            "toolbox", "maintenancekit", "revolver", "cart_crate",
            "cokeoven", "alloysmelter", "blastfurnace", "blastfurnace_advanced", "assembler", "squeezer",
            "fermenter", "refinery", "arcfurnace", "autoworkbench", "mixer", "shelf", "radiotower", "chunkloader");
    static final ResourceLocation DATA = ResourceLocation.tryParse(MOD + ":container_data");
    public static final ResourceLocation UPDATE = ResourceLocation.tryParse(MOD + ":container_update");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    public interface Observed {
        void siu$listen(@Nullable Consumer<List<Pair<Integer, DataPair<?>>>> listener);
    }

    private EngineeringMenus() {}

    static boolean detached(ServerPlayer player, AbstractContainerMenu menu) {
        return menu != player.containerMenu && menu instanceof IEContainerMenu
                && BOUND.contains(menu.getType()) && DesktopSessions.shouldCapture(player);
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> MENUS.forEach(EngineeringMenus::bind));
    }

    private static void bind(String name) {
        var type = NativeMenuSupport.type(MOD + ":" + name);
        if (type == null || !BOUND.add(type)) return;
        boolean needsData = name.equals("workbench") || name.equals("maintenancekit") || name.equals("revolver");
        NativeMenuSupport.bindNative(type, needsData, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                return slot instanceof IESlot.ItemHandlerGhost;
            }
        }, null);
        DesktopServerApi.registerWindow(type, new EngineeringMenus());
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> switch (name) {
            case "woodencrate", "cart_crate" -> slot.index < menu.slots.size() - 36;
            case "craftingtable" -> slot.index >= 10 && slot.index < menu.slots.size() - 36;
            default -> false;
        });
        switch (name) {
            case "toolbox", "revolver", "maintenancekit" -> {
                DesktopItemSources.registerMultiple(type, EngineeringMenus::held);
                if (name.equals("maintenancekit")) DesktopServerApi.registerNativePayload(type, EngineeringWire.KIT,
                        (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) EngineeringMenus::update);
            }
            case "woodencrate", "cart_crate", "circuittable", "sorter", "fluidsorter", "item_batcher",
                    "turret_gun", "turret_chem", "assembler", "autoworkbench", "mixer", "shelf", "radiotower" ->
                    DesktopServerApi.registerNativePayload(type, UPDATE,
                            (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) EngineeringMenus::update);
        }
    }

    private static List<DesktopItemSources.Source> held(Player player, AbstractContainerMenu menu) {
        // The toolkit and cylinder transmit an equipment slot. The toolbox
        // uses an ordinary open packet and accepts first use in the main hand.
        boolean offhand = menu instanceof ItemContainer container ? container.getEquipmentSlot() == EquipmentSlot.OFFHAND
                : !(player.getMainHandItem().getItem() instanceof ToolboxItem);
        var first = hand(player, offhand);
        return menu instanceof RevolverContainer drum && !drum.secondRevolver.isEmpty()
                ? List.of(first, hand(player, !offhand)) : List.of(first);
    }

    private static DesktopItemSources.Source hand(Player player, boolean offhand) {
        int slot = offhand ? Inventory.SLOT_OFFHAND : player.getInventory().selected;
        var stack = offhand ? player.getOffhandItem() : player.getMainHandItem();
        var item = stack.getItem();
        return new DesktopItemSources.Source(slot, MOD + ":hand/" + slot, stack, current -> current.is(item));
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof CrateMenu || menu instanceof IEContainerMenu
                || menu instanceof MaintenanceKitContainer || menu instanceof RevolverContainer;
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        if (!(context.menu() instanceof Observed menu)) return;
        var player = context.player();
        int session = context.sessionId();
        menu.siu$listen(changes -> {
            byte[] bytes = EngineeringWire.encode(new MessageContainerData(changes), player);
            SessionFragments.send(bytes, part -> DesktopSessions.sendSessionPayload(player, session, DATA, part));
        });
    }

    @Override public void closed(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        if (context.menu() instanceof Observed menu) menu.siu$listen(null);
    }

    private static void update(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        if (!context.visible() || context.player().isSpectator() || !menu.stillValid(context.player())
                || !EngineeringWire.update(context)) {
            context.reject("Invalid Immersive Engineering control");
            return;
        }
        context.broadcastChanges();
    }
}
