package org.mod.nova_core.nlib.energy;

import net.minecraftforge.energy.EnergyStorage;

// Хранилище энергии с обратным вызовом при изменении
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Energy storage with a change callback
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseEnergyStorage extends EnergyStorage {
    // Может быть null / May be null
    private final Runnable changeListener;

    public BaseEnergyStorage(int capacity, Runnable changeListener) {
        this(capacity, capacity, capacity, changeListener);
    }

    public BaseEnergyStorage(int capacity, int maxReceive, int maxExtract, Runnable changeListener) {
        this(capacity, maxReceive, maxExtract, 0, changeListener);
    }

    public BaseEnergyStorage(int capacity, int maxReceive, int maxExtract, int energy, Runnable changeListener) {
        super(capacity, maxReceive, maxExtract, energy);
        this.changeListener = changeListener;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int received = super.receiveEnergy(maxReceive, simulate);
        if (!simulate && received != 0) notifyChanged();
        return received;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int extracted = super.extractEnergy(maxExtract, simulate);
        if (!simulate && extracted != 0) notifyChanged();
        return extracted;
    }

    // Прямая установка энергии, без лимитов приёма / Sets the energy directly, ignoring receive limits
    public void setEnergyStored(int energy) {
        this.energy = energy;
        notifyChanged();
    }

    private void notifyChanged() {
        if (changeListener != null) changeListener.run();
    }
}