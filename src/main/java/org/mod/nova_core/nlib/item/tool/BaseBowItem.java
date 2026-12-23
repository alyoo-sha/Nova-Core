package org.mod.nova_core.nlib.item.tool;

import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;
import org.mod.nova_core.nlib.iface.ICustomBow;

import java.util.function.Function;

// Лук с множителем натяжения и бонусом урона; releaseUsing скопирован из BowItem
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Bow with a draw speed multiplier and bonus damage; releaseUsing is copied from BowItem
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseBowItem extends BowItem implements ICustomBow {
    public BaseBowItem(Function<Properties, Properties> properties) {
        super(properties.apply(new Properties()));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return;

        boolean infinite = player.getAbilities().instabuild
                || EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack) > 0;
        ItemStack ammo = player.getProjectile(stack);

        // Изменение: учитываем множитель скорости натяжения / Change: account for the draw speed multiplier
        int charge = (int) ((getUseDuration(stack) - timeLeft) * getDrawSpeedMulti(stack));
        charge = ForgeEventFactory.onArrowLoose(stack, level, player, charge, !ammo.isEmpty() || infinite);
        if (charge < 0) return;
        if (ammo.isEmpty() && !infinite) return;
        if (ammo.isEmpty()) ammo = new ItemStack(Items.ARROW);

        float power = getPowerForTime(charge);
        if (power < 0.1F) return;

        boolean noConsume = player.getAbilities().instabuild
                || (ammo.getItem() instanceof ArrowItem infiniteArrow && infiniteArrow.isInfinite(ammo, stack, player));

        if (!level.isClientSide()) {
            ArrowItem arrowItem = ammo.getItem() instanceof ArrowItem item ? item : (ArrowItem) Items.ARROW;
            AbstractArrow arrow = customArrow(arrowItem.createArrow(level, ammo, player));
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 3.0F, 1.0F);
            if (power == 1.0F) arrow.setCritArrow(true);

            // Изменение: бонус к урону / Change: bonus damage
            arrow.setBaseDamage(arrow.getBaseDamage() + getBonusDamage(stack));

            int powerLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, stack);
            if (powerLevel > 0) arrow.setBaseDamage(arrow.getBaseDamage() + powerLevel * 0.5D + 0.5D);

            int punchLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, stack);
            if (punchLevel > 0) arrow.setKnockback(punchLevel);

            if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack) > 0) {
                arrow.setSecondsOnFire(100);
            }

            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));

            if (noConsume || player.getAbilities().instabuild
                    && (ammo.is(Items.SPECTRAL_ARROW) || ammo.is(Items.TIPPED_ARROW))) {
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }

            level.addFreshEntity(arrow);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS,
                1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);

        if (!noConsume && !player.getAbilities().instabuild) {
            ammo.shrink(1);
            if (ammo.isEmpty()) player.getInventory().removeItem(ammo);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override
    public boolean hasFOVChange() {
        return true;
    }

    // Свойство модели "pull" / The "pull" model property
    @OnlyIn(Dist.CLIENT)
    public static ItemPropertyFunction getPullPropertyGetter() {
        return (stack, level, entity, seed) -> {
            if (entity == null || entity.getUseItem() != stack) return 0.0F;
            return (stack.getUseDuration() - entity.getUseItemRemainingTicks())
                    * ((ICustomBow) stack.getItem()).getDrawSpeedMulti(stack) / 20.0F;
        };
    }

    // Свойство модели "pulling" / The "pulling" model property
    @OnlyIn(Dist.CLIENT)
    public static ItemPropertyFunction getPullingPropertyGetter() {
        return (stack, level, entity, seed) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F;
    }
}