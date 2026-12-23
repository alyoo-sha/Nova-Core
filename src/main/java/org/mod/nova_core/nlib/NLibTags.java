package org.mod.nova_core.nlib;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.mod.nova_core.Nova_core;

// Теги NLib / NLib tags
public final class NLibTags {
    public static final TagKey<Block> MINEABLE_WITH_SICKLE = block("mineable/sickle");
    public static final TagKey<Block> MINEABLE_WITH_PAXEL = block("mineable/paxel");

    private NLibTags() {}

    private static TagKey<Block> block(String path) {
        return TagKey.create(Registries.BLOCK, Nova_core.makeId(path));
    }
}