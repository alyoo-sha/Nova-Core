package org.mod.nova_core.nlib;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.mod.nova_core.nlib.energy.ILongEnergyHandler;

// Capability NLib / NLib capabilities
public final class NLibCapabilities {
    public static final Capability<ILongEnergyHandler> LONG_ENERGY = CapabilityManager.get(new CapabilityToken<>() {});

    private NLibCapabilities() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(NLibCapabilities::onRegisterCapabilities);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(ILongEnergyHandler.class);
    }
}