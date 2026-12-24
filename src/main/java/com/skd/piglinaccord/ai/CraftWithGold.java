package com.skd.piglinaccord.ai;

import com.google.common.collect.ImmutableMap;
import com.skd.piglinaccord.greed.PiglinGreed;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.piglin.Piglin;

public class CraftWithGold extends Behavior<Piglin> {

    public CraftWithGold() {
        super(ImmutableMap.of(MemoryModuleType.ADMIRING_ITEM, MemoryStatus.VALUE_ABSENT));
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Piglin owner) {
        return PiglinGreed.canCraftFor(owner, owner);
    }

    @Override
    protected void start(ServerLevel level, Piglin entity, long gameTime) {
        PiglinGreed.craftFor(entity, entity);
    }
}
