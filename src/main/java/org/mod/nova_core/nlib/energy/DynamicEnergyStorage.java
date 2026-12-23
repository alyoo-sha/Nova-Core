package org.mod.nova_core.nlib.energy;

// Хранилище с изменяемой ёмкостью (например, от улучшений)
// Storage with a changeable capacity (for example, from upgrades)
public class DynamicEnergyStorage extends BaseEnergyStorage {
    private final int initialCapacity;

    public DynamicEnergyStorage(int capacity, Runnable changeListener) {
        super(capacity, changeListener);
        this.initialCapacity = capacity;
    }

    public void setMaxEnergyStorage(int capacity) {
        this.capacity = capacity;
    }

    public void setMaxEnergyStorage(double capacity) {
        this.capacity = (int) capacity;
    }

    public void resetMaxEnergyStorage() {
        this.capacity = initialCapacity;
    }
}