package com.skd.piglinaccord.ai;

import com.google.common.collect.ImmutableMap;
import com.skd.piglinaccord.life.HoglinFeeding;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;
import java.util.Comparator;

public class SeekFood extends Behavior<Hoglin> {

    private int cooldown;
    @Nullable
    private ItemEntity target;

    public SeekFood() {
        super(ImmutableMap.of(
                MemoryModuleType.ATE_RECENTLY, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.AVOID_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.NEAREST_REPELLENT, MemoryStatus.VALUE_ABSENT
        ), 200);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Hoglin hoglin) {
        if (this.cooldown-- > 0) {
            return false;
        }
        this.cooldown = 20 + hoglin.getRandom().nextInt(20);
        if (!HoglinFeeding.wantsFood(hoglin) || !EventHooks.canEntityGrief(level, hoglin)) {
            return false;
        }
        this.target = level.getEntitiesOfClass(ItemEntity.class, hoglin.getBoundingBox().inflate(8.0, 4.0, 8.0),
                        item -> hoglin.isFood(item.getItem()) && hoglin.hasLineOfSight(item))
                .stream()
                .min(Comparator.comparingDouble(hoglin::distanceToSqr))
                .orElse(null);
        return this.target != null;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Hoglin hoglin, long gameTime) {
        if (this.target == null || !this.target.isAlive() || !hoglin.isFood(this.target.getItem())
                || !HoglinFeeding.wantsFood(hoglin) || !this.target.closerThan(hoglin, 12.0)) {
            return false;
        }
        Brain<Hoglin> brain = hoglin.getBrain();
        return !brain.hasMemoryValue(MemoryModuleType.ATE_RECENTLY)
                && !brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                && !brain.hasMemoryValue(MemoryModuleType.AVOID_TARGET)
                && !brain.hasMemoryValue(MemoryModuleType.BREED_TARGET)
                && !brain.hasMemoryValue(MemoryModuleType.NEAREST_REPELLENT);
    }

    @Override
    protected void tick(ServerLevel level, Hoglin hoglin, long gameTime) {
        if (this.target == null) {
            return;
        }
        BehaviorUtils.setWalkAndLookTargetMemories(hoglin, this.target, 0.6F, 0);
        if (!this.target.hasPickUpDelay()
                && hoglin.getBoundingBox().inflate(1.0, 0.5, 1.0).intersects(this.target.getBoundingBox())) {
            HoglinFeeding.eat(hoglin, this.target);
        }
    }

    @Override
    protected void stop(ServerLevel level, Hoglin hoglin, long gameTime) {
        this.target = null;
        hoglin.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }
}
