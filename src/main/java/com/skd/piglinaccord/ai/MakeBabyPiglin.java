package com.skd.piglinaccord.ai;

import com.google.common.collect.ImmutableMap;
import com.skd.piglinaccord.life.PiglinEmotes;
import com.skd.piglinaccord.life.PiglinGrowth;
import com.skd.piglinaccord.registry.ModMemoryModuleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.piglin.Piglin;

import java.util.Optional;

public class MakeBabyPiglin extends Behavior<Piglin> {

    private long birthTimestamp;

    public MakeBabyPiglin() {
        super(ImmutableMap.of(
                ModMemoryModuleTypes.BREEDING_TARGET.get(), MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT
        ), 350, 350);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Piglin owner) {
        return this.isBreedingPossible(owner);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Piglin entity, long gameTime) {
        return gameTime <= this.birthTimestamp && this.isBreedingPossible(entity);
    }

    @Override
    protected void start(ServerLevel level, Piglin owner, long gameTime) {
        Piglin target = owner.getBrain().getMemory(ModMemoryModuleTypes.BREEDING_TARGET.get()).get();
        BehaviorUtils.lockGazeAndWalkToEachOther(owner, target, 0.5F, 2);
        PiglinEmotes.show(target, PiglinEmotes.LOVE);
        PiglinEmotes.show(owner, PiglinEmotes.LOVE);
        this.birthTimestamp = gameTime + 275 + owner.getRandom().nextInt(50);
    }

    @Override
    protected void tick(ServerLevel level, Piglin owner, long gameTime) {
        Piglin target = owner.getBrain().getMemory(ModMemoryModuleTypes.BREEDING_TARGET.get()).get();
        if (owner.distanceToSqr(target) <= 5.0) {
            BehaviorUtils.lockGazeAndWalkToEachOther(owner, target, 0.5F, 2);
            if (gameTime >= this.birthTimestamp) {
                PiglinGrowth.breed(level, owner, target);
            } else if (owner.getRandom().nextInt(35) == 0) {
                PiglinEmotes.show(target, PiglinEmotes.LOVE);
                PiglinEmotes.show(owner, PiglinEmotes.LOVE);
            }
        }
    }

    @Override
    protected void stop(ServerLevel level, Piglin entity, long gameTime) {
        entity.getBrain().eraseMemory(ModMemoryModuleTypes.BREEDING_TARGET.get());
    }

    private boolean isBreedingPossible(Piglin owner) {
        Brain<Piglin> brain = owner.getBrain();
        Optional<Piglin> optional = brain.getMemory(ModMemoryModuleTypes.BREEDING_TARGET.get());
        return optional.isPresent()
                && BehaviorUtils.targetIsValid(brain, ModMemoryModuleTypes.BREEDING_TARGET.get(), EntityType.PIGLIN)
                && PiglinGrowth.canBreed(owner)
                && PiglinGrowth.canBreed(optional.get());
    }
}
