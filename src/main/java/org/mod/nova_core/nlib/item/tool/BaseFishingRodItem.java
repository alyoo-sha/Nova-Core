package org.mod.nova_core.nlib.item.tool;

import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.function.Function;

// Удочка / Fishing rod
public class BaseFishingRodItem extends FishingRodItem {
    public BaseFishingRodItem(Function<Properties, Properties> properties) {
        super(properties.apply(new Properties()));
    }

    // Свойство модели "cast" (как у ванильной удочки) / The "cast" model property (like the vanilla rod)
    @OnlyIn(Dist.CLIENT)
    public static ItemPropertyFunction getCastPropertyGetter() {
        return (stack, level, entity, seed) -> {
            if (entity == null) return 0.0F;

            boolean mainHand = entity.getMainHandItem() == stack;
            boolean offHand = entity.getOffhandItem() == stack;
            if (entity.getMainHandItem().getItem() instanceof FishingRodItem) {
                offHand = false;
            }

            return (mainHand || offHand) && entity instanceof Player player && player.fishing != null ? 1.0F : 0.0F;
        };
    }
}