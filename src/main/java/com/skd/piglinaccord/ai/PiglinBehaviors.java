package com.skd.piglinaccord.ai;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import com.skd.piglinaccord.life.PiglinGrowth;
import com.skd.piglinaccord.registry.ModMemoryModuleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.InteractWith;
import net.minecraft.world.entity.monster.piglin.Piglin;

import java.util.List;

public final class PiglinBehaviors {

    private PiglinBehaviors() {
    }

    public static ImmutableList<Pair<? extends BehaviorControl<? super Piglin>, Integer>> withExtraIdleBehaviors(
            List<Pair<? extends BehaviorControl<? super Piglin>, Integer>> original) {
        ImmutableList.Builder<Pair<? extends BehaviorControl<? super Piglin>, Integer>> builder = ImmutableList.builder();
        builder.addAll(original);
        builder.add(Pair.of(new ShareGold(), 2));
        builder.add(Pair.of(new CraftWithGold(), 2));
        builder.add(Pair.of(new MakeBabyPiglin(), 3));
        builder.add(Pair.of(new FeedHoglins(), 2));
        builder.add(Pair.of(InteractWith.<Piglin, Piglin>of(EntityType.PIGLIN, 8, PiglinGrowth::canBreed,
                PiglinGrowth::canBreed, ModMemoryModuleTypes.BREEDING_TARGET.get(), 0.5F, 2), 1));
        return builder.build();
    }
}
