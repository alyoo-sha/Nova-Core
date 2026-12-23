package org.mod.nova_core.nlib.item.tool;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

import java.util.function.Function;

// Меч / Sword
public class BaseSwordItem extends SwordItem {
    public BaseSwordItem(Tier tier) {
        this(tier, 3, -2.4F, p -> p);
    }

    public BaseSwordItem(Tier tier, Function<Properties, Properties> properties) {
        this(tier, 3, -2.4F, properties);
    }

    public BaseSwordItem(Tier tier, int attackDamage, float attackSpeed, Function<Properties, Properties> properties) {
        super(tier, attackDamage, attackSpeed, properties.apply(new Properties()));
    }
}