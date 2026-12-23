package org.mod.nova_core.nlib.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

// Ступени / Stairs
public class BaseStairsBlock extends StairBlock {
    public BaseStairsBlock(Block block) {
        this(block, Properties.copy(block));
    }

    public BaseStairsBlock(Block block, Properties properties) {
        this(block::defaultBlockState, properties);
    }

    public BaseStairsBlock(Supplier<BlockState> state, Properties properties) {
        super(state, properties);
    }

    public BaseStairsBlock(Supplier<BlockState> state, SoundType sound, float hardness, float resistance) {
        this(state, BaseBlock.properties(sound, hardness, resistance, false));
    }

    public BaseStairsBlock(Supplier<BlockState> state, SoundType sound, float hardness, float resistance, boolean tool) {
        this(state, BaseBlock.properties(sound, hardness, resistance, tool));
    }
}