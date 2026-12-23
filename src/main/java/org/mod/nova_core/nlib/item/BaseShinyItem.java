package org.mod.nova_core.nlib.item;

import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

// Предмет с эффектом зачарования / Item with the enchantment glint
public class BaseShinyItem extends BaseItem {
    public BaseShinyItem() {
        super();
    }

    public BaseShinyItem(Function<Properties, Properties> properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}