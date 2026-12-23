package org.mod.nova_core.nlib.energy;

// Хранилище long-энергии с обратным вызовом при изменении (по мотивам LongEnergy из IndustrialTech)
// Long energy storage with a change callback (based on LongEnergy from IndustrialTech)
public class LongEnergyStorage implements ILongEnergyHandler {
    private final long capacity;
    // Может быть null / May be null
    private final Runnable changeListener;
    private long energy;

    public LongEnergyStorage(long capacity, Runnable changeListener) {
        this.capacity = capacity;
        this.changeListener = changeListener;
    }

    @Override
    public long receive(long max, boolean simulate) {
        if (max <= 0) return 0;

        long accepted = Math.min(capacity - energy, max);
        if (!simulate && accepted > 0) {
            energy += accepted;
            notifyChanged();
        }
        return accepted;
    }

    // Списать энергию внутри машины; false, если не хватает / Spend energy inside the machine; false if not enough
    public boolean extractInternal(long amount) {
        if (energy < amount) return false;

        energy -= amount;
        notifyChanged();
        return true;
    }

    // Для загрузки из NBT, без вызова слушателя / For loading from NBT, without calling the listener
    public void setStored(long value) {
        this.energy = Math.max(0, Math.min(capacity, value));
    }

    @Override
    public long getStored() {
        return energy;
    }

    @Override
    public long getCapacity() {
        return capacity;
    }

    private void notifyChanged() {
        if (changeListener != null) changeListener.run();
    }
}