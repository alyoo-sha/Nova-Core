package org.mod.nova_core.nlib.energy;

import net.minecraftforge.energy.IEnergyStorage;

// Для кабелей и модов, знающих только int-версию Forge Energy: только приём
// For cables and mods that only know the int Forge Energy: receive only
public record LongEnergyIntAdapter(ILongEnergyHandler handler) implements IEnergyStorage {
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return (int) handler.receive(maxReceive, simulate);
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return (int) Math.min(handler.getStored(), Integer.MAX_VALUE);
    }

    @Override
    public int getMaxEnergyStored() {
        return (int) Math.min(handler.getCapacity(), Integer.MAX_VALUE);
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }
}