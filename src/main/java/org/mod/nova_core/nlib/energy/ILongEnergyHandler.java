package org.mod.nova_core.nlib.energy;

// Энергия в long: снаружи можно только принимать, списание только внутри машины
// Long-based energy: outsiders can only insert, extraction happens only inside the machine
public interface ILongEnergyHandler {
    long receive(long max, boolean simulate);

    long getStored();

    long getCapacity();
}