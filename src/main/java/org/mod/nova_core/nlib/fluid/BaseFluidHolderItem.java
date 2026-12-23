package org.mod.nova_core.nlib.fluid;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.mod.nova_core.nlib.iface.IFluidHolder;

// Обработчик жидкости для предмета-ёмкости (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Fluid handler for a fluid-holding item (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseFluidHolderItem extends FluidTank implements IFluidHandlerItem {
    private final IFluidHolder holder;
    private final ItemStack stack;

    public BaseFluidHolderItem(ItemStack stack, IFluidHolder holder) {
        super(holder.getCapacity(stack));
        this.stack = stack;
        this.holder = holder;
    }

    @NotNull
    @Override
    public ItemStack getContainer() {
        return stack;
    }

    @NotNull
    @Override
    public FluidStack getFluid() {
        return holder.getFluid(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return holder.fill(stack, resource, action.execute());
    }

    @NotNull
    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return drain(resource.getAmount(), action);
    }

    @NotNull
    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return holder.drain(stack, maxDrain, action.execute());
    }
}