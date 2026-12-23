package org.mod.nova_core.nlib.util;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

// Реестр флагов функций для условий рецептов (nova_core:feature_flag)
// Регистрируйте флаги в конструкторе мода, до загрузки датапаков
// Feature flag registry for recipe conditions (nova_core:feature_flag)
// Register flags in the mod constructor, before datapacks load
public final class NLibFeatureFlags {
    private static final Map<ResourceLocation, BooleanSupplier> FLAGS = new ConcurrentHashMap<>();

    private NLibFeatureFlags() {}

    // Пример: register(new ResourceLocation("mymod", "armor"), () -> MyConfig.ARMOR.get())
    // Example: register(new ResourceLocation("mymod", "armor"), () -> MyConfig.ARMOR.get())
    public static void register(ResourceLocation id, BooleanSupplier condition) {
        FLAGS.put(id, condition);
    }

    // Неизвестный флаг считается выключенным / An unknown flag counts as disabled
    public static boolean isEnabled(ResourceLocation id) {
        BooleanSupplier condition = FLAGS.get(id);
        return condition != null && condition.getAsBoolean();
    }
}