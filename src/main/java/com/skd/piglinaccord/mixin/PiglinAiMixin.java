package com.skd.piglinaccord.mixin;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import com.skd.piglinaccord.ai.PiglinBehaviors;
import com.skd.piglinaccord.ai.PiglinTargets;
import com.skd.piglinaccord.ai.StartAdmiringFood;
import com.skd.piglinaccord.barter.PiglinBarter;
import com.skd.piglinaccord.life.PiglinEmotes;
import com.skd.piglinaccord.life.PiglinFood;
import com.skd.piglinaccord.registry.ModTags;
import com.skd.piglinaccord.reputation.PiglinReputation;
import com.skd.piglinaccord.reputation.PiglinReputationEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(PiglinAi.class)
public class PiglinAiMixin {

    @ModifyReturnValue(method = "isLovedItem", at = @At("RETURN"))
    private static boolean piglinAccord$isLovedItem(boolean original, ItemStack item) {
        return original || PiglinBarter.isBarterItem(item);
    }

    @WrapOperation(
            method = {"stopHoldingOffHandItem", "wantsToPickup"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;isPiglinCurrency()Z"
            )
    )
    private static boolean piglinAccord$isBarterCurrency(ItemStack stack, Operation<Boolean> original) {
        return original.call(stack) || PiglinBarter.isBarterItem(stack);
    }

    @WrapOperation(
            method = "canAdmire",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;isPiglinCurrency()Z"
            )
    )
    private static boolean piglinAccord$admireLoved(ItemStack stack, Operation<Boolean> original) {
        return original.call(stack) || PiglinBarter.isLoved(stack);
    }

    @WrapOperation(
            method = "pickUpItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"
            )
    )
    private static boolean piglinAccord$takeOneBarterItem(ItemStack stack, Item item, Operation<Boolean> original) {
        return original.call(stack, item) && !PiglinBarter.isBarterItem(stack);
    }

    @Inject(method = "pickUpItem", at = @At("HEAD"))
    private static void piglinAccord$rememberGoldSource(Piglin piglin, ItemEntity itemEntity, CallbackInfo ci) {
        ItemStack stack = itemEntity.getItem();
        if (!PiglinBarter.isLoved(stack) && !PiglinFood.isFood(piglin, stack)) {
            return;
        }
        Entity owner = itemEntity.getOwner();
        PiglinReputation.setPreviousInteractor(piglin, owner);
        if (owner instanceof Player) {
            piglin.setPersistenceRequired();
        }
    }

    @Inject(method = "stopHoldingOffHandItem", at = @At("HEAD"))
    private static void piglinAccord$onStopHolding(Piglin piglin, boolean shouldBarter, CallbackInfo ci) {
        PiglinBarter.onStopHolding(piglin, piglin.getOffhandItem(), shouldBarter);
    }

    @WrapOperation(
            method = "stopHoldingOffHandItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/monster/piglin/PiglinAi;getBarterResponseItems(Lnet/minecraft/world/entity/monster/piglin/Piglin;)Ljava/util/List;"
            )
    )
    private static List<ItemStack> piglinAccord$getBarterLoot(Piglin piglin, Operation<List<ItemStack>> original,
                                                              @Local(ordinal = 0) ItemStack payment) {
        return PiglinBarter.getLoot(piglin, payment, () -> original.call(piglin));
    }

    @Inject(method = "mobInteract", at = @At("RETURN"))
    private static void piglinAccord$rememberInteractor(Piglin piglin, Player player, InteractionHand hand,
                                                        CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue().consumesAction()) {
            PiglinReputation.setPreviousInteractor(piglin, player);
            piglin.setPersistenceRequired();
        }
    }

    @ModifyExpressionValue(
            method = "angerNearbyPiglins",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"
            )
    )
    private static List<Piglin> piglinAccord$angerPiglins(List<Piglin> original, Player player, boolean angerOnlyIfCanSee) {
        if (player.level().isClientSide()) {
            return original;
        }
        List<Piglin> angerable = new ArrayList<>();
        for (Piglin piglin : original) {
            if (PiglinReputation.isAllyOrTeammate(piglin, player)) {
                continue;
            }
            angerable.add(piglin);
            if (piglin.getBrain().isActive(Activity.IDLE)
                    && (!angerOnlyIfCanSee || BehaviorUtils.canSee(piglin, player))) {
                PiglinReputation.add(piglin, PiglinReputationEvent.GOLD_STOLEN, player);
            }
        }
        return angerable;
    }

    @ModifyExpressionValue(
            method = "createIdleMovementBehaviors",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/common/collect/ImmutableList;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableList;"
            )
    )
    private static ImmutableList<Pair<? extends BehaviorControl<? super Piglin>, Integer>> piglinAccord$addIdleBehaviors(
            ImmutableList<Pair<? extends BehaviorControl<? super Piglin>, Integer>> original) {
        return PiglinBehaviors.withExtraIdleBehaviors(original);
    }

    @WrapOperation(
            method = "pickUpItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/monster/piglin/PiglinAi;eat(Lnet/minecraft/world/entity/monster/piglin/Piglin;)V"
            )
    )
    private static void piglinAccord$holdFood(Piglin piglin, Operation<Void> original, @Local ItemStack food) {
        if (PiglinFood.isFood(piglin, food)) {
            PiglinFood.hold(piglin, food);
        } else {
            original.call(piglin);
        }
    }

    @ModifyReturnValue(method = "wantsToPickup", at = @At("RETURN"))
    private static boolean piglinAccord$wantsToPickup(boolean original, Piglin piglin, ItemStack stack) {
        return original && PiglinFood.canPickUp(piglin, stack);
    }

    @Inject(method = "initCoreActivity", at = @At("TAIL"))
    private static void piglinAccord$addCoreBehaviors(Brain<Piglin> brain, CallbackInfo ci) {
        brain.addActivity(Activity.CORE, 9, ImmutableList.of(StartAdmiringFood.create()));
    }

    @ModifyReturnValue(method = "isZombified", at = @At("RETURN"))
    private static boolean piglinAccord$isAvoided(boolean original, EntityType<?> entityType) {
        return entityType.is(ModTags.EntityTypes.PIGLINS_AVOID);
    }

    @ModifyReturnValue(method = "wantsToDance", at = @At("RETURN"))
    private static boolean piglinAccord$wantsToDance(boolean original, LivingEntity piglin, LivingEntity target) {
        return PiglinTargets.wantsToDance(piglin, target, original);
    }

    @Inject(method = "setAngerTarget", at = @At("HEAD"))
    private static void piglinAccord$showAnger(AbstractPiglin piglin, LivingEntity target, CallbackInfo ci) {
        if (piglin instanceof Piglin angry
                && !angry.getBrain().isMemoryValue(MemoryModuleType.ANGRY_AT, target.getUUID())
                && Sensor.isEntityAttackableIgnoringLineOfSight(angry, target)) {
            PiglinEmotes.show(angry, PiglinEmotes.ANGER);
        }
    }
}
