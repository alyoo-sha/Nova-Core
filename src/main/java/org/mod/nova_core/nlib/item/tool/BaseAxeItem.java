package org.mod.nova_core.nlib.item.tool;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Tier;

import java.util.function.Function;

// Топор со ванильными характеристиками по умолчанию / Axe with vanilla default stats
public class BaseAxeItem extends AxeItem {
    public BaseAxeItem(Tier tier) {
        this(tier, 6.0F, -3.0F, p -> p);
    }

    public BaseAxeItem(Tier tier, Function<Properties, Properties> properties) {
        this(tier, 6.0F, -3.0F, properties);
    }

    public BaseAxeItem(Tier tier, float attackDamage, float attackSpeed, Function<Properties, Properties> properties) {
        super(tier, attackDamage, attackSpeed, properties.apply(new Properties()));
    }
}