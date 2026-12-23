package org.mod.nova_core.nlib.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.DigDurabilityEnchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

// Многоразовый предмет в крафте: остаётся в сетке, тратя прочность
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Reusable crafting item: stays in the grid, losing durability
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseReusableItem extends BaseItem {
    private static final RandomSource RANDOM = RandomSource.createThreadSafe();
    private static final String KEY = "tooltip.nova_core.nlib.";

    // false: бесконечные использования / false: unlimited uses
    private final boolean damage;
    private final boolean tooltip;

    public BaseReusableItem(int uses) {
        this(uses, p -> p);
    }

    public BaseReusableItem(Function<Properties, Properties> properties) {
        this(true, properties);
    }

    public BaseReusableItem(boolean tooltip, Function<Properties, Properties> properties) {
        this(0, tooltip, properties);
    }

    public BaseReusableItem(int uses, Function<Properties, Properties> properties) {
        this(uses, true, properties);
    }

    public BaseReusableItem(int uses, boolean tooltip, Function<Properties, Properties> properties) {
        // uses - 1: последний крафт ломает предмет / uses - 1: the last craft breaks the item
        super(properties.compose(p -> p.defaultDurability(Math.max(uses - 1, 0)).setNoRepair()));
        this.damage = uses > 0;
        this.tooltip = tooltip;
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);

        if (!damage) return copy;

        // Прочность Unbreaking, как у ванильных инструментов / Unbreaking, same as vanilla tools
        int unbreaking = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.UNBREAKING, stack);
        if (unbreaking > 0 && DigDurabilityEnchantment.shouldIgnoreDurabilityDrop(stack, unbreaking, RANDOM)) {
            return copy;
        }

        copy.setDamageValue(stack.getDamageValue() + 1);
        return copy.getDamageValue() > stack.getMaxDamage() ? ItemStack.EMPTY : copy;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (!this.tooltip) return;

        if (damage) {
            int left = stack.getMaxDamage() - stack.getDamageValue() + 1;
            Component line = left == 1
                    ? Component.translatable(KEY + "one_use_left")
                    : Component.translatable(KEY + "uses_left", left);
            tooltip.add(line.copy().withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable(KEY + "unlimited_uses").withStyle(ChatFormatting.GRAY));
        }
    }
}