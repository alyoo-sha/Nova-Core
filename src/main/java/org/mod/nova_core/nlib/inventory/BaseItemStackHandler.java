package org.mod.nova_core.nlib.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

// Инвентарь с валидаторами, выходными слотами и лимитами слотов
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Inventory with validators, output slots and slot limits
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseItemStackHandler extends ItemStackHandler {
    private static final int VANILLA_STACK_SIZE = 64;

    // Может быть null / May be null
    private final Runnable changeListener;
    private final Map<Integer, Integer> slotSizeMap = new HashMap<>();
    private final RecipeWrapper recipeWrapper;

    private BiFunction<Integer, ItemStack, Boolean> canInsert = null;
    private Function<Integer, Boolean> canExtract = null;
    private int maxStackSize = VANILLA_STACK_SIZE;
    // null: выходные слоты не заданы / null: output slots are not set
    private int[] outputSlots = null;

    protected BaseItemStackHandler(int size, Runnable changeListener) {
        super(size);
        this.changeListener = changeListener;
        this.recipeWrapper = new RecipeWrapper(this);
    }

    @NotNull
    @Override
    public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        return insertItem(slot, stack, simulate, false);
    }

    // container = true: вставка самим блоком, минуя запрет на выходные слоты
    // container = true: insertion by the block itself, bypassing the output slot restriction
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate, boolean container) {
        if (!container && isOutputSlot(slot)) return stack;
        return super.insertItem(slot, stack, simulate);
    }

    @NotNull
    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return extractItem(slot, amount, simulate, false);
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate, boolean container) {
        if (!container) {
            if (canExtract != null && !canExtract.apply(slot)) return ItemStack.EMPTY;
            // Если выходные слоты заданы, извлекать можно только из них / If output slots are set, only they can be extracted from
            if (outputSlots != null && !isOutputSlot(slot)) return ItemStack.EMPTY;
        }
        return super.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return slotSizeMap.getOrDefault(slot, maxStackSize);
    }

    // Лимит выше 64 масштабируется по размеру стека предмета (лимит кратен 64)
    // A limit above 64 is scaled by the item's stack size (the limit is a multiple of 64)
    @Override
    protected int getStackLimit(int slot, @NotNull ItemStack stack) {
        int limit = getSlotLimit(slot);
        if (limit <= VANILLA_STACK_SIZE) return Math.min(limit, stack.getMaxStackSize());
        return limit / VANILLA_STACK_SIZE * stack.getMaxStackSize();
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return canInsert == null || canInsert.apply(slot, stack);
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (changeListener != null) changeListener.run();
    }

    // Скопировано из ItemStackHandler#serializeNBT / Copied from ItemStackHandler#serializeNBT
    @Override
    public CompoundTag serializeNBT() {
        ListTag items = new ListTag();
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (stack.isEmpty()) continue;

            CompoundTag item = new CompoundTag();
            item.putInt("Slot", i);
            // Изменение: сохраняем реальный размер стека больше 64 / Change: store the real stack size above 64
            if (stack.getCount() > VANILLA_STACK_SIZE) {
                item.putInt("ExtendedCount", stack.getCount());
            }
            stack.save(item);
            items.add(item);
        }

        CompoundTag nbt = new CompoundTag();
        nbt.put("Items", items);
        nbt.putInt("Size", stacks.size());
        return nbt;
    }

    // Скопировано из ItemStackHandler#deserializeNBT / Copied from ItemStackHandler#deserializeNBT
    @Override
    public void deserializeNBT(CompoundTag nbt) {
        setSize(nbt.contains("Size", Tag.TAG_INT) ? nbt.getInt("Size") : stacks.size());

        ListTag items = nbt.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag item = items.getCompound(i);
            int slot = item.getInt("Slot");
            if (slot < 0 || slot >= stacks.size()) continue;

            ItemStack stack = ItemStack.of(item);
            // Изменение: берём ExtendedCount, если он есть / Change: use ExtendedCount if present
            if (item.contains("ExtendedCount")) {
                stack.setCount(item.getInt("ExtendedCount"));
            }
            stacks.set(slot, stack);
        }

        onLoad();
    }

    public NonNullList<ItemStack> getStacks() {
        return stacks;
    }

    public int[] getOutputSlots() {
        return outputSlots;
    }

    public void setDefaultSlotLimit(int size) {
        this.maxStackSize = size;
    }

    public void addSlotLimit(int slot, int size) {
        if (size > VANILLA_STACK_SIZE && size % VANILLA_STACK_SIZE != 0) {
            throw new IllegalArgumentException("Slot limits above 64 must be a multiple of 64");
        }
        slotSizeMap.put(slot, size);
    }

    public void setCanInsert(BiFunction<Integer, ItemStack, Boolean> validator) {
        this.canInsert = validator;
    }

    public void setCanExtract(Function<Integer, Boolean> canExtract) {
        this.canExtract = canExtract;
    }

    public void setOutputSlots(int... slots) {
        this.outputSlots = slots;
    }

    public Container toContainer() {
        return new SimpleContainer(stacks.toArray(new ItemStack[0]));
    }

    public RecipeWrapper asRecipeWrapper() {
        return recipeWrapper;
    }

    public RecipeInventory toRecipeInventory(int start, int size) {
        return new RecipeInventory(this, start, size);
    }

    public BaseItemStackHandler copy() {
        BaseItemStackHandler copy = new BaseItemStackHandler(getSlots(), changeListener);
        copy.setDefaultSlotLimit(maxStackSize);
        copy.setCanInsert(canInsert);
        copy.setCanExtract(canExtract);
        copy.setOutputSlots(outputSlots);
        slotSizeMap.forEach(copy::addSlotLimit);
        for (int i = 0; i < getSlots(); i++) {
            copy.setStackInSlot(i, getStackInSlot(i).copy());
        }
        return copy;
    }

    private boolean isOutputSlot(int slot) {
        if (outputSlots == null) return false;
        for (int outputSlot : outputSlots) {
            if (outputSlot == slot) return true;
        }
        return false;
    }

    public static BaseItemStackHandler create(int size) {
        return create(size, builder -> {});
    }

    public static BaseItemStackHandler create(int size, Runnable changeListener) {
        return create(size, changeListener, builder -> {});
    }

    public static BaseItemStackHandler create(int size, Consumer<BaseItemStackHandler> builder) {
        return create(size, null, builder);
    }

    public static BaseItemStackHandler create(int size, Runnable changeListener, Consumer<BaseItemStackHandler> builder) {
        BaseItemStackHandler handler = new BaseItemStackHandler(size, changeListener);
        builder.accept(handler);
        return handler;
    }
}