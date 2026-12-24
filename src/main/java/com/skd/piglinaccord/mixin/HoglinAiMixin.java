package com.skd.piglinaccord.mixin;

import com.google.common.collect.ImmutableList;
import com.skd.piglinaccord.ai.SeekFood;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.hoglin.HoglinAi;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HoglinAi.class)
public class HoglinAiMixin {

    @Inject(method = "initCoreActivity", at = @At("TAIL"))
    private static void piglinAccord$addCoreBehaviors(Brain<Hoglin> brain, CallbackInfo ci) {
        brain.addActivity(Activity.CORE, 2, ImmutableList.of(new SeekFood()));
    }
}
