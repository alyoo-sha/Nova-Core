package org.mod.nova_core.nlib.item.tool;

import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;

import java.util.function.Function;

// Кирка / Pickaxe
public class BasePickaxeItem extends PickaxeItem {
    public BasePickaxeItem(Tier tier) {
        this(tier, 1, -2.8F, p -> p);
    }

    public BasePickaxeItem(Tier tier, Function<Properties, Properties> properties) {
        this(tier, 1, -2.8F, properties);
    }

    public BasePickaxeItem(Tier tier, int attackDamage, float attackSpeed, Function<Properties, Properties> properties) {
        super(tier, attackDamage, attackSpeed, properties.apply(new Properties()));
    }
}