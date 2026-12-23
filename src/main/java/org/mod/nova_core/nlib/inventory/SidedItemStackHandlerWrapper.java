package org.mod.nova_core.nlib.inventory;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.NotNull;
import org.mod.nova_core.nlib.util.TriFunction;

import java.util.function.BiFunction;

// Обёртка инвентаря для отдельной стороны блока (с правилами вставки и извлечения по стороне)
// Inventory wrapper for one block side (with per-side insert and extract rules)
public record SidedItemStackHandlerWrapper(BaseItemStackHandler inventory,
                                           Direction direction,
                                           TriFunction<Integer, ItemStack, Direction, Boolean> canInsert,
                                           BiFunction<Integer, Direction, Boolean> canExtract) implements IItemHandlerModifiable {
    @Override
    public void setStackInSlot(int slot, @NotNull ItemStack stack) {
        inventory.setStackInSlot(slot, stack);
    }

    @Override
    public int getSlots() {
        return inventory.getSlots();
    }

    @NotNull
    @Override
    public ItemStack getStackInSlot(int slot) {
        return inventory.getStackInSlot(slot);
    }

    @NotNull
    @Override
    public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (!isItemValid(slot, stack)) return stack;
        return inventory.insertItem(slot, stack, simulate);
    }

    @NotNull
    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (canExtract != null && !canExtract.apply(slot, direction)) return ItemStack.EMPTY;
        return inventory.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return inventory.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return canInsert == null || canInsert.apply(slot, stack, direction);
    }

    // По одному LazyOptional на каждую сторону / One LazyOptional per side
    @SuppressWarnings("unchecked")
    public static LazyOptional<IItemHandlerModifiable>[] create(BaseItemStackHandler inventory, Direction[] sides,
                                                                TriFunction<Integer, ItemStack, Direction, Boolean> canInsert,
                                                                BiFunction<Integer, Direction, Boolean> canExtract) {
        LazyOptional<IItemHandlerModifiable>[] result = new LazyOptional[sides.length];
        for (int i = 0; i < sides.length; i++) {
            Direction side = sides[i];
            result[i] = LazyOptional.of(() -> new SidedItemStackHandlerWrapper(inventory, side, canInsert, canExtract));
        }
        return result;
    }
}