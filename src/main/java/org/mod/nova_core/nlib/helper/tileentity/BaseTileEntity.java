package org.mod.nova_core.nlib.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.mod.nova_core.nlib.helper.NLibTileEntityHelper;

// Базовый BlockEntity с синхронизацией с клиентом (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Base BlockEntity with client synchronization (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseTileEntity extends BlockEntity {
    private boolean changed = false;

    public BaseTileEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this, BlockEntity::saveWithFullMetadata);
    }

    @NotNull
    @Override
    public CompoundTag getUpdateTag() {
        return saveWithFullMetadata();
    }

    @Override
    public void setChanged() {
        super.setChanged();
        changed = true;
    }

    // Быстрая пометка без пересчёта компараторов / Quick mark without updating comparators
    public void setChangedFast() {
        if (level != null) {
            level.blockEntityChanged(getBlockPos());
            changed = true;
        }
    }

    // Пометить изменённым и сразу отправить клиентам / Mark changed and send to clients right away
    public void setChangedAndDispatch() {
        setChanged();
        NLibTileEntityHelper.dispatchToNearbyPlayers(this);
        changed = false;
    }

    // Отправить клиентам, только если были изменения / Send to clients only if something changed
    public void dispatchIfChanged() {
        if (changed) {
            NLibTileEntityHelper.dispatchToNearbyPlayers(this);
            changed = false;
        }
    }
}