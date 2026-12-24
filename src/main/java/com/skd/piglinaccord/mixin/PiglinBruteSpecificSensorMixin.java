package com.skd.piglinaccord.mixin;

import com.skd.piglinaccord.ai.PiglinTargets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.PiglinBruteSpecificSensor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PiglinBruteSpecificSensor.class)
public class PiglinBruteSpecificSensorMixin {

    @Inject(method = "doTick", at = @At("TAIL"))
    private void piglinAccord$updateTargets(ServerLevel level, LivingEntity entity, CallbackInfo ci) {
        PiglinTargets.updateNemesis(entity);
    }
}
