package com.thelongtravail.item;

import com.thelongtravail.config.Ability;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

enum AbilityText {
    trueForm(Ability.hitFrames, Ability.hitBuff, Ability.hitAll),
    retaliation(Ability.targetHatredFire, Ability.attackBuff),
    seamless(Ability.boostBuff, Ability.cleanse),
    defiance(Ability.armorFloor, Ability.stance),
    avertedEyes(Ability.helmetWear, Ability.visual),
    lifeAndDeath(Ability.stiff, Ability.attackFrames),
    unclouded(Ability.vision, Ability.underground),
    uprootEvil(Ability.swiftness, Ability.randomBuff),
    mercy(Ability.flightDamage, Ability.hitCap),
    slowPace(Ability.altitude, Ability.movingArmor),
    noSelf(Ability.ward, Ability.frames),
    slayAll(Ability.phantoms, Ability.endBonus),
    styx(Ability.erosion, Ability.environmentDamage),
    weakWater(Ability.mining, Ability.charge),
    raiseWaters(Ability.fluidImmunity, Ability.environmentImmunity),
    dragonTemple(Ability.fishing, Ability.aquatic),
    autumn(Ability.healPenalty, Ability.incomingDamage),
    hunger(Ability.exhaustion, Ability.food),
    agelessSpring(Ability.healthGrowth, Ability.healGrowth),
    lingeringTaste(Ability.sprint, Ability.starvation),
    deceit(Ability.outgoingDamage, Ability.experience),
    ragingFlame(Ability.heatHealing, Ability.heatBuff),
    fortuneAndTreasure(Ability.fortune, Ability.looting),
    earthOfficial(Ability.anvil, Ability.slots);

    private final Ability[] abilities;

    AbilityText(Ability... abilities) {
        this.abilities = abilities;
    }

    private boolean allEnabled() {
        for (Ability ability : abilities) if (!ability.enabled(true)) return false;
        return true;
    }

    static Component render(AbilityText first, AbilityText second, String key, Object... args) {
        if (first.allEnabled() && second.allEnabled()) return Component.translatable(key, args);
        boolean healthLoss = key.endsWith(".health_loss");
        String base = healthLoss ? key.substring(0, key.lastIndexOf('.')) : key;
        MutableComponent result = Component.empty();
        boolean visible = first.append(result, base, healthLoss, args, false);
        if (second.append(result, base, healthLoss, args, visible) || visible) return result;
        return Component.translatable(
                base.contains(".malice.")
                        ? "tooltip.the_long_travail.malice.disabled"
                        : "tooltip.the_long_travail.witness.disabled");
    }

    private boolean append(
            MutableComponent result,
            String base,
            boolean healthLoss,
            Object[] args,
            boolean separate) {
        String prefix = base + "." + name() + ".";
        boolean shown = false;
        for (Ability ability : abilities) {
            if (!ability.enabled(true)) continue;
            if (!shown) {
                if (separate) result.append("\n\n");
                String heading = healthLoss && this == trueForm ? "heading.health_loss" : "heading";
                result.append(Component.translatable(prefix + heading));
                shown = true;
            }
            String suffix = healthLoss && ability == Ability.visual ? ".health_loss" : "";
            result.append("\n")
                    .append(Component.translatable(prefix + ability.name() + suffix, args));
        }
        if (shown && this == agelessSpring) result.append("\n• {flourishing_progress}");
        return shown;
    }
}
