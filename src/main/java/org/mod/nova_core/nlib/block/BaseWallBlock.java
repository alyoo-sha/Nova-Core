package org.mod.nova_core.nlib.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;

// Стена / Wall
public class BaseWallBlock extends WallBlock {
    public BaseWallBlock(Block block) {
        this(Properties.copy(block));
    }

    public BaseWallBlock(Properties properties) {
        super(properties);
    }

    public BaseWallBlock(SoundType sound, float hardness, float resistance) {
        this(BaseBlock.properties(sound, hardness, resistance, false));
    }

    public BaseWallBlock(SoundType sound, float hardness, float resistance, boolean tool) {
        this(BaseBlock.properties(sound, hardness, resistance, tool));
    }
}