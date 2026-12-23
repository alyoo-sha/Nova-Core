package org.mod.nova_core.nlib.item.tool;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.mod.nova_core.nlib.NLibTags;
import org.mod.nova_core.nlib.helper.NLibBlockHelper;

import java.util.function.Function;

// Серп: при добыче ломает подходящие блоки кубом вокруг
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Sickle: breaks suitable blocks in a cube around the mined one
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseSickleItem extends DiggerItem {
    // Не ломаем блоки заметно твёрже центрального / Do not break blocks much harder than the center one
    private static final float MAX_HARDNESS_EXCESS = 5.0F;
    // Шанс потратить прочность на мгновенно ломаемые блоки / Durability loss chance for instantly broken blocks
    private static final float FREE_BLOCK_DAMAGE_CHANCE = 0.33F;

    private final int range;

    public BaseSickleItem(Tier tier, int range) {
        this(tier, range, p -> p);
    }

    public BaseSickleItem(Tier tier, int range, Function<Properties, Properties> properties) {
        super(4.0F, -3.0F, tier, NLibTags.MINEABLE_WITH_SICKLE, properties.apply(new Properties()));
        this.range = range;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return state.is(NLibTags.MINEABLE_WITH_SICKLE) ? getTier().getSpeed() / 2 : super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        Level level = player.level();
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            harvestArea(stack, level, serverPlayer, pos);
        }
        // false: центральный блок ломает сама игра / false: the game breaks the center block itself
        return false;
    }

    private void harvestArea(ItemStack stack, Level level, ServerPlayer player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (range <= 0 || !isCorrectToolForDrops(stack, state)) return;

        float hardness = state.getDestroySpeed(level, pos);

        for (BlockPos aoePos : BlockPos.betweenClosed(pos.offset(-range, -range, -range), pos.offset(range, range, range))) {
            if (stack.isEmpty()) return;
            if (aoePos.equals(pos)) continue;

            BlockState aoeState = level.getBlockState(aoePos);
            if (!isCorrectToolForDrops(stack, aoeState)) continue;

            float aoeHardness = aoeState.getDestroySpeed(level, aoePos);
            if (aoeHardness > hardness + MAX_HARDNESS_EXCESS) continue;

            boolean harvested = NLibBlockHelper.harvestAOEBlock(stack, level, player, aoePos.immutable());
            if (harvested && !player.getAbilities().instabuild && aoeHardness <= 0.0F
                    && player.getRandom().nextFloat() < FREE_BLOCK_DAMAGE_CHANCE) {
                stack.hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(player.getUsedItemHand()));
            }
        }
    }
}