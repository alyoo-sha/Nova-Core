package org.mod.nova_core.nlib.util;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;

// Набор смещений для мультиблока относительно главного блока
// A set of multiblock offsets relative to the main block
public class MultiblockPositions {
    private final List<BlockPos> offsets;

    private MultiblockPositions(List<BlockPos> offsets) {
        this.offsets = List.copyOf(offsets);
    }

    // Абсолютные позиции для главного блока pos / Absolute positions for the main block pos
    public List<BlockPos> get(BlockPos pos) {
        return offsets.stream().map(pos::offset).toList();
    }

    public static MultiblockPositions of(List<BlockPos> offsets) {
        return new MultiblockPositions(offsets);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final List<BlockPos> offsets = new ArrayList<>();

        public Builder pos(int x, int y, int z) {
            offsets.add(new BlockPos(x, y, z));
            return this;
        }

        public MultiblockPositions build() {
            return new MultiblockPositions(offsets);
        }
    }
}