package com.skd.piglinaccord.ai;

import com.skd.piglinaccord.PiglinAccordConfig;
import com.skd.piglinaccord.registry.ModTags;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;

import java.util.Optional;

public final class PiglinTargets {

    private static final UniformInt HUNT_INTERVAL = TimeUtil.rangeOfSeconds(30, 120);

    private static NearestVisibleLivingEntities visible(LivingEntity entity) {
        return entity.getBrain()
                .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .orElse(NearestVisibleLivingEntities.empty());
    }

    public static void updateNemesis(LivingEntity piglin) {
        Brain<?> brain = piglin.getBrain();
        Optional<Mob> nemesis = visible(piglin)
                .findClosest(entity -> entity instanceof Mob
                        && entity.getType().is(ModTags.EntityTypes.PIGLINS_HATE)
                        && !piglin.isAlliedTo(entity))
                .map(Mob.class::cast);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS, nemesis);
    }

    public static void ignoreTeammates(LivingEntity piglin) {
        Brain<?> brain = piglin.getBrain();
        Optional<LivingEntity> zombified = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED);
        if (zombified.isPresent() && piglin.isAlliedTo(zombified.get())) {
            Optional<LivingEntity> replacement = visible(piglin)
                    .findClosest(entity -> entity.getType().is(ModTags.EntityTypes.PIGLINS_AVOID)
                            && !entity.getType().is(ModTags.EntityTypes.PIGLINS_HATE)
                            && !piglin.isAlliedTo(entity));
            brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, replacement);
        }

        Optional<Hoglin> huntable = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN);
        if (huntable.isPresent() && piglin.isAlliedTo(huntable.get())) {
            Optional<Hoglin> replacement = visible(piglin)
                    .findClosest(entity -> entity instanceof Hoglin hoglin && hoglin.canBeHunted()
                            && !piglin.isAlliedTo(hoglin))
                    .map(Hoglin.class::cast);
            brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN, replacement);
        }
    }

    public static void updateAdultPiglins(Hoglin hoglin) {
        Brain<?> brain = hoglin.getBrain();
        Optional<AbstractPiglin> closest = Optional.empty();
        int count = 0;
        for (LivingEntity entity : visible(hoglin)
                .findAll(entity -> entity instanceof AbstractPiglin adult && adult.isAdult())) {
            AbstractPiglin adult = (AbstractPiglin) entity;
            count++;
            if (closest.isEmpty()) {
                closest = Optional.of(adult);
            }
        }
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN, closest);
        brain.setMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, count);
    }

    public static boolean wantsToDance(LivingEntity piglin, LivingEntity victim, boolean original) {
        if (victim.getType().is(ModTags.EntityTypes.PIGLINS_HUNT)) {
            return original;
        }
        Level level = piglin.level();
        return RandomSource.create(level.getGameTime()).nextFloat() < PiglinAccordConfig.COMMON.DANCE_CHANCE.get();
    }

    public static void rememberHunt(LivingEntity victim) {
        if (victim.getType() == EntityType.HOGLIN || !victim.getType().is(ModTags.EntityTypes.PIGLINS_HUNT)) {
            return;
        }
        for (Piglin piglin : victim.level().getEntitiesOfClass(Piglin.class, victim.getBoundingBox().inflate(16.0))) {
            if (piglin.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, victim)) {
                piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.HUNTED_RECENTLY, true,
                        HUNT_INTERVAL.sample(piglin.getRandom()));
            }
        }
    }

    private PiglinTargets() {
    }
}
