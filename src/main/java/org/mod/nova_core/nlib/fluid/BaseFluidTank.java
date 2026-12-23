package org.mod.nova_core.nlib.fluid;

import net.minecraftforge.fluids.capability.templates.FluidTank;

// Бак жидкости для блоков с обратным вызовом при изменении
// Fluid tank for blocks with a change callback
public class BaseFluidTank extends FluidTank {
    // Может быть null / May be null
    private final Runnable changeListener;

    public BaseFluidTank(int capacity, Runnable changeListener) {
        super(capacity);
        this.changeListener = changeListener;
    }

    @Override
    protected void onContentsChanged() {
        if (changeListener != null) changeListener.run();
    }
}