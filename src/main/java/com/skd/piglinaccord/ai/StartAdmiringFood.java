package com.skd.piglinaccord.ai;

import com.skd.piglinaccord.life.PiglinFood;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;

public final class StartAdmiringFood {

    public static BehaviorControl<Piglin> create() {
        return BehaviorBuilder.create(
                instance -> instance.group(
                                instance.present(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM),
                                instance.absent(MemoryModuleType.ADMIRING_ITEM),
                                instance.absent(MemoryModuleType.ADMIRING_DISABLED),
                                instance.absent(MemoryModuleType.DISABLE_WALK_TO_ADMIRE_ITEM)
                        )
                        .apply(instance, (wantedItem, admiringItem, admiringDisabled, disableWalkToAdmire) ->
                                (level, piglin, gameTime) -> {
                                    ItemEntity itemEntity = instance.get(wantedItem);
                                    if (!PiglinFood.isFood(piglin, itemEntity.getItem())) {
                                        return false;
                                    }
                                    admiringItem.setWithExpiry(true, 119L);
                                    return true;
                                })
        );
    }

    private StartAdmiringFood() {
    }
}
