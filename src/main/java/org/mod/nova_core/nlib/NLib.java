package org.mod.nova_core.nlib;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import org.mod.nova_core.Nova_core;
import org.mod.nova_core.nlib.config.NLibConfig;
import org.mod.nova_core.nlib.crafting.NLibRecipeSerializers;

// Точка входа NLib. Вызывать в конце конструктора Nova_core (после установки modEventBus)
// NLib entry point. Call at the end of the Nova_core constructor (after modEventBus is set)
public final class NLib {
    private NLib() {}

    public static void init() {
        // Свои имена файлов: nova_core-client.toml уже занят / Own file names: nova_core-client.toml is already taken
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, NLibConfig.CLIENT_SPEC, "nova_core-nlib-client.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, NLibConfig.COMMON_SPEC, "nova_core-nlib-common.toml");

        NLibRecipeSerializers.register(Nova_core.modEventBus);
        NLibCapabilities.register(Nova_core.modEventBus);
    }
}