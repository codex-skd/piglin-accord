package com.skd.piglinaccord.life;

import com.skd.piglinaccord.registry.ModAttachments;
import com.skd.piglinaccord.reputation.PiglinReputation;
import com.skd.piglinaccord.reputation.PiglinReputationEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public final class PiglinFood {

    public static boolean isFood(Piglin piglin, ItemStack stack) {
        return stack.is(ItemTags.PIGLIN_FOOD) && stack.getFoodProperties(piglin) != null;
    }

    public static boolean isHoldingFood(Piglin piglin) {
        return isFood(piglin, piglin.getOffhandItem());
    }

    public static void hold(Piglin piglin, ItemStack food) {
        if (!piglin.getOffhandItem().isEmpty()) {
            piglin.spawnAtLocation(piglin.getOffhandItem());
        }
        piglin.setItemSlot(EquipmentSlot.OFFHAND, food);
        piglin.setGuaranteedDrop(EquipmentSlot.OFFHAND);
        piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.ADMIRING_ITEM, true, 119L);
        piglin.getBrain().eraseMemory(MemoryModuleType.TIME_TRYING_TO_REACH_ADMIRE_ITEM);
        piglin.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        piglin.getNavigation().stop();
    }

    public static InteractionResult offer(Piglin piglin, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isFood(piglin, stack) || piglin.isAggressive() || !piglin.getOffhandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (piglin.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (piglin.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_DISABLED)
                || piglin.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_ITEM)
                || piglin.getBrain().hasMemoryValue(MemoryModuleType.ATE_RECENTLY)) {
            return InteractionResult.PASS;
        }
        hold(piglin, stack.consumeAndReturn(1, player));
        PiglinReputation.setPreviousInteractor(piglin, player);
        piglin.setPersistenceRequired();
        return InteractionResult.CONSUME;
    }

    public static boolean canPickUp(Piglin piglin, ItemStack stack) {
        if (isHoldingFood(piglin)) {
            return false;
        }
        if (isFood(piglin, stack)) {
            return piglin.getOffhandItem().isEmpty();
        }
        return true;
    }

    public static void tick(Piglin piglin) {
        if (isHoldingFood(piglin) && !piglin.isUsingItem()
                && !piglin.getBrain().hasMemoryValue(MemoryModuleType.ATE_RECENTLY)) {
            piglin.startUsingItem(InteractionHand.OFF_HAND);
        }
    }

    public static void onEaten(Piglin piglin, ItemStack food) {
        FoodProperties properties = food.getFoodProperties(piglin);
        if (properties == null) {
            return;
        }
        piglin.heal(properties.nutrition());
        piglin.getData(ModAttachments.PIGLIN_AGE).increaseFoodLevel(properties.nutrition());
        piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.ATE_RECENTLY, true, 200L);
        PiglinReputation.addForPreviousInteractor(piglin, PiglinReputationEvent.FOOD_GIFT);
    }

    private PiglinFood() {
    }
}
