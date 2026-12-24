package com.skd.piglinaccord.mixin;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.skd.piglinaccord.life.HoglinFeeding;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hoglin.class)
public class HoglinMixin {

    @ModifyExpressionValue(
            method = "brainProvider",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/monster/hoglin/Hoglin;MEMORY_TYPES:Lcom/google/common/collect/ImmutableList;"
            )
    )
    private ImmutableList<MemoryModuleType<?>> piglinAccord$addMemories(ImmutableList<MemoryModuleType<?>> original) {
        return ImmutableList.<MemoryModuleType<?>>builder()
                .addAll(original)
                .add(MemoryModuleType.ATE_RECENTLY)
                .build();
    }

    @WrapOperation(
            method = "mobInteract",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/Animal;mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"
            )
    )
    private InteractionResult piglinAccord$reactToFood(Hoglin hoglin, Player player, InteractionHand hand,
                                                       Operation<InteractionResult> original) {
        boolean food = hoglin.isFood(player.getItemInHand(hand));
        InteractionResult result = original.call(hoglin, player, hand);
        if (food) {
            HoglinFeeding.onOffered(hoglin, result.consumesAction());
        }
        return result;
    }
}
