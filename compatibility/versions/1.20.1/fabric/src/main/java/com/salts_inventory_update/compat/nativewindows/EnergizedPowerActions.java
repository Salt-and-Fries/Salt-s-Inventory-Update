package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** EP 2.15 uses the same wire data for Fabric and Forge, but Forge's receiver
 * requires an actual NetworkEvent.Context. Reproduce only the two menu-relative
 * operations on the owning machine. All position-only controls stay native. */
public enum EnergizedPowerActions {
    CYCLE("auto_crafter", "cycle_auto_crafter_recipe_output", "CycleAutoCrafterRecipeOutput", false),
    PATTERN("auto_crafter", "set_auto_crafter_pattern_input_slots", "SetAutoCrafterPatternInputSlots", true),
    ADVANCED_CYCLE("advanced_auto_crafter", "cycle_advanced_auto_crafter_recipe_output", "CycleAdvancedAutoCrafterRecipeOutput", false),
    ADVANCED_PATTERN("advanced_auto_crafter", "set_advanced_auto_crafter_pattern_input_slots", "SetAdvancedAutoCrafterPatternInputSlots", true);

    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private final String menuId, packet;
    private final ResourceLocation channel;
    private final boolean pattern;

    EnergizedPowerActions(String menu, String path, String action, boolean pattern) {
        this.menuId = "energizedpower:" + menu;
        this.packet = "me.jddev0.ep.networking.packet." + action + "C2SPacket";
        this.channel = ResourceIds.of("energizedpower", path);
        this.pattern = pattern;
    }

    public static ResourceLocation channel(String className) {
        for (var action : values()) if (className.equals(action.packet)) return action.channel;
        return null;
    }

    static void install() {
        for (var cycle : new EnergizedPowerActions[]{CYCLE, ADVANCED_CYCLE}) {
            var type = NativeMenuSupport.type(cycle.menuId);
            if (type == null || !BOUND.add(type)) continue;
            for (var action : values()) if (action.menuId.equals(cycle.menuId))
                DesktopServerApi.registerNativePayload(type, action.channel, action::receive);
        }
    }

    private void receive(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        if (!context.visible() || !menu.stillValid(context.player())) return;
        var owner = (BlockEntity) ForeignMenuAccess.invoke(menu, "getBlockEntity");
        var level = context.player().level();
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        try {
            if (owner == null || owner.isRemoved() || owner.getLevel() != level
                    || data.readableBytes() < 8 || !owner.getBlockPos().equals(data.readBlockPos())
                    || level.getBlockEntity(owner.getBlockPos()) != owner) {
                context.reject("Energized Power action does not belong to this crafter");
                return;
            }
            var stacks = pattern ? new ItemStack[9] : null;
            if (pattern) for (int i = 0; i < stacks.length; i++) stacks[i] = data.readItem();
            var recipe = pattern ? data.readResourceLocation() : null;
            if (data.isReadable()) {
                context.reject("Trailing Energized Power crafter data");
                return;
            }
            DesktopSessions.withSessionTransition(context.player(), context.sessionId(), () -> {
                boolean advanced = this == ADVANCED_CYCLE || this == ADVANCED_PATTERN;
                int index = advanced ? (int) ForeignMenuAccess.invoke(owner, "getCurrentRecipeIndex") : 0;
                if (pattern) {
                    Object slots = ForeignMenuAccess.invoke(menu, "getPatternSlots");
                    var grid = advanced ? ((Container[]) slots)[index] : (Container) slots;
                    for (int i = 0; i < stacks.length; i++) grid.setItem(i, stacks[i]);
                    ForeignMenuAccess.invoke(owner, "setRecipeIdForSetRecipe", new Class<?>[]{ResourceLocation.class}, recipe);
                } else ForeignMenuAccess.invoke(owner, "cycleRecipe");
                if (advanced)
                    ForeignMenuAccess.invoke(owner, "resetProgressAndMarkAsChanged", new Class<?>[]{int.class}, index);
                else ForeignMenuAccess.invoke(owner, "resetProgressAndMarkAsChanged");
            });
        } finally { data.release(); }
        context.broadcastChanges();
    }
}
