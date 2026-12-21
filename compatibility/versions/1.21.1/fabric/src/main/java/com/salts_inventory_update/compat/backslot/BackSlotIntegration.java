package com.salts_inventory_update.compat.backslot;

import java.util.ArrayList;
import java.util.List;
import com.salts_inventory_update.api.client.desktop.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** BackSlot's physical equipment cells, retaining its native slots and restrictions. */
public final class BackSlotIntegration {
    private static final int BACK = 41;
    private static final int BELT = 42;
    private BackSlotIntegration() { }
    public static void initializeClient() {
        DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "backslot/character"),
            DesktopWorkspaceWindow.Kind.CHARACTER, Character::new);
        // BackSlot's callback draws at its own configured coordinates, independently of Raised's hotbar.
        DesktopHudApi.register("salts_inventory_compat:backslot", 100, (c, layout) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || configBoolean("disableBackslotHud")) return layout;
            int x = c.viewportWidth() / 2 - (mc.player.getMainArm().getOpposite() == HumanoidArm.LEFT ? 139 : 117)
                + configInt("hudSlotX");
            int y = c.viewportHeight() - 19 + configInt("hudSlotY");
            var slots = new ArrayList<>(layout.slots());
            slots.add(new DesktopHudSlot(DesktopHudSlot.Kind.PLAYER_INVENTORY, BACK, new DesktopTransform(x, y, 1), true, true));
            slots.add(new DesktopHudSlot(DesktopHudSlot.Kind.PLAYER_INVENTORY, BELT, new DesktopTransform(x - 22, y, 1), true, true));
            return new DesktopHudLayout(slots);
        });
    }
    private static Object config(String field) {
        try {
            Object config = Class.forName("net.backslot.BackSlotMain").getField("CONFIG").get(null);
            return config.getClass().getField(field).get(config);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("BackSlot config: " + field, e); }
    }
    private static int configInt(String field) { return ((Number) config(field)).intValue(); }
    private static boolean configBoolean(String field) { return (Boolean) config(field); }
    public static Slot equipment(AbstractContainerMenu menu, net.minecraft.world.entity.player.Inventory inventory, int physical) {
        return menu.slots.stream().filter(s -> s.container == inventory && s.getContainerSlot() == physical && s.isActive())
            .findFirst().orElse(null);
    }
    private static final class Character implements DesktopBuiltinAttachment {
        @Override public boolean requestsBuiltinSlot(int menuSlotId) { return menuSlotId == 45; }
        private static final int Y = 62;
        private int x(int physical) { return physical == BACK ? 95 : 113; }
        @Override public java.util.Optional<DesktopWindowBounds> recipeBookButtonBounds(DesktopWindowContext<AbstractContainerMenu, Void> c) {
            return java.util.Optional.of(new DesktopWindowBounds(c.contentX()+147, c.contentY()+61, 20, 18));
        }
        @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
            for (int physical : new int[]{BACK,BELT}) {
                Slot slot = equipment(c.model(), c.minecraft().player.getInventory(), physical);
                if (slot != null) c.slot(slot, c.contentX() + x(physical), c.contentY() + Y);
            }
        }
        @Override public DesktopSlotHit slotAt(DesktopSlotContext<AbstractContainerMenu, Void> c, double x, double y) {
            for (int physical : new int[]{BACK,BELT}) {
                Slot slot = equipment(c.model(), c.minecraft().player.getInventory(), physical);
                if (slot == null) continue;
                var hit = c.menuSlotHit(c.menuSlotId(slot), c.contentX() + x(physical), c.contentY() + Y, x, y);
                if (hit != null) return hit;
            }
            return null;
        }
        @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
            var result = new ArrayList<DesktopWindowRegion>();
            for (int physical : new int[]{BACK,BELT}) if (equipment(c.model(), c.minecraft().player.getInventory(), physical) != null)
                result.add(DesktopWindowRegion.visualAndInteractive(c.contentX()-c.windowX()+x(physical)-1,
                    c.contentY()-c.windowY()+Y-1,18,18));
            return result;
        }
    }
}
