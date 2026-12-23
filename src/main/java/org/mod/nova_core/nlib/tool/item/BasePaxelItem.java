package org.mod.nova_core.nlib.item.tool;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.mod.nova_core.nlib.NLibTags;

import java.util.function.Function;

// Паксель: топор + кирка + лопата в одном предмете
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Paxel: axe + pickaxe + shovel in one item
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BasePaxelItem extends DiggerItem {
    // Прочность в 1.5 раза выше, чем у тира / Durability is 1.5x the tier's
    private static final float DURABILITY_MULTIPLIER = 1.5F;

    public BasePaxelItem(Tier tier) {
        this(tier, p -> p);
    }

    public BasePaxelItem(Tier tier, Function<Properties, Properties> properties) {
        super(4.0F, -3.2F, tier, NLibTags.MINEABLE_WITH_PAXEL,
                properties.apply(new Properties().defaultDurability((int) (tier.getUses() * DURABILITY_MULTIPLIER))));
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction action) {
        return ToolActions.DEFAULT_AXE_ACTIONS.contains(action)
                || ToolActions.DEFAULT_PICKAXE_ACTIONS.contains(action)
                || ToolActions.DEFAULT_SHOVEL_ACTIONS.contains(action);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // Сначала топор, потом лопата / Axe first, then shovel
        InteractionResult result = tryAxe(context);
        return result == InteractionResult.PASS ? tryShovel(context) : result;
    }

    private static InteractionResult tryAxe(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        BlockState state = level.getBlockState(pos);

        BlockState newState = state.getToolModifiedState(context, ToolActions.AXE_STRIP, false);
        if (newState != null) {
            level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
        } else if ((newState = state.getToolModifiedState(context, ToolActions.AXE_SCRAPE, false)) != null) {
            level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.levelEvent(player, 3005, pos, 0);
        } else if ((newState = state.getToolModifiedState(context, ToolActions.AXE_WAX_OFF, false)) != null) {
            level.playSound(player, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.levelEvent(player, 3004, pos, 0);
        }

        if (newState == null) return InteractionResult.PASS;

        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, context.getItemInHand());
        }
        level.setBlock(pos, newState, 11);
        damage(context, player);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static InteractionResult tryShovel(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        BlockState state = level.getBlockState(pos);

        BlockState flattened = state.getToolModifiedState(context, ToolActions.SHOVEL_FLATTEN, false);
        BlockState newState = null;

        if (flattened != null && level.isEmptyBlock(pos.above())) {
            level.playSound(player, pos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F);
            newState = flattened;
        } else if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
            // Тушим костёр / Put out the campfire
            if (!level.isClientSide()) level.levelEvent(null, 1009, pos, 0);
            CampfireBlock.dowse(player, level, pos, state);
            newState = state.setValue(CampfireBlock.LIT, Boolean.FALSE);
        }

        if (newState == null) return InteractionResult.PASS;

        if (!level.isClientSide()) {
            level.setBlock(pos, newState, 11);
            damage(context, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static void damage(UseOnContext context, Player player) {
        if (player == null) return;
        InteractionHand hand = context.getHand();
        context.getItemInHand().hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(hand));
    }
}