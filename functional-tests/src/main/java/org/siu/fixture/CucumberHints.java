package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Observe Cucumber's real item events on the first input of a basic Extended Crafting table. */
public final class CucumberHints {
    public enum View {
        PROMPT("ec-hints", 0), TAGS("ec-tags", InputConstants.KEY_LCONTROL), DATA("ec-data", InputConstants.KEY_LALT);

        public final String label;
        private final int key;

        View(String label, int key) {
            this.label = label;
            this.key = key;
        }
    }

    private final boolean nbt;
    private Object option;
    private boolean advanced, previous;
    private int held;

    public CucumberHints(String version) {
        nbt = version.equals("1.20.1");
    }

    public void supply(AbstractContainerMenu menu, boolean add) {
        var slot = menu.getSlot(1);
        if (add ? slot.hasItem() : !ready(menu))
            throw new IllegalStateException("Unexpected Cucumber tooltip sample");
        ItemStack sample = add ? new ItemStack(Items.DIAMOND) : ItemStack.EMPTY;
        if (add && nbt) {
            // Forge 1.20.1 shows no NBT hint on plain diamonds.
            try {
                ItemStack.class.getMethod("setHoverName", Component.class).invoke(sample, Component.literal("Gem"));
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot name the tooltip sample", error);
            }
        }
        slot.set(sample);
        menu.broadcastChanges();
    }

    public boolean ready(AbstractContainerMenu menu) {
        var stack = menu.getSlot(1).getItem();
        return stack.is(Items.DIAMOND) && stack.getCount() == 1 && menu.getCarried().isEmpty();
    }

    public void begin(Minecraft client, View view) {
        begin(client, view.key, true);
    }

    public void cameraControl(Minecraft client) {
        begin(client, InputConstants.KEY_LALT, false);
    }

    private void begin(Minecraft client, int key, boolean dataHints) {
        boolean enabled = false;
        try {
            option = Class.forName("com.blakebr0.cucumber.config.ModConfigs").getField(
                    nbt ? "ENABLE_NBT_TOOLTIPS" : "ENABLE_DATA_COMPONENT_TOOLTIPS").get(null);
            previous = (boolean) option.getClass().getMethod("get").invoke(option);
            advanced = client.options.advancedItemTooltips;
            option.getClass().getMethod("set", Object.class).invoke(option, dataHints);
            enabled = true;
            client.options.advancedItemTooltips = true;
            held = key;
            if (held != 0) HostedInput.hold(held, true);
        } catch (ReflectiveOperationException | RuntimeException error) {
            if (enabled) restore(client);
            throw new IllegalStateException("Cannot enable Cucumber tooltip details", error);
        }
    }

    public void verify(Minecraft client, AbstractContainerMenu menu, View view, Runnable capture) {
        try {
            List<String> lines = Screen.getTooltipFromItem(client, menu.getSlot(1).getItem())
                    .stream().map(Component::getString).toList();
            String data = nbt ? "Hold ALT to see NBT" : "Hold ALT to see Data Components";
            boolean actual = switch (view) {
                case PROMPT -> lines.contains("Hold CTRL to see tags") && lines.contains(data);
                case TAGS -> lines.contains("Item Tags:") && lines.stream().anyMatch(line -> line.contains("diamond"))
                        && !lines.contains("Hold CTRL to see tags");
                case DATA -> lines.contains("Hold CTRL to see tags") && !lines.contains(data)
                        && (nbt ? lines.stream().anyMatch(line -> line.contains("display")) : lines.contains("Data Components:"));
            };
            if (!ready(menu) || !actual) throw new IllegalStateException(view.label + " " + lines);
            capture.run();
        } finally {
            restore(client);
        }
    }

    public void restore(Minecraft client) {
        try {
            if (held != 0) HostedInput.hold(held, false);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot release tooltip modifier", failure);
        } finally {
            client.options.advancedItemTooltips = advanced;
            try {
                option.getClass().getMethod("set", Object.class).invoke(option, previous);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot restore Cucumber tooltip settings", failure);
            }
        }
    }
}
