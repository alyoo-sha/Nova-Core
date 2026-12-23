package org.mod.nova_core.nlib.item.tool;

import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Tier;

import java.util.function.Function;

// Мотыга / Hoe
public class BaseHoeItem extends HoeItem {
    public BaseHoeItem(Tier tier) {
        this(tier, -1, -2.0F, p -> p);
    }

    public BaseHoeItem(Tier tier, Function<Properties, Properties> properties) {
        this(tier, -1, -2.0F, properties);
    }

    public BaseHoeItem(Tier tier, int attackDamage, float attackSpeed, Function<Properties, Properties> properties) {
        super(tier, attackDamage, attackSpeed, properties.apply(new Properties()));
    }
}