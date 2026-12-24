package com.skd.piglinaccord.mixin;

import com.skd.piglinaccord.ai.PiglinTargets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.sensing.HoglinSpecificSensor;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HoglinSpecificSensor.class)
public class HoglinSpecificSensorMixin {

    @Inject(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/monster/hoglin/Hoglin;)V", at = @At("TAIL"))
    private void piglinAccord$countBrutes(ServerLevel level, Hoglin entity, CallbackInfo ci) {
        PiglinTargets.updateAdultPiglins(entity);
    }
}
