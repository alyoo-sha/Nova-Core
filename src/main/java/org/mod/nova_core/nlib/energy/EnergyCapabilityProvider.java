package org.mod.nova_core.nlib.energy;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;

// Провайдер энергии для предметов (initCapabilities) / Energy provider for items (initCapabilities)
public class EnergyCapabilityProvider implements ICapabilityProvider {
    private final LazyOptional<IEnergyStorage> optional;

    public EnergyCapabilityProvider(IEnergyStorage instance) {
        this.optional = LazyOptional.of(() -> instance);
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, Direction direction) {
        return ForgeCapabilities.ENERGY.orEmpty(capability, optional);
    }
}