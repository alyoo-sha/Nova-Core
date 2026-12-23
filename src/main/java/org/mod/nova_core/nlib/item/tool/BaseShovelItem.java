package org.mod.nova_core.nlib.item.tool;

import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;

import java.util.function.Function;

// Лопата / Shovel
public class BaseShovelItem extends ShovelItem {
    public BaseShovelItem(Tier tier) {
        this(tier, 1.5F, -3.0F, p -> p);
    }

    public BaseShovelItem(Tier tier, Function<Properties, Properties> properties) {
        this(tier, 1.5F, -3.0F, properties);
    }

    public BaseShovelItem(Tier tier, float attackDamage, float attackSpeed, Function<Properties, Properties> properties) {
        super(tier, attackDamage, attackSpeed, properties.apply(new Properties()));
    }
}