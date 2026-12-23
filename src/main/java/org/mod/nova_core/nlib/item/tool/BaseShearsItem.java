package org.mod.nova_core.nlib.item.tool;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.IForgeShearable;

import java.util.List;
import java.util.function.Function;

// Ножницы, стригущие блоки IForgeShearable при начале добычи
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Shears that shear IForgeShearable blocks when mining starts
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseShearsItem extends ShearsItem {
    private static final float SPREAD = 0.7F;

    public BaseShearsItem(Function<Properties, Properties> properties) {
        super(properties.apply(new Properties()));
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        Level level = player.level();
        if (level.isClientSide()) return false;

        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof IForgeShearable shearable) || !shearable.isShearable(stack, level, pos)) {
            return false;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        // Лут считаем как для ванильных ножниц / Loot is evaluated as for vanilla shears
        LootParams.Builder params = new LootParams.Builder((ServerLevel) level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.SHEARS))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity);

        List<ItemStack> drops = state.getDrops(params);
        RandomSource random = level.getRandom();
        for (ItemStack drop : drops) {
            ItemEntity entity = new ItemEntity(level,
                    pos.getX() + offset(random), pos.getY() + offset(random), pos.getZ() + offset(random), drop);
            entity.setPickUpDelay(10);
            level.addFreshEntity(entity);
        }

        stack.hurtAndBreak(1, player, e -> e.broadcastBreakEvent(player.getUsedItemHand()));
        player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()), 1);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        return true;
    }

    private static double offset(RandomSource random) {
        return random.nextFloat() * SPREAD + (1.0D - SPREAD) * 0.5D;
    }
}