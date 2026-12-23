package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import de.maxhenkel.easyvillagers.ClientConfig.CycleTradesButtonLocation;
import de.maxhenkel.easyvillagers.EasyVillagersMod;
import de.maxhenkel.easyvillagers.EasyVillagersClientMod;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class VillagerClient {
    static final Identifier ARROW = Identifier.tryParse("easy_villagers:textures/gui/container/arrow_button.png");

    private VillagerClient() {}

    static boolean enabled() {
        return EasyVillagersMod.SERVER_CONFIG.getConfigSpec().isLoaded() && EasyVillagersMod.SERVER_CONFIG.tradeCycling.get();
    }

    static CycleTradesButtonLocation location() {
        return EasyVillagersMod.CLIENT_CONFIG.cycleTradesButtonLocation.get();
    }

    static final class Trader extends VillagerWindows.AutoTrader {
        @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                              MouseButtonEvent event, boolean twice) {
            return event.button() == InputConstants.MOUSE_BUTTON_LEFT && select(c, event.x(), event.y());
        }
    }

    static final class Cycle extends VillagerCycle {
        @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                              MouseButtonEvent event, boolean twice) {
            return event.button() == InputConstants.MOUSE_BUTTON_LEFT && occludes(c, event.x(), event.y()) && cycle(c);
        }

        @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> c, KeyEvent event) {
            return press(c, event.key(), EasyVillagersClientMod.CYCLE_TRADES_KEY.getKey().getValue());
        }

        @Override public boolean keyReleased(DesktopInputContext<AbstractContainerMenu, Void> c, KeyEvent event) {
            return release(c, event.key(), EasyVillagersClientMod.CYCLE_TRADES_KEY.getKey().getValue());
        }
    }
}
