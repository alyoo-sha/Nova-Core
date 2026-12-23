package org.mod.nova_core.nlib.iface;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

// Окраска блоков и предметов. Регистрируйте цветовые обработчики у себя на клиенте
// Block and item tinting. Register the color handlers yourself on the client
public interface IColored {
    default int getColor(int index) {
        return -1;
    }

    default int getColor(int index, ItemStack stack) {
        return getColor(index);
    }

    class BlockColors implements BlockColor {
        @Override
        public int getColor(BlockState state, BlockAndTintGetter level, BlockPos pos, int index) {
            return ((IColored) state.getBlock()).getColor(index);
        }
    }

    class ItemColors implements ItemColor {
        @Override
        public int getColor(ItemStack stack, int index) {
            return ((IColored) stack.getItem()).getColor(index, stack);
        }
    }

    // Для предметов-блоков: цвет берётся у самого блока / For block items: the color comes from the block itself
    class ItemBlockColors implements ItemColor {
        @Override
        public int getColor(ItemStack stack, int index) {
            return ((IColored) Block.byItem(stack.getItem())).getColor(index, stack);
        }
    }
}