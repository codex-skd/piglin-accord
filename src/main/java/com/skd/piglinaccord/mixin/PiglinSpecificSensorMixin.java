package com.skd.piglinaccord.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.skd.piglinaccord.ai.PiglinTargets;
import com.skd.piglinaccord.reputation.PiglinReputation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.PiglinSpecificSensor;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PiglinSpecificSensor.class)
public class PiglinSpecificSensorMixin {

    @WrapOperation(
            method = "doTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/monster/piglin/PiglinAi;isWearingGold(Lnet/minecraft/world/entity/LivingEntity;)Z"
            )
    )
    private boolean piglinAccord$toleratesAttire(LivingEntity player, Operation<Boolean> original,
                                                 ServerLevel level, LivingEntity entity) {
        return PiglinReputation.toleratesAttire(entity, player, original.call(player));
    }

    @Inject(method = "doTick", at = @At("TAIL"))
    private void piglinAccord$updateTargets(ServerLevel level, LivingEntity entity, CallbackInfo ci) {
        PiglinTargets.updateNemesis(entity);
        PiglinTargets.ignoreTeammates(entity);
    }
}
