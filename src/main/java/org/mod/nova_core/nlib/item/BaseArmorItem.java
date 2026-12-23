package org.mod.nova_core.nlib.item;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;

import java.util.function.Function;

// Базовая броня / Base armor
public class BaseArmorItem extends ArmorItem {
    public BaseArmorItem(ArmorMaterial material, ArmorItem.Type type) {
        super(material, type, new Properties());
    }

    public BaseArmorItem(ArmorMaterial material, ArmorItem.Type type, Function<Properties, Properties> properties) {
        super(material, type, properties.apply(new Properties()));
    }
}