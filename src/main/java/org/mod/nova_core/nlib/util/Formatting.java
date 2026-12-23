package org.mod.nova_core.nlib.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import java.text.NumberFormat;

// Форматирование чисел для тултипов и GUI с учётом локали
// Locale-aware number formatting for tooltips and GUI
public final class Formatting {
    private Formatting() {}

    public static MutableComponent number(Number value) {
        return Component.literal(NumberFormat.getInstance().format(value));
    }

    public static MutableComponent percent(Number value) {
        return number(value).append("%");
    }

    public static MutableComponent energy(Number value) {
        return number(value).append(" FE");
    }

    public static MutableComponent perTick(Number value) {
        return number(value).append(" /t");
    }

    public static MutableComponent energyPerTick(Number value) {
        return number(value).append(" FE/t");
    }

    public static MutableComponent itemWithCount(ItemStack stack) {
        return itemWithCount(stack, stack.getCount());
    }

    public static MutableComponent itemWithCount(ItemStack stack, int count) {
        return Component.literal(count + "x ").append(stack.getHoverName());
    }
}