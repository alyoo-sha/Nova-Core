package org.mod.nova_core.nlib.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;

// Плита / Slab
public class BaseSlabBlock extends SlabBlock {
    public BaseSlabBlock(Block block) {
        this(Properties.copy(block));
    }

    public BaseSlabBlock(Properties properties) {
        super(properties);
    }

    public BaseSlabBlock(SoundType sound, float hardness, float resistance) {
        this(BaseBlock.properties(sound, hardness, resistance, false));
    }

    public BaseSlabBlock(SoundType sound, float hardness, float resistance, boolean tool) {
        this(BaseBlock.properties(sound, hardness, resistance, tool));
    }
}