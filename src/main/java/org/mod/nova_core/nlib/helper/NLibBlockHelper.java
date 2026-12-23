package org.mod.nova_core.nlib.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;

// Добыча блоков от лица игрока (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Block harvesting on behalf of a player (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public final class NLibBlockHelper {
    private NLibBlockHelper() {}

    public static boolean harvestBlock(ItemStack stack, Level level, ServerPlayer player, BlockPos pos, boolean playEvent) {
        if (level.isClientSide()) return true;

        GameType type = player.gameMode.getGameModeForPlayer();

        // События Forge и защита территорий / Forge events and claim protection
        int exp = ForgeHooks.onBlockBreakEvent(level, type, player, pos);
        if (exp == -1) return false;
        if (player.blockActionRestricted(level, pos, type)) return false;

        BlockState state = level.getBlockState(pos);
        // Берём BlockEntity до разрушения блока / Grab the BlockEntity before the block is destroyed
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (playEvent) level.levelEvent(2001, pos, Block.getId(state));

        boolean destroyed = destroyBlock(state, level, player, pos);
        if (player.isCreative()) return true;

        if (destroyed && state.canHarvestBlock(level, pos, player)) {
            state.getBlock().playerDestroy(level, player, pos, state, blockEntity, stack);
            stack.mineBlock(level, state, pos, player);
        }

        if (destroyed && exp > 0 && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
            ExperienceOrb.award(player.serverLevel(), Vec3.atCenterOf(pos), exp);
        }

        return true;
    }

    // Добыча в области: дополнительно синхронизирует блок с клиентом / Area harvest: also syncs the block to the client
    public static boolean harvestAOEBlock(ItemStack stack, Level level, ServerPlayer player, BlockPos pos) {
        if (harvestBlock(stack, level, player, pos, false)) {
            player.connection.send(new ClientboundBlockUpdatePacket(level, pos));
            return true;
        }
        return false;
    }

    public static boolean destroyBlock(BlockState state, Level level, Player player, BlockPos pos) {
        boolean canHarvest = !player.isCreative() && state.canHarvestBlock(level, pos, player);
        boolean destroyed = state.onDestroyedByPlayer(level, pos, player, canHarvest, level.getFluidState(pos));
        if (destroyed) state.getBlock().destroy(level, pos, state);
        return destroyed;
    }
}