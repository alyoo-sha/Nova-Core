package org.mod.nova_core.nlib.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Function;

// Прозрачный блок: без спавна, проводимости, удушья и перекрытия обзора
// Transparent block: no spawning, redstone conduction, suffocation or view blocking
public class BaseGlassBlock extends GlassBlock {
    public BaseGlassBlock(Function<Properties, Properties> properties) {
        super(glass(properties.apply(Properties.of())));
    }

    public BaseGlassBlock(SoundType sound, float hardness, float resistance) {
        this(sound, hardness, resistance, false);
    }

    public BaseGlassBlock(SoundType sound, float hardness, float resistance, boolean tool) {
        super(glass(BaseBlock.properties(sound, hardness, resistance, tool)));
    }

    private static Properties glass(Properties properties) {
        return properties
                .noOcclusion()
                .isValidSpawn(BaseGlassBlock::never)
                .isRedstoneConductor(BaseGlassBlock::never)
                .isSuffocating(BaseGlassBlock::never)
                .isViewBlocking(BaseGlassBlock::never);
    }

    private static boolean never(BlockState state, BlockGetter level, BlockPos pos, EntityType<?> entity) {
        return false;
    }

    private static boolean never(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }
}