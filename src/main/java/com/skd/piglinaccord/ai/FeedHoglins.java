package com.skd.piglinaccord.ai;

import com.google.common.collect.ImmutableMap;
import com.skd.piglinaccord.life.HoglinFeeding;
import com.skd.piglinaccord.registry.ModMemoryModuleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.Optional;

public class FeedHoglins extends Behavior<Piglin> {

    private static final int MAX_ADULTS = 4;
    private static final UniformInt FEEDING_INTERVAL = TimeUtil.rangeOfSeconds(30, 120);

    @Nullable
    private Hoglin target;

    public FeedHoglins() {
        super(ImmutableMap.of(
                ModMemoryModuleTypes.FED_RECENTLY.get(), MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.HUNTED_RECENTLY, MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.ANGRY_AT, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT
        ), 200);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Piglin piglin) {
        if (!piglin.isAdult()) {
            return false;
        }
        boolean crowded = piglin.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT).orElse(0)
                >= MAX_ADULTS;
        Optional<LivingEntity> found = piglin.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(entity -> entity instanceof Hoglin hoglin
                        && HoglinFeeding.wantsFood(hoglin)
                        && (hoglin.isBaby() || !crowded)
                        && !hoglin.getBrain().hasMemoryValue(MemoryModuleType.ATE_RECENTLY)));
        this.target = found.filter(Hoglin.class::isInstance)
                .map(Hoglin.class::cast)
                .orElse(null);
        return this.target != null;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Piglin piglin, long gameTime) {
        return this.target != null
                && this.target.isAlive()
                && this.target.closerThan(piglin, 16.0)
                && HoglinFeeding.wantsFood(this.target)
                && !piglin.getBrain().hasMemoryValue(ModMemoryModuleTypes.FED_RECENTLY.get())
                && !piglin.getBrain().hasMemoryValue(MemoryModuleType.ANGRY_AT);
    }

    @Override
    protected void tick(ServerLevel level, Piglin piglin, long gameTime) {
        if (this.target == null) {
            return;
        }
        BehaviorUtils.lockGazeAndWalkToEachOther(piglin, this.target, 0.5F, 1);
        if (piglin.distanceToSqr(this.target) <= 6.0) {
            piglin.swing(InteractionHand.OFF_HAND);
            BehaviorUtils.throwItem(piglin, new ItemStack(Items.CRIMSON_FUNGUS), this.target.position());
            piglin.getBrain().setMemoryWithExpiry(ModMemoryModuleTypes.FED_RECENTLY.get(), true,
                    FEEDING_INTERVAL.sample(piglin.getRandom()));
        }
    }

    @Override
    protected void stop(ServerLevel level, Piglin piglin, long gameTime) {
        this.target = null;
    }
}
