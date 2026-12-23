package org.mod.nova_core.nlib.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

import java.util.function.Function;

// Базовый блок (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Base block (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseBlock extends Block {
    public BaseBlock(Function<Properties, Properties> properties) {
        super(properties.apply(Properties.of()));
    }

    public BaseBlock(SoundType sound, float hardness, float resistance) {
        this(sound, hardness, resistance, false);
    }

    // tool = true: дроп только правильным инструментом / tool = true: drops only with the correct tool
    public BaseBlock(SoundType sound, float hardness, float resistance, boolean tool) {
        super(properties(sound, hardness, resistance, tool));
    }

    // Общие свойства для всех базовых блоков / Shared properties for all base blocks
    public static Properties properties(SoundType sound, float hardness, float resistance, boolean tool) {
        Properties properties = Properties.of().sound(sound).strength(hardness, resistance);
        return tool ? properties.requiresCorrectToolForDrops() : properties;
    }
}