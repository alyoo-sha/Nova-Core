package org.mod.nova_core.nlib.helper;

import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

// Рассылка обновлений BlockEntity ближайшим игрокам / Sending BlockEntity updates to nearby players
public final class NLibTileEntityHelper {
    // Радиус рассылки по горизонтали / Horizontal dispatch radius
    private static final double RANGE = 64.0D;

    private NLibTileEntityHelper() {}

    public static void dispatchToNearbyPlayers(BlockEntity tile) {
        Level level = tile.getLevel();
        if (level == null) return;

        Packet<?> packet = tile.getUpdatePacket();
        if (packet == null) return;

        double x = tile.getBlockPos().getX() + 0.5D;
        double z = tile.getBlockPos().getZ() + 0.5D;

        for (Object entry : level.players()) {
            if (entry instanceof ServerPlayer player && Math.hypot(player.getX() - x, player.getZ() - z) < RANGE) {
                player.connection.send(packet);
            }
        }
    }
}