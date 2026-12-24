package com.skd.piglinaccord.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.skd.piglinaccord.registry.ModTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zoglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Zoglin.class)
public class ZoglinMixin {

    @ModifyReturnValue(method = "isTargetable", at = @At("RETURN"))
    private boolean piglinAccord$ignoreTagged(boolean original, LivingEntity target) {
        return original && !target.getType().is(ModTags.EntityTypes.ZOGLINS_IGNORE);
    }
}
