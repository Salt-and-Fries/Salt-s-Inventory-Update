package com.salts_inventory_update.compat.nativewindows.mixin;

import static org.junit.jupiter.api.Assertions.*;
import static org.objectweb.asm.Opcodes.*;

import com.salts_inventory_update.compat.nativewindows.EnchantmentHover;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

class EnchantmentHoverTest {
    @Test void onlyTargetsTheSlotBasedReader() {
        assertFalse(NativeWindowsMixinPlugin.usesContainerHover(null));
        var node = new ClassNode();
        var method = new MethodNode(ACC_PUBLIC | ACC_STATIC, "getHoveredStack",
                "()Lnet/minecraft/world/item/ItemStack;", null, null);
        node.methods.add(method);
        assertFalse(NativeWindowsMixinPlugin.usesContainerHover(node));
        var call = new MethodInsnNode(INVOKEINTERFACE,
                "net/darkhax/enchdesc/common/mixin/patch/AccessorAbstractContainerScreen",
                "enchdesc$hoveredSlot", "()Lnet/minecraft/world/inventory/Slot;", true);
        method.instructions.add(call);
        assertTrue(NativeWindowsMixinPlugin.usesContainerHover(node));
        call.owner = "another/mod/AccessorAbstractContainerScreen";
        assertFalse(NativeWindowsMixinPlugin.usesContainerHover(node));
    }

    @Test void preservesPublisherResultsAndRestoresNestedAndFailingTooltips() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        var sword = new ItemStack(Items.DIAMOND_SWORD);
        assertSame(ItemStack.EMPTY, EnchantmentHover.fallback(ItemStack.EMPTY));
        assertThrows(IllegalStateException.class, () -> EnchantmentHover.with(book, () -> {
            assertSame(sword, EnchantmentHover.fallback(sword));
            assertSame(book, EnchantmentHover.fallback(ItemStack.EMPTY));
            assertThrows(IllegalArgumentException.class, () -> EnchantmentHover.with(sword, () -> {
                assertSame(sword, EnchantmentHover.fallback(ItemStack.EMPTY));
                throw new IllegalArgumentException("nested");
            }));
            assertSame(book, EnchantmentHover.fallback(ItemStack.EMPTY));
            throw new IllegalStateException("outer");
        }));
        assertSame(ItemStack.EMPTY, EnchantmentHover.fallback(ItemStack.EMPTY));
    }
}
