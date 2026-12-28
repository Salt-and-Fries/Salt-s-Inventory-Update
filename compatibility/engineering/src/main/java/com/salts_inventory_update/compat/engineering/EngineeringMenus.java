package com.salts_inventory_update.compat.engineering;

import blusunrize.immersiveengineering.common.gui.CrateEntityContainer;
import blusunrize.immersiveengineering.common.gui.CrateMenu;
import blusunrize.immersiveengineering.common.gui.AssemblerMenu;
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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Nameable;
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
    public static final ResourceLocation GHOST = ResourceLocation.tryParse(MOD + ":set_ghost_slot");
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
        if (name.equals("assembler") || name.equals("sorter") || name.equals("item_batcher"))
            DesktopServerApi.registerNativePayload(type, GHOST,
                    (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) EngineeringMenus::samples);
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

    @Override public Component openingTitle(AbstractContainerMenu menu, Component providerTitle) {
        // IE opens this menu through a vehicle, but its editor reads the title and
        // writes back to the contained crate. A long vehicle name even triggers a
        // write during init when the 30-character field truncates it.
        if (EngineeringWire.EDITABLE_CRATES && menu instanceof CrateEntityContainer
                && menu.getSlot(0).container instanceof Nameable crate) return crate.getDisplayName();
        return providerTitle;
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

    // IE's original packet targets player.containerMenu. Keep the complete
    // request atomic and constrain multi-slot edits to one assembler pattern.
    private static void samples(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        if (!context.visible() || context.player().isSpectator() || !menu.stillValid(context.player())
                || !context.carriedStack().isEmpty()) {
            context.reject("Inactive Immersive Engineering sample target");
            return;
        }
        var values = EngineeringWire.samples(context);
        int limit = menu instanceof AssemblerMenu ? 9 : 1;
        if (values.isEmpty() || values.size() > limit) {
            context.reject("Invalid Immersive Engineering sample count");
            return;
        }
        int bank = values.keySet().iterator().next() / 10;
        for (var entry : values.entrySet()) {
            int i = entry.getKey();
            var stack = entry.getValue();
            if (i < 0 || i >= menu.slots.size() || i / 10 != bank
                    || !(menu.getSlot(i) instanceof IESlot.ItemHandlerGhost ghost) || !ghost.isActive()
                    || !stack.isEmpty() && stack.getCount() > ghost.getMaxStackSize(stack)) {
                context.reject("Invalid Immersive Engineering sample slot");
                return;
            }
        }
        values.forEach((i, stack) -> menu.setItem(i, menu.getStateId(), stack));
        context.broadcastChanges();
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
