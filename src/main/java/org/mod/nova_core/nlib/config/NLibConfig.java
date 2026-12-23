package org.mod.nova_core.nlib.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

// Настройки NLib: клиентские и общие / NLib settings: client and common
public final class NLibConfig {
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec COMMON_SPEC;

    // Клиент / Client
    public static final ForgeConfigSpec.BooleanValue TAG_TOOLTIPS;
    public static final ForgeConfigSpec.BooleanValue NBT_TOOLTIPS;

    // Общие / Common
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MOD_TAG_PRIORITIES;
    public static final ForgeConfigSpec.BooleanValue AUTO_REFRESH_TAG_ENTRIES;

    static {
        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        TAG_TOOLTIPS = client.comment("Показывать теги по Ctrl / Show tags on Ctrl").define("tagTooltips", true);
        NBT_TOOLTIPS = client.comment("Показывать NBT по Alt / Show NBT on Alt").define("nbtTooltips", true);
        CLIENT_SPEC = client.build();

        ForgeConfigSpec.Builder common = new ForgeConfigSpec.Builder();
        MOD_TAG_PRIORITIES = common
                .comment("Моды по порядку приоритета при выборе предмета для тега / Mod ids in priority order when picking an item for a tag")
                .defineListAllowEmpty("modTagPriorities",
                        List.of("thermal", "mekanism", "tconstruct", "immersiveengineering", "appliedenergistics2"),
                        entry -> entry instanceof String);
        AUTO_REFRESH_TAG_ENTRIES = common
                .comment("Обновлять записи, указывающие на несуществующие предметы / Refresh entries that point to missing items")
                .define("autoRefreshTagEntries", true);
        COMMON_SPEC = common.build();
    }

    private NLibConfig() {}
}