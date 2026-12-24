package com.skd.piglinaccord.mixin;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.skd.piglinaccord.life.PiglinEmotes;
import com.skd.piglinaccord.life.PiglinFood;
import com.skd.piglinaccord.life.PiglinGrowth;
import com.skd.piglinaccord.registry.ModMemoryModuleTypes;
import com.skd.piglinaccord.reputation.PiglinReputation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Piglin.class)
public class PiglinMixin {

    @Inject(method = "customServerAiStep", at = @At("TAIL"))
    private void piglinAccord$tickDecay(CallbackInfo ci) {
        Piglin piglin = (Piglin) (Object) this;
        PiglinReputation.tickDecay(piglin);
        PiglinFood.tick(piglin);
        PiglinGrowth.tick(piglin);
    }

    @ModifyExpressionValue(
            method = "brainProvider",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/monster/piglin/Piglin;MEMORY_TYPES:Lcom/google/common/collect/ImmutableList;"
            )
    )
    private ImmutableList<MemoryModuleType<?>> piglinAccord$addMemories(ImmutableList<MemoryModuleType<?>> original) {
        return ImmutableList.<MemoryModuleType<?>>builder()
                .addAll(original)
                .add(ModMemoryModuleTypes.BREEDING_TARGET.get())
                .add(ModMemoryModuleTypes.FED_RECENTLY.get())
                .build();
    }

    @WrapMethod(method = "mobInteract")
    private InteractionResult piglinAccord$interact(Player player, InteractionHand hand, Operation<InteractionResult> original) {
        Piglin piglin = (Piglin) (Object) this;
        ItemStack offered = player.getItemInHand(hand).copy();
        InteractionResult result = original.call(player, hand);
        if (!result.consumesAction()) {
            result = PiglinFood.offer(piglin, player, hand);
        }
        PiglinEmotes.onInteract(piglin, offered, result.consumesAction());
        return result;
    }
}
