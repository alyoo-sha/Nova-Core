package org.mod.nova_core.nlib.iface;

import net.minecraft.world.item.ItemStack;

// Параметры кастомного лука или арбалета / Parameters of a custom bow or crossbow
public interface ICustomBow {
    // Множитель скорости натяжения / Draw speed multiplier
    default float getDrawSpeedMulti(ItemStack stack) {
        return 1.0F;
    }

    // Бонус к урону стрелы / Bonus arrow damage
    default float getBonusDamage(ItemStack stack) {
        return 0.0F;
    }

    // Сужать ли поле зрения при натяжении / Whether the FOV narrows while drawing
    boolean hasFOVChange();
}