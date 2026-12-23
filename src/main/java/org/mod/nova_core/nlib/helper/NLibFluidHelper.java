package org.mod.nova_core.nlib.helper;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

// Работа с жидкостью, хранящейся в NBT предмета / Working with a fluid stored in an item's NBT
public final class NLibFluidHelper {
    private NLibFluidHelper() {}

    public static FluidStack getFluidFromStack(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? FluidStack.EMPTY : FluidStack.loadFluidStackFromNBT(tag);
    }

    public static Rarity getFluidRarity(FluidStack fluid) {
        return fluid.getFluid().getFluidType().getRarity();
    }

    public static int getFluidAmount(ItemStack stack) {
        return getFluidFromStack(stack).getAmount();
    }

    // Ведро с жидкостью внутри в NBT / A bucket with the fluid stored in its NBT
    public static ItemStack getFilledBucket(FluidStack fluid, Item bucket, int capacity) {
        if (!ForgeRegistries.FLUIDS.containsValue(fluid.getFluid())) return ItemStack.EMPTY;

        ItemStack filled = new ItemStack(bucket);
        CompoundTag tag = new CompoundTag();
        new FluidStack(fluid, capacity).writeToNBT(tag);
        filled.setTag(tag);
        return filled;
    }

    // Округляет вниз до целых вёдер / Rounds down to whole buckets
    public static int toBuckets(int amount) {
        return amount - (amount % 1000);
    }
}