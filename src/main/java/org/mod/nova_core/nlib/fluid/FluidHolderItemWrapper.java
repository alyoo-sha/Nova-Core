package org.mod.nova_core.nlib.fluid;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;
import org.mod.nova_core.nlib.iface.IFluidHolder;

// Провайдер жидкости для предметов-ёмкостей (initCapabilities)
// Fluid provider for fluid-holding items (initCapabilities)
public class FluidHolderItemWrapper implements ICapabilityProvider {
    private final LazyOptional<IFluidHandlerItem> optional;

    public FluidHolderItemWrapper(ItemStack stack, IFluidHolder holder) {
        this.optional = LazyOptional.of(() -> new BaseFluidHolderItem(stack, holder));
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, Direction direction) {
        return ForgeCapabilities.FLUID_HANDLER_ITEM.orEmpty(capability, optional);
    }
}