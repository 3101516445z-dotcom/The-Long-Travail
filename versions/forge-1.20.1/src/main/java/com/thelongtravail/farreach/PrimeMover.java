package com.thelongtravail.farreach;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.api.TravailStateApi.AspectState;
import com.thelongtravail.boundless.timestop.TimeStopManager;
import com.thelongtravail.combat.DerivedDamage;
import com.thelongtravail.combat.DamageActors;
import com.thelongtravail.config.FarReachItemsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class PrimeMover {
    private static final String POWER = "TravailPrimeMoverPower";
    public static final TagKey<EntityType<?>> EXCLUDE = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(TheLongTravail.MODID, "prime_mover_exclude"));
    private static final int STEPS = 8;
    private static final double EPSILON = 1.0e-5;
    private static final Map<LivingEntity, PrimeMover> ACTIVE = new IdentityHashMap<>();

    private final LivingEntity shooter;
    private final ServerLevel level;
    private final AspectState phase;
    private final Vec3 direction;
    private final int arrowId;
    private final double power;
    private double damage, strength, distance, moved;
    private Vec3 delta;
    private int steps;

    static void mark(AbstractArrow arrow, float power) {
        arrow.getPersistentData().putFloat(POWER, power);
    }

    private static boolean marked(AbstractArrow arrow) {
        return arrow.getPersistentData().getFloat(POWER) > 0;
    }

    private static double value(String key) {
        return FarReachItemsConfig.get("prime_mover." + key);
    }

    private PrimeMover(AbstractArrow arrow, LivingEntity shooter, ServerLevel level) {
        this.shooter = shooter;
        this.level = level;
        phase = DamageActors.phase(shooter, TravailAspect.FAR_REACH);
        arrowId = arrow.getId();
        power = Mth.clamp(arrow.getPersistentData().getFloat(POWER), 0, 1);
        strength = arrow.getKnockback();
        Vec3 unit = arrow.getDeltaMovement().normalize();
        // 平射时忽略轻微下坠。陡射保留原水平朝向，限制垂直位移。
        direction = Math.abs(unit.y) < Math.sin(Math.PI / 12)
                ? new Vec3(unit.x, 0, unit.z).normalize()
                : new Vec3(unit.x, Mth.clamp(unit.y, -.7, .7), unit.z);
    }

    // 确认伤害时接管受击击退，待护盾和生命损失全部记账后启动。
    public static PrimeMover prepare(AbstractArrow arrow, LivingEntity target, DamageSource source) {
        if (!marked(arrow) || !(target.level() instanceof ServerLevel level)
                || target.getType().is(EXCLUDE) || value("maxDistance") <= 0) return null;
        LivingEntity actor = DamageActors.attacker(source);
        if (actor == null || actor != arrow.getOwner() || !DamageActors.arrowTarget(actor, target)) return null;
        return new PrimeMover(arrow, actor, level);
    }

    public void start(LivingEntity target, double damage) {
        this.damage = damage;
        ACTIVE.put(target, this);
    }

    public static boolean takesKnockback(AbstractArrow arrow, LivingEntity target) {
        var push = ACTIVE.get(target);
        return push != null && push.arrowId == arrow.getId();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (ACTIVE.isEmpty()) return;
        // 移动及伤害回调可能再次命中同一目标。
        for (var target : List.copyOf(ACTIVE.keySet())) {
            var push = ACTIVE.get(target);
            if (push != null && push.step(target)) ACTIVE.remove(target, push);
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        ACTIVE.clear();
    }

    private boolean step(LivingEntity target) {
        if (!target.isAlive() || !shooter.isAlive() || target.isRemoved() || shooter.isRemoved()
                || target.level() != level || shooter.level() != level || TimeStopManager.frozen(target))
            return true;
        // 在首次移动前按最终击退强度确定总距离。
        if (steps == 0) {
            distance = power * Math.min(value("maxDistance"),
                    value("baseDistance") + Math.max(0, strength) * value("distancePerKnockback"));
            if (distance <= 0 || direction.lengthSqr() == 0) return true;
            delta = direction.scale(distance / STEPS);
        }
        Vec3 before = target.position();
        if (!level.hasChunkAt(target.blockPosition()) || !level.hasChunkAt(BlockPos.containing(before.add(delta))))
            return true;
        target.move(MoverType.SELF, delta);
        if (!target.isAlive() || target.level() != level) return true;
        Vec3 actual = target.position().subtract(before);
        if (target instanceof ServerPlayer player && actual.lengthSqr() > EPSILON * EPSILON)
            player.connection.teleport(
                    player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        moved += Mth.clamp(actual.dot(direction.normalize()), 0, delta.length());
        boolean blocked = blocked(target, actual);
        if (!blocked && ++steps < STEPS) return false;
        if (phase == AspectState.MALICE) {
            strike(target, damage * (Math.pow(2, moved / value("doublingDistance")) - 1));
        } else if (phase == AspectState.WITNESS && blocked && distance - moved > EPSILON) {
            Vec3 center = target.getBoundingBox().getCenter();
            level.sendParticles(ParticleTypes.CRIT, center.x, center.y, center.z, 8, .25, .25, .25, .1);
            level.sendParticles(ParticleTypes.POOF, center.x, center.y, center.z, 4, .2, .2, .2, .03);
            level.playSound(
                    null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, .7F, .8F);
            strike(target, target.getMaxHealth() * (distance - moved) * value("impactFraction"));
        }
        return true;
    }

    // 实体、定身或时间停止也会截断移动。只有受阻方向确有方块碰撞形状才算撞击。
    private boolean blocked(LivingEntity target, Vec3 actual) {
        Vec3 rest = delta.subtract(actual);
        if (rest.lengthSqr() < EPSILON * EPSILON) return false;
        Vec3 probe = new Vec3(contact(delta.x, rest.x), contact(delta.y, rest.y), contact(delta.z, rest.z));
        return probe.lengthSqr() > 0 && level.getBlockCollisions(target,
                target.getBoundingBox().deflate(EPSILON).expandTowards(probe)).iterator().hasNext();
    }

    private static double contact(double requested, double rest) {
        return requested * rest > 0 && Math.abs(rest) > EPSILON ? Math.copySign(.001, requested) : 0;
    }

    private void strike(LivingEntity target, double amount) {
        if (!(amount > 0) || !Double.isFinite(amount) || !DamageActors.arrowTarget(shooter, target)) return;
        DerivedDamage.hurtPreservingCooldown(target, target,
                DerivedDamage.direct(DerivedDamage.Origin.PRIME_MOVER, shooter),
                (float) Math.min(Float.MAX_VALUE, amount), false);
    }
}
