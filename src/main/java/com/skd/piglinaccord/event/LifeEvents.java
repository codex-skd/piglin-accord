package com.skd.piglinaccord.event;

import com.skd.piglinaccord.PiglinAccord;
import com.skd.piglinaccord.ai.PiglinTargets;
import com.skd.piglinaccord.life.PiglinFood;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

@EventBusSubscriber(modid = PiglinAccord.MOD_ID)
public final class LifeEvents {

    @SubscribeEvent
    public static void onFinishUsingItem(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof Piglin piglin) {
            PiglinFood.onEaten(piglin, event.getItem());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        PiglinTargets.rememberHunt(event.getEntity());
    }

    private LifeEvents() {
    }
}
