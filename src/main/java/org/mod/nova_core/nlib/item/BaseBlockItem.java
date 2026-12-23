package org.mod.nova_core.nlib.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

import java.util.function.Function;

// Базовый предмет-блок / Base block item
public class BaseBlockItem extends BlockItem {
    public BaseBlockItem(Block block) {
        super(block, new Properties());
    }

    public BaseBlockItem(Block block, Function<Properties, Properties> properties) {
        super(block, properties.apply(new Properties()));
    }
}