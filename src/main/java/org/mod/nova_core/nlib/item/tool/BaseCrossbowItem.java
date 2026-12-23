package org.mod.nova_core.nlib.item.tool;

import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.mod.nova_core.nlib.iface.ICustomBow;

import java.util.List;
import java.util.function.Function;

// Арбалет с множителем натяжения и бонусом урона; методы стрельбы скопированы из CrossbowItem,
// чтобы использовать свой getArrow. Требует access transformer (см. accesstransformer.cfg)
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Crossbow with a draw speed multiplier and bonus damage; shooting methods are copied from CrossbowItem
// to use our own getArrow. Requires the access transformer (see accesstransformer.cfg)
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class BaseCrossbowItem extends CrossbowItem implements ICustomBow {
    public BaseCrossbowItem(Function<Properties, Properties> properties) {
        super(properties.apply(new Properties()));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        // Изменение: множитель скорости натяжения / Change: draw speed multiplier
        int charge = (int) ((getUseDuration(stack) - timeLeft) * getDrawSpeedMulti(stack));
        float power = getPowerForTime(charge, stack);

        if (power >= 1.0F && !isCharged(stack) && tryLoadProjectiles(entity, stack)) {
            setCharged(stack, true);
            SoundSource source = entity instanceof Player ? SoundSource.PLAYERS : SoundSource.HOSTILE;
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CROSSBOW_LOADING_END, source,
                    1.0F, 1.0F / (level.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F);
        }
    }

    // Скопировано из CrossbowItem#use, чтобы работал наш performShooting
    // Copied from CrossbowItem#use so that our performShooting is used
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (isCharged(stack)) {
            performShooting(level, player, hand, stack, getShootingPower(stack), 1.0F);
            setCharged(stack, false);
            return InteractionResultHolder.consume(stack);
        }

        if (!player.getProjectile(stack).isEmpty()) {
            startSoundPlayed = false;
            midLoadSoundPlayed = false;
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        return InteractionResultHolder.fail(stack);
    }

    @Override
    public boolean hasFOVChange() {
        return false;
    }

    // Скрывает одноимённый ванильный статический метод / Hides the vanilla static method of the same name
    public static void performShooting(Level level, LivingEntity shooter, InteractionHand hand, ItemStack crossbow,
                                       float velocity, float inaccuracy) {
        if (shooter instanceof Player player && ForgeEventFactory.onArrowLoose(crossbow, shooter.level(), player, 1, true) < 0) {
            return;
        }

        List<ItemStack> projectiles = getChargedProjectiles(crossbow);
        float[] pitches = getShotPitches(shooter.getRandom());
        boolean creative = shooter instanceof Player shooterPlayer && shooterPlayer.getAbilities().instabuild;

        for (int i = 0; i < projectiles.size(); i++) {
            ItemStack projectile = projectiles.get(i);
            if (projectile.isEmpty()) continue;

            // Угол разброса: центр, влево, вправо / Spread angle: center, left, right
            float angle = i == 1 ? -10.0F : i == 2 ? 10.0F : 0.0F;
            if (i <= 2) {
                shootProjectile(level, shooter, hand, crossbow, projectile, pitches[i], creative, velocity, inaccuracy, angle);
            }
        }

        onCrossbowShot(level, shooter, crossbow);
    }

    private static void shootProjectile(Level level, LivingEntity shooter, InteractionHand hand, ItemStack crossbow,
                                        ItemStack ammo, float soundPitch, boolean creative, float velocity,
                                        float inaccuracy, float angle) {
        if (level.isClientSide()) return;

        boolean firework = ammo.is(Items.FIREWORK_ROCKET);
        Projectile projectile;

        if (firework) {
            projectile = new FireworkRocketEntity(level, ammo, shooter, shooter.getX(),
                    shooter.getEyeY() - 0.15000000596046448D, shooter.getZ(), true);
        } else {
            AbstractArrow arrow = getArrow(level, shooter, crossbow, ammo);
            if (creative || angle != 0.0F) arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            projectile = arrow;
        }

        if (shooter instanceof CrossbowAttackMob mob) {
            mob.shootCrossbowProjectile(mob.getTarget(), crossbow, projectile, angle);
        } else {
            Vec3 up = shooter.getUpVector(1.0F);
            Quaternionf rotation = new Quaternionf().setAngleAxis(angle * Mth.DEG_TO_RAD, up.x, up.y, up.z);
            Vec3 view = shooter.getViewVector(1.0F);
            Vector3f direction = view.toVector3f().rotate(rotation);
            projectile.shoot(direction.x(), direction.y(), direction.z(), velocity, inaccuracy);
        }

        crossbow.hurtAndBreak(firework ? 3 : 1, shooter, e -> e.broadcastBreakEvent(hand));
        level.addFreshEntity(projectile);
        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), SoundEvents.CROSSBOW_SHOOT,
                SoundSource.PLAYERS, 1.0F, soundPitch);
    }

    // Скопировано из CrossbowItem#getArrow / Copied from CrossbowItem#getArrow
    private static AbstractArrow getArrow(Level level, LivingEntity shooter, ItemStack crossbow, ItemStack ammo) {
        ArrowItem arrowItem = ammo.getItem() instanceof ArrowItem item ? item : (ArrowItem) Items.ARROW;
        AbstractArrow arrow = arrowItem.createArrow(level, ammo, shooter);

        if (shooter instanceof Player) arrow.setCritArrow(true);

        // Изменение: бонус к урону / Change: bonus damage
        arrow.setBaseDamage(arrow.getBaseDamage() + ((ICustomBow) crossbow.getItem()).getBonusDamage(crossbow));
        arrow.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        arrow.setShotFromCrossbow(true);

        int piercing = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PIERCING, crossbow);
        if (piercing > 0) arrow.setPierceLevel((byte) piercing);

        return arrow;
    }

    // Свойства модели: pull, pulling, charged, firework / Model properties: pull, pulling, charged, firework
    @OnlyIn(Dist.CLIENT)
    public static ItemPropertyFunction getPullPropertyGetter() {
        return (stack, level, entity, seed) -> {
            if (entity == null || isCharged(stack)) return 0.0F;
            return (stack.getUseDuration() - entity.getUseItemRemainingTicks())
                    * ((ICustomBow) stack.getItem()).getDrawSpeedMulti(stack) / getChargeDuration(stack);
        };
    }

    @OnlyIn(Dist.CLIENT)
    public static ItemPropertyFunction getPullingPropertyGetter() {
        return (stack, level, entity, seed) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !isCharged(stack) ? 1.0F : 0.0F;
    }

    @OnlyIn(Dist.CLIENT)
    public static ItemPropertyFunction getChargedPropertyGetter() {
        return (stack, level, entity, seed) -> entity != null && isCharged(stack) ? 1.0F : 0.0F;
    }

    @OnlyIn(Dist.CLIENT)
    public static ItemPropertyFunction getFireworkPropertyGetter() {
        return (stack, level, entity, seed) ->
                entity != null && isCharged(stack) && containsChargedProjectile(stack, Items.FIREWORK_ROCKET) ? 1.0F : 0.0F;
    }
}