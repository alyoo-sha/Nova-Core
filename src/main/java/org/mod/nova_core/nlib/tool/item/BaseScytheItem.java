package org.mod.nova_core.nlib.tool.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;

import java.util.List;
import java.util.function.Function;

// Коса: собирает спелые культуры по площади и бьёт по области
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Scythe: harvests ripe crops in an area and attacks in an area
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseScytheItem extends SwordItem {
    private static final int ATTACK_DAMAGE = 4;
    private static final float ATTACK_SPEED = -2.8F;
    private static final int NETHER_WART_MAX_AGE = 3;

    private final int range;

    public BaseScytheItem(Tier tier, int range) {
        this(tier, range, p -> p);
    }

    public BaseScytheItem(Tier tier, int range, Function<Properties, Properties> properties) {
        super(tier, ATTACK_DAMAGE, ATTACK_SPEED, properties.apply(new Properties()));
        this.range = range;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.FAIL;

        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        ItemStack stack = context.getItemInHand();
        if (!player.mayUseItemAt(pos.relative(face), face, stack)) return InteractionResult.FAIL;

        Level level = context.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        InteractionHand hand = context.getHand();
        boolean harvested = false;

        // Квадрат range*2+1 в плоскости блока / A (range*2+1) square in the block's plane
        for (BlockPos aoePos : BlockPos.betweenClosed(pos.offset(-range, 0, -range), pos.offset(range, 0, range))) {
            if (stack.isEmpty()) break;
            harvested |= tryHarvest(player, level, aoePos.immutable(), stack, hand);
        }

        if (harvested) {
            level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (player.getAttackStrengthScale(0.5F) >= 0.95F) {
            Level level = player.level();
            double reach = range >= 2 ? 1.0D + (range - 1) * 0.25D : 1.0D;
            AABB area = entity.getBoundingBox().inflate(reach, 0.25D, reach);
            float damage = getAreaDamage() * 0.67F;
            DamageSource source = player.damageSources().playerAttack(player);

            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area)) {
                // Союзников не бьём / Do not hit allies
                if (target == player || target == entity || player.isAlliedTo(target)) continue;
                target.knockback(0.4F, Mth.sin(player.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
                target.hurt(source, damage);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, player.getSoundSource(), 1.0F, 1.0F);
            player.sweepAttack();
        }
        return super.onLeftClickEntity(stack, player, entity);
    }

    private float getAreaDamage() {
        return ATTACK_DAMAGE + getTier().getAttackDamageBonus();
    }

    private static boolean tryHarvest(Player player, Level level, BlockPos pos, ItemStack stack, InteractionHand hand) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        if (block instanceof CropBlock crop) {
            // Семя берём из pick-block культуры / The seed comes from the crop's pick-block
            Item seed = crop.getCloneItemStack(level, pos, state).getItem();
            if (crop.isMaxAge(state) && seed != Items.AIR) {
                return harvest(player, level, pos, state, crop.getStateForAge(0), seed, stack, hand);
            }
        } else if (block instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) == NETHER_WART_MAX_AGE) {
            return harvest(player, level, pos, state, state.setValue(NetherWartBlock.AGE, 0), Items.NETHER_WART, stack, hand);
        }
        return false;
    }

    private static boolean harvest(Player player, Level level, BlockPos pos, BlockState state, BlockState newState,
                                   Item seed, ItemStack stack, InteractionHand hand) {
        if (MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player))) return false;

        popDrops(state, (ServerLevel) level, pos, seed);
        stack.hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(hand));
        level.setBlockAndUpdate(pos, newState);
        return true;
    }

    // Одно семя остаётся в земле (пересадка) / One seed stays in the ground (replanting)
    private static void popDrops(BlockState state, ServerLevel level, BlockPos pos, Item seed) {
        List<ItemStack> drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos));

        for (ItemStack drop : drops) {
            if (!drop.isEmpty() && drop.getItem() == seed) {
                drop.shrink(1);
                break;
            }
        }

        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) Block.popResource(level, pos, drop);
        }
    }
}