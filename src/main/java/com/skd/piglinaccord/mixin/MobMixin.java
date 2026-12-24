package com.skd.piglinaccord.mixin;

import com.skd.piglinaccord.life.PiglinEmotes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class MobMixin {

    @Inject(method = "handleEntityEvent", at = @At("HEAD"), cancellable = true)
    private void piglinAccord$showEmote(byte id, CallbackInfo ci) {
        if ((Object) this instanceof Piglin piglin && PiglinEmotes.handleEvent(piglin, id)) {
            ci.cancel();
        }
    }
}
