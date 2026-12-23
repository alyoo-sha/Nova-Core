package org.mod.nova_core.nlib.helper;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;

// Операции со стеками (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Item stack operations (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public final class NLibStackHelper {
    private NLibStackHelper() {}

    // Копия стека нужного размера; size <= 0 даёт пустой стек или остаток крафта
    // A copy of the stack with the given size; size <= 0 gives an empty stack or the crafting remainder
    public static ItemStack withSize(ItemStack stack, int size, boolean container) {
        if (size <= 0) {
            return container && stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem() : ItemStack.EMPTY;
        }

        ItemStack copy = stack.copy();
        copy.setCount(size);
        return copy;
    }

    public static ItemStack grow(ItemStack stack, int amount) {
        return withSize(stack, stack.getCount() + amount, false);
    }

    public static ItemStack shrink(ItemStack stack, int amount, boolean container) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        return withSize(stack, stack.getCount() - amount, container);
    }

    public static boolean areItemsEqual(ItemStack stack1, ItemStack stack2) {
        if (stack1.isEmpty() && stack2.isEmpty()) return true;
        return !stack1.isEmpty() && ItemStack.isSameItem(stack1, stack2);
    }

    public static boolean areStacksEqual(ItemStack stack1, ItemStack stack2) {
        return areItemsEqual(stack1, stack2) && ItemStack.isSameItemSameTags(stack1, stack2);
    }

    public static boolean canCombineStacks(ItemStack stack1, ItemStack stack2) {
        if (!stack1.isEmpty() && stack2.isEmpty()) return true;
        return areStacksEqual(stack1, stack2) && stack1.getCount() + stack2.getCount() <= stack1.getMaxStackSize();
    }

    public static ItemStack combineStacks(ItemStack stack1, ItemStack stack2) {
        if (stack1.isEmpty()) return stack2.copy();
        return grow(stack1, stack2.getCount());
    }

    // true, если все ключи NBT первого стека есть во втором с теми же значениями
    // true if every NBT key of the first stack is present in the second with the same value
    public static boolean compareTags(ItemStack stack1, ItemStack stack2) {
        CompoundTag tag1 = stack1.getTag();
        if (tag1 == null) return true;

        CompoundTag tag2 = stack2.getTag();
        if (tag2 == null) return false;

        for (String key : tag1.getAllKeys()) {
            if (!tag2.contains(key)) return false;
            if (!NbtUtils.compareNbt(tag1.get(key), tag2.get(key), true)) return false;
        }
        return true;
    }
}