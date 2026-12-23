package org.mod.nova_core.nlib.item;

import net.minecraft.world.item.Item;

import java.util.function.Function;

// Базовый предмет (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Base item (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseItem extends Item {
    public BaseItem() {
        super(new Properties());
    }

    public BaseItem(Function<Properties, Properties> properties) {
        super(properties.apply(new Properties()));
    }
}