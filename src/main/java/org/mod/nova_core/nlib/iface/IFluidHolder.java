package org.mod.nova_core.nlib.iface;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

// Предмет-ёмкость для жидкости / Item that holds a fluid
public interface IFluidHolder {
    int getCapacity(ItemStack stack);

    FluidStack getFluid(ItemStack stack);

    // canFill = false: только симуляция / canFill = false: simulation only
    int fill(ItemStack stack, FluidStack fluid, boolean canFill);

    FluidStack drain(ItemStack stack, int amount, boolean canDrain);
}