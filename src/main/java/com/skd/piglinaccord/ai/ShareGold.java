package com.skd.piglinaccord.ai;

import com.google.common.collect.ImmutableMap;
import com.skd.piglinaccord.greed.PiglinGreed;
import com.skd.piglinaccord.life.PiglinEmotes;
import com.skd.piglinaccord.reputation.PiglinReputation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.piglin.Piglin;

import java.util.Optional;

public class ShareGold extends Behavior<Piglin> {

    public ShareGold() {
        super(ImmutableMap.of(
                MemoryModuleType.INTERACTION_TARGET, MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT
        ));
    }

    private Optional<Piglin> ally(Piglin owner) {
        return owner.getBrain()
                .getMemory(MemoryModuleType.INTERACTION_TARGET)
                .filter(Piglin.class::isInstance)
                .map(Piglin.class::cast)
                .filter(piglin -> BehaviorUtils.targetIsValid(owner.getBrain(), MemoryModuleType.INTERACTION_TARGET, owner.getType()));
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Piglin owner) {
        if (!PiglinGreed.isFullyEquipped(owner)) {
            return false;
        }
        return this.ally(owner).filter(ally -> PiglinGreed.canCraftFor(owner, ally)).isPresent();
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Piglin entity, long gameTime) {
        return this.checkExtraStartConditions(level, entity);
    }

    @Override
    protected void start(ServerLevel level, Piglin owner, long gameTime) {
        this.ally(owner).ifPresent(ally -> BehaviorUtils.lockGazeAndWalkToEachOther(owner, ally, 0.5F, 2));
    }

    @Override
    protected void tick(ServerLevel level, Piglin owner, long gameTime) {
        this.ally(owner).ifPresent(ally -> {
            if (owner.distanceToSqr(ally) <= 5.0) {
                BehaviorUtils.lockGazeAndWalkToEachOther(owner, ally, 0.5F, 2);
                PiglinReputation.exchangeGossip(owner, ally, gameTime);
                if (PiglinGreed.craftFor(owner, ally)) {
                    owner.swing(InteractionHand.OFF_HAND);
                    PiglinEmotes.show(ally, PiglinEmotes.ACCEPT);
                }
            }
        });
    }

    @Override
    protected void stop(ServerLevel level, Piglin entity, long gameTime) {
        entity.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
    }
}
